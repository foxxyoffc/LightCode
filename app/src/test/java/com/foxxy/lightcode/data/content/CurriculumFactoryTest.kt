package com.foxxy.lightcode.data.content

import com.foxxy.lightcode.domain.model.LearningTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumFactoryTest {

    @Test
    fun allTenTracksBuildWithThirtyLevels() {
        val tracks = CurriculumFactory.allTracks()
        assertEquals(10, tracks.size)
        tracks.forEach { track ->
            assertEquals("${track.id} levels", 30, track.levels.size)
            assertEquals((1..30).toSet(), track.levels.map { it.number }.toSet())
        }
    }

    @Test
    fun tiersCoverTheDocumentedRanges() {
        val levels = CurriculumFactory.allTracks().first().levels
        assertEquals(LearningTier.FOUNDATION, levels[0].tier)
        assertEquals(LearningTier.BASIC, levels[5].tier)
        assertEquals(LearningTier.MEDIUM, levels[10].tier)
        assertEquals(LearningTier.PRO, levels[15].tier)
        assertEquals(LearningTier.MASTER, levels[20].tier)
        assertTrue(levels[29].isEvaluation || levels[29].project != null)
    }

    @Test
    fun examsAndTitlesArePresentForEveryTrack() {
        CurriculumFactory.allTracks().forEach { track ->
            assertEquals("${track.id} academic", 15, track.academicExam.questions.size)
            assertEquals(80, track.academicExam.passScore)
            assertTrue("${track.id} rubric", track.practicalExam.rubric.isNotEmpty())
            assertTrue("${track.id} titles", track.titles.isNotEmpty())
            assertNotNull(track.defaultLanguage)
        }
    }

    @Test
    fun everyLanguageOfEveryTrackBuilds() {
        CurriculumFactory.trackIds().forEach { trackId ->
            val languages = CurriculumFactory.languages(trackId)
            assertTrue("$trackId has languages", languages.isNotEmpty())
            languages.forEach { language ->
                val track = CurriculumFactory.track(trackId, language.id)
                assertNotNull("$trackId/${language.id}", track)
                assertEquals(30, track!!.levels.size)
            }
        }
    }

    @Test
    fun unknownTrackReturnsNull() {
        assertEquals(null, CurriculumFactory.track("missing", "python"))
        assertEquals(false, CurriculumFactory.specExists("missing"))
    }
}
