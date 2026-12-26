package com.example.data.model

import com.example.data.local.CourseEntity
import com.example.data.local.StandingEntryEntity
import kotlin.math.roundToInt

data class GradeResult(
    val letter: String,
    val point: Double,
    val remark: String
)

data class GradeBand(
    val letter: String,
    val rangeText: String,
    val point: Double,
    val remark: String
)

data class HonoursBand(
    val title: String,
    val shortTitle: String,
    val minGpa: Double,
    val maxGpa: Double
)

data class ComputedCourse(
    val course: CourseEntity,
    val effectiveCaScore: Double,
    val effectiveCaMax: Double,
    val totalScore: Double,
    val grade: GradeResult,
    val qualityPoints: Double
)

data class GpaSummary(
    val gpa: Double,
    val totalUnits: Int,
    val totalQualityPoints: Double,
    val courseCount: Int,
    val passedCount: Int,
    val failedCount: Int,
    val honours: HonoursBand,
    val nextHonours: HonoursBand?,
    val gapToNextHonours: Double?
)

data class SemesterGpaPoint(
    val level: Int,
    val semester: Int,
    val gpa: Double,
    val units: Int,
    val courseCount: Int
)

data class RankedStanding(
    val rank: Int,
    val entry: StandingEntryEntity,
    val honours: HonoursBand,
    val percentile: Int // e.g., top 10% -> 90th+
)

object GradingEngine {

    fun gradeForScore(totalScore: Double, scale: Int): GradeResult {
        val score = totalScore.roundToInt().coerceIn(0, 100)
        return if (scale == 4) {
            when {
                score >= 70 -> GradeResult("A", 4.0, "Excellent")
                score >= 60 -> GradeResult("B", 3.0, "Very Good")
                score >= 50 -> GradeResult("C", 2.0, "Good")
                score >= 45 -> GradeResult("D", 1.0, "Pass")
                else -> GradeResult("F", 0.0, "Fail")
            }
        } else {
            when {
                score >= 70 -> GradeResult("A", 5.0, "Excellent")
                score >= 60 -> GradeResult("B", 4.0, "Very Good")
                score >= 50 -> GradeResult("C", 3.0, "Good")
                score >= 45 -> GradeResult("D", 2.0, "Fair")
                score >= 40 -> GradeResult("E", 1.0, "Pass")
                else -> GradeResult("F", 0.0, "Fail")
            }
        }
    }

    fun gradeBands(scale: Int): List<GradeBand> = if (scale == 4) {
        listOf(
            GradeBand("A", "70 – 100", 4.0, "Excellent"),
            GradeBand("B", "60 – 69", 3.0, "Very Good"),
            GradeBand("C", "50 – 59", 2.0, "Good"),
            GradeBand("D", "45 – 49", 1.0, "Pass"),
            GradeBand("F", "0 – 44", 0.0, "Fail")
        )
    } else {
        listOf(
            GradeBand("A", "70 – 100", 5.0, "Excellent"),
            GradeBand("B", "60 – 69", 4.0, "Very Good"),
            GradeBand("C", "50 – 59", 3.0, "Good"),
            GradeBand("D", "45 – 49", 2.0, "Fair"),
            GradeBand("E", "40 – 44", 1.0, "Pass"),
            GradeBand("F", "0 – 39", 0.0, "Fail")
        )
    }

    fun honoursBands(scale: Int): List<HonoursBand> = if (scale == 4) {
        listOf(
            HonoursBand("First Class Honours", "1st Class", 3.50, 4.00),
            HonoursBand("Second Class Upper", "2:1 Upper", 3.00, 3.49),
            HonoursBand("Second Class Lower", "2:2 Lower", 2.00, 2.99),
            HonoursBand("Third Class Honours", "3rd Class", 1.00, 1.99),
            HonoursBand("Academic Probation", "Probation", 0.00, 0.99)
        )
    } else {
        listOf(
            HonoursBand("First Class Honours", "1st Class", 4.50, 5.00),
            HonoursBand("Second Class Upper", "2:1 Upper", 3.50, 4.49),
            HonoursBand("Second Class Lower", "2:2 Lower", 2.40, 3.49),
            HonoursBand("Third Class Honours", "3rd Class", 1.50, 2.39),
            HonoursBand("Pass Degree", "Pass", 1.00, 1.49),
            HonoursBand("Academic Probation", "Probation", 0.00, 0.99)
        )
    }

