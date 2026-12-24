package com.mochyy.mochymusic.ui.performance

import org.junit.Assert.assertEquals
import org.junit.Test

class DisplayRefreshRatesTest {
    @Test
    fun `saved refresh rate outside the supported range falls back to 120`() {
        assertEquals(120, DefaultPerformanceRefreshRate)
        assertEquals(120, normalizePerformanceRefreshRate(0))
        assertEquals(120, normalizePerformanceRefreshRate(49))
        assertEquals(120, normalizePerformanceRefreshRate(241))
        assertEquals(120, normalizePerformanceRefreshRate(-60))
    }

    @Test
    fun `saved refresh rate inside the supported range is kept`() {
        assertEquals(50, normalizePerformanceRefreshRate(50))
        assertEquals(60, normalizePerformanceRefreshRate(60))
        assertEquals(90, normalizePerformanceRefreshRate(90))
        assertEquals(120, normalizePerformanceRefreshRate(120))
        assertEquals(144, normalizePerformanceRefreshRate(144))
        assertEquals(240, normalizePerformanceRefreshRate(240))
    }

    @Test
    fun `nearest supported refresh rate is chosen for another device's preference`() {
        val rates = listOf(60, 90, 120, 144)
        assertEquals(60, closestPerformanceRefreshRate(rates, 60))
        assertEquals(90, closestPerformanceRefreshRate(rates, 90))
        assertEquals(120, closestPerformanceRefreshRate(rates, 120))
        assertEquals(144, closestPerformanceRefreshRate(rates, 144))
        assertEquals(120, closestPerformanceRefreshRate(rates, 100))
        assertEquals(144, closestPerformanceRefreshRate(rates, 165))
        assertEquals(60, closestPerformanceRefreshRate(listOf(60), 120))
    }

    @Test
    fun `nearest supported refresh rate falls back to the preferred rate when the list is empty`() {
        assertEquals(60, closestPerformanceRefreshRate(emptyList(), 60))
        assertEquals(120, closestPerformanceRefreshRate(emptyList(), 120))
    }
}
