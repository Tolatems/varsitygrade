package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentProfileDao {
    @Query("SELECT * FROM student_profile WHERE id = 1")
    fun observeProfile(): Flow<StudentProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: StudentProfileEntity)
}

@Dao
interface CourseDao {
    @Query("SELECT * FROM courses ORDER BY level DESC, semester DESC, courseCode ASC")
    fun observeAllCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM test_assessments ORDER BY recordedAt ASC")
    fun observeAllAssessments(): Flow<List<TestAssessmentEntity>>

    @Query("SELECT * FROM test_assessments WHERE courseId = :courseId ORDER BY recordedAt ASC")
    fun observeAssessmentsForCourse(courseId: Long): Flow<List<TestAssessmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: CourseEntity): Long

    @Update
    suspend fun updateCourse(course: CourseEntity)

    @Delete
    suspend fun deleteCourse(course: CourseEntity)

    @Query("DELETE FROM courses WHERE id = :courseId")
    suspend fun deleteCourseById(courseId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessment(assessment: TestAssessmentEntity): Long

    @Update
    suspend fun updateAssessment(assessment: TestAssessmentEntity)

    @Query("DELETE FROM test_assessments WHERE id = :assessmentId")
    suspend fun deleteAssessmentById(assessmentId: Long)

    @Query("DELETE FROM courses")
    suspend fun clearAllCourses()
}

@Dao
interface StandingDao {
    @Query("SELECT * FROM standing_entries ORDER BY gpa DESC, studentName ASC")
    fun observeAllStandings(): Flow<List<StandingEntryEntity>>

    @Query(
        """
        SELECT * FROM standing_entries 
        WHERE universityId = :universityId 
          AND department = :department 
          AND level = :level 
          AND isCurrentUser = 1 
        LIMIT 1
        """
    )
    suspend fun findCurrentUserStanding(
        universityId: String,
        department: String,
        level: Int
    ): StandingEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStanding(entry: StandingEntryEntity): Long

    @Update
    suspend fun updateStanding(entry: StandingEntryEntity)

    @Query("DELETE FROM standing_entries WHERE id = :id")
    suspend fun deleteStandingById(id: Long)

    @Query("DELETE FROM standing_entries")
    suspend fun clearAllStandings()
}
