package com.mochyy.mochymusic.core.updater

import java.io.IOException

data class ReleaseAsset(val name: String, val url: String, val sizeBytes: Long)

class UpdateNotConfiguredException : IOException("Yume repo is not configured")

private fun hasArchToken(name: String, token: String): Boolean {
    val lower = name.lowercase()
    var from = 0
    while (true) {
        val i = lower.indexOf(token, from)
        if (i < 0) return false
        val before = if (i == 0) null else lower[i - 1]
        val afterIndex = i + token.length
        val after = if (afterIndex >= lower.length) null else lower[afterIndex]
        fun boundary(c: Char?): Boolean = c == null || !(c.isLetterOrDigit() || c == '_')
        if (boundary(before) && boundary(after)) return true
        from = i + 1
    }
}

/**
 * Picks a release APK without ever guessing: only the running arch's asset or a universal asset.
 * Generic `.apk` names and other architectures are ignored.
 */
fun pickReleaseApk(arch: String, assets: List<ReleaseAsset>): ReleaseAsset? {
    val normalized = arch.trim().lowercase().ifBlank { "universal" }
    val apks = assets.filter { it.name.endsWith(".apk", ignoreCase = true) && it.url.isNotBlank() }
    if (normalized != "universal") {
        apks.firstOrNull { hasArchToken(it.name, normalized) }?.let { return it }
    }
    return apks.firstOrNull { hasArchToken(it.name, "universal") }
}

fun updateFailureMessage(error: Throwable, notConfiguredMessage: String, fallbackMessage: String): String =
    if (error is UpdateNotConfiguredException) notConfiguredMessage else fallbackMessage
