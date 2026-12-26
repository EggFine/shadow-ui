package com.eggfine.shadow.ui

import org.junit.Assert.*
import org.junit.Test

class ShadowStatisticsTest {
    @Test fun emptyAndZeroAreSafe() {
        assertTrue(chartUnits(emptyList()).isEmpty())
        assertEquals(listOf(0f,0f), chartUnits(listOf(0L,-2L)))
    }
    @Test fun normalizesByLargestPositiveValue() {
        assertEquals(listOf(0f,.5f,1f,0f), chartUnits(listOf(0L,5L,10L,-1L)))
        assertEquals(listOf(1f),chartUnits(listOf(Long.MAX_VALUE)))
    }
}
