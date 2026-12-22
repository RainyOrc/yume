package com.mochyy.mochymusic.core.updater

import com.mochyy.mochymusic.BuildConfig
import org.junit.Assert.assertEquals
import org.junit.Test

class BuildIdentityTest {
    @Test
    fun debugBuildIdentityIsYumeUnderOldNamespace() {
        assertEquals("fun.yume.player.debug", BuildConfig.APPLICATION_ID)
        assertEquals("1.0.0", BuildConfig.VERSION_NAME)
        assertEquals(1, BuildConfig.VERSION_CODE)
        assertEquals("com.mochyy.mochymusic", Class.forName("com.mochyy.mochymusic.BuildConfig").packageName)
    }
}
