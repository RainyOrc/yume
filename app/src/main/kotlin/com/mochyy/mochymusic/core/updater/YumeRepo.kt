package com.mochyy.mochymusic.core.updater

import com.mochyy.mochymusic.BuildConfig

/** The original upstream project; used only for credits and license/source links. */
const val UpstreamRepoUrl = "https://github.com/realidkroo/mochy-music"

/**
 * Yume's own GitHub repo, configured at build time from `yume.repository` or `GITHUB_REPOSITORY`.
 * Every address is null when the build has no valid owner/repo, so nothing silently falls back to Mochy.
 */
object YumeRepo {
    private val SlugPattern = Regex("[A-Za-z0-9][A-Za-z0-9._-]*")

    fun parse(owner: String?, name: String?): String? {
        val o = owner?.trim().orEmpty()
        val n = name?.trim().orEmpty()
        if (!SlugPattern.matches(o) || !SlugPattern.matches(n)) return null
        return "$o/$n"
    }

    val slug: String? = parse(BuildConfig.YUME_REPO_OWNER, BuildConfig.YUME_REPO_NAME)
    val isConfigured: Boolean get() = slug != null

    val repoUrl: String? get() = slug?.let { "https://github.com/$it" }
    val profileUrl: String? get() = slug?.substringBefore("/")?.let { "https://github.com/$it" }
    val releasesUrl: String? get() = repoUrl?.let { "$it/releases" }
    val releasesApiUrl: String? get() = slug?.let { "https://api.github.com/repos/$it/releases?per_page=20" }
    val contributorsApiUrl: String? get() = slug?.let { "https://api.github.com/repos/$it/contributors" }
    val commitsApiUrl: String? get() = commitsApiUrlFor(1)
    fun commitsApiUrlFor(perPage: Int): String? =
        slug?.let { "https://api.github.com/repos/$it/commits?per_page=${perPage.coerceAtLeast(1)}" }
    val assetsBaseUrl: String? get() = slug?.let { "https://raw.githubusercontent.com/$it/main/assets/discord/v1" }

    fun releaseAssetUrl(tag: String, assetName: String): String? {
        if (slug == null || tag.isBlank() || assetName.isBlank()) return null
        return "$repoUrl/releases/download/$tag/$assetName"
    }

    const val userAgent = "yume-android"
}
