package com.mochyy.mochymusic.core.updater

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class YumeRepoTest {
    @Test
    fun parseAcceptsOwnerRepo() {
        assertEquals("acme/yume", YumeRepo.parse("acme", "yume"))
        assertEquals("acme/yume", YumeRepo.parse(" acme ", " yume "))
    }

    @Test
    fun parseRejectsInvalidSlugs() {
        assertNull(YumeRepo.parse(null, null))
        assertNull(YumeRepo.parse("", ""))
        assertNull(YumeRepo.parse("acme/extra", "yume"))
        assertNull(YumeRepo.parse("acme", "a/b"))
        assertNull(YumeRepo.parse("ac me", "yume"))
        assertNull(YumeRepo.parse("acme", ".."))
        assertNull(YumeRepo.parse("acme", ".hidden"))
    }

    @Test
    fun urlsFollowBuildConfig() {
        assertEquals("yume-android", YumeRepo.userAgent)
        if (!YumeRepo.isConfigured) {
            assertNull(YumeRepo.slug)
            assertNull(YumeRepo.repoUrl)
            assertNull(YumeRepo.profileUrl)
            assertNull(YumeRepo.releasesUrl)
            assertNull(YumeRepo.releasesApiUrl)
            assertNull(YumeRepo.contributorsApiUrl)
            assertNull(YumeRepo.commitsApiUrl)
            assertNull(YumeRepo.assetsBaseUrl)
            assertNull(YumeRepo.releaseAssetUrl("yume-1.0.0", "yume-1.0.0-arm64.apk"))
        } else {
            val slug = YumeRepo.slug!!
            val owner = slug.substringBefore("/")
            assertEquals("https://github.com/$slug", YumeRepo.repoUrl)
            assertEquals("https://github.com/$owner", YumeRepo.profileUrl)
            assertEquals("https://github.com/$slug/releases", YumeRepo.releasesUrl)
            assertEquals("https://api.github.com/repos/$slug/releases?per_page=20", YumeRepo.releasesApiUrl)
            assertEquals("https://api.github.com/repos/$slug/contributors", YumeRepo.contributorsApiUrl)
            assertEquals("https://api.github.com/repos/$slug/commits?per_page=1", YumeRepo.commitsApiUrl)
            assertEquals("https://raw.githubusercontent.com/$slug/main/assets/discord/v1", YumeRepo.assetsBaseUrl)
            assertEquals(
                "https://github.com/$slug/releases/download/yume-1.0.0/yume-1.0.0-arm64.apk",
                YumeRepo.releaseAssetUrl("yume-1.0.0", "yume-1.0.0-arm64.apk"),
            )
            assertNull(YumeRepo.releaseAssetUrl("", "yume-1.0.0-arm64.apk"))
            assertNull(YumeRepo.releaseAssetUrl("yume-1.0.0", ""))
        }
    }
}
