package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.StandingEntryEntity
import com.example.data.model.GradingEngine
import com.example.data.model.RankedStanding
import com.example.data.model.UniversityCatalog
import com.example.ui.MainUiState
import com.example.ui.components.DepartmentPickerSheet
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.UniversityPickerSheet
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ScholarGold
import com.example.ui.theme.ScholarGoldContainerLight

@Composable
fun StandingsScreen(
    state: MainUiState,
    onSelectUniversity: (String) -> Unit,
    onSelectDepartment: (String) -> Unit,
    onSelectLevel: (Int?) -> Unit,
    onResetToMyClass: () -> Unit,
    onSaveStandingEntry: (
        existingId: Long,
        studentName: String,
        matricNumber: String,
        universityId: String,
        department: String,
        level: Int,
        gpa: Double,
        scale: Int,
        isCurrentUser: Boolean,
        alsoUpdateProfileName: Boolean
    ) -> Unit,
    onDeleteStandingEntry: (StandingEntryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeUniv = remember(state.standingFilterUniversityId) {
        UniversityCatalog.findById(state.standingFilterUniversityId)
            ?: state.university
    }
    val activeDept = state.standingFilterDepartment
    val activeLevel = state.standingFilterLevel
    val ranked = state.rankedStandings
    val myStanding = state.myStandingInActiveClass
    val isViewingMyClass = state.standingFilterUniversityId == state.profile.universityId &&
        activeDept.equals(state.profile.department, ignoreCase = true) &&
        activeLevel == state.profile.currentLevel

    var showUniversityPicker by remember { mutableStateOf(false) }
    var showDepartmentPicker by remember { mutableStateOf(false) }
    var showSaveModal by remember { mutableStateOf(false) }
    var modalIsCurrentUser by remember { mutableStateOf(true) }
    var editingEntry by remember { mutableStateOf<StandingEntryEntity?>(null) }

    val classAvg = if (ranked.isNotEmpty()) ranked.map { it.entry.gpa }.average() else 0.0
    val highestGpa = ranked.firstOrNull()?.entry?.gpa ?: 0.0

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Class Standings",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OfflinePin,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Offline local database · ${activeUniv.defaultScale}.0 / ${state.profile.gradingScale}.0 scales",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (!isViewingMyClass) {
                        Surface(
                            onClick = onResetToMyClass,
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("standing_my_class_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = "Jump to my class",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "My Class",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }

            // University & Department Pickers
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PickerFieldCard(
                        label = "University",
                        value = activeUniv.name,
                        subtitle = "${activeUniv.shortName} · ${activeUniv.type.label} · ${activeUniv.state}",
                        icon = Icons.Rounded.AccountBalance,
                        testTag = "standing_university_picker",
                        onClick = { showUniversityPicker = true }
                    )
                    PickerFieldCard(
                        label = "Department",
                        value = activeDept,
                        subtitle = "Browse ${activeUniv.departments.size} departments in ${activeUniv.shortName}",
                        icon = Icons.Rounded.MenuBook,
                        testTag = "standing_department_picker",
                        onClick = { showDepartmentPicker = true }
                    )
                }
            }

            // Level / Part Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        StandingLevelChip(
                            label = "All Parts",
                            selected = activeLevel == null,
                            onClick = { onSelectLevel(null) }
                        )
                    }
                    items(UniversityCatalog.availableLevels) { lvl ->
                        StandingLevelChip(
                            label = "${lvl}L",
                            selected = activeLevel == lvl,
                            onClick = { onSelectLevel(lvl) }
                        )
                    }
                }
            }

            // Save Your Name & GPA Prompt Card (Explicitly Requested)
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BookmarkAdded,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (myStanding != null) {
                                        "Your name is saved as #${myStanding.rank}"
                                    } else {
                                        "Keep your name saved in this standing"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = if (myStanding != null) {
                                        "${myStanding.entry.studentName} · ${GradingEngine.formatGpa(myStanding.entry.gpa)} GPA saved offline"
                                    } else {
                                        "Save your name with your calculated CGPA (${GradingEngine.formatGpa(state.cgpaSummary.gpa)}) or enter a custom GPA offline."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    editingEntry = myStanding?.entry
                                    modalIsCurrentUser = true
                                    showSaveModal = true
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("save_my_standing_button")
                            ) {
                                Text(
                                    text = if (myStanding != null) "Update My GPA" else "Save My Name",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    editingEntry = null
                                    modalIsCurrentUser = false
                                    showSaveModal = true
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("add_classmate_button")
                            ) {
                                Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "Add Peer",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            if (ranked.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No standings saved in this class",
                        description = "Be the first to save your name and GPA for ${activeUniv.shortName} · $activeDept${activeLevel?.let { " · ${it}L" } ?: ""} in your offline local database.",
                        ctaLabel = "Save My Name & GPA",
                        onCtaClick = {
                            editingEntry = null
                            modalIsCurrentUser = true
                            showSaveModal = true
                        },
                        ctaTestTag = "standings_empty_save_button"
                    )
                }
            } else {
                // Class Summary Metrics
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StandingStatCard(
                            label = "Your Rank",
                            value = myStanding?.let { "#${it.rank}" } ?: "—",
                            modifier = Modifier.weight(1f)
                        )
                        StandingStatCard(
                            label = "Class Avg",
                            value = GradingEngine.formatGpa(classAvg),
                            modifier = Modifier.weight(1f)
                        )
                        StandingStatCard(
                            label = "Top GPA",
                            value = GradingEngine.formatGpa(highestGpa),
                            modifier = Modifier.weight(1f)
                        )
                        StandingStatCard(
                            label = "Saved",
                            value = "${ranked.size}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Podium Highlight for Top 3
                if (ranked.size >= 2) {
                    item {
                        TopPodiumCard(topEntries = ranked.take(3))
                    }
                }

                // Ranked List
                item {
                    Text(
                        text = "Ranking (${activeLevel?.let { "${it}L" } ?: "All Parts"})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                items(ranked, key = { it.entry.id }) { item ->
                    StandingRowCard(
                        ranked = item,
                        onEdit = {
                            editingEntry = item.entry
                            modalIsCurrentUser = item.entry.isCurrentUser
                            showSaveModal = true
                        },
                        onDelete = { onDeleteStandingEntry(item.entry) }
                    )
                }
            }

            item { Spacer(Modifier.height(18.dp)) }
        }
    }

    if (showUniversityPicker) {
        UniversityPickerSheet(
            selectedUniversityId = activeUniv.id,
            onSelect = { onSelectUniversity(it.id) },
            onDismiss = { showUniversityPicker = false }
        )
    }

    if (showDepartmentPicker) {
        DepartmentPickerSheet(
            university = activeUniv,
            selectedDepartment = activeDept,
            onSelect = { onSelectDepartment(it) },
            onDismiss = { showDepartmentPicker = false }
        )
    }

    if (showSaveModal) {
        SaveStandingSheet(
            existingEntry = editingEntry,
            defaultIsCurrentUser = modalIsCurrentUser,
            defaultName = if (modalIsCurrentUser) state.profile.fullName else "",
            defaultMatric = if (modalIsCurrentUser) state.profile.matricNumber else "",
            calculatedCgpa = state.cgpaSummary.gpa,
            hasCalculatedCourses = state.allCourses.isNotEmpty(),
            universityId = activeUniv.id,
            universityShortName = activeUniv.shortName,
            department = activeDept,
            defaultLevel = activeLevel ?: state.profile.currentLevel,
            defaultScale = activeUniv.defaultScale.takeIf { it == state.profile.gradingScale } ?: state.profile.gradingScale,
            onSave = onSaveStandingEntry,
            onDismiss = {
                showSaveModal = false
                editingEntry = null
            }
        )
    }
}

