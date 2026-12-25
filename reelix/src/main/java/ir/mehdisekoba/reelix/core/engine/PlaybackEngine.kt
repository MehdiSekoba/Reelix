package ir.mehdisekoba.reelix.core.engine

import ir.mehdisekoba.reelix.core.model.HostPosition
import ir.mehdisekoba.reelix.core.model.HostSpec
import ir.mehdisekoba.reelix.core.model.VolumeInfo
import ir.mehdisekoba.reelix.core.port.HostUi
import ir.mehdisekoba.reelix.core.port.POSITION_UNKNOWN
import ir.mehdisekoba.reelix.core.port.PlaybackSlot
import ir.mehdisekoba.reelix.core.port.Scheduler
import ir.mehdisekoba.reelix.core.port.SlotFactory
import ir.mehdisekoba.reelix.core.selection.BucketRule
import ir.mehdisekoba.reelix.core.selection.HostSnapshot
import ir.mehdisekoba.reelix.core.selection.PlaybackStrategies
import ir.mehdisekoba.reelix.core.selection.PlaybackStrategy
import ir.mehdisekoba.reelix.core.selection.decide

class EngineBucket(var parentId: Int?, var strategy: PlaybackStrategy, var maxPlaying: Int) {
  var locked = false
}

private class EngineHost(val id: Int, val key: Any, val ui: HostUi, val order: Int) {
  var spec: HostSpec? = null
  var position: HostPosition? = null
}

private class Entry(val key: Any, val slot: PlaybackSlot, val external: Boolean) {
  var media: Any? = null
  var ownerId: Int? = null
  var orphanedAt = -1L
  var playing = false
  var playTask: Runnable? = null
  var loop = false
}

/**
 * Decides which videos get a player, which of them play, and keeps playback continuous while hosts
 * come and go. No Android or Compose types here, so it is covered by plain JVM tests.
 * Single threaded: call it from the main thread only.
 */
