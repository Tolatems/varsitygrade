package com.example.ui

import android.annotation.SuppressLint
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.CourseEntity
import com.example.ui.screens.AddEditCourseSheet
import com.example.ui.screens.CourseDetailSheet
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StandingsScreen
import com.example.ui.theme.VarsityGradeTheme
import kotlinx.coroutines.flow.collectLatest

private fun AppTab.icon(selected: Boolean): ImageVector = when (this) {
    AppTab.OVERVIEW -> if (selected) Icons.Rounded.Dashboard else Icons.Outlined.Dashboard
    AppTab.COURSES -> if (selected) Icons.Rounded.MenuBook else Icons.Outlined.MenuBook
    AppTab.STANDINGS -> if (selected) Icons.Rounded.EmojiEvents else Icons.Outlined.EmojiEvents
    AppTab.PROFILE -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
}

@Composable
fun VarsityGradeApp(viewModel: MainViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    VarsityGradeTheme {
        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            !state.profile.onboardingCompleted -> {
                OnboardingScreen(
                    onComplete = { name, matric, univId, dept, level, semester, scale ->
                        viewModel.completeOnboarding(name, matric, univId, dept, level, semester, scale)
                    },
                    onSkip = { viewModel.skipOnboarding() }
                )
            }
            else -> {
                MainShell(
                    state = state,
                    viewModel = viewModel,
                    snackbarHostState = snackbarHostState
                )
            }
        }
    }
}

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
private fun MainShell(
    state: MainUiState,
    viewModel: MainViewModel,
    snackbarHostState: SnackbarHostState
) {
    var activeTab by rememberSaveable { mutableStateOf(AppTab.OVERVIEW) }
    var showCourseEditor by remember { mutableStateOf(false) }
    var editingCourse by remember { mutableStateOf<CourseEntity?>(null) }
    var detailCourseId by remember { mutableStateOf<Long?>(null) }

    val detailCourse = remember(detailCourseId, state.allCourses) {
        detailCourseId?.let { id -> state.allCourses.firstOrNull { it.course.id == id } }
    }

    BackHandler(enabled = activeTab != AppTab.OVERVIEW) {
        activeTab = AppTab.OVERVIEW
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon(selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (activeTab == AppTab.COURSES) {
                    FloatingActionButton(
                        onClick = {
                            editingCourse = null
                            showCourseEditor = true
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_add_course")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add course")
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon(selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    Crossfade(targetState = activeTab, label = "tabTransition") { tab ->
                        when (tab) {
                            AppTab.OVERVIEW -> OverviewScreen(
                                state = state,
                                onAddCourseClick = {
                                    editingCourse = null
                                    showCourseEditor = true
                                },
                                onOpenCourse = { detailCourseId = it.course.id },
                                onNavigateToCourses = { activeTab = AppTab.COURSES },
                                onNavigateToStandings = { activeTab = AppTab.STANDINGS },
                                onNavigateToProfile = { activeTab = AppTab.PROFILE },
                                onSelectSemesterCard = { lvl, sem ->
                                    viewModel.setCourseLevelFilter(lvl)
                                    viewModel.setCourseSemesterFilter(sem)
                                    activeTab = AppTab.COURSES
                                }
                            )
                            AppTab.COURSES -> CoursesScreen(
                                state = state,
                                onSelectLevel = { viewModel.setCourseLevelFilter(it) },
                                onSelectSemester = { viewModel.setCourseSemesterFilter(it) },
                                onAddCourseClick = {
                                    editingCourse = null
                                    showCourseEditor = true
                                },
                                onEditCourse = {
                                    editingCourse = it.course
                                    showCourseEditor = true
                                },
                                onOpenCourseDetail = { detailCourseId = it.course.id }
                            )
                            AppTab.STANDINGS -> StandingsScreen(
                                state = state,
                                onSelectUniversity = { viewModel.setStandingUniversity(it) },
                                onSelectDepartment = { viewModel.setStandingDepartment(it) },
                                onSelectLevel = { viewModel.setStandingLevel(it) },
                                onResetToMyClass = { viewModel.resetStandingToMyClass() },
                                onSaveStandingEntry = { id, name, matric, uId, dept, lvl, gpa, sc, isMe, syncProfile ->
                                    viewModel.saveStandingEntry(id, name, matric, uId, dept, lvl, gpa, sc, isMe, syncProfile)
                                },
                                onDeleteStandingEntry = { viewModel.deleteStandingEntry(it) }
                            )
                            AppTab.PROFILE -> ProfileScreen(
                                state = state,
                                onUpdateProfile = { name, matric, uId, dept, lvl, sem, sc, semStyle ->
                                    viewModel.updateProfile(name, matric, uId, dept, lvl, sem, sc, semStyle)
                                },
                                onUpdateScale = { viewModel.updateScale(it) },
                                onUpdateSemesterStyle = { viewModel.updateSemesterLabelStyle(it) },
                                onClearAllData = { viewModel.clearAllData() },
                                buildShareSummary = { viewModel.buildShareSummaryText(state) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCourseEditor) {
        AddEditCourseSheet(
            existingCourse = editingCourse,
            defaultLevel = state.courseFilter.level ?: state.profile.currentLevel,
            defaultSemester = state.courseFilter.semester ?: state.profile.currentSemester,
            scale = state.profile.gradingScale,
            semesterStyle = state.profile.semesterLabelStyle,
            onSave = { id, code, title, units, lvl, sem, ca, caMax, exam ->
                viewModel.saveCourse(id, code, title, units, lvl, sem, ca, caMax, exam)
            },
            onDelete = { id, code ->
                viewModel.deleteCourse(id, code)
            },
            onDismiss = {
                showCourseEditor = false
                editingCourse = null
            }
        )
    }

    detailCourse?.let { item ->
        CourseDetailSheet(
            item = item,
            assessments = state.assessmentsByCourse[item.course.id].orEmpty(),
            semesterStyle = state.profile.semesterLabelStyle,
            onAddAssessment = { title, score, max ->
                viewModel.addTestAssessment(item.course, title, score, max)
            },
            onDeleteAssessment = { assessment ->
                viewModel.deleteTestAssessment(item.course, assessment)
            },
            onUpdateExamScore = { exam ->
                viewModel.updateCourseExamScore(item.course, exam)
            },
            onEditCourse = {
                editingCourse = item.course
                showCourseEditor = true
            },
            onDismiss = { detailCourseId = null }
        )
    }
}
