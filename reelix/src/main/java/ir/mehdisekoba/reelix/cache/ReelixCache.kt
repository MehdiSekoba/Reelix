@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package ir.mehdisekoba.reelix.cache

import android.content.Context
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import java.io.File

/** Disk cache shared by all players. SimpleCache allows only one instance per directory. */
object ReelixCache {
  private var cache: SimpleCache? = null

  @Synchronized
  private fun get(context: Context, maxBytes: Long): SimpleCache =
    cache ?: SimpleCache(
      File(context.cacheDir, "reelix_media"),
      LeastRecentlyUsedCacheEvictor(maxBytes),
      StandaloneDatabaseProvider(context),
    ).also { cache = it }

  /** [maxBytes] is read only the first time. */
  fun mediaSourceFactory(context: Context, maxBytes: Long = 256L * 1024 * 1024): DefaultMediaSourceFactory {
    require(maxBytes > 0L) { "maxBytes must be > 0" }
    val app = context.applicationContext
    val dataSource = CacheDataSource.Factory()
      .setCache(get(app, maxBytes))
      .setUpstreamDataSourceFactory(DefaultDataSource.Factory(app))
      .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
    return DefaultMediaSourceFactory(app).setDataSourceFactory(dataSource)
  }
}
