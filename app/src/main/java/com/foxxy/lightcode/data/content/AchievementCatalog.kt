package com.foxxy.lightcode.data.content

import com.foxxy.lightcode.core.localization.LText
import com.foxxy.lightcode.domain.model.Achievement
import com.foxxy.lightcode.domain.model.AchievementIcon
import com.foxxy.lightcode.domain.model.AchievementMetric
import com.foxxy.lightcode.domain.model.Rarity

object AchievementCatalog {

    val all: List<Achievement> = listOf(
        achievement(
            "first_step", "Langkah Pertama", "First Step",
            "Selesaikan level pertamamu.", "Complete your first level.",
            "1 level selesai", "1 level completed",
            "Belajar", "Learning", Rarity.COMMON, AchievementIcon.SPARK,
            AchievementMetric.LESSONS_COMPLETED, 1,
        ),
        achievement(
            "ten_levels", "Sepuluh Langkah", "Ten Steps",
            "Selesaikan 10 level.", "Complete 10 levels.",
            "10 level selesai", "10 levels completed",
            "Belajar", "Learning", Rarity.COMMON, AchievementIcon.CODE,
            AchievementMetric.LESSONS_COMPLETED, 10,
        ),
        achievement(
            "fifty_levels", "Setengah Jalan", "Halfway There",
            "Selesaikan 50 level.", "Complete 50 levels.",
            "50 level selesai", "50 levels completed",
            "Belajar", "Learning", Rarity.RARE, AchievementIcon.COMPASS,
            AchievementMetric.LESSONS_COMPLETED, 50,
        ),
        achievement(
            "hundred_levels", "Seratus Level", "One Hundred Levels",
            "Selesaikan 100 level.", "Complete 100 levels.",
            "100 level selesai", "100 levels completed",
            "Belajar", "Learning", Rarity.EPIC, AchievementIcon.TROPHY,
            AchievementMetric.LESSONS_COMPLETED, 100,
        ),
        achievement(
            "perfect_three", "Presisi", "Precision",
            "Dapatkan skor 100 pada 3 level.", "Score 100 on 3 levels.",
            "3 skor sempurna", "3 perfect scores",
            "Kualitas", "Quality", Rarity.UNCOMMON, AchievementIcon.TARGET,
            AchievementMetric.PERFECT_SCORES, 3,
        ),
        achievement(
            "perfect_ten", "Tanpa Cela", "Flawless",
            "Dapatkan skor 100 pada 10 level.", "Score 100 on 10 levels.",
            "10 skor sempurna", "10 perfect scores",
            "Kualitas", "Quality", Rarity.EPIC, AchievementIcon.DIAMOND,
            AchievementMetric.PERFECT_SCORES, 10,
        ),
        achievement(
            "xp_1000", "Energi Awal", "First Energy",
            "Kumpulkan 1.000 XP.", "Earn 1,000 XP.",
            "1.000 XP", "1,000 XP",
            "Progres", "Progress", Rarity.COMMON, AchievementIcon.BOLT,
            AchievementMetric.XP_TOTAL, 1000,
        ),
        achievement(
            "xp_10000", "Reaktor XP", "XP Reactor",
            "Kumpulkan 10.000 XP.", "Earn 10,000 XP.",
            "10.000 XP", "10,000 XP",
            "Progres", "Progress", Rarity.LEGENDARY, AchievementIcon.BOLT,
            AchievementMetric.XP_TOTAL, 10000,
        ),
        achievement(
            "quest_five", "Pemburu Quest", "Quest Hunter",
            "Klaim 5 hadiah quest.", "Claim 5 quest rewards.",
            "5 quest diklaim", "5 quests claimed",
            "Quest", "Quest", Rarity.UNCOMMON, AchievementIcon.COMPASS,
            AchievementMetric.QUEST_CLAIMS, 5,
        ),
        achievement(
            "quest_twenty", "Kolektor Hadiah", "Reward Collector",
            "Klaim 20 hadiah quest.", "Claim 20 quest rewards.",
            "20 quest diklaim", "20 quests claimed",
            "Quest", "Quest", Rarity.RARE, AchievementIcon.TROPHY,
            AchievementMetric.QUEST_CLAIMS, 20,
        ),
        achievement(
            "lab_first", "Penyelidik", "Investigator",
            "Selesaikan lab keamanan pertama.", "Complete your first security lab.",
            "1 lab selesai", "1 lab completed",
            "Lab", "Lab", Rarity.UNCOMMON, AchievementIcon.LAB,
            AchievementMetric.LABS_COMPLETED, 1,
        ),
        achievement(
            "lab_all", "Analis Keamanan", "Security Analyst",
            "Selesaikan semua lab keamanan.", "Complete every security lab.",
            "5 lab selesai", "5 labs completed",
            "Lab", "Lab", Rarity.EPIC, AchievementIcon.SHIELD,
            AchievementMetric.LABS_COMPLETED, 5,
        ),
        achievement(
            "logic_80", "Logika Tajam", "Sharp Logic",
            "Capai skor 80 di Logic Challenge.", "Reach 80 in the Logic Challenge.",
            "Skor logika 80", "Logic score 80",
            "Tantangan", "Challenge", Rarity.RARE, AchievementIcon.BRAIN,
            AchievementMetric.LOGIC_SCORE, 80,
        ),
        achievement(
            "streak_3", "Konsisten", "Consistent",
            "Jaga streak 3 hari.", "Maintain a 3-day streak.",
            "Streak 3 hari", "3-day streak",
            "Kebiasaan", "Habit", Rarity.COMMON, AchievementIcon.FLAME,
            AchievementMetric.STREAK, 3,
        ),
        achievement(
            "streak_14", "Api Abadi", "Eternal Flame",
            "Jaga streak 14 hari.", "Maintain a 14-day streak.",
            "Streak 14 hari", "14-day streak",
            "Kebiasaan", "Habit", Rarity.LEGENDARY, AchievementIcon.FLAME,
            AchievementMetric.STREAK, 14,
        ),
        achievement(
            "tracks_three", "Penjelajah", "Explorer",
            "Mulai 3 track berbeda.", "Start 3 different tracks.",
            "3 track dimulai", "3 tracks started",
            "Eksplorasi", "Exploration", Rarity.UNCOMMON, AchievementIcon.COMPASS,
            AchievementMetric.TRACKS_STARTED, 3,
        ),
        achievement(
            "titles_five", "Koleksi Gelar", "Title Collection",
            "Dapatkan 5 gelar.", "Earn 5 titles.",
            "5 gelar", "5 titles",
            "Pencapaian", "Achievement", Rarity.RARE, AchievementIcon.CROWN,
            AchievementMetric.TITLES_EARNED, 5,
        ),
        achievement(
            "achievements_ten", "Pencari Pencapaian", "Achievement Seeker",
            "Dapatkan 10 pencapaian.", "Earn 10 achievements.",
            "10 pencapaian", "10 achievements",
            "Pencapaian", "Achievement", Rarity.EPIC, AchievementIcon.DIAMOND,
            AchievementMetric.ACHIEVEMENTS_EARNED, 10,
        ),
        achievement(
            "academic_pass", "Lulus Akademik", "Academic Pass",
            "Lulus ujian akademik pertama.", "Pass your first academic exam.",
            "1 ujian akademik lulus", "1 academic exam passed",
            "Ujian", "Exam", Rarity.RARE, AchievementIcon.TROPHY,
            AchievementMetric.ACADEMIC_PASSED, 1,
        ),
        achievement(
            "practical_pass", "Lulus Praktik", "Practical Pass",
            "Lulus ujian praktik pertama.", "Pass your first practical exam.",
            "1 ujian praktik lulus", "1 practical exam passed",
            "Ujian", "Exam", Rarity.RARE, AchievementIcon.CODE,
            AchievementMetric.PRACTICAL_PASSED, 1,
        ),
        achievement(
            "exam_ten", "Veteran Ujian", "Exam Veteran",
            "Lulus 10 ujian.", "Pass 10 exams.",
            "10 ujian lulus", "10 exams passed",
            "Ujian", "Exam", Rarity.EPIC, AchievementIcon.TROPHY,
            AchievementMetric.EXAM_PASSED, 10,
        ),
        achievement(
            "master_one", "Master Pertama", "First Master",
            "Kuasai satu track penuh.", "Master one complete track.",
            "1 track dikuasai", "1 track mastered",
            "Master", "Master", Rarity.MYTHIC, AchievementIcon.CROWN,
            AchievementMetric.MASTERED_TRACKS, 1,
        ),
        achievement(
            "master_three", "Polimath", "Polymath",
            "Kuasai 3 track.", "Master 3 tracks.",
            "3 track dikuasai", "3 tracks mastered",
            "Master", "Master", Rarity.MYTHIC, AchievementIcon.CROWN,
            AchievementMetric.MASTERED_TRACKS, 3,
        ),
    )

    fun byId(id: String): Achievement? = all.firstOrNull { it.id == id }

    private fun achievement(
        id: String,
        nameId: String,
        nameEn: String,
        descriptionId: String,
        descriptionEn: String,
        requirementId: String,
        requirementEn: String,
        categoryId: String,
        categoryEn: String,
        rarity: Rarity,
        icon: AchievementIcon,
        metric: AchievementMetric,
        target: Int,
    ) = Achievement(
        id = id,
        name = LText(nameId, nameEn),
        description = LText(descriptionId, descriptionEn),
        requirement = LText(requirementId, requirementEn),
        category = LText(categoryId, categoryEn),
        rarity = rarity,
        icon = icon,
        metric = metric,
        target = target,
    )
}
