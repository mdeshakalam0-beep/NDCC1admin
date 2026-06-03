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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.*
import com.example.ui.viewmodel.TuitionViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AcademicManagementScreen(viewModel: TuitionViewModel) {
    val classes by viewModel.classes.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    val students by viewModel.students.collectAsState()
    val teachers by viewModel.teachers.collectAsState()
    val attendance by viewModel.attendance.collectAsState()
    val homeworkList by viewModel.homework.collectAsState()
    val testsList by viewModel.tests.collectAsState()
    val testResultsList by viewModel.testResults.collectAsState()

    var academicTabState by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Academic Center",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Coordinate classes, syllabi, class books, attendance files & MCQ testing",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Tab Row
        ScrollableTabRow(
            selectedTabIndex = academicTabState,
            edgePadding = 0.dp,
            modifier = Modifier.fillMaxWidth().height(44.dp)
        ) {
            val tabs = listOf("Classes", "Subjects", "Attendance Desk", "Homework", "Exams Suite")
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = academicTabState == index,
                    onClick = { academicTabState = index }
                ) {
                    Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 8.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.weight(1f)) {
            when (academicTabState) {
                0 -> ClassRegistryPane(classes, students, teachers, viewModel)
                1 -> SubjectSyllabusPane(subjects, teachers, viewModel)
                2 -> AttendanceDeskPane(classes, students, attendance, viewModel)
                3 -> HomeworkHubPane(homeworkList, classes, subjects, teachers, viewModel)
                4 -> ExamsSuitePane(testsList, testResultsList, students, classes, subjects, viewModel)
            }
        }
    }
}

// ------------------- SUB-PANES IMPLEMENTATIONS -------------------

