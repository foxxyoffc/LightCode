package com.foxxy.lightcode.domain.logic

import com.foxxy.lightcode.domain.model.LearningLevel
import com.foxxy.lightcode.domain.model.LearningTier

object XpRules {
    fun levelCompletionXp(level: LearningLevel, score: Int): Int {
        val base = when (level.tier) {
            LearningTier.FOUNDATION, LearningTier.BASIC -> 45
            LearningTier.MEDIUM -> 60
            LearningTier.PRO -> 100
            LearningTier.MASTER -> 140
        }
        val qualityBonus = (score.coerceIn(0, 100) / 100f * base * 0.35f).toInt()
        return base + qualityBonus
    }

    const val ACADEMIC_EXAM_XP = 250
    const val PRACTICAL_EXAM_XP = 400
    const val LAB_XP = 120
    const val LOGIC_CHALLENGE_XP = 100
    const val PERFECT_SCORE_BONUS = 20
}
