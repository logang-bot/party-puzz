package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import com.restrusher.partypuzl.ui.views.game.miniGames.common.MiniGameShape
import org.junit.Assert.assertEquals
import org.junit.Test

class ShapeSpinTest {

    @Test
    fun `the light starts on the first shape and lands on the picked one`() {
        MiniGameShape.entries.forEach { target ->
            assertEquals(MiniGameShape.entries.first(), litShape(0f, target))
            assertEquals(target, litShape(SHAPE_SPIN_SECONDS, target))
            assertEquals(target, litShape(SHAPE_SPIN_SECONDS + 1f, target))
        }
    }
}
