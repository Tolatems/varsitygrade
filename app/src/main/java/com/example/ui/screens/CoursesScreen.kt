package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CourseEntity
import com.example.data.local.TestAssessmentEntity
import com.example.data.model.ComputedCourse
import com.example.data.model.GradingEngine
import com.example.data.model.UniversityCatalog
import com.example.ui.MainUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GradeBadge
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun CoursesScreen(
    state: MainUiState,
    onSelectLevel: (Int?) -> Unit,
    onSelectSemester: (Int?) -> Unit,
    onAddCourseClick: () -> Unit,
    onEditCourse: (ComputedCourse) -> Unit,
    onOpenCourseDetail: (ComputedCourse) -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.profile
    val summary = state.filteredGpaSummary
    val semStyle = profile.semesterLabelStyle

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Courses & Test Scores",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Tap any subject to log individual tests, quizzes, and exam scores.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Level filter chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterPill(
                            label = "All Parts",
                            selected = state.courseFilter.level == null,
                            onClick = { onSelectLevel(null) }
                        )
                    }
                    items(UniversityCatalog.availableLevels) { lvl ->
                        FilterPill(
                            label = "${lvl}L",
                            selected = state.courseFilter.level == lvl,
                            onClick = { onSelectLevel(lvl) }
                        )
                    }
                }
            }

            // Semester segmented chips
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val options = listOf(
                        null to "All Semesters",
                        1 to UniversityCatalog.shortSemesterLabel(1, semStyle),
                        2 to UniversityCatalog.shortSemesterLabel(2, semStyle)
                    )
                    options.forEach { (sem, label) ->
                        FilterPill(
                            label = label,
                            selected = state.courseFilter.semester == sem,
                            onClick = { onSelectSemester(sem) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Summary strip for active filter
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (state.courseFilter.level == null && state.courseFilter.semester == null) {
                                    "OVERALL CGPA"
                                } else {
                                    val lvlText = state.courseFilter.level?.let { "${it}L " } ?: "ALL "
                                    val semText = state.courseFilter.semester?.let {
                                        UniversityCatalog.shortSemesterLabel(it, semStyle).uppercase()
                                    } ?: "BOTH SEMS"
                                    "$lvlText$semText GPA"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                            )
                            Text(
                                text = "${GradingEngine.formatGpa(summary.gpa)} / ${profile.gradingScale}.0",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${summary.courseCount}",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Courses",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${summary.totalUnits}",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Units",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }

            if (state.filteredCourses.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No courses recorded here",
                        description = if (state.allCourses.isEmpty()) {
                            "Add your subjects, credit units, test (CA) and exam scores to compute your GPA automatically."
                        } else {
                            "No courses match the selected level/semester filter. Add a course here or tap All Parts."
                        },
                        ctaLabel = "Add Course",
                        onCtaClick = onAddCourseClick,
                        ctaTestTag = "courses_empty_add_button"
                    )
                }
            } else {
                items(state.filteredCourses, key = { it.course.id }) { computed ->
                    val testCount = state.assessmentsByCourse[computed.course.id]?.size ?: 0
                    CourseCard(
                        item = computed,
                        testCount = testCount,
                        semesterStyle = semStyle,
                        onOpen = { onOpenCourseDetail(computed) },
                        onEdit = { onEditCourse(computed) }
                    )
                }
            }

            item { Spacer(Modifier.height(84.dp)) }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CourseCard(
    item: ComputedCourse,
    testCount: Int,
    semesterStyle: Int,
    onOpen: () -> Unit,
    onEdit: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onOpen)
            .testTag("course_card_${item.course.courseCode.lowercase().replace(" ", "_")}"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = item.course.courseCode,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = "${item.course.creditUnits} ${if (item.course.creditUnits == 1) "Unit" else "Units"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "· ${item.course.level}L ${UniversityCatalog.shortSemesterLabel(item.course.semester, semesterStyle)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = item.course.courseTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(10.dp))
                GradeBadge(letter = item.grade.letter, point = item.grade.point)
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    ScoreChip(
                        label = if (testCount > 0) "CA ($testCount)" else "CA",
                        value = "${GradingEngine.formatScore(item.effectiveCaScore)}/${GradingEngine.formatScore(item.course.caMaxScore)}"
                    )
                    ScoreChip(
                        label = "Exam",
                        value = "${GradingEngine.formatScore(item.course.examScore)}/${GradingEngine.formatScore(100.0 - item.course.caMaxScore)}"
                    )
                    ScoreChip(
                        label = "Total",
                        value = "${GradingEngine.formatScore(item.totalScore)}%"
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit ${item.course.courseCode}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ScoreChip(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCourseSheet(
    existingCourse: CourseEntity?,
    defaultLevel: Int,
    defaultSemester: Int,
    scale: Int,
    semesterStyle: Int,
    onSave: (
        existingId: Long,
        code: String,
        title: String,
        units: Int,
        level: Int,
        semester: Int,
        caScore: Double,
        caMaxScore: Double,
        examScore: Double
    ) -> Unit,
    onDelete: ((Long, String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var code by remember { mutableStateOf(existingCourse?.courseCode ?: "") }
    var title by remember { mutableStateOf(existingCourse?.courseTitle ?: "") }
    var unitsText by remember { mutableStateOf(existingCourse?.creditUnits?.toString() ?: "3") }
    var level by remember { mutableIntStateOf(existingCourse?.level ?: defaultLevel) }
    var semester by remember { mutableIntStateOf(existingCourse?.semester ?: defaultSemester) }
    var caMax by remember { mutableDoubleStateOf(existingCourse?.caMaxScore ?: 30.0) }
    var caScoreText by remember {
        mutableStateOf(existingCourse?.let { GradingEngine.formatScore(it.caScore) } ?: "")
    }
    var examScoreText by remember {
        mutableStateOf(existingCourse?.let { GradingEngine.formatScore(it.examScore) } ?: "")
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val examMax = (100.0 - caMax).coerceAtLeast(0.0)
    val parsedCa = caScoreText.toDoubleOrNull()?.coerceIn(0.0, caMax) ?: 0.0
    val parsedExam = examScoreText.toDoubleOrNull()?.coerceIn(0.0, examMax) ?: 0.0
    val previewTotal = (parsedCa + parsedExam).coerceIn(0.0, 100.0)
    val previewGrade = GradingEngine.gradeForScore(previewTotal, scale)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existingCourse == null) "Add Course" else "Edit ${existingCourse.courseCode}",
                    style = MaterialTheme.typography.headlineMedium
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close")
                }
            }

            // Live grade preview banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Live Total Preview",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                        )
                        Text(
                            text = "${GradingEngine.formatScore(previewTotal)} / 100 · ${previewGrade.remark}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    GradeBadge(letter = previewGrade.letter, point = previewGrade.point)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it; errorMsg = null },
                    label = { Text("Course Code") },
                    placeholder = { Text("CSC 201") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("course_code_input")
                )
                OutlinedTextField(
                    value = unitsText,
                    onValueChange = { if (it.length <= 2) unitsText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Units") },
                    placeholder = { Text("3") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .width(96.dp)
                        .testTag("course_units_input")
                )
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Course Title") },
                placeholder = { Text("e.g., Computer Programming I") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("course_title_input")
            )

            // Part / Level selector
            Text("Level / Part", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(UniversityCatalog.availableLevels) { lvl ->
                    FilterPill(
                        label = "${lvl}L",
                        selected = level == lvl,
                        onClick = { level = lvl }
                    )
                }
            }

            // Semester selector
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(1, 2).forEach { sem ->
                    FilterPill(
                        label = UniversityCatalog.semesterLabel(sem, semesterStyle),
                        selected = semester == sem,
                        onClick = { semester = sem },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // CA split toggle (30/70 or 40/60)
            Text("Test (CA) / Exam Split", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(30.0 to "30 CA / 70 Exam", 40.0 to "40 CA / 60 Exam").forEach { (split, label) ->
                    FilterPill(
                        label = label,
                        selected = caMax == split,
                        onClick = { caMax = split },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = caScoreText,
                    onValueChange = { caScoreText = it },
                    label = { Text("CA Score (/${caMax.toInt()})") },
                    placeholder = { Text("0 - ${caMax.toInt()}") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("course_ca_input")
                )
                OutlinedTextField(
                    value = examScoreText,
                    onValueChange = { examScoreText = it },
                    label = { Text("Exam (/${examMax.toInt()})") },
                    placeholder = { Text("0 - ${examMax.toInt()}") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("course_exam_input")
                )
            }

            errorMsg?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = {
                    val trimmedCode = code.trim()
                    val units = unitsText.toIntOrNull() ?: 0
                    when {
                        trimmedCode.isBlank() -> errorMsg = "Enter a course code (e.g., CSC 201)"
                        units < 1 -> errorMsg = "Credit units must be at least 1"
                        else -> {
                            onSave(
                                existingCourse?.id ?: 0L,
                                trimmedCode,
                                title.trim().ifEmpty { trimmedCode.uppercase() },
                                units,
                                level,
                                semester,
                                caScoreText.toDoubleOrNull() ?: 0.0,
                                caMax,
                                examScoreText.toDoubleOrNull() ?: 0.0
                            )
                            onDismiss()
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("save_course_button")
            ) {
                Text(if (existingCourse == null) "Save Course" else "Update Course")
            }

            if (existingCourse != null && onDelete != null) {
                TextButton(
                    onClick = {
                        onDelete(existingCourse.id, existingCourse.courseCode)
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Delete Course", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseDetailSheet(
    item: ComputedCourse,
    assessments: List<TestAssessmentEntity>,
    semesterStyle: Int,
    onAddAssessment: (title: String, score: Double, maxScore: Double) -> Unit,
    onDeleteAssessment: (TestAssessmentEntity) -> Unit,
    onUpdateExamScore: (Double) -> Unit,
    onEditCourse: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var testTitle by remember { mutableStateOf("Test ${assessments.size + 1}") }
    var testScore by remember { mutableStateOf("") }
    var testMax by remember { mutableStateOf("15") }
    var examText by remember { mutableStateOf(GradingEngine.formatScore(item.course.examScore)) }

    val examMax = (100.0 - item.course.caMaxScore).coerceAtLeast(0.0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${item.course.courseCode} · ${item.course.level}L ${UniversityCatalog.shortSemesterLabel(item.course.semester, semesterStyle)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = item.course.courseTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${item.course.creditUnits} credit units · Quality points: ${GradingEngine.formatScore(item.qualityPoints)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                GradeBadge(letter = item.grade.letter, point = item.grade.point)
            }

            // Score summary trio
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DetailStatBox(
                    label = "CA Total",
                    value = "${GradingEngine.formatScore(item.effectiveCaScore)}/${GradingEngine.formatScore(item.course.caMaxScore)}",
                    modifier = Modifier.weight(1f)
                )
                DetailStatBox(
                    label = "Exam",
                    value = "${GradingEngine.formatScore(item.course.examScore)}/${GradingEngine.formatScore(examMax)}",
                    modifier = Modifier.weight(1f)
                )
                DetailStatBox(
                    label = "Total",
                    value = "${GradingEngine.formatScore(item.totalScore)}%",
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Individual Test Scores List
            Text(
                text = "Test & CA Breakdown",
                style = MaterialTheme.typography.titleMedium
            )
            if (assessments.isEmpty()) {
                Text(
                    text = "No individual tests logged yet. Add Test 1, Quiz, Assignment, or Lab scores below to auto-sum your CA score.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                assessments.forEach { test ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Assignment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = test.title,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "${GradingEngine.formatScore(test.score)} / ${GradingEngine.formatScore(test.maxScore)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteAssessment(test) }) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = "Remove ${test.title}",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Quick Add Test Form
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Add Test / Assignment Score",
                        style = MaterialTheme.typography.labelLarge
                    )
                    OutlinedTextField(
                        value = testTitle,
                        onValueChange = { testTitle = it },
                        label = { Text("Label (e.g., Mid-Sem Test, Quiz 1)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("test_title_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = testScore,
                            onValueChange = { testScore = it },
                            label = { Text("Score") },
                            placeholder = { Text("e.g., 12") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("test_score_input")
                        )
                        OutlinedTextField(
                            value = testMax,
                            onValueChange = { testMax = it },
                            label = { Text("Out of") },
                            placeholder = { Text("15") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("test_max_input")
                        )
                    }
                    Button(
                        onClick = {
                            val s = testScore.toDoubleOrNull() ?: return@Button
                            val m = testMax.toDoubleOrNull()?.takeIf { it > 0 } ?: 10.0
                            onAddAssessment(testTitle, s, m)
                            testScore = ""
                            testTitle = "Test ${assessments.size + 2}"
                        },
                        enabled = testScore.toDoubleOrNull() != null,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("add_test_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Test Score")
                    }
                }
            }

            // Quick Exam Score Update
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = examText,
                    onValueChange = { examText = it },
                    label = { Text("Exam Score (/${examMax.toInt()})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        examText.toDoubleOrNull()?.let { onUpdateExamScore(it) }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 52.dp)
                ) {
                    Text("Save Exam")
                }
            }

            OutlinedButton(
                onClick = {
                    onDismiss()
                    onEditCourse()
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Edit Course Details")
            }
        }
    }
}

@Composable
private fun DetailStatBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
