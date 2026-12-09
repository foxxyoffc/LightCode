package com.foxxy.lightcode.domain.logic

import com.foxxy.lightcode.core.localization.LText
import com.foxxy.lightcode.domain.model.LearningLevel
import com.foxxy.lightcode.domain.model.LearningTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class XpRulesTest {

    private fun level(tier: LearningTier): LearningLevel = LearningLevel(
        id = "test-${tier.name}",
        number = tier.levelRange.first,
        tier = tier,
        title = LText("Judul", "Title"),
        summary = LText("Ringkasan", "Summary"),
        objective = LText("Tujuan", "Objective"),
        sections = emptyList(),
        exercises = emptyList(),
        project = null,
        xpReward = 100,
        estimatedMinutes = 10,
    )

    @Test
    fun higherTiersAwardMoreXp() {
        val foundation = XpRules.levelCompletionXp(level(LearningTier.FOUNDATION), 0)
        val basic = XpRules.levelCompletionXp(level(LearningTier.BASIC), 0)
        val medium = XpRules.levelCompletionXp(level(LearningTier.MEDIUM), 0)
        val pro = XpRules.levelCompletionXp(level(LearningTier.PRO), 0)
        val master = XpRules.levelCompletionXp(level(LearningTier.MASTER), 0)
        assertTrue(foundation < medium)
        assertTrue(medium < pro)
        assertTrue(pro < master)
        assertEquals(foundation, basic)
        assertEquals(45, foundation)
    }

    @Test
    fun scoreAddsQualityBonus() {
        val zero = XpRules.levelCompletionXp(level(LearningTier.PRO), 0)
        val perfect = XpRules.levelCompletionXp(level(LearningTier.PRO), 100)
        assertEquals(100, zero)
        assertEquals(135, perfect)
    }

    @Test
    fun scoreIsClampedToValidRange() {
        val below = XpRules.levelCompletionXp(level(LearningTier.PRO), -20)
        val above = XpRules.levelCompletionXp(level(LearningTier.PRO), 400)
        assertEquals(100, below)
        assertEquals(135, above)
    }

    @Test
    fun rewardConstantsMatchProductContract() {
        assertEquals(250, XpRules.ACADEMIC_EXAM_XP)
        assertEquals(400, XpRules.PRACTICAL_EXAM_XP)
        assertEquals(120, XpRules.LAB_XP)
        assertEquals(100, XpRules.LOGIC_CHALLENGE_XP)
        assertEquals(20, XpRules.PERFECT_SCORE_BONUS)
    }
}
