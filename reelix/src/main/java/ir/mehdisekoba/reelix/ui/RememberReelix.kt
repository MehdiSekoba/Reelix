package ir.mehdisekoba.reelix.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import ir.mehdisekoba.reelix.runtime.ReelixViewModel
import ir.mehdisekoba.reelix.config.ReelixConfig
import ir.mehdisekoba.reelix.runtime.Reelix

private const val SAVED_KEY = "ir.mehdisekoba.reelix.positions"

/**
 * Returns the [Reelix] of the current ViewModelStoreOwner (Activity or navigation entry), so players
 * and positions survive configuration changes; positions of String/Int/Long keys also survive
 * process death. [config] is read only when it is first created.
 */
@Composable
fun rememberReelix(config: ReelixConfig = ReelixConfig()): Reelix {
  val appContext = LocalContext.current.applicationContext
  val reelix = viewModel { ReelixViewModel(appContext, config) }.reelix

  val registry = LocalSaveableStateRegistry.current
  DisposableEffect(reelix, registry) {
    (registry?.consumeRestored(SAVED_KEY) as? List<*>)?.filterIsInstance<String>()?.let(reelix::importState)
    val entry = registry?.registerProvider(SAVED_KEY) { reelix.exportState() }
    onDispose { entry?.unregister() }
  }

  LifecycleStartEffect(reelix) {
    reelix.start()
    onStopOrDispose { reelix.stop() }
  }
  return reelix
}
