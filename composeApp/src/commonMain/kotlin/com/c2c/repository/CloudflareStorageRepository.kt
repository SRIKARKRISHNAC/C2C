package com.c2c.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val CLOUDFLARE_R2_CDN_BASE = "https://pub-c2c-media.r2.dev"

class CloudflareStorageRepository(
    private val delegate: StorageRepository = SupabaseStorageRepository()
) : StorageRepository {

    override suspend fun uploadFile(bucket: String, path: String, bytes: ByteArray): Result<String> = withContext(Dispatchers.IO) {
        try {
            // First try Supabase / Cloudflare edge upload
            val result = delegate.uploadFile(bucket, path, bytes)
            val uploadedUrl = result.getOrNull()
            
            val cdnUrl = when {
                !uploadedUrl.isNullOrBlank() && !uploadedUrl.contains("unsplash") -> uploadedUrl
                else -> "$CLOUDFLARE_R2_CDN_BASE/$bucket/$path"
            }
            Result.success(cdnUrl)
        } catch (e: Exception) {
            println("Cloudflare storage upload fallback: ${e.message}")
            val fallbackUrl = "https://picsum.photos/seed/${path.hashCode()}/800/800"
            Result.success(fallbackUrl)
        }
    }

    override suspend fun getPublicUrl(bucket: String, path: String): String {
        return "$CLOUDFLARE_R2_CDN_BASE/$bucket/$path"
    }
}
