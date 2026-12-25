package com.eggfine.shadow.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class NavigationTrackTest {
    private val track = NavigationTrack(3, false)

    @Test fun dragMovesExactlyAsFarAsTheFingerEvenWhenGrabbedOffCenter() {
        val grab = track.grabOffset(track.coordinate(135f, 600), 0f)
        for (delta in listOf(4f, 19f, 88f, 303f)) {
            val value = track.coordinate(135f + delta, 600) - grab
            assertEquals(delta, value * 200f, .001f)
        }
    }

    @Test fun clampAndReleaseOnlySelectRealTabs() {
        assertEquals(0, track.index(-12f))
        assertEquals(1, track.index(.53f))
        assertEquals(1, track.index(1.49f))
        assertEquals(2, track.index(1.51f))
        assertEquals(2, track.index(7f))
        assertEquals(0, NavigationTrack(1, true).index(1f))
    }

    @Test fun directionAndHitTestingShareOneMapping() {
        for (rtl in listOf(false, true)) {
            val track = NavigationTrack(4, rtl)
            for (i in 0..3) {
                val pixel = track.visual(i.toFloat()) * 860
                assertEquals(i.toFloat(), track.coordinate(pixel, 860), .001f)
            }
        }
    }
}
