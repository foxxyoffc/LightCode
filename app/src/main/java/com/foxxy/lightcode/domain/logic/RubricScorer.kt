package com.foxxy.lightcode.domain.logic

import com.foxxy.lightcode.domain.model.RubricCriterion

data class CriterionScore(
    val criterion: RubricCriterion,
    val matchedKeywords: List<String>,
    val met: Boolean,
)

data class RubricScore(
    val score: Int,
    val passed: Boolean,
    val criteria: List<CriterionScore>,
    val lengthShortfall: Boolean,
) {
    val metCount: Int get() = criteria.count { it.met }
}

/**
 * Transparent local rubric scoring. It rewards evidence keywords, not writing
 * style, and never claims to be an AI or official assessment.
 */
object RubricScorer {
    fun score(
        response: String,
        rubric: List<RubricCriterion>,
        passScore: Int = 70,
        minimumLength: Int = 0,
    ): RubricScore {
        val normalized = response.lowercase()
        val results = rubric.map { criterion ->
            val matched = criterion.keywords.filter { keyword ->
                normalized.contains(keyword.lowercase())
            }
            CriterionScore(
                criterion = criterion,
                matchedKeywords = matched,
                met = matched.isNotEmpty(),
            )
        }
        var score = results.filter { it.met }.sumOf { it.criterion.weight }.coerceIn(0, 100)
        val shortfall = minimumLength > 0 && response.trim().length < minimumLength
        if (shortfall) score = minOf(score, 35)
        return RubricScore(
            score = score,
            passed = score >= passScore,
            criteria = results,
            lengthShortfall = shortfall,
        )
    }
}
