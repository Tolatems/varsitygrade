package com.example.data.local

import kotlinx.coroutines.flow.Flow

class AcademicRepository(
    private val profileDao: StudentProfileDao,
    private val courseDao: CourseDao,
    private val standingDao: StandingDao
) {
    val profileFlow: Flow<StudentProfileEntity?> = profileDao.observeProfile()
    val allCoursesFlow: Flow<List<CourseEntity>> = courseDao.observeAllCourses()
    val allAssessmentsFlow: Flow<List<TestAssessmentEntity>> = courseDao.observeAllAssessments()
    val allStandingsFlow: Flow<List<StandingEntryEntity>> = standingDao.observeAllStandings()

    suspend fun saveProfile(profile: StudentProfileEntity) {
        profileDao.upsertProfile(profile.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun saveCourse(course: CourseEntity): Long {
        return courseDao.insertCourse(course.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun updateCourse(course: CourseEntity) {
        courseDao.updateCourse(course.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteCourse(courseId: Long) {
        courseDao.deleteCourseById(courseId)
    }

    suspend fun saveAssessment(assessment: TestAssessmentEntity): Long {
        return courseDao.insertAssessment(assessment.copy(recordedAt = System.currentTimeMillis()))
    }

    suspend fun deleteAssessment(assessmentId: Long) {
        courseDao.deleteAssessmentById(assessmentId)
    }

    suspend fun saveStanding(entry: StandingEntryEntity): Long {
        val now = System.currentTimeMillis()
        if (entry.isCurrentUser) {
            val existing = standingDao.findCurrentUserStanding(
                universityId = entry.universityId,
                department = entry.department,
                level = entry.level
            )
            if (existing != null) {
                standingDao.updateStanding(entry.copy(id = existing.id, updatedAt = now))
                return existing.id
            }
        }
        return standingDao.insertStanding(entry.copy(updatedAt = now))
    }

    suspend fun updateStanding(entry: StandingEntryEntity) {
        standingDao.updateStanding(entry.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteStanding(id: Long) {
        standingDao.deleteStandingById(id)
    }

    suspend fun clearAllAcademicData() {
        courseDao.clearAllCourses()
        standingDao.clearAllStandings()
    }
}
