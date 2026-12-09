package com.foxxy.lightcode.domain.logic

import com.foxxy.lightcode.core.localization.LText
import com.foxxy.lightcode.domain.model.RubricCriterion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RubricScorerTest {

    private val rubric = listOf(
        RubricCriterion("a", LText("Masalah", "Problem"), listOf("masalah", "problem"), 30),
        RubricCriterion("b", LText("Solusi", "Solution"), listOf("solusi", "solution"), 40),
        RubricCriterion("c", LText("Uji", "Test"), listOf("uji", "test"), 30),
    )

    @Test
    fun fullEvidenceScoresOneHundred() {
        val result = RubricScorer.score(
            "Masalah: aplikasi lambat. Solusi: cache. Uji: benchmark.",
            rubric,
            passScore = 80,
        )
        assertEquals(100, result.score)
        assertTrue(result.passed)
        assertEquals(3, result.metCount)
    }

    @Test
    fun absentEvidenceScoresZero() {
        val result = RubricScorer.score("Saya tidak tahu.", rubric, passScore = 80)
        assertEquals(0, result.score)
        assertFalse(result.passed)
        assertEquals(0, result.metCount)
    }

    @Test
    fun keywordsAreCaseInsensitive() {
        val result = RubricScorer.score("PROBLEM dan SOLUTION jelas", rubric)
        assertEquals(70, result.score)
        assertEquals(2, result.metCount)
    }

    @Test
    fun shortResponseIsCappedAndFlagged() {
        val result = RubricScorer.score(
            response = "masalah solusi uji",
            rubric = rubric,
            passScore = 80,
            minimumLength = 160,
        )
        assertEquals(35, result.score)
        assertTrue(result.lengthShortfall)
        assertFalse(result.passed)
    }

    @Test
    fun longCompleteResponseIsNotFlagged() {
        val response = (
            "Masalah utama adalah proses yang berjalan berulang. " +
                "Solusi yang dipilih memakai cache dan pengukuran. " +
                "Uji dilakukan dengan test beban serta benchmark."
            ).padEnd(180, '.')
        val result = RubricScorer.score(response, rubric, passScore = 80, minimumLength = 160)
        assertEquals(100, result.score)
        assertFalse(result.lengthShortfall)
        assertTrue(result.passed)
    }
}
