package ir.mehdisekoba.reelix.runtime

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.lifecycle.ViewModel
import ir.mehdisekoba.reelix.config.ReelixConfig
import ir.mehdisekoba.reelix.core.port.Scheduler

internal class HandlerScheduler : Scheduler {
  private val handler = Handler(Looper.getMainLooper())
  override fun now() = SystemClock.uptimeMillis()
  override fun post(task: Runnable) { handler.post(task) }
  override fun postDelayed(task: Runnable, delayMs: Long) { handler.postDelayed(task, delayMs) }
  override fun cancel(task: Runnable) = handler.removeCallbacks(task)
}

/** Keeps the [Reelix] alive over configuration changes. */
internal class ReelixViewModel(context: Context, config: ReelixConfig) : ViewModel() {
  val reelix = Reelix(context, config)
  override fun onCleared() = reelix.release()
}
