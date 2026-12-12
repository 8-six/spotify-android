package com.quackify.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache

/**
 * Artwork is the bulk of what the app draws, and the CDN serves immutable
 * URLs, so the loader keeps more in memory and on disk than Coil's defaults
 * and trusts the cache instead of revalidating.
 */
class QuackifyApp : Application(), ImageLoaderFactory {

    override fun newImageLoader(): ImageLoader = ImageLoader.Builder(this)
        .memoryCache { MemoryCache.Builder(this).maxSizePercent(0.25).build() }
        .diskCache {
            DiskCache.Builder()
                .directory(cacheDir.resolve("artwork"))
                .maxSizeBytes(DISK_CACHE_BYTES)
                .build()
        }
        .respectCacheHeaders(false)
        .crossfade(false)
        .build()

    private companion object {
        const val DISK_CACHE_BYTES = 384L * 1024 * 1024
    }
}
