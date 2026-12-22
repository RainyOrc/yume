package com.mochyy.mochymusic.core.updater

import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UpdateRepoBehaviorTest {
    private fun apk(name: String) =
        ReleaseAsset(name, "https://github.com/acme/yume/releases/download/t/$name", 10L)

    @Test
    fun pickReleaseApkPrefersMatchingArchThenUniversal() {
        assertEquals(
            "yume-1.0.0-arm64.apk",
            pickReleaseApk("arm64", listOf(apk("yume-1.0.0-universal.apk"), apk("yume-1.0.0-arm64.apk")))?.name,
        )
        assertEquals(
            "yume-1.0.0-universal.apk",
            pickReleaseApk("arm64", listOf(apk("yume-1.0.0-x86_64.apk"), apk("yume-1.0.0-universal.apk")))?.name,
        )
    }

    @Test
    fun pickReleaseApkNeverFallsBackToGenericOrOtherArch() {
        assertNull(pickReleaseApk("arm64", listOf(apk("yume-1.0.0.apk"), apk("yume-1.0.0-x86.apk"), apk("notes.txt"))))
        assertNull(pickReleaseApk("mips", listOf(apk("yume-1.0.0-arm64.apk"), apk("yume-1.0.0.apk"))))
        assertNull(pickReleaseApk("x86", listOf(apk("yume-1.0.0-x86_64.apk"))))
        assertEquals("yume-1.0.0-x86_64.apk", pickReleaseApk("x86_64", listOf(apk("yume-1.0.0-x86_64.apk")))?.name)
        assertNull(pickReleaseApk("universal", listOf(apk("yume-1.0.0-arm64.apk"), apk("yume-1.0.0.apk"))))
        assertEquals(
            "yume-1.0.0-universal.apk",
            pickReleaseApk("", listOf(apk("yume-1.0.0-arm64.apk"), apk("yume-1.0.0-universal.apk")))?.name,
        )
        assertNull(pickReleaseApk("arm64", listOf(ReleaseAsset("yume-1.0.0-arm64.apk", "", 0L))))
    }

    @Test
    fun updateFailureMessageMapsNotConfigured() {
        assertEquals("not configured", updateFailureMessage(UpdateNotConfiguredException(), "not configured", "fallback"))
        assertEquals("fallback", updateFailureMessage(IOException("offline"), "not configured", "fallback"))
    }
}