// 1. Classes Registry Tab
@Composable
fun ClassRegistryPane(
    classes: List<ClassEntity>,
    students: List<StudentEntity>,
    teachers: List<TeacherEntity>,
    viewModel: TuitionViewModel
) {
    var showCreateClassDialog by remember { mutableStateOf(false) }
    var classNameForm by remember { mutableStateOf("") }
    var classSubjectsForm by remember { mutableStateOf("") }
    var classTeachersForm by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Registered Divisions (${classes.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Button(
                onClick = {
                    classNameForm = ""
                    classSubjectsForm = "Mathematics, Physics, Chemistry"
                    classTeachersForm = "Subhash Chandra"
                    showCreateClassDialog = true
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, "add")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Create Class", fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(classes) { cls ->
                val enrolledStudentsCount = students.count { it.className == cls.className }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(38.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Class, "class icon", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(cls.className, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Syllabi: ${cls.assignedSubjects}", fontSize = 11.sp, color = Color.Gray, maxLines = 1)
                            Text("Instructors: ${cls.assignedTeachers}", fontSize = 11.sp, color = Color.Gray, maxLines = 1)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("$enrolledStudentsCount Students", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            IconButton(onClick = { viewModel.deleteClass(cls) }) {
                                Icon(Icons.Default.Delete, "Delete class", tint = Color.LightGray, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateClassDialog) {
        AlertDialog(
            onDismissRequest = { showCreateClassDialog = false },
            title = { Text("Assemble New Class Division") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = classNameForm,
                        onValueChange = { classNameForm = it },
                        placeholder = { Text("e.g. Class 10") },
                        label = { Text("Division Title *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = classSubjectsForm,
                        onValueChange = { classSubjectsForm = it },
                        label = { Text("Subjects Mapped (CSV)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = classTeachersForm,
                        onValueChange = { classTeachersForm = it },
                        label = { Text("Instructors Allocated (CSV)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (classNameForm.isEmpty()) return@Button
                        viewModel.addOrUpdateClass(
                            ClassEntity(
                                className = classNameForm,
                                assignedSubjects = classSubjectsForm,
                                assignedTeachers = classTeachersForm
                            )
                        )
                        showCreateClassDialog = false
                    }
                ) { Text("Deploy Class") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateClassDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// 2. Subjects Syllabus Tab
@Composable
fun SubjectSyllabusPane(
    subjects: List<SubjectEntity>,
    teachers: List<TeacherEntity>,
    viewModel: TuitionViewModel
) {
    var showCreateSubjectDialog by remember { mutableStateOf(false) }
    var subNameForm by remember { mutableStateOf("") }
    var subCodeForm by remember { mutableStateOf("") }
    var subClassesForm by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Indexed Subjects (${subjects.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Button(
                onClick = {
                    subNameForm = ""
                    subCodeForm = "SUBJ-${100 + subjects.size}"
                    subClassesForm = "Class 9, Class 10"
                    showCreateSubjectDialog = true
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, "add")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Index Subject", fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(subjects) { subject ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(38.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = CircleShape
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Book, "book", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(subject.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Code: ${subject.code} | Targets: ${subject.assignedClasses}", fontSize = 11.sp, color = Color.Gray)
                        }

                        IconButton(onClick = { viewModel.deleteSubject(subject) }) {
                            Icon(Icons.Default.Delete, "Delete subject", tint = Color.LightGray, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }

    if (showCreateSubjectDialog) {
        AlertDialog(
            onDismissRequest = { showCreateSubjectDialog = false },
            title = { Text("Index Syllabus Course") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = subNameForm,
                        onValueChange = { subNameForm = it },
                        placeholder = { Text("e.g. Organic Chemistry") },
                        label = { Text("Syllabus Title *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = subCodeForm,
                        onValueChange = { subCodeForm = it },
                        label = { Text("Syllabus Code *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = subClassesForm,
                        onValueChange = { subClassesForm = it },
                        label = { Text("Allotted Divisions (CSV)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (subNameForm.isEmpty() || subCodeForm.isEmpty()) return@Button
                        viewModel.addOrUpdateSubject(
                            SubjectEntity(
                                name = subNameForm,
                                code = subCodeForm,
                                assignedClasses = subClassesForm,
                                assignedTeachers = "Malini Iyer"
                            )
                        )
                        showCreateSubjectDialog = false
                    }
                ) { Text("Deploy Syllabus") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateSubjectDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// 3. Attendance Desk Tab
@Composable
fun AttendanceDeskPane(
    classes: List<ClassEntity>,
    students: List<StudentEntity>,
    attendanceRecords: List<AttendanceEntity>,
    viewModel: TuitionViewModel
) {
    var selectedClass by remember { mutableStateOf("Class 10") }
    val formatter = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    var selectedDate by remember { mutableStateOf(formatter.format(Date())) }

    // Attendance Temp States mapped by Student ID to State (Present, Absent, Late)
    val tempAttendanceStates = remember { mutableStateMapOf<String, String>() }

    val classStudents = students.filter { it.className == selectedClass }

    // When list variables change, load existing records if any
    LaunchedEffect(selectedClass, selectedDate, attendanceRecords) {
        // Query if there's saved attendance for this day
        val loggedForDay = attendanceRecords.filter { it.className == selectedClass && it.date == selectedDate }
        tempAttendanceStates.clear()
        classStudents.forEach { student ->
            val match = loggedForDay.firstOrNull { it.studentId == student.studentId }
            tempAttendanceStates[student.studentId] = match?.status ?: "Present" // default to Present if not logged
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Class Picker
            var classPickerExpanded by remember { mutableStateOf(false) }
            Box(modifier = Modifier.weight(1f)) {
                Button(
                    onClick = { classPickerExpanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
                ) {
                    Text("Select: $selectedClass", fontSize = 11.sp)
                }
                DropdownMenu(expanded = classPickerExpanded, onDismissRequest = { classPickerExpanded = false }) {
                    val fallbackClasses = listOf("Class 8", "Class 9", "Class 10", "Class 11", "Class 12")
                    val choices = if (classes.isNotEmpty()) classes.map { it.className } else fallbackClasses
                    choices.forEach { choice ->
                        DropdownMenuItem(
                            text = { Text(choice) },
                            onClick = {
                                selectedClass = choice
                                classPickerExpanded = false
                            }
                        )
                    }
                }
            }

            // Date Input simple txt
            OutlinedTextField(
                value = selectedDate,
                onValueChange = { selectedDate = it },
                label = { Text("Date (YYYY-MM-DD)") },
                singleLine = true,
                modifier = Modifier.weight(1.2f).height(50.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Register Class List (${classStudents.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Button(
                onClick = {
                    val checklist = classStudents.map { student ->
                        AttendanceEntity(
                            date = selectedDate,
                            studentId = student.studentId,
                            studentName = student.fullName,
                            className = selectedClass,
                            status = tempAttendanceStates[student.studentId] ?: "Present"
                        )
                    }
                    viewModel.recordAttendance(checklist)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Check, "confirm")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Publish attendance", fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (classStudents.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No students enrolled inside $selectedClass.", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(classStudents) { student ->
                    val curSelection = tempAttendanceStates[student.studentId] ?: "Present"
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .padding(10.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(student.fullName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("ID: ${student.studentId}", fontSize = 11.sp, color = Color.Gray)
                            }

                            // Horizontal toggle row (Present, Absent, Late)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("Present", "Absent", "Late").forEach { choice ->
                                    val isSelected = curSelection == choice
                                    Button(
                                        onClick = { tempAttendanceStates[student.studentId] = choice },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(30.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isSelected) {
                                                when (choice) {
                                                    "Present" -> MaterialTheme.colorScheme.secondaryContainer
                                                    "Absent" -> MaterialTheme.colorScheme.errorContainer
                                                    else -> MaterialTheme.colorScheme.tertiaryContainer
                                                }
                                            } else MaterialTheme.colorScheme.surface,
                                            contentColor = if (isSelected) {
                                                when (choice) {
                                                    "Present" -> MaterialTheme.colorScheme.onSecondaryContainer
                                                    "Absent" -> MaterialTheme.colorScheme.onErrorContainer
                                                    else -> MaterialTheme.colorScheme.onTertiaryContainer
                                                }
                                            } else Color.Gray
                                        ),
                                        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f)),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(choice, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 4. Homework Hub Tab
@Composable
fun HomeworkHubPane(
    homeworkList: List<HomeworkEntity>,
    classes: List<ClassEntity>,
    subjects: List<SubjectEntity>,
    teachers: List<TeacherEntity>,
    viewModel: TuitionViewModel
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    // Form states
    var formTitle by remember { mutableStateOf("") }
    var formDesc by remember { mutableStateOf("") }
    var formClass by remember { mutableStateOf("Class 10") }
    var formSubject by remember { mutableStateOf("Mathematics") }
    var formTeacher by remember { mutableStateOf("Subhash Chandra") }
    var formDueDate by remember { mutableStateOf("2026-06-10") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Assigned Tasks (${homeworkList.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Button(
                onClick = {
                    formTitle = ""
                    formDesc = ""
                    formDueDate = "2026-06-12"
                    showCreateDialog = true
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, "add")
                Spacer(modifier = Modifier.width(4.dp))
                Text("New Homework", fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (homeworkList.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No homework boards active right now.", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(homeworkList) { hw ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = hw.subjectName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )

                                IconButton(onClick = { viewModel.deleteHomework(hw) }) {
                                    Icon(Icons.Default.Delete, "Delete", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                                }
                            }

                            Text(hw.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
                            Text(hw.description, fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(vertical = 4.dp))

                            Divider(modifier = Modifier.padding(vertical = 6.dp), color = Color.LightGray.copy(alpha = 0.3f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Class: ${hw.className} | By: ${hw.teacherName}", fontSize = 11.sp, color = Color.Gray)
                                Text("Due: ${hw.dueDate}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Distribute Academic Task Sheet") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = formTitle,
                        onValueChange = { formTitle = it },
                        placeholder = { Text("e.g. Calculus Practice Set") },
                        label = { Text("Task Title *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = formDesc,
                        onValueChange = { formDesc = it },
                        placeholder = { Text("Task questions detail checklist...") },
                        label = { Text("Description & Instructions *") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = formClass,
                            onValueChange = { formClass = it },
                            label = { Text("Target Class") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = formSubject,
                            onValueChange = { formSubject = it },
                            label = { Text("Subject") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = formTeacher,
                        onValueChange = { formTeacher = it },
                        label = { Text("Responsible Instructor") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = formDueDate,
                        onValueChange = { formDueDate = it },
                        label = { Text("Submission Deadline (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (formTitle.isEmpty() || formDesc.isEmpty()) return@Button
                        viewModel.assignHomework(
                            HomeworkEntity(
                                title = formTitle,
                                description = formDesc,
                                className = formClass,
                                subjectName = formSubject,
                                teacherName = formTeacher,
                                dueDate = formDueDate,
                                createdDate = "2026-06-03"
                            )
                        )
                        showCreateDialog = false
                    }
                ) { Text("Assign Task Sheet") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// 5. Exams Suite Tab (with Simulated AUTO EVALUATION)
@Composable
fun ExamsSuitePane(
    tests: List<TestEntity>,
    results: List<TestResultEntity>,
    students: List<StudentEntity>,
    classes: List<ClassEntity>,
    subjects: List<SubjectEntity>,
    viewModel: TuitionViewModel
) {
    var showCreateTestDialog by remember { mutableStateOf(false) }

    // Form states
    var formTitle by remember { mutableStateOf("") }
    var formClass by remember { mutableStateOf("Class 10") }
    var formSubject by remember { mutableStateOf("Mathematics") }
    var formDuration by remember { mutableStateOf("30") }
    var formTotalMarks by remember { mutableStateOf("20") }
    var formPassingMarks by remember { mutableStateOf("8") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Registered Tests (${tests.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Button(
                onClick = {
                    formTitle = ""
                    showCreateTestDialog = true
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, "add")
                Spacer(modifier = Modifier.width(4.dp))
                Text("New Test", fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (tests.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No online MCQs configured inside app registry.", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(tests) { test ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = test.className,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )

                                IconButton(onClick = { viewModel.deleteOnlineTest(test) }) {
                                    Icon(Icons.Default.Delete, "del", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                                }
                            }

                            Text(test.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
                            Text("Subject: ${test.subjectName} | Duration: ${test.durationMinutes} mins", fontSize = 12.sp, color = Color.Gray)
                            Text("Total Marks: ${test.totalMarks} | Passing: ${test.passingMarks}", fontSize = 11.sp, color = Color.Gray)

                            Spacer(modifier = Modifier.height(10.dp))

                            // Simulated action triggers
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Auto-Evaluate simulator
                                Button(
                                    onClick = {
                                        // Pick a couple of students in that class who didn't take this test yet
                                        val enrolledStudents = students.filter { it.className == test.className }
                                        if (enrolledStudents.isEmpty()) {
                                            // Fallback
                                            students.take(2).forEachIndexed { idx, s ->
                                                val randScore = (8 + (Math.random() * (test.totalMarks - 8))).toInt()
                                                viewModel.recordQuizScore(
                                                    TestResultEntity(
                                                        testId = test.id,
                                                        testTitle = test.title,
                                                        studentId = s.studentId,
                                                        studentName = s.fullName,
                                                        score = randScore,
                                                        totalMarks = test.totalMarks,
                                                        rank = idx + 1,
                                                        date = "2026-06-03"
                                                    )
                                                )
                                            }
                                        } else {
                                            enrolledStudents.forEachIndexed { idx, s ->
                                                val randScore = (6 + (Math.random() * (test.totalMarks - 6))).toInt()
                                                viewModel.recordQuizScore(
                                                    TestResultEntity(
                                                        testId = test.id,
                                                        testTitle = test.title,
                                                        studentId = s.studentId,
                                                        studentName = s.fullName,
                                                        score = randScore,
                                                        totalMarks = test.totalMarks,
                                                        rank = idx + 1,
                                                        date = "2026-06-03"
                                                    )
                                                )
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f).height(36.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, "sim", modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Auto-Evaluate Exam", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }

                                // View Grades Summary
                                Button(
                                    onClick = { /* No-op, just lets user know results are visible */ },
                                    modifier = Modifier.weight(1f).height(36.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("Results published:", fontSize = 10.sp)
                                }
                            }

                            // Render mini Results List under that test card!
                            val testGrades = results.filter { it.testId == test.id }
                            if (testGrades.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Scorecards Ledger (${testGrades.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp)
                                        .background(Color.LightGray.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                        .padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    testGrades.forEach { grade ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("${grade.studentName} (Rank #${grade.rank})", fontSize = 11.sp)
                                            Text("${grade.score}/${grade.totalMarks}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (grade.score >= test.passingMarks) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateTestDialog) {
        AlertDialog(
            onDismissRequest = { showCreateTestDialog = false },
            title = { Text("Assemble Online MCQ Exam") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = formTitle,
                        onValueChange = { formTitle = it },
                        placeholder = { Text("Midterm Syllabus Evaluation") },
                        label = { Text("Test Title *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = formClass,
                            onValueChange = { formClass = it },
                            label = { Text("Class Group") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = formSubject,
                            onValueChange = { formSubject = it },
                            label = { Text("Course Subject") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = formDuration,
                            onValueChange = { formDuration = it },
                            label = { Text("Mins") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = formTotalMarks,
                            onValueChange = { formTotalMarks = it },
                            label = { Text("Tot. Marks") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = formPassingMarks,
                            onValueChange = { formPassingMarks = it },
                            label = { Text("Pass Marks") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = "Note: Form will auto-inject 2 Algebra MCQ items to the test configuration database structure.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (formTitle.isEmpty()) return@Button
                        viewModel.createOnlineTest(
                            TestEntity(
                                title = formTitle,
                                className = formClass,
                                subjectName = formSubject,
                                durationMinutes = formDuration.toIntOrNull() ?: 30,
                                totalMarks = formTotalMarks.toIntOrNull() ?: 20,
                                passingMarks = formPassingMarks.toIntOrNull() ?: 8,
                                questionsJson = "[]"
                            )
                        )
                        showCreateTestDialog = false
                    }
                ) { Text("Deploy MCQ Test") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateTestDialog = false }) { Text("Cancel") }
            }
        )
    }
}
