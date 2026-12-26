package com.mochyy.mochymusic.ui.component.crescent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LargeTitleScaffoldPolicyTest {
    @Test fun constantsMatchSpec() {
        assertEquals(56f, LargeTitleBarHeightDp, 0.0001f)
        assertEquals(4f, LargeTitleTopGapDp, 0.0001f)
        assertEquals(12f, LargeTitleBottomGapDp, 0.0001f)
        assertEquals(16f, LargeTitleBottomInsetExtraDp, 0.0001f)
    }

    @Test fun collapseWaitsUntilMeasuredTitleIsFullyPassed() {
        assertFalse(largeTitleIsCollapsed(0, 0, 120))
        assertFalse(largeTitleIsCollapsed(0, 119, 120))
        assertTrue(largeTitleIsCollapsed(0, 120, 120))
        assertTrue(largeTitleIsCollapsed(0, 500, 120))
    }

    @Test fun laterItemsAlwaysCollapseEvenBeforeTitleHeightIsMeasured() {
        assertTrue(largeTitleIsCollapsed(1, 0, 120))
        assertTrue(largeTitleIsCollapsed(1, 0, 0))
    }

    @Test fun unmeasuredTitleNeverCollapsesAtFirstItem() {
        assertFalse(largeTitleIsCollapsed(0, 50, 0))
    }

    @Test fun overscrollDoesNotCollapse() {
        assertFalse(largeTitleIsCollapsed(0, -30, 120))
    }

    @Test fun negativeIndexBehavesLikeFirstItem() {
        assertFalse(largeTitleIsCollapsed(-1, 0, 120))
        assertFalse(largeTitleIsCollapsed(-1, 119, 120))
        assertTrue(largeTitleIsCollapsed(-1, 120, 120))
    }
}
