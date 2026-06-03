package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextOverflow
import coil.compose.AsyncImage
import com.example.data.database.TeacherEntity
import com.example.ui.viewmodel.TuitionViewModel

@Composable
fun TeacherManagementScreen(viewModel: TuitionViewModel) {
    val teachers by viewModel.teachers.collectAsState()
    val subjectsList by viewModel.subjects.collectAsState()
    val classesList by viewModel.classes.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var teacherToEdit by remember { mutableStateOf<TeacherEntity?>(null) }
    var selectedTeacherForDetail by remember { mutableStateOf<TeacherEntity?>(null) }

    // Assign Role Toggles Dialog
    var showAssignDialog by remember { mutableStateOf(false) }
    var assigningTeacher by remember { mutableStateOf<TeacherEntity?>(null) }
    val assignedSubjectsState = remember { mutableStateListOf<String>() }
    val assignedClassesState = remember { mutableStateListOf<String>() }

    // Form inputs
    var formFullName by remember { mutableStateOf("") }
    var formMobile by remember { mutableStateOf("") }
    var formQualification by remember { mutableStateOf("") }
    var formJoiningDate by remember { mutableStateOf("2026-06-03") }
    var formProfilePhoto by remember { mutableStateOf("") }

    val filteredTeachers = teachers.filter { teacher ->
        teacher.fullName.contains(searchQuery, ignoreCase = true) ||
                teacher.mobileNumber.contains(searchQuery) ||
                teacher.subjects.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    teacherToEdit = null
                    formFullName = ""
                    formMobile = ""
                    formQualification = ""
                    formJoiningDate = "2026-06-03"
                    formProfilePhoto = ""
                    showAddDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_teacher_fab")
            ) {
                Icon(Icons.Default.Add, "Add Teacher")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = "Faculty Roster",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Manage educators profile, allocate subjects, and assign divisions",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Search Filter
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search teachers by name, subject expertise, etc.") },
                leadingIcon = { Icon(Icons.Default.Search, "Search icon") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("teacher_search_input")
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredTeachers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.School, "empty face", modifier = Modifier.size(60.dp), tint = Color.LightGray)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("No matching mentors found in database records.", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredTeachers, key = { it.id }) { teacher ->
                        TeacherCardItem(
                            teacher = teacher,
                            onViewDetail = { selectedTeacherForDetail = teacher },
                            onAssignRoles = {
                                assigningTeacher = teacher
                                assignedSubjectsState.clear()
                                assignedSubjectsState.addAll(teacher.subjects.split(", ").filter { it.isNotEmpty() })
                                assignedClassesState.clear()
                                assignedClassesState.addAll(teacher.classesAssigned.split(", ").filter { it.isNotEmpty() })
                                showAssignDialog = true
                            },
                            onDelete = { viewModel.deleteTeacher(teacher) },
                            onEdit = {
                                teacherToEdit = teacher
                                formFullName = teacher.fullName
                                formMobile = teacher.mobileNumber
                                formQualification = teacher.qualification
                                formJoiningDate = teacher.joiningDate
                                formProfilePhoto = teacher.profilePhoto
                                showAddDialog = true
                            }
                        )
                    }
                }
            }
        }
    }

    // ADD OR EDIT DIALOG
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(if (teacherToEdit == null) "Hire Academic Mentor" else "Update Mentor Profile") },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = formFullName,
                        onValueChange = { formFullName = it },
                        label = { Text("Full Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = formMobile,
                        onValueChange = { formMobile = it },
                        label = { Text("Verified Mobile Number *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = formQualification,
                        onValueChange = { formQualification = it },
                        label = { Text("Qualifications & Experience *") },
                        placeholder = { Text("e.g. M.Sc Chemistry, B.Ed") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = formJoiningDate,
                        onValueChange = { formJoiningDate = it },
                        label = { Text("Date of Joining") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    com.example.ui.components.CloudinaryUploadButton(
                        currentUrl = formProfilePhoto,
                        onUrlUploaded = { formProfilePhoto = it },
                        label = "Teacher Profile Photo (Cloudinary Integrated)",
                        allowedMimeType = "image/*"
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (formFullName.isEmpty() || formMobile.isEmpty()) return@Button
                        val mentor = TeacherEntity(
                            id = teacherToEdit?.id ?: 0,
                            fullName = formFullName,
                            mobileNumber = formMobile,
                            subjects = teacherToEdit?.subjects ?: "Mathematics",
                            classesAssigned = teacherToEdit?.classesAssigned ?: "Class 10",
                            qualification = formQualification,
                            joiningDate = formJoiningDate,
                            profilePhoto = formProfilePhoto,
                            status = teacherToEdit?.status ?: "Active",
                            passwordResetCount = teacherToEdit?.passwordResetCount ?: 0
                        )
                        viewModel.addOrUpdateTeacher(mentor)
                        showAddDialog = false
                    }
                ) {
                    Text("Register Mentor")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }

    // SUBJECTS & CLASSES ALLOCATOR DIALOG
    if (showAssignDialog && assigningTeacher != null) {
        val teacher = assigningTeacher!!
        AlertDialog(
            onDismissRequest = { showAssignDialog = false },
            title = { Text("Allocate Assignments: ${teacher.fullName}", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .fillMaxWidth()
                ) {
                    Text("Instructors Subjects", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                    val subjectsOption = listOf("Mathematics", "Physics", "Chemistry", "Biology", "English Literature", "Social Science")
                    subjectsOption.forEach { subject ->
                        val isChecked = assignedSubjectsState.contains(subject)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (isChecked) assignedSubjectsState.remove(subject)
                                    else assignedSubjectsState.add(subject)
                                }
                                .padding(vertical = 4.dp)
                        ) {
                            Checkbox(checked = isChecked, onCheckedChange = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(subject, fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("Divisions Mapped", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                    val classesOption = listOf("Class 8", "Class 9", "Class 10", "Class 11", "Class 12")
                    classesOption.forEach { cls ->
                        val isChecked = assignedClassesState.contains(cls)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (isChecked) assignedClassesState.remove(cls)
                                    else assignedClassesState.add(cls)
                                }
                                .padding(vertical = 4.dp)
                        ) {
                            Checkbox(checked = isChecked, onCheckedChange = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(cls, fontSize = 13.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updatedTeacher = teacher.copy(
                            subjects = assignedSubjectsState.joinToString(", "),
                            classesAssigned = assignedClassesState.joinToString(", ")
                        )
                        viewModel.addOrUpdateTeacher(updatedTeacher)
                        showAssignDialog = false
                    }
                ) {
                    Text("Apply Layout")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAssignDialog = false }) { Text("Dismiss") }
            }
        )
    }

    // TEACHER DETAILS SHEET
    if (selectedTeacherForDetail != null) {
        val mentor = selectedTeacherForDetail!!
        AlertDialog(
            onDismissRequest = { selectedTeacherForDetail = null },
            title = { Text("Mentor Academic Profile", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(54.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            if (mentor.profilePhoto.isNotEmpty()) {
                                AsyncImage(
                                    model = mentor.profilePhoto,
                                    contentDescription = "mentor",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.clip(CircleShape)
                                )
                            } else {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(mentor.fullName.take(2).uppercase(), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(mentor.fullName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(mentor.qualification, fontSize = 11.sp, color = Color.Gray)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    DetailField(label = "Mentoring Mobile", value = mentor.mobileNumber)
                    DetailField(label = "Syllabus Expertise", value = mentor.subjects)
                    DetailField(label = "Assigned Timetables", value = mentor.classesAssigned)
                    DetailField(label = "Hired Date", value = mentor.joiningDate)
                    DetailField(
                        label = "Credentials Reset Count", 
                        value = "${mentor.passwordResetCount} System Override Password PINs"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("Administrative Actions", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.resetTeacherPassword(mentor) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                        ) {
                            Text("Reset Pin", fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                viewModel.toggleTeacherStatus(mentor)
                                selectedTeacherForDetail = mentor.copy(
                                    status = if (mentor.status == "Active") "Deactivated" else "Active"
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (mentor.status == "Active") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                            )
                        ) {
                            Text(if (mentor.status == "Active") "Deactivate" else "Activate", fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { selectedTeacherForDetail = null }) { Text("OK") }
            }
        )
    }
}

// Teacher Card Item row list
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TeacherCardItem(
    teacher: TeacherEntity,
    onViewDetail: () -> Unit,
    onAssignRoles: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("teacher_item_card_${teacher.id}")
            .combinedClickable(
                onClick = onViewDetail,
                onLongClick = onEdit
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(46.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                if (teacher.profilePhoto.isNotEmpty()) {
                    AsyncImage(
                        model = teacher.profilePhoto,
                        contentDescription = "teacher face",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.clip(CircleShape)
                    )
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = teacher.fullName.take(2).uppercase(),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = teacher.fullName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = teacher.subjects,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Divs: ${teacher.classesAssigned}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row {
                IconButton(onClick = onAssignRoles) {
                    Icon(
                        imageVector = Icons.Default.Assignment,
                        contentDescription = "Map Roles",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, "Edit", tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
