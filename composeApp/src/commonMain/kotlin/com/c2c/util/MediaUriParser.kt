package com.c2c.util

import android.net.Uri

/**
 * Helper to parse media URLs and Android Content URIs for Coil 3 compatibility.
 * If a raw String starts with "content://" or "file://", parses it as android.net.Uri.
 * If blank or fragile Unsplash link, returns a high-speed Picsum seed fallback URL.
 */
fun parseMediaModel(urlOrUri: String?, postId: String = "c2c_post"): Any {
    val trimmed = urlOrUri?.trim() ?: ""
    return when {
        trimmed.startsWith("content://") || trimmed.startsWith("file://") -> {
            try {
                Uri.parse(trimmed)
            } catch (e: Exception) {
                trimmed
            }
        }
        trimmed.isBlank() || trimmed.contains("unsplash") -> {
            val seed = if (postId.isNotBlank()) postId else "post_${trimmed.hashCode()}"
            "https://picsum.photos/seed/$seed/800/800"
        }
        else -> trimmed
    }
}
