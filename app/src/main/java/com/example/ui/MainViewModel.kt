package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AcademicRepository
import com.example.data.local.AppDatabase
import com.example.data.local.CourseEntity
import com.example.data.local.StandingEntryEntity
import com.example.data.local.StudentProfileEntity
import com.example.data.local.TestAssessmentEntity
import com.example.data.model.ComputedCourse
import com.example.data.model.GpaSummary
import com.example.data.model.GradingEngine
import com.example.data.model.NigerianUniversity
import com.example.data.model.RankedStanding
import com.example.data.model.SemesterGpaPoint
import com.example.data.model.UniversityCatalog
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    OVERVIEW("Overview"),
    COURSES("Courses"),
    STANDINGS("Standings"),
    PROFILE("Profile")
}

data class CourseFilterState(
    val level: Int? = null, // null = All levels
    val semester: Int? = null // null = All semesters
)

data class StandingFilterState(
    val universityId: String? = null, // null means follow profile
    val department: String? = null, // null means follow profile
    val level: Int? = null // null = All levels within univ/dept, or specific level
)

data class MainUiState(
    val isLoading: Boolean = true,
    val profile: StudentProfileEntity = StudentProfileEntity(),
    val university: NigerianUniversity = UniversityCatalog.universities.first(),
    val allCourses: List<ComputedCourse> = emptyList(),
    val assessmentsByCourse: Map<Long, List<TestAssessmentEntity>> = emptyMap(),
    val cgpaSummary: GpaSummary = GradingEngine.computeGpaSummary(emptyList(), 5),
    val semesterBreakdown: List<SemesterGpaPoint> = emptyList(),
    val courseFilter: CourseFilterState = CourseFilterState(),
    val filteredCourses: List<ComputedCourse> = emptyList(),
    val filteredGpaSummary: GpaSummary = GradingEngine.computeGpaSummary(emptyList(), 5),
    val allStandings: List<StandingEntryEntity> = emptyList(),
    val standingFilterUniversityId: String = "unilag",
    val standingFilterDepartment: String = "Computer Science",
    val standingFilterLevel: Int? = 200,
    val rankedStandings: List<RankedStanding> = emptyList(),
    val myStandingInActiveClass: RankedStanding? = null,
    val myStandingInOwnClass: RankedStanding? = null,
    val totalAssessmentsCount: Int = 0
)

