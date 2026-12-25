package com.eggfine.shadow.ui

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertThrows
import org.junit.Test

class GlassStrokeTest {
    @Test fun allowsDiagonal() {
        GlassStroke(Offset(0f, 1f), Offset(1f, 0f), .08f)
    }

    @Test fun rejectsDegenerateGeometryBeforeItReachesTheShader() {
        assertThrows(IllegalArgumentException::class.java) {
            GlassStroke(Offset.Zero, Offset.Zero, .1f)
        }
        assertThrows(IllegalArgumentException::class.java) {
            GlassStroke(Offset.Zero, Offset(.2f, .7f), 0f)
        }
        assertThrows(IllegalArgumentException::class.java) {
            GlassStroke(Offset(Float.NaN, 0f), Offset(1f, .7f), .1f)
        }
    }
}
