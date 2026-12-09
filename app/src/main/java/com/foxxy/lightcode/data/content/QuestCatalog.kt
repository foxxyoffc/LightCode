package com.foxxy.lightcode.data.content

import com.foxxy.lightcode.core.localization.LText
import com.foxxy.lightcode.domain.model.Quest
import com.foxxy.lightcode.domain.model.QuestAction
import com.foxxy.lightcode.domain.model.QuestCategory
import com.foxxy.lightcode.domain.model.QuestMetric

object QuestCatalog {

    val all: List<Quest> = listOf(
        quest(
            "daily_lesson", QuestCategory.DAILY,
            "Satu Langkah Hari Ini", "One Step Today",
            "Selesaikan satu level hari ini.", "Complete one level today.",
            30, 1, QuestMetric.LESSONS_TODAY, QuestAction.LEARN, true,
        ),
        quest(
            "daily_xp", QuestCategory.DAILY,
            "Kumpulkan Energi", "Collect Energy",
            "Dapatkan 80 XP hari ini.", "Earn 80 XP today.",
            40, 80, QuestMetric.XP_TODAY, QuestAction.LEARN, true,
        ),
        quest(
            "daily_high", QuestCategory.DAILY,
            "Skor Tinggi", "High Score",
            "Capai skor 90 pada satu level hari ini.", "Score 90 on a level today.",
            50, 90, QuestMetric.HIGH_SCORE_TODAY, QuestAction.LEARN, true,
        ),
        quest(
            "daily_logic", QuestCategory.DAILY,
            "Latihan Otak", "Brain Training",
            "Selesaikan Logic Challenge hari ini.", "Complete the Logic Challenge today.",
            35, 1, QuestMetric.LOGIC_COMPLETED, QuestAction.LOGIC, true,
        ),
        quest(
            "weekly_lessons", QuestCategory.WEEKLY,
            "Lima Level", "Five Levels",
            "Selesaikan 5 level minggu ini.", "Complete 5 levels this week.",
            90, 5, QuestMetric.LESSONS_WEEK, QuestAction.LEARN, true,
        ),
        quest(
            "weekly_xp", QuestCategory.WEEKLY,
            "Pekan Produktif", "Productive Week",
            "Dapatkan 500 XP minggu ini.", "Earn 500 XP this week.",
            120, 500, QuestMetric.XP_WEEK, QuestAction.LEARN, true,
        ),
        quest(
            "weekly_lab", QuestCategory.WEEKLY,
            "Lab Pekan Ini", "Lab of the Week",
            "Selesaikan satu lab minggu ini.", "Complete one lab this week.",
            80, 1, QuestMetric.LABS_WEEK, QuestAction.LABS, true,
        ),
        quest(
            "weekly_perfect", QuestCategory.WEEKLY,
            "Presisi Pekan Ini", "Weekly Precision",
            "Dapatkan 2 skor sempurna minggu ini.", "Earn 2 perfect scores this week.",
            100, 2, QuestMetric.PERFECT_SCORES, QuestAction.LEARN, true,
        ),
        quest(
            "learning_tier_foundation", QuestCategory.LEARNING,
            "Fondasi Selesai", "Foundation Complete",
            "Selesaikan seluruh tier Foundation pada satu track.", "Complete the whole Foundation tier on one track.",
            60, 1, QuestMetric.ANY_TIER_COMPLETE, QuestAction.LEARN, false,
        ),
        quest(
            "learning_basic", QuestCategory.LEARNING,
            "Dasar Terkuasai", "Basics Mastered",
            "Selesaikan tier Basic pada satu track.", "Complete the Basic tier on one track.",
            90, 1, QuestMetric.BASIC_TIER_COMPLETE, QuestAction.LEARN, false,
        ),
        quest(
            "learning_medium", QuestCategory.LEARNING,
            "Naik ke Menengah", "Into Intermediate",
            "Selesaikan tier Medium pada satu track.", "Complete the Medium tier on one track.",
            140, 1, QuestMetric.MEDIUM_TIER_COMPLETE, QuestAction.LEARN, false,
        ),
        quest(
            "learning_lab", QuestCategory.LEARNING,
            "Praktik Nyata", "Hands-on Practice",
            "Selesaikan lab keamanan pertamamu.", "Complete your first security lab.",
            70, 1, QuestMetric.LAB_COMPLETED, QuestAction.LABS, false,
        ),
        quest(
            "challenge_logic_80", QuestCategory.CHALLENGE,
            "Logika 80", "Logic 80",
            "Capai skor minimal 80 di Logic Challenge.", "Reach at least 80 in the Logic Challenge.",
            100, 80, QuestMetric.LOGIC_SCORE_80, QuestAction.LOGIC, false,
        ),
        quest(
            "challenge_titles", QuestCategory.CHALLENGE,
            "Kolektor Gelar", "Title Collector",
            "Dapatkan 3 gelar.", "Earn 3 titles.",
            80, 3, QuestMetric.TITLES_EARNED, QuestAction.TITLES, false,
        ),
        quest(
            "challenge_achievements", QuestCategory.CHALLENGE,
            "Pencari Lencana", "Badge Seeker",
            "Dapatkan 5 pencapaian.", "Earn 5 achievements.",
            90, 5, QuestMetric.ACHIEVEMENTS_EARNED, QuestAction.ACHIEVEMENTS, false,
        ),
        quest(
            "master_academic", QuestCategory.MASTER,
            "Lulus Akademik", "Academic Pass",
            "Lulus satu ujian akademik.", "Pass one academic exam.",
            150, 1, QuestMetric.ACADEMIC_PASSED, QuestAction.LEARN, false,
        ),
        quest(
            "master_practical", QuestCategory.MASTER,
            "Lulus Praktik", "Practical Pass",
            "Lulus satu ujian praktik.", "Pass one practical exam.",
            200, 1, QuestMetric.PRACTICAL_PASSED, QuestAction.LEARN, false,
        ),
        quest(
            "master_track", QuestCategory.MASTER,
            "Kuasai Track", "Master a Track",
            "Selesaikan seluruh level, akademik, dan praktik pada satu track.", "Complete all levels, academic, and practical on one track.",
            500, 1, QuestMetric.TRACK_MASTERED, QuestAction.LEARN, false,
        ),
    )

    fun byId(id: String): Quest? = all.firstOrNull { it.id == id }

    fun forCategory(category: QuestCategory): List<Quest> = all.filter { it.category == category }

    private fun quest(
        id: String,
        category: QuestCategory,
        titleId: String,
        titleEn: String,
        descriptionId: String,
        descriptionEn: String,
        reward: Int,
        target: Int,
        metric: QuestMetric,
        action: QuestAction,
        repeatable: Boolean,
    ) = Quest(
        id = id,
        category = category,
        title = LText(titleId, titleEn),
        description = LText(descriptionId, descriptionEn),
        rewardXp = reward,
        target = target,
        metric = metric,
        action = action,
        repeatable = repeatable,
    )
}
