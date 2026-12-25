package com.eggfine.shadow.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SwitchTrackTest {
    private val ltr = SwitchTrack(false)
    private val rtl = SwitchTrack(true)

    @Test fun visualPositionFollowsTheFingerFromEitherDirection() {
        for (track in listOf(ltr, rtl)) {
            val start = .43f
            val target = track.drag(start, 12f, 60f)
            assertEquals(12f, (track.visual(target) - track.visual(start)) * 60f, .001f)
        }
    }

    @Test fun movementStaysBetweenTheEndCaps() {
        assertEquals(1f, ltr.drag(.45f, 100f, 20f), 0f)
        assertEquals(0f, rtl.drag(.45f, 100f, 20f), 0f)
        assertEquals(.6f, ltr.drag(.6f, 10f, 0f), 0f)
    }

    @Test fun halfwayKeepsTheCurrentValueAndTheOtherHalfCommits() {
        assertTrue(ltr.target(.5f, true))
        assertFalse(ltr.target(.5f, false))
        assertTrue(rtl.target(.65f, false))
        assertFalse(rtl.target(.35f, true))
    }
}
