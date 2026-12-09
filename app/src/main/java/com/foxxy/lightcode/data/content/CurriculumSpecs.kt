package com.foxxy.lightcode.data.content

import com.foxxy.lightcode.domain.model.Difficulty
import com.foxxy.lightcode.domain.model.LanguageKind
import com.foxxy.lightcode.domain.model.TrackIcon

internal data class LanguageSpec(
    val id: String,
    val name: String,
    val kind: LanguageKind,
    val isDefault: Boolean = false,
)

internal data class TitleSpec(
    val id: String,
    val nameId: String,
    val nameEn: String,
    val descriptionId: String,
    val descriptionEn: String,
    val levelRequired: Int,
    val tierOrder: Int,
    val emblemStyle: Int,
)

internal data class AdvancedSpec(
    val titleId: String,
    val titleEn: String,
    val summaryId: String,
    val summaryEn: String,
    val detailId: String,
    val detailEn: String,
    val exampleId: String,
    val exampleEn: String,
    val quizPromptId: String,
    val quizPromptEn: String,
    val correctId: String,
    val correctEn: String,
    val wrongId: List<String>,
    val wrongEn: List<String>,
    val explanationId: String,
    val explanationEn: String,
    val hintId: String,
    val hintEn: String,
)

internal data class CaseSpec(
    val titleId: String,
    val titleEn: String,
    val scenarioId: String,
    val scenarioEn: String,
    val analysisId: String,
    val analysisEn: String,
    val promptId: String,
    val promptEn: String,
    val correctId: String,
    val correctEn: String,
    val wrongId: List<String>,
    val wrongEn: List<String>,
    val explanationId: String,
    val explanationEn: String,
)

internal data class PracticalCriterionSpec(
    val labelId: String,
    val labelEn: String,
    val keywords: List<String>,
    val weight: Int,
)

internal data class PracticalSpec(
    val promptId: String,
    val promptEn: String,
    val starterCode: String,
    val isCode: Boolean,
    val criteria: List<PracticalCriterionSpec>,
)

internal data class ProjectSpec(
    val titleId: String,
    val titleEn: String,
    val briefId: String,
    val briefEn: String,
)

internal data class TrackSpec(
    val id: String,
    val nameId: String,
    val nameEn: String,
    val descriptionId: String,
    val descriptionEn: String,
    val taglineId: String,
    val taglineEn: String,
    val icon: TrackIcon,
    val difficulty: Difficulty,
    val estimatedHours: Int,
    val colorStart: Long,
    val colorEnd: Long,
    val contextId: String,
    val contextEn: String,
    val languages: List<LanguageSpec>,
    val titles: List<TitleSpec>,
    val advanced: List<AdvancedSpec>,
    val caseStudy: CaseSpec,
    val debugCase: CaseSpec,
    val practical: PracticalSpec,
    val projects: List<ProjectSpec>,
)

internal object CurriculumSpecs {
    val tracks: List<TrackSpec> get() = TrackSpecData.tracks
}
