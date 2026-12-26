package com.mochyy.mochymusic.ui.component.crescent

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Test

class YumeIconsTest {
    private val expectedNames = listOf(
        "play", "pause", "next", "previous", "shuffle", "repeat", "repeatOne", "heart",
        "heartFill", "queue", "cast", "lyrics", "more", "moreCircle", "chevronDown",
        "chevronLeft", "chevronRight", "search", "close", "home", "library", "settings",
        "compass", "plus", "minus", "check", "xCircle", "download", "downloadDone",
        "share", "edit", "trash", "clock", "timer", "mic", "wifi", "headphones", "link",
        "eye", "lock", "pin", "folder", "list", "grid", "sliders", "radio", "sparkle",
        "crescent",
    )

    @Test fun requiredNamesMatchContractInOrder() {
        assertEquals(48, expectedNames.size)
        assertEquals(48, expectedNames.toSet().size)
        assertEquals(expectedNames, YumeIcons.requiredNames)
    }

    @Test fun byNameContainsEveryGlyphInOrder() {
        assertEquals(48, YumeIcons.byName.size)
        assertEquals(YumeIcons.requiredNames, YumeIcons.byName.keys.toList())
    }

    @Test fun everyPropertyIsAccessibleAndNamedOnThe24Grid() {
        val vectors = listOf(
            YumeIcons.play, YumeIcons.pause, YumeIcons.next, YumeIcons.previous,
            YumeIcons.shuffle, YumeIcons.repeat, YumeIcons.repeatOne, YumeIcons.heart,
            YumeIcons.heartFill, YumeIcons.queue, YumeIcons.cast, YumeIcons.lyrics,
            YumeIcons.more, YumeIcons.moreCircle, YumeIcons.chevronDown,
            YumeIcons.chevronLeft, YumeIcons.chevronRight, YumeIcons.search,
            YumeIcons.close, YumeIcons.home, YumeIcons.library, YumeIcons.settings,
            YumeIcons.compass, YumeIcons.plus, YumeIcons.minus, YumeIcons.check,
            YumeIcons.xCircle, YumeIcons.download, YumeIcons.downloadDone,
            YumeIcons.share, YumeIcons.edit, YumeIcons.trash, YumeIcons.clock,
            YumeIcons.timer, YumeIcons.mic, YumeIcons.wifi, YumeIcons.headphones,
            YumeIcons.link, YumeIcons.eye, YumeIcons.lock, YumeIcons.pin,
            YumeIcons.folder, YumeIcons.list, YumeIcons.grid, YumeIcons.sliders,
            YumeIcons.radio, YumeIcons.sparkle, YumeIcons.crescent,
        )
        assertEquals(48, vectors.size)
        assertEquals(48, vectors.toSet().size)
        for ((name, vector) in expectedNames.zip(vectors)) {
            assertEquals("yume_$name", vector.name)
            assertEquals(24.dp, vector.defaultWidth)
            assertEquals(24.dp, vector.defaultHeight)
            assertEquals(24f, vector.viewportWidth, 0.001f)
            assertEquals(24f, vector.viewportHeight, 0.001f)
            assertEquals(vector, YumeIcons.byName[name])
            assertEquals(vector, YumeIcons[name])
            assertTrue(vector.defaultWidth.value == 24f && vector.defaultHeight.value == 24f)
        }
    }

    @Test fun statePairsAndAliasesAreDistinctInstances() {
        assertNotSame(YumeIcons.heart, YumeIcons.heartFill)
        assertNotSame(YumeIcons.more, YumeIcons.moreCircle)
        assertNotSame(YumeIcons.download, YumeIcons.downloadDone)
        assertNotSame(YumeIcons.repeat, YumeIcons.repeatOne)
        assertNotSame(YumeIcons.crescent, YumeIcons.byName["play"])
    }
}
