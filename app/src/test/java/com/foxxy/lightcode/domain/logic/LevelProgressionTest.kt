package com.foxxy.lightcode.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelProgressionTest {

    @Test
    fun levelOneStartsAtZeroXp() {
        assertEquals(0, LevelProgression.totalXpForLevel(1))
        assertEquals(1, LevelProgression.levelForXp(0))
    }

    @Test
    fun thresholdsFollowTheConfiguredCurve() {
        assertEquals(150, LevelProgression.totalXpForLevel(2))
        assertEquals(400, LevelProgression.totalXpForLevel(3))
        assertEquals(750, LevelProgression.totalXpForLevel(4))
    }

    @Test
    fun levelForXpHonoursEachThreshold() {
        assertEquals(1, LevelProgression.levelForXp(149))
        assertEquals(2, LevelProgression.levelForXp(150))
        assertEquals(2, LevelProgression.levelForXp(399))
        assertEquals(3, LevelProgression.levelForXp(400))
    }

    @Test
    fun withinLevelXpResetsAtEachLevel() {
        assertEquals(0, LevelProgression.xpWithinLevel(150))
        assertEquals(50, LevelProgression.xpWithinLevel(200))
        assertEquals(0, LevelProgression.xpWithinLevel(400))
    }

    @Test
    fun progressIsBoundedBetweenZeroAndOne() {
        assertEquals(0f, LevelProgression.progressWithinLevel(0), 0.0001f)
        assertEquals(0.2f, LevelProgression.progressWithinLevel(30), 0.0001f)
        assertTrue(LevelProgression.progressWithinLevel(149) < 1f)
        assertTrue(LevelProgression.progressWithinLevel(Int.MAX_VALUE) <= 1f)
    }

    @Test
    fun levelCapsAtNinetyNine() {
        assertEquals(99, LevelProgression.levelForXp(Int.MAX_VALUE))
        assertEquals("LVL 42", LevelProgression.levelLabel(42))
    }
}
