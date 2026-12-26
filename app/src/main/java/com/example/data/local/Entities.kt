package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "student_profile")
data class StudentProfileEntity(
    @PrimaryKey val id: Int = 1,
    val fullName: String = "",
    val matricNumber: String = "",
    val universityId: String = "unilag",
    val department: String = "Computer Science",
    val currentLevel: Int = 200,
    val currentSemester: Int = 1,
    val gradingScale: Int = 5, // 5 or 4
    val semesterLabelStyle: Int = 0, // 0 = 1st/2nd Semester, 1 = Harmattan/Rain
    val onboardingCompleted: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val courseCode: String,
    val courseTitle: String,
    val creditUnits: Int,
    val level: Int,
    val semester: Int,
    val caScore: Double,
    val caMaxScore: Double = 30.0,
    val examScore: Double,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "test_assessments",
    foreignKeys = [
        ForeignKey(
            entity = CourseEntity::class,
            parentColumns = ["id"],
            childColumns = ["courseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["courseId"])]
)
data class TestAssessmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val courseId: Long,
    val title: String,
    val score: Double,
    val maxScore: Double,
    val recordedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "standing_entries",
    indices = [Index(value = ["universityId", "department", "level"])]
)
data class StandingEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentName: String,
    val matricNumber: String = "",
    val universityId: String,
    val department: String,
    val level: Int,
    val gpa: Double,
    val scale: Int = 5,
    val isCurrentUser: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