private data class CombinedFilterState(
    val courseFilter: CourseFilterState,
    val standingFilter: StandingFilterState
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AcademicRepository = AppDatabase.getInstance(application).let { db ->
        AcademicRepository(
            profileDao = db.studentProfileDao(),
            courseDao = db.courseDao(),
            standingDao = db.standingDao()
        )
    }

    private val _courseFilter = MutableStateFlow(CourseFilterState())
    private val _standingFilter = MutableStateFlow(StandingFilterState())
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val uiState: StateFlow<MainUiState> = combine(
        repository.profileFlow,
        repository.allCoursesFlow,
        repository.allAssessmentsFlow,
        repository.allStandingsFlow,
        combine(_courseFilter, _standingFilter) { cf, sf -> CombinedFilterState(cf, sf) }
    ) { profileEntity, courses, assessments, standings, filters ->
        val profile = profileEntity ?: StudentProfileEntity()
        val univ = UniversityCatalog.findById(profile.universityId)
            ?: UniversityCatalog.findById("unilag")
            ?: UniversityCatalog.universities.first()
        val scale = profile.gradingScale.takeIf { it == 4 || it == 5 } ?: univ.defaultScale

        val assessmentsMap = assessments.groupBy { it.courseId }

        val computedCourses = courses.map { course ->
            val linkedTests = assessmentsMap[course.id].orEmpty()
            val effectiveCa: Double
            val effectiveCaMax: Double
            if (linkedTests.isNotEmpty()) {
                val sumScore = linkedTests.sumOf { it.score }
                val sumMax = linkedTests.sumOf { it.maxScore }.coerceAtLeast(1.0)
                // If user logged tests summing to course.caMaxScore or custom, scale cleanly to caMaxScore if max exceeds 0
                effectiveCa = sumScore.coerceIn(0.0, course.caMaxScore)
                effectiveCaMax = sumMax.coerceAtLeast(course.caMaxScore)
            } else {
                effectiveCa = course.caScore.coerceIn(0.0, course.caMaxScore)
                effectiveCaMax = course.caMaxScore
            }
            val examMax = (100.0 - course.caMaxScore).coerceAtLeast(0.0)
            val safeExam = course.examScore.coerceIn(0.0, examMax)
            val total = (effectiveCa + safeExam).coerceIn(0.0, 100.0)
            val grade = GradingEngine.gradeForScore(total, scale)
            ComputedCourse(
                course = course,
                effectiveCaScore = effectiveCa,
                effectiveCaMax = effectiveCaMax,
                totalScore = total,
                grade = grade,
                qualityPoints = grade.point * course.creditUnits
            )
        }

        val cgpaSummary = GradingEngine.computeGpaSummary(computedCourses, scale)
        val breakdown = GradingEngine.computeSemesterBreakdown(computedCourses, scale)

        val cf = filters.courseFilter
        val filteredCourses = computedCourses.filter { item ->
            val levelOk = cf.level == null || item.course.level == cf.level
            val semOk = cf.semester == null || item.course.semester == cf.semester
            levelOk && semOk
        }
        val filteredSummary = GradingEngine.computeGpaSummary(filteredCourses, scale)

        val sf = filters.standingFilter
        val activeUnivId = sf.universityId ?: profile.universityId
        val activeDept = sf.department ?: profile.department
        val activeLevel = if (sf.universityId == null && sf.department == null && sf.level == null) {
            profile.currentLevel
        } else {
            sf.level
        }

        val activeStandingEntries = standings.filter { entry ->
            entry.universityId == activeUnivId &&
                entry.department.equals(activeDept, ignoreCase = true) &&
                (activeLevel == null || entry.level == activeLevel)
        }
        val rankedActive = GradingEngine.rankStandings(activeStandingEntries)
        val myStandingActive = rankedActive.firstOrNull { it.entry.isCurrentUser }

        val ownClassEntries = standings.filter { entry ->
            entry.universityId == profile.universityId &&
                entry.department.equals(profile.department, ignoreCase = true) &&
                entry.level == profile.currentLevel
        }
        val myStandingOwn = GradingEngine.rankStandings(ownClassEntries)
            .firstOrNull { it.entry.isCurrentUser }

        MainUiState(
            isLoading = false,
            profile = profile,
            university = univ,
            allCourses = computedCourses,
            assessmentsByCourse = assessmentsMap,
            cgpaSummary = cgpaSummary,
            semesterBreakdown = breakdown,
            courseFilter = cf,
            filteredCourses = filteredCourses,
            filteredGpaSummary = filteredSummary,
            allStandings = standings,
            standingFilterUniversityId = activeUnivId,
            standingFilterDepartment = activeDept,
            standingFilterLevel = activeLevel,
            rankedStandings = rankedActive,
            myStandingInActiveClass = myStandingActive,
            myStandingInOwnClass = myStandingOwn,
            totalAssessmentsCount = assessments.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    fun completeOnboarding(
        fullName: String,
        matricNumber: String,
        universityId: String,
        department: String,
        level: Int,
        semester: Int,
        scale: Int
    ) {
        viewModelScope.launch {
            val univ = UniversityCatalog.findById(universityId)
            val profile = StudentProfileEntity(
                id = 1,
                fullName = fullName.trim(),
                matricNumber = matricNumber.trim().uppercase(),
                universityId = universityId,
                department = department.trim().ifEmpty { "Computer Science" },
                currentLevel = level,
                currentSemester = semester,
                gradingScale = scale,
                semesterLabelStyle = univ?.defaultSemesterStyle ?: 0,
                onboardingCompleted = true
            )
            repository.saveProfile(profile)
            _standingFilter.value = StandingFilterState(
                universityId = universityId,
                department = profile.department,
                level = level
            )
            _messages.tryEmit("Academic profile saved offline")
        }
    }

    fun skipOnboarding() {
        viewModelScope.launch {
            val current = uiState.value.profile
            repository.saveProfile(current.copy(onboardingCompleted = true))
        }
    }

    fun updateProfile(
        fullName: String,
        matricNumber: String,
        universityId: String,
        department: String,
        level: Int,
        semester: Int,
        scale: Int,
        semesterLabelStyle: Int
    ) {
        viewModelScope.launch {
            val updated = uiState.value.profile.copy(
                fullName = fullName.trim(),
                matricNumber = matricNumber.trim().uppercase(),
                universityId = universityId,
                department = department.trim().ifEmpty { "Computer Science" },
                currentLevel = level,
                currentSemester = semester,
                gradingScale = scale,
                semesterLabelStyle = semesterLabelStyle,
                onboardingCompleted = true
            )
            repository.saveProfile(updated)
            _messages.tryEmit("Profile updated locally")
        }
    }

    fun updateScale(scale: Int) {
        viewModelScope.launch {
            val updated = uiState.value.profile.copy(gradingScale = scale)
            repository.saveProfile(updated)
            _messages.tryEmit("Switched to $scale.0 GPA scale")
        }
    }

    fun updateSemesterLabelStyle(style: Int) {
        viewModelScope.launch {
            val updated = uiState.value.profile.copy(semesterLabelStyle = style)
            repository.saveProfile(updated)
        }
    }

    fun setCourseLevelFilter(level: Int?) {
        _courseFilter.value = _courseFilter.value.copy(level = level)
    }

    fun setCourseSemesterFilter(semester: Int?) {
        _courseFilter.value = _courseFilter.value.copy(semester = semester)
    }

    fun saveCourse(
        existingId: Long = 0L,
        code: String,
        title: String,
        units: Int,
        level: Int,
        semester: Int,
        caScore: Double,
        caMaxScore: Double,
        examScore: Double
    ) {
        viewModelScope.launch {
            val safeCaMax = caMaxScore.coerceIn(10.0, 50.0)
            val safeCa = caScore.coerceIn(0.0, safeCaMax)
            val safeExam = examScore.coerceIn(0.0, (100.0 - safeCaMax).coerceAtLeast(0.0))
            val entity = CourseEntity(
                id = existingId,
                courseCode = code.trim().uppercase(),
                courseTitle = title.trim().ifEmpty { code.trim().uppercase() },
                creditUnits = units.coerceIn(1, 10),
                level = level,
                semester = semester,
                caScore = safeCa,
                caMaxScore = safeCaMax,
                examScore = safeExam
            )
            if (existingId == 0L) {
                repository.saveCourse(entity)
                _messages.tryEmit("${entity.courseCode} saved")
            } else {
                repository.updateCourse(entity)
                _messages.tryEmit("${entity.courseCode} updated")
            }
        }
    }

    fun deleteCourse(courseId: Long, courseCode: String) {
        viewModelScope.launch {
            repository.deleteCourse(courseId)
            _messages.tryEmit("$courseCode removed")
        }
    }

    fun addTestAssessment(
        course: CourseEntity,
        title: String,
        score: Double,
        maxScore: Double
    ) {
        viewModelScope.launch {
            val safeMax = maxScore.coerceAtLeast(1.0)
            val safeScore = score.coerceIn(0.0, safeMax)
            repository.saveAssessment(
                TestAssessmentEntity(
                    courseId = course.id,
                    title = title.trim().ifEmpty { "Test" },
                    score = safeScore,
                    maxScore = safeMax
                )
            )
            // Keep course.caScore in sync with sum of assessments
            val existingTests = uiState.value.assessmentsByCourse[course.id].orEmpty()
            val newTotalCa = (existingTests.sumOf { it.score } + safeScore).coerceIn(0.0, course.caMaxScore)
            repository.updateCourse(course.copy(caScore = newTotalCa))
            _messages.tryEmit("Test score added to ${course.courseCode}")
        }
    }

    fun deleteTestAssessment(course: CourseEntity, assessment: TestAssessmentEntity) {
        viewModelScope.launch {
            repository.deleteAssessment(assessment.id)
            val remaining = uiState.value.assessmentsByCourse[course.id].orEmpty()
                .filter { it.id != assessment.id }
            val newTotalCa = remaining.sumOf { it.score }.coerceIn(0.0, course.caMaxScore)
            repository.updateCourse(course.copy(caScore = newTotalCa))
            _messages.tryEmit("Removed ${assessment.title}")
        }
    }

    fun updateCourseExamScore(course: CourseEntity, examScore: Double) {
        viewModelScope.launch {
            val examMax = (100.0 - course.caMaxScore).coerceAtLeast(0.0)
            repository.updateCourse(course.copy(examScore = examScore.coerceIn(0.0, examMax)))
            _messages.tryEmit("Exam score updated for ${course.courseCode}")
        }
    }

    fun setStandingUniversity(universityId: String) {
        val univ = UniversityCatalog.findById(universityId)
        val currentDept = _standingFilter.value.department ?: uiState.value.profile.department
        val validDept = if (univ != null && univ.departments.any { it.equals(currentDept, ignoreCase = true) }) {
            currentDept
        } else {
            univ?.departments?.firstOrNull() ?: currentDept
        }
        _standingFilter.value = _standingFilter.value.copy(
            universityId = universityId,
            department = validDept
        )
    }

    fun setStandingDepartment(department: String) {
        _standingFilter.value = _standingFilter.value.copy(department = department)
    }

    fun setStandingLevel(level: Int?) {
        _standingFilter.value = _standingFilter.value.copy(
            universityId = _standingFilter.value.universityId ?: uiState.value.profile.universityId,
            department = _standingFilter.value.department ?: uiState.value.profile.department,
            level = level
        )
    }

    fun resetStandingToMyClass() {
        val p = uiState.value.profile
        _standingFilter.value = StandingFilterState(
            universityId = p.universityId,
            department = p.department,
            level = p.currentLevel
        )
    }

    fun saveStandingEntry(
        existingId: Long = 0L,
        studentName: String,
        matricNumber: String,
        universityId: String,
        department: String,
        level: Int,
        gpa: Double,
        scale: Int,
        isCurrentUser: Boolean,
        alsoUpdateProfileName: Boolean = false
    ) {
        viewModelScope.launch {
            val safeGpa = gpa.coerceIn(0.0, scale.toDouble())
            val entry = StandingEntryEntity(
                id = existingId,
                studentName = studentName.trim(),
                matricNumber = matricNumber.trim().uppercase(),
                universityId = universityId,
                department = department.trim(),
                level = level,
                gpa = safeGpa,
                scale = scale,
                isCurrentUser = isCurrentUser
            )
            if (existingId != 0L) {
                repository.updateStanding(entry)
                _messages.tryEmit("Updated ${entry.studentName}'s standing")
            } else {
                repository.saveStanding(entry)
                _messages.tryEmit(
                    if (isCurrentUser) "Your standing is saved offline!"
                    else "Added ${entry.studentName} to class standing"
                )
            }
            if (isCurrentUser && alsoUpdateProfileName && studentName.isNotBlank()) {
                val p = uiState.value.profile
                repository.saveProfile(
                    p.copy(
                        fullName = studentName.trim(),
                        matricNumber = matricNumber.trim().uppercase().ifBlank { p.matricNumber }
                    )
                )
            }
        }
    }

    fun deleteStandingEntry(entry: StandingEntryEntity) {
        viewModelScope.launch {
            repository.deleteStanding(entry.id)
            _messages.tryEmit("Removed ${entry.studentName}")
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllAcademicData()
            _messages.tryEmit("Local courses and standings cleared")
        }
    }

    fun buildShareSummaryText(state: MainUiState): String {
        val sb = StringBuilder()
        val p = state.profile
        sb.appendLine("VarsityGrade Academic Summary")
        sb.appendLine("-----------------------------")
        if (p.fullName.isNotBlank()) sb.appendLine("Student: ${p.fullName}")
        if (p.matricNumber.isNotBlank()) sb.appendLine("Matric No: ${p.matricNumber}")
        sb.appendLine("University: ${state.university.name} (${state.university.shortName})")
        sb.appendLine("Department: ${p.department}")
        sb.appendLine("Level: ${UniversityCatalog.fullLevelLabel(p.currentLevel)}")
        sb.appendLine(
            "CGPA: ${GradingEngine.formatGpa(state.cgpaSummary.gpa)} / ${p.gradingScale}.0 " +
                "(${state.cgpaSummary.honours.title})"
        )
        sb.appendLine("Total Units: ${state.cgpaSummary.totalUnits} | Courses: ${state.cgpaSummary.courseCount}")
        state.myStandingInOwnClass?.let { standing ->
            sb.appendLine("Offline Class Standing: #${standing.rank} (${standing.entry.department} ${standing.entry.level}L)")
        }
        if (state.semesterBreakdown.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("Semester Breakdown:")
            state.semesterBreakdown.forEach { sem ->
                val semName = UniversityCatalog.shortSemesterLabel(sem.semester, p.semesterLabelStyle)
                sb.appendLine("- ${sem.level}L $semName: ${GradingEngine.formatGpa(sem.gpa)} GPA (${sem.units} units)")
            }
        }
        return sb.toString().trim()
    }
}
