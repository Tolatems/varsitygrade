package com.example

import com.example.data.local.CourseEntity
import com.example.data.local.StandingEntryEntity
import com.example.data.model.ComputedCourse
import com.example.data.model.GradingEngine
import com.example.data.model.UniversityCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GradingEngineTest {

    @Test
    fun fivePointScaleGradesMatchNucStandard() {
        assertEquals("A", GradingEngine.gradeForScore(70.0, 5).letter)
        assertEquals(5.0, GradingEngine.gradeForScore(85.0, 5).point, 0.001)
        assertEquals("B", GradingEngine.gradeForScore(64.0, 5).letter)
        assertEquals("C", GradingEngine.gradeForScore(52.0, 5).letter)
        assertEquals("D", GradingEngine.gradeForScore(46.0, 5).letter)
        assertEquals("E", GradingEngine.gradeForScore(41.0, 5).letter)
        assertEquals("F", GradingEngine.gradeForScore(38.0, 5).letter)
    }

    @Test
    fun fourPointScaleGradesMatchUiStandard() {
        assertEquals("A", GradingEngine.gradeForScore(72.0, 4).letter)
        assertEquals(4.0, GradingEngine.gradeForScore(72.0, 4).point, 0.001)
        assertEquals("B", GradingEngine.gradeForScore(65.0, 4).letter)
        assertEquals("D", GradingEngine.gradeForScore(45.0, 4).letter)
        assertEquals("F", GradingEngine.gradeForScore(44.0, 4).letter)
    }

    @Test
    fun cgpaComputationWeightsCreditUnitsCorrectly() {
        val c1 = CourseEntity(id = 1, courseCode = "CSC 201", courseTitle = "Programming", creditUnits = 3, level = 200, semester = 1, caScore = 24.0, examScore = 51.0) // 75 -> A (5.0 * 3 = 15)
        val c2 = CourseEntity(id = 2, courseCode = "MTH 201", courseTitle = "Calculus", creditUnits = 4, level = 200, semester = 1, caScore = 20.0, examScore = 44.0) // 64 -> B (4.0 * 4 = 16)
        val list = listOf(c1, c2).map {
            val total = it.caScore + it.examScore
            val g = GradingEngine.gradeForScore(total, 5)
            ComputedCourse(it, it.caScore, it.caMaxScore, total, g, g.point * it.creditUnits)
        }
        val summary = GradingEngine.computeGpaSummary(list, 5)
        assertEquals(7, summary.totalUnits)
        assertEquals(31.0, summary.totalQualityPoints, 0.001)
        assertEquals(4.43, summary.gpa, 0.01)
        assertEquals("Second Class Upper", summary.honours.title)
        assertEquals(0.07, summary.gapToNextHonours ?: 0.0, 0.01)
    }

    @Test
    fun standingRankingHandlesTiesAndUserHighlight() {
        val entries = listOf(
            StandingEntryEntity(id = 1, studentName = "Bola", universityId = "unilag", department = "Computer Science", level = 200, gpa = 4.60, scale = 5),
            StandingEntryEntity(id = 2, studentName = "Adewale", universityId = "unilag", department = "Computer Science", level = 200, gpa = 4.82, scale = 5, isCurrentUser = true),
            StandingEntryEntity(id = 3, studentName = "Chinedu", universityId = "unilag", department = "Computer Science", level = 200, gpa = 4.60, scale = 5)
        )
        val ranked = GradingEngine.rankStandings(entries)
        assertEquals("Adewale", ranked[0].entry.studentName)
        assertEquals(1, ranked[0].rank)
        assertEquals(2, ranked[1].rank)
        assertEquals(2, ranked[2].rank)
    }

    @Test
    fun universityCatalogContainsMajorNigerianUniversitiesWithDepartments() {
        assertTrue(UniversityCatalog.universities.size >= 40)
        val ui = UniversityCatalog.findById("ui")
        assertEquals(4, ui?.defaultScale)
        assertTrue(UniversityCatalog.findById("unilag")?.departments?.isNotEmpty() == true)
        assertTrue(UniversityCatalog.findById("oau")?.departments?.isNotEmpty() == true)
        assertTrue(UniversityCatalog.findById("covenant")?.departments?.isNotEmpty() == true)
        assertTrue(UniversityCatalog.findById("futa")?.departments?.isNotEmpty() == true)
    }
}