@Composable
private fun StandingLevelChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.heightIn(min = 48.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StandingStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TopPodiumCard(topEntries: List<RankedStanding>) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            topEntries.forEach { ranked ->
                val isFirst = ranked.rank == 1
                val badgeBg = when (ranked.rank) {
                    1 -> ScholarGoldContainerLight
                    2 -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                val accent = when (ranked.rank) {
                    1 -> ScholarGold
                    2 -> EmeraldPrimary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(if (isFirst) 28.dp else 22.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = ranked.entry.studentName.substringBefore(" "),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 6.dp, bottomEnd = 6.dp),
                        color = badgeBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isFirst) 70.dp else if (ranked.rank == 2) 56.dp else 46.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "#${ranked.rank}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = accent
                            )
                            Text(
                                text = GradingEngine.formatGpa(ranked.entry.gpa),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StandingRowCard(
    ranked: RankedStanding,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isMe = ranked.entry.isCurrentUser
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isMe) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isMe) 1.5.dp else 1.dp,
            color = if (isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("standing_row_${ranked.rank}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            ranked.rank == 1 -> ScholarGoldContainerLight
                            isMe -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#${ranked.rank}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = when {
                        ranked.rank == 1 -> Color(0xFF4F3700)
                        isMe -> MaterialTheme.colorScheme.onPrimary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = ranked.entry.studentName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isMe) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = "YOU",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = buildString {
                        append("${ranked.entry.level}L · ${ranked.honours.shortTitle}")
                        if (ranked.entry.matricNumber.isNotBlank()) append(" · ${ranked.entry.matricNumber}")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = GradingEngine.formatGpa(ranked.entry.gpa),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "/ ${ranked.entry.scale}.0",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Edit ${ranked.entry.studentName}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = "Delete ${ranked.entry.studentName}",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SaveStandingSheet(
    existingEntry: StandingEntryEntity?,
    defaultIsCurrentUser: Boolean,
    defaultName: String,
    defaultMatric: String,
    calculatedCgpa: Double,
    hasCalculatedCourses: Boolean,
    universityId: String,
    universityShortName: String,
    department: String,
    defaultLevel: Int,
    defaultScale: Int,
    onSave: (
        existingId: Long,
        studentName: String,
        matricNumber: String,
        universityId: String,
        department: String,
        level: Int,
        gpa: Double,
        scale: Int,
        isCurrentUser: Boolean,
        alsoUpdateProfileName: Boolean
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(existingEntry?.studentName ?: defaultName) }
    var matric by remember { mutableStateOf(existingEntry?.matricNumber ?: defaultMatric) }
    var level by remember { mutableIntStateOf(existingEntry?.level ?: defaultLevel) }
    var scale by remember { mutableIntStateOf(existingEntry?.scale ?: defaultScale) }
    var useCalculated by remember {
        mutableStateOf(defaultIsCurrentUser && hasCalculatedCourses && existingEntry == null)
    }
    var gpaText by remember {
        mutableStateOf(
            when {
                defaultIsCurrentUser && hasCalculatedCourses && existingEntry == null -> GradingEngine.formatGpa(calculatedCgpa)
                existingEntry != null -> GradingEngine.formatGpa(existingEntry.gpa)
                else -> ""
            }
        )
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            existingEntry != null -> "Update Standing Entry"
                            defaultIsCurrentUser -> "Save My Name & GPA"
                            else -> "Add Classmate to Standing"
                        },
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "$universityShortName · $department · Offline",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close")
                }
            }

            if (defaultIsCurrentUser && hasCalculatedCourses) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StandingLevelChip(
                        label = "Use CGPA (${GradingEngine.formatGpa(calculatedCgpa)})",
                        selected = useCalculated,
                        onClick = {
                            useCalculated = true
                            gpaText = GradingEngine.formatGpa(calculatedCgpa)
                        }
                    )
                    StandingLevelChip(
                        label = "Enter GPA manually",
                        selected = !useCalculated,
                        onClick = { useCalculated = false }
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; errorMsg = null },
                label = { Text(if (defaultIsCurrentUser) "Your Full Name" else "Student Full Name") },
                placeholder = { Text("e.g., Chinedu Okafor") },
                leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("standing_name_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = gpaText,
                    onValueChange = {
                        useCalculated = false
                        gpaText = it
                        errorMsg = null
                    },
                    label = { Text("GPA / CGPA (/$scale.0)") },
                    placeholder = { Text(if (scale == 4) "e.g., 3.75" else "e.g., 4.62") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("standing_gpa_input")
                )
                OutlinedTextField(
                    value = matric,
                    onValueChange = { matric = it },
                    label = { Text("Matric (opt.)") },
                    placeholder = { Text("2104...") },
                    leadingIcon = { Icon(Icons.Outlined.Badge, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Level / Part", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(UniversityCatalog.availableLevels) { lvl ->
                    StandingLevelChip(
                        label = "${lvl}L",
                        selected = level == lvl,
                        onClick = { level = lvl }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(5 to "5.0 Scale", 4 to "4.0 Scale").forEach { (sc, label) ->
                    Surface(
                        onClick = { scale = sc },
                        shape = RoundedCornerShape(12.dp),
                        color = if (scale == sc) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (scale == sc) MaterialTheme.colorScheme.primary else Color.Transparent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (scale == sc) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            errorMsg?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    val trimmedName = name.trim()
                    val parsedGpa = gpaText.toDoubleOrNull()
                    when {
                        trimmedName.isBlank() -> errorMsg = "Please enter a name to save in the standing"
                        parsedGpa == null || parsedGpa < 0.0 || parsedGpa > scale.toDouble() ->
                            errorMsg = "Enter a valid GPA between 0.00 and $scale.00"
                        else -> {
                            onSave(
                                existingEntry?.id ?: 0L,
                                trimmedName,
                                matric,
                                universityId,
                                department,
                                level,
                                parsedGpa,
                                scale,
                                defaultIsCurrentUser,
                                defaultIsCurrentUser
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
                    .testTag("confirm_save_standing_button")
            ) {
                Text(
                    text = if (defaultIsCurrentUser) "Save My Standing Offline" else "Add to Offline Standing"
                )
            }
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text("Cancel")
            }
        }
    }
}
