package com.mochyy.mochymusic.social

import com.mochyy.mochymusic.discord.DiscordAuth
import com.mochyy.mochymusic.modules.EssentialPacks
import com.mochyy.mochymusic.modules.ModuleCatalog
import com.mochyy.mochymusic.modules.browser.ModuleFeed
import com.mochyy.mochymusic.together.TogetherServers
import com.mochyy.mochymusic.ui.screens.settings.modules.MochyDevUrl
import com.mochyy.mochymusic.ui.screens.settings.modules.ModuleDocsUrl
import com.mochyy.mochymusic.ui.screens.settings.modules.ModulesTroubleUrl
import com.mochyy.mochymusic.ui.screens.social.SocialRoutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class MochyEndpointsNeutralizedTest {
    @Test
    fun mochyEndpointsAreBlank() {
        assertEquals("", SocialServer.Official)
        assertFalse(SocialServer.hasServer)
        assertEquals("", ModuleFeed.FeedUrl)
        assertEquals("", ModuleFeed.AssetsUrl)
        assertEquals("", ModuleFeed.LoginUrl)
        assertEquals("", DiscordAuth.RedirectUri)
        assertEquals("", SocialRoutes.PrivacyUrl)
        assertEquals("", SocialRoutes.OfficialReleasesUrl)
        assertEquals("", ModuleDocsUrl)
        assertEquals("", ModulesTroubleUrl)
        assertEquals("", EssentialPacks.ListUrl)
        assertNull(EssentialPacks.SignatureUrl)
        assertEquals("", ModuleCatalog.CatalogUrl)
        assertEquals("", MochyDevUrl)
        assertEquals("", TogetherServers.Official)
    }

    @Test
    fun sharedLinksAndTogetherNeverBuildBlankUrls() {
        assertNull(SharedPlaylists.webUrl("abc123"))
        assertEquals(listOf("https://x.test"), TogetherServers.usableServers("", listOf("", "https://x.test")))
        assertEquals("", TogetherServers.defaultSelection(emptyList(), null))
        assertEquals("https://x.test", TogetherServers.defaultSelection(listOf("https://x.test"), null))
    }
}