    fun honoursForGpa(gpa: Double, scale: Int): HonoursBand {
        val bands = honoursBands(scale)
        return bands.firstOrNull { gpa >= it.minGpa } ?: bands.last()
    }

    fun computeGpaSummary(courses: List<ComputedCourse>, scale: Int): GpaSummary {
        if (courses.isEmpty()) {
            val emptyBand = HonoursBand("No Courses Yet", "Unranked", 0.0, scale.toDouble())
            return GpaSummary(
                gpa = 0.0,
                totalUnits = 0,
                totalQualityPoints = 0.0,
                courseCount = 0,
                passedCount = 0,
                failedCount = 0,
                honours = emptyBand,
                nextHonours = honoursBands(scale).firstOrNull(),
                gapToNextHonours = null
            )
        }

        val totalUnits = courses.sumOf { it.course.creditUnits }
        val totalQp = courses.sumOf { it.qualityPoints }
        val rawGpa = if (totalUnits > 0) totalQp / totalUnits.toDouble() else 0.0
        val gpa = ((rawGpa * 100.0).roundToInt() / 100.0).coerceIn(0.0, scale.toDouble())
        val passed = courses.count { it.grade.letter != "F" }
        val failed = courses.size - passed

        val bands = honoursBands(scale)
        val currentIdx = bands.indexOfFirst { gpa >= it.minGpa }.coerceAtLeast(0)
        val currentBand = bands[currentIdx]
        val nextBand = if (currentIdx > 0) bands[currentIdx - 1] else null
        val gap = nextBand?.let { (it.minGpa - gpa).coerceAtLeast(0.0) }

        return GpaSummary(
            gpa = gpa,
            totalUnits = totalUnits,
            totalQualityPoints = totalQp,
            courseCount = courses.size,
            passedCount = passed,
            failedCount = failed,
            honours = currentBand,
            nextHonours = nextBand,
            gapToNextHonours = gap
        )
    }

    fun computeSemesterBreakdown(
        courses: List<ComputedCourse>,
        scale: Int
    ): List<SemesterGpaPoint> {
        return courses
            .groupBy { it.course.level to it.course.semester }
            .toSortedMap(compareBy({ it.first }, { it.second }))
            .map { (key, list) ->
                val summary = computeGpaSummary(list, scale)
                SemesterGpaPoint(
                    level = key.first,
                    semester = key.second,
                    gpa = summary.gpa,
                    units = summary.totalUnits,
                    courseCount = list.size
                )
            }
    }

    fun rankStandings(entries: List<StandingEntryEntity>): List<RankedStanding> {
        if (entries.isEmpty()) return emptyList()
        val sorted = entries.sortedWith(
            compareByDescending<StandingEntryEntity> { it.gpa }
                .thenByDescending { it.isCurrentUser }
                .thenBy { it.studentName.lowercase() }
        )
        val total = sorted.size
        var currentRank = 0
        var prevGpa: Double? = null
        return sorted.mapIndexed { index, entry ->
            if (prevGpa == null || kotlin.math.abs(entry.gpa - prevGpa!!) > 0.0001) {
                currentRank = index + 1
                prevGpa = entry.gpa
            }
            val pct = if (total == 1) 100 else {
                (((total - currentRank + 1).toDouble() / total.toDouble()) * 100.0).roundToInt()
            }
            RankedStanding(
                rank = currentRank,
                entry = entry,
                honours = honoursForGpa(entry.gpa, entry.scale),
                percentile = pct
            )
        }
    }

    fun formatGpa(gpa: Double): String = String.format(java.util.Locale.US, "%.2f", gpa)

    fun formatScore(score: Double): String {
        return if (kotlin.math.abs(score - score.roundToInt()) < 0.05) {
            score.roundToInt().toString()
        } else {
            String.format(java.util.Locale.US, "%.1f", score)
        }
    }
}