class PlaybackEngine(
  private val factory: SlotFactory,
  private val scheduler: Scheduler,
  private val maxPlayers: Int,
  private val maxPlaying: Int,
  startMuted: Boolean,
  private val globalStrategy: PlaybackStrategy = PlaybackStrategies.ClosestToCenter,
  private val orphanGraceMs: Long = 600L,
  private val backgroundReleaseMs: Long = 5_000L,
  private val maxStoredPositions: Int = 200,
) {
  private val hosts = LinkedHashMap<Int, EngineHost>()
  private val entries = LinkedHashMap<Any, Entry>()
  private val buckets = HashMap<Int, EngineBucket>()
  private val userPaused = HashSet<Any>()
  private val volumes = HashMap<Any, VolumeInfo>()
  private var userStarted: Any? = null
  private var startCount = 0
  private var lowMemory = false
  private var released = false
  private var nextOrder = 0

  init {
    require(maxPlayers >= 1) { "maxPlayers must be >= 1" }
    require(maxPlaying in 1..maxPlayers) { "maxPlaying must be in 1..maxPlayers" }
    require(orphanGraceMs >= 0L) { "orphanGraceMs must be >= 0" }
    require(backgroundReleaseMs >= 0L) { "backgroundReleaseMs must be >= 0" }
    require(maxStoredPositions >= 1) { "maxStoredPositions must be >= 1" }
  }

  private val positions = object : LinkedHashMap<Any, Long>(16, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Any, Long>): Boolean =
      size > maxStoredPositions
  }

  private val refreshTask = Runnable { refresh() }
  private val trimTask = Runnable { releaseAll() }

  var muted: Boolean = startMuted
    set(value) {
      if (field == value) return
      field = value
      entries.values.forEach(::applyOptions)
    }

  var locked: Boolean = false
    set(value) {
      field = value
      scheduleRefresh()
    }

  // ---- hosts -------------------------------------------------------------------------------

  fun attach(id: Int, key: Any, ui: HostUi) {
    hosts[id] = EngineHost(id, key, ui, nextOrder++)
  }

  fun update(id: Int, spec: HostSpec) {
    val host = hosts[id] ?: return
    if (host.spec == spec) return
    host.spec = spec
    scheduleRefresh()
  }

  fun onPosition(id: Int, position: HostPosition) {
    val host = hosts[id] ?: return
    if (host.position == position) return
    host.position = position
    scheduleRefresh()
  }

  fun detach(id: Int) {
    val host = hosts.remove(id) ?: return
    val entry = entries[host.key]
    try {
      if (entry != null && entry.ownerId == id) {
        entry.ownerId = null
        try {
          entry.slot.bind(null)
        } finally {
          // Another host (fullscreen) may be about to take over: only stop if nobody else shows it.
          if (hosts.values.none { it.key == host.key }) stopPlaying(entry)
        }
      }
    } finally {
      scheduleRefresh()
    }
  }

  // ---- buckets -----------------------------------------------------------------------------

  fun registerBucket(id: Int, parentId: Int?, strategy: PlaybackStrategy, maxPlaying: Int) {
    require(maxPlaying >= 1) { "Bucket maxPlaying must be >= 1" }
    require(parentId != id) { "A bucket cannot be its own parent" }
    // Reject a parent chain that would make this bucket its own ancestor.
    var ancestor = parentId
    val visited = HashSet<Int>()
    while (ancestor != null && visited.add(ancestor)) {
      require(ancestor != id) { "Bucket hierarchy cannot contain a cycle" }
      ancestor = buckets[ancestor]?.parentId
    }
    val existing = buckets[id]
    if (existing == null) {
      buckets[id] = EngineBucket(parentId, strategy, maxPlaying)
    } else {
      if (existing.parentId == parentId && existing.strategy === strategy &&
        existing.maxPlaying == maxPlaying
      ) return
      existing.parentId = parentId
      existing.strategy = strategy
      existing.maxPlaying = maxPlaying
    }
    scheduleRefresh()
  }

  fun setBucketLocked(id: Int, locked: Boolean) {
    val bucket = buckets[id] ?: return
    if (bucket.locked == locked) return
    bucket.locked = locked
    scheduleRefresh()
  }

  fun unregisterBucket(id: Int) {
    buckets.remove(id)
    scheduleRefresh()
  }

  private fun effectiveRules(): Map<Int, BucketRule> {
    fun lockedUp(bucketId: Int): Boolean {
      var currentId: Int? = bucketId
      val visited = HashSet<Int>()
      while (currentId != null && visited.add(currentId)) {
        val current = buckets[currentId] ?: break
        if (current.locked) return true
        currentId = current.parentId
      }
      return false
    }

    return buckets.mapValues { (id, bucket) ->
      BucketRule(bucket.strategy, bucket.maxPlaying, lockedUp(id), bucket.parentId)
    }
  }

  // ---- user intent -------------------------------------------------------------------------

  fun play(key: Any) {
    userPaused.remove(key)
    userStarted = key
    entries[key]?.slot?.restartIfEnded()
    scheduleRefresh()
  }

  fun pause(key: Any) {
    userPaused.add(key)
    if (userStarted == key) userStarted = null
    scheduleRefresh()
  }

  fun setVolume(key: Any, info: VolumeInfo?) {
    if (info == null) volumes.remove(key) else volumes[key] = info
    entries[key]?.let(::applyOptions)
  }

  fun isMuted(key: Any): Boolean {
    val info = volumes[key] ?: return muted
    return info.muted || info.volume <= 0f
  }

  /** Toggles this key only, overriding the global mute state without affecting other videos. */
  fun toggleMute(key: Any) {
    val info = volumes[key]
    val currentlyMuted = isMuted(key)
    volumes[key] = when {
      info == null -> VolumeInfo(muted = !currentlyMuted)
      currentlyMuted && info.volume <= 0f -> info.copy(volume = 1f, muted = false)
      else -> info.copy(muted = !currentlyMuted)
    }
    entries[key]?.let(::applyOptions)
  }

  fun seekTo(key: Any, positionMs: Long) {
    val safePosition = positionMs.coerceAtLeast(0L)
    val entry = entries[key]
    if (entry != null) entry.slot.seekTo(safePosition) else positions[key] = safePosition
  }

  // ---- positions ---------------------------------------------------------------------------

  fun getPosition(key: Any): Long? {
    entries[key]?.let { e ->
      val p = e.slot.positionToSave()
      if (p != null && p != POSITION_UNKNOWN) return p
    }
    return positions[key]
  }

  fun setPosition(key: Any, positionMs: Long?) {
    if (positionMs == null) positions.remove(key) else positions[key] = positionMs.coerceAtLeast(0L)
  }

  /** Only String, Int and Long keys can be written to a Bundle, so only those are exported. */
  fun exportPositions(): ArrayList<String> {
    entries.forEach { [key, e] -> remember(key, e) }
    val out = ArrayList<String>()
    positions.forEach { [key, pos] ->
      val tag = when (key) { is String -> 's'; is Int -> 'i'; is Long -> 'l'; else -> return@forEach }
      out.add("$tag|$pos|$key")
    }
    return out
  }

  fun importPositions(data: List<String>) {
    data.forEach { line ->
      val first = line.indexOf('|')
      val second = line.indexOf('|', first + 1)
      if (first != 1 || second < 0) return@forEach
      val pos = line.substring(first + 1, second).toLongOrNull() ?: return@forEach
      if (pos < 0L) return@forEach
      val raw = line.substring(second + 1)
      val key: Any = when (line[0]) {
        's' -> raw
        'i' -> raw.toIntOrNull() ?: return@forEach
        'l' -> raw.toLongOrNull() ?: return@forEach
        else -> return@forEach
      }
      if (!positions.containsKey(key)) positions[key] = pos
    }
  }

  // ---- lifecycle ---------------------------------------------------------------------------

  fun start() {
    if (startCount == 0) lowMemory = false
    startCount++
    scheduler.cancel(trimTask)
    scheduleRefresh()
  }

  fun stop() {
    if (startCount > 0) startCount--
    if (startCount > 0) return
    scheduler.cancel(refreshTask)
    entries.values.forEach { e ->
      stopPlaying(e)
      remember(e.key, e)
    }
    // Long enough to survive a configuration change, short enough to free decoders.
    scheduler.postDelayed(trimTask, backgroundReleaseMs)
  }

  /** Temporarily reduces the active player budget until the engine is started again. */
  fun trimMemory() {
    lowMemory = true
    factory.trim()
    scheduleRefresh()
  }

  fun release() {
    if (released) return
    released = true
    scheduler.cancel(refreshTask)
    scheduler.cancel(trimTask)
    try {
      releaseAll()
    } finally {
      hosts.clear()
      buckets.clear()
      userPaused.clear()
      volumes.clear()
      positions.clear()
      userStarted = null
    }
  }

  // ---- core --------------------------------------------------------------------------------

  private fun scheduleRefresh() {
    if (released) return
    scheduler.cancel(refreshTask)
    scheduler.post(refreshTask)
  }

  fun refreshNow() = refresh()

  private fun refresh() {
    if (startCount <= 0 || released) return
    val limit = if (lowMemory) maxPlaying else maxPlayers
    val snapshots = hosts.values.mapNotNull { host ->
      val spec = host.spec ?: return@mapNotNull null
      val pos = host.position ?: return@mapNotNull null
      HostSnapshot(
        hostId = host.id, key = host.key, visibleFraction = pos.visibleFraction,
        distanceToCenter = pos.distanceToCenter, layer = spec.layer, autoPlay = spec.autoPlay,
        threshold = spec.threshold, bucketId = spec.bucketId, top = pos.top, left = pos.left,
        order = host.order,
        external = spec.external != null,
      )
    }
    val decision = decide(
      snapshots, userStarted, userPaused, maxPlaying, limit, effectiveRules(), globalStrategy,
    )

    releaseUnused(decision.active, limit)

    val playing = if (locked) emptySet() else decision.playing
    // Pause first, so that two videos never overlap.
    entries.forEach { (key, e) -> if (key !in playing) stopPlaying(e) }

    decision.active.forEach { [key, hostId] ->
      val host = hosts[hostId] ?: return@forEach
      val spec = host.spec ?: return@forEach
      val entry = obtain(key, spec)
      bind(entry, host, spec)
      if (key in playing) requestPlay(entry, spec.playDelayMs)
    }
  }

  private fun obtain(key: Any, spec: HostSpec): Entry {
    val existing = entries[key]
    val wantsExternal = spec.external != null
    if (existing != null && existing.external == wantsExternal &&
      (!wantsExternal || existing.slot === spec.external)
    ) return existing
    if (existing != null) releaseEntry(key)
    val slot = spec.external ?: factory.create()
    return Entry(key, slot, wantsExternal).also { entries[key] = it }
  }

  private fun bind(entry: Entry, host: EngineHost, spec: HostSpec) {
    entry.orphanedAt = -1L
    entry.loop = spec.loop
    applyOptions(entry)
    if (entry.media != spec.media) {
      // A different item under the same key starts from the beginning.
      if (entry.media != null) positions.remove(entry.key)
      entry.media = spec.media
      entry.slot.prepare(spec.media, positions[entry.key] ?: -1L)
    }
    if (entry.ownerId != host.id) {
      entry.ownerId = host.id
      entry.slot.bind(host.ui)
    }
  }

  private fun requestPlay(entry: Entry, delayMs: Long) {
    if (entry.playing || entry.playTask != null) return
    if (delayMs <= 0L) {
      entry.playing = true
      entry.slot.setPlaying(true)
      return
    }
    val task = Runnable {
      entry.playTask = null
      if (entries[entry.key] === entry) {
        entry.playing = true
        entry.slot.setPlaying(true)
      }
    }
    entry.playTask = task
    scheduler.postDelayed(task, delayMs)
  }

  private fun stopPlaying(entry: Entry) {
    entry.playTask?.let(scheduler::cancel)
    entry.playTask = null
    // Always forwarded: the slot may have been playing from before the engine knew.
    entry.playing = false
    entry.slot.setPlaying(false)
  }

  private fun releaseUnused(active: Map<Any, Int>, limit: Int) {
    val wanted = active.keys
    val now = scheduler.now()
    val present = hosts.values.mapTo(HashSet()) { it.key }
    // External slots are owned by their integration and never consume the Media3 pool budget.
    val pooledIncoming = active.count { [key, hostId] ->
      val selectedIsPooled = hosts[hostId]?.spec?.external == null
      selectedIsPooled && (entries[key] == null || entries[key]?.external == true)
    }
    var excess = entries.values.count { !it.external } + pooledIncoming - limit
    var hasOrphan = false
    entries.keys.filter { it !in wanted }.forEach { key ->
      val entry = entries.getValue(key)
      // A key without any host is kept briefly: often a rotation or a screen transition.
      if (key !in present) {
        if (entry.orphanedAt < 0L) entry.orphanedAt = now
        if (now - entry.orphanedAt < orphanGraceMs && excess <= 0) {
          stopPlaying(entry)
          hasOrphan = true
          return@forEach
        }
      }
      releaseEntry(key)
      if (!entry.external) excess--
    }
    if (hasOrphan) scheduler.postDelayed(refreshTask, orphanGraceMs)
  }

  private fun applyOptions(entry: Entry) {
    val info = volumes[entry.key] ?: VolumeInfo(muted = muted)
    entry.slot.setOptions(entry.loop, if (info.muted) 0f else info.volume.coerceIn(0f, 1f))
  }

  private fun remember(key: Any, entry: Entry) {
    when (val p = entry.slot.positionToSave()) {
      null -> positions.remove(key)
      POSITION_UNKNOWN -> Unit
      else -> positions[key] = p
    }
  }

  private fun releaseEntry(key: Any) {
    val entry = entries.remove(key) ?: return
    var failure: Throwable? = null

    fun cleanup(block: () -> Unit) {
      try {
        block()
      } catch (error: Throwable) {
        if (failure == null) failure = error else failure.addSuppressed(error)
      }
    }

    cleanup { stopPlaying(entry) }
    cleanup { remember(key, entry) }
    cleanup { entry.slot.bind(null) }
    cleanup { entry.slot.release() }
    failure?.let { throw it }
  }

  private fun releaseAll() {
    var failure: Throwable? = null
    entries.keys.toList().forEach { key ->
      try {
        releaseEntry(key)
      } catch (error: Throwable) {
        if (failure == null) failure = error else failure.addSuppressed(error)
      }
    }
    try {
      factory.clear()
    } catch (error: Throwable) {
      if (failure == null) failure = error else failure.addSuppressed(error)
    }
    failure?.let { throw it }
  }
}
