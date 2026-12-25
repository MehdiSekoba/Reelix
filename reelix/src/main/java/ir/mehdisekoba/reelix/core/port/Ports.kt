package ir.mehdisekoba.reelix.core.port

/** Time and posting, abstracted so the engine can run in plain JVM tests. */
interface Scheduler {
  fun now(): Long
  fun post(task: Runnable)
  fun postDelayed(task: Runnable, delayMs: Long)
  fun cancel(task: Runnable)
}

/** Opaque handle of the UI that shows a video; implemented by [ReelixVideoState]. Not for apps. */
interface HostUi

const val POSITION_UNKNOWN = -1L

/** One player (or external player such as YouTube) working for one video key. */
interface PlaybackSlot {
  /** [startPositionMs] < 0 means from the beginning (or the item's default). */
  fun prepare(media: Any, startPositionMs: Long)
  fun setPlaying(playing: Boolean)
  fun setOptions(loop: Boolean, volume: Float)
  fun restartIfEnded()

  /** null: forget the position (ended, live); [POSITION_UNKNOWN]: leave it as it is. */
  fun positionToSave(): Long?
  fun seekTo(positionMs: Long)
  fun bind(ui: HostUi?)

  /** Gives the player back; an external slot only stops. */
  fun release()
}

interface SlotFactory {
  fun create(): PlaybackSlot
  /** Drops idle players, under memory pressure. */
  fun trim()
  fun clear()
}
