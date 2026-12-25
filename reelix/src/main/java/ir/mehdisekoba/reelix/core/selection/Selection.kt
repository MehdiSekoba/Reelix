package ir.mehdisekoba.reelix.core.selection

/** What one on-screen host looks like right now. Pure Kotlin, so it is unit testable. */
internal data class HostSnapshot(
  val hostId: Int,
  val key: Any,
  val visibleFraction: Float,
  val distanceToCenter: Float,
  val layer: Int,
  val autoPlay: Boolean,
  val threshold: Float,
  val bucketId: Int = 0,
  val top: Float = 0f,
  val left: Float = 0f,
  val order: Int = hostId,
  /** External players are managed by their integration and do not consume the Media3 pool. */
  val external: Boolean = false,
) {
  val eligible: Boolean get() = visibleFraction > 0f && visibleFraction >= threshold

  fun toCandidate() = PlaybackCandidate(key, bucketId, visibleFraction, distanceToCenter, top, left, order)
}

/** Effective rules of a bucket; `locked` already includes the locks of its parents. */
internal data class BucketRule(
  val strategy: PlaybackStrategy = PlaybackStrategies.ClosestToCenter,
  val maxPlaying: Int = 1,
  val locked: Boolean = false,
  val parentId: Int? = null,
)

internal data class Decision(
  /** Keys that should own a player, mapped to the host that shows it. Ordered by importance. */
  val active: Map<Any, Int>,
  val playing: Set<Any>,
)

internal fun decide(
  hosts: List<HostSnapshot>,
  userStarted: Any?,
  userPaused: Set<Any>,
  maxPlaying: Int,
  maxPlayers: Int,
  buckets: Map<Int, BucketRule> = emptyMap(),
  globalStrategy: PlaybackStrategy = PlaybackStrategies.ClosestToCenter,
): Decision {
  // A visible higher layer (fullscreen) hides everything below it.
  val topLayer = hosts.filter { it.visibleFraction > 0f }.maxOfOrNull { it.layer }
    ?: return Decision(emptyMap(), emptySet())

  // One host per key: the most visible, then the closest to the center.
  val bestPerKey = hosts.filter { it.layer == topLayer }
    .groupBy { it.key }
    .map { (_, same) ->
      same.sortedWith(
        compareByDescending<HostSnapshot> { it.visibleFraction }.thenBy { it.distanceToCenter },
      ).first()
    }
  fun rule(h: HostSnapshot) = buckets[h.bucketId] ?: BucketRule()

  val playable = bestPerKey.filter { it.eligible && !rule(it).locked && it.key !in userPaused }

  val manual = playable.firstOrNull { it.key == userStarted }
  val playingKeys: Set<Any> = if (manual != null) {
    // Explicit user intent takes priority over automatic bucket selection.
    setOf(manual.key)
  } else {
    val candidates = playable.filter { it.autoPlay }
    val byBucket = candidates.groupBy { it.bucketId }

    // Select bottom-up: each bucket first applies its own strategy and limit to its
    // direct candidates plus the winners of its child buckets. This makes a parent's
    // maxPlaying a real aggregate limit over its complete subtree.
    val visiting = HashSet<Int>()
    val selectedByBucket = HashMap<Int, List<PlaybackCandidate>>()
    val childrenByParent = HashMap<Int, MutableList<Int>>()
    buckets.forEach { (childId, rule) ->
      rule.parentId?.let { parentId ->
        childrenByParent.getOrPut(parentId) { ArrayList() }.add(childId)
      }
    }

    fun selectBucket(bucketId: Int): List<PlaybackCandidate> {
      selectedByBucket[bucketId]?.let { return it }
      // Defensive cycle protection. Cycles are rejected by PlaybackEngine when registered;
      // this also keeps this pure selector safe when called directly from tests.
      if (!visiting.add(bucketId)) return emptyList()

      val pool = ArrayList<PlaybackCandidate>()
      pool.addAll(byBucket[bucketId].orEmpty().map { it.toCandidate() })
      childrenByParent[bucketId].orEmpty().forEach { childId ->
        pool.addAll(selectBucket(childId))
      }

      val bucketRule = buckets[bucketId] ?: BucketRule()
      val selected = bucketRule.strategy.select(pool).take(bucketRule.maxPlaying)
      visiting.remove(bucketId)
      selectedByBucket[bucketId] = selected
      return selected
    }

    // Registered root buckets and unregistered bucket IDs are independent roots.
    val roots = LinkedHashSet<Int>()
    roots += byBucket.keys.filter { it !in buckets }
    roots += buckets.keys.filter { id ->
      val parent = buckets[id]?.parentId
      parent == null || parent !in buckets
    }

    val rootWinners = ArrayList<PlaybackCandidate>()
    roots.forEach { rootId -> rootWinners += selectBucket(rootId) }
    globalStrategy.select(rootWinners)
      .take(minOf(maxPlaying, maxPlayers))
      .mapTo(LinkedHashSet()) { it.key }
  }

  val ranked = bestPerKey.sortedWith(
    compareByDescending<HostSnapshot> { it.key in playingKeys }
      .thenByDescending { it.eligible }
      .thenByDescending { it.visibleFraction > 0f }
      .thenBy { it.distanceToCenter },
  )
  val active = LinkedHashMap<Any, Int>()
  var pooledCount = 0
  ranked.forEach { host ->
    if (host.external || pooledCount < maxPlayers) {
      active[host.key] = host.hostId
      if (!host.external) pooledCount++
    }
  }
  return Decision(active, playingKeys.filterTo(LinkedHashSet()) { it in active })
}
