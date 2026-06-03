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
import coil.compose.AsyncImage
import com.example.data.database.StudentEntity
import com.example.ui.viewmodel.TuitionViewModel

@Composable
fun StudentManagementScreen(viewModel: TuitionViewModel) {
    val students by viewModel.students.collectAsState()
    val classes by viewModel.classes.collectAsState()
    val feesList by viewModel.fees.collectAsState()
    val resultsList by viewModel.testResults.collectAsState()
    val attendanceList by viewModel.attendance.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedClassFilter by remember { mutableStateOf("All Classes") }

    var showAddDialog by remember { mutableStateOf(false) }
    var studentToEdit by remember { mutableStateOf<StudentEntity?>(null) }
    var selectedStudentForDetail by remember { mutableStateOf<StudentEntity?>(null) }

    // Active Tab in details Sheet
    var detailSheetTab by remember { mutableIntStateOf(0) }

    // Form states
    var formFullName by remember { mutableStateOf("") }
    var formStudentId by remember { mutableStateOf("") }
    var formMobile by remember { mutableStateOf("") }
    var formParentName by remember { mutableStateOf("") }
    var formParentMobile by remember { mutableStateOf("") }
    var formAddress by remember { mutableStateOf("") }
    var formClass by remember { mutableStateOf("Class 10") }
    var formSection by remember { mutableStateOf("A") }
    var formAdmissionDate by remember { mutableStateOf("2026-06-03") }
    var formProfilePhoto by remember { mutableStateOf("") }

    val filteredStudents = students.filter { student ->
        val matchesSearch = student.fullName.contains(searchQuery, ignoreCase = true) ||
                student.studentId.contains(searchQuery, ignoreCase = true) ||
                student.mobileNumber.contains(searchQuery)
        val matchesClass = selectedClassFilter == "All Classes" || student.className == selectedClassFilter
        matchesSearch && matchesClass
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    studentToEdit = null
                    formFullName = ""
                    formStudentId = "STU20260${(students.size + 1).coerceAtLeast(10)}"
                    formMobile = ""
                    formParentName = ""
                    formParentMobile = ""
                    formAddress = ""
                    formClass = if (classes.isNotEmpty()) classes[0].className else "Class 10"
                    formSection = "A"
                    formAdmissionDate = "2026-06-03"
                    formProfilePhoto = ""
                    showAddDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_student_fab")
            ) {
                Icon(Icons.Default.Add, "Add Student")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Header Screen Info
            Text(
                text = "Student Directory",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Manage enrollment cards, verify attendance, results & collections",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Search and Filters Segment
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search Students (Name, ID, Phone)") },
                    leadingIcon = { Icon(Icons.Default.Search, "Search icon") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("student_search_input")
                )

                // Quick mini Class selection filter row
                Box {
                    var showFilterDropdown by remember { mutableStateOf(false) }
                    Button(
                        onClick = { showFilterDropdown = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(selectedClassFilter, fontSize = 12.sp)
                            Icon(Icons.Default.ArrowDropDown, "down arrow")
                        }
                    }

                    DropdownMenu(
                        expanded = showFilterDropdown,
                        onDismissRequest = { showFilterDropdown = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("All Classes") },
                            onClick = {
                                selectedClassFilter = "All Classes"
                                showFilterDropdown = false
                            }
                        )
                        val classNamesList = listOf("Class 8", "Class 9", "Class 10", "Class 11", "Class 12")
                        classNamesList.forEach { cn ->
                            DropdownMenuItem(
                                text = { Text(cn) },
                                onClick = {
                                    selectedClassFilter = cn
                                    showFilterDropdown = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Student Cards Directory List
            if (filteredStudents.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Group,
                            contentDescription = "Empty",
                            modifier = Modifier.size(64.dp),
                            tint = Color.LightGray
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No students matched selected parameters.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredStudents, key = { it.id }) { student ->
                        StudentCardItem(
                            student = student,
                            onViewDetail = { selectedStudentForDetail = student },
                            onToggleStatus = { viewModel.toggleStudentStatus(student) },
                            onDelete = { viewModel.deleteStudent(student) },
                            onEdit = {
                                studentToEdit = student
                                formFullName = student.fullName
                                formStudentId = student.studentId
                                formMobile = student.mobileNumber
                                formParentName = student.parentName
                                formParentMobile = student.parentMobileNumber
                                formAddress = student.address
                                formClass = student.className
                                formSection = student.section
                                formAdmissionDate = student.admissionDate
                                formProfilePhoto = student.profilePhoto
                                showAddDialog = true
                            }
                        )
                    }
                }
            }
        }
    }

    // CREATE OR EDIT STUDENT DIALOG
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    text = if (studentToEdit == null) "Enroll Academic Student" else "Update Student profile",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = formFullName,
                        onValueChange = { formFullName = it },
                        label = { Text("Student Full Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = formStudentId,
                        onValueChange = { formStudentId = it },
                        label = { Text("Registration Student ID *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = formMobile,
                        onValueChange = { formMobile = it },
                        label = { Text("Student Mobile *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = formParentName,
                        onValueChange = { formParentName = it },
                        label = { Text("Parent/Guardian Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = formParentMobile,
                        onValueChange = { formParentMobile = it },
                        label = { Text("Parent Mobile *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = formAddress,
                        onValueChange = { formAddress = it },
                        label = { Text("Residential Address") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Choose Class
                    var classExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = formClass,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Class Assigned") },
                            trailingIcon = {
                                IconButton(onClick = { classExpanded = true }) {
                                    Icon(Icons.Default.ArrowDropDown, "drop")
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        DropdownMenu(
                            expanded = classExpanded,
                            onDismissRequest = { classExpanded = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val classNamesList = listOf("Class 8", "Class 9", "Class 10", "Class 11", "Class 12")
                            classNamesList.forEach { cn ->
                                DropdownMenuItem(
                                    text = { Text(cn) },
                                    onClick = {
                                        formClass = cn
                                        classExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = formSection,
                            onValueChange = { formSection = it },
                            label = { Text("Section") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = formAdmissionDate,
                            onValueChange = { formAdmissionDate = it },
                            label = { Text("Admission Date") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    com.example.ui.components.CloudinaryUploadButton(
                        currentUrl = formProfilePhoto,
                        onUrlUploaded = { formProfilePhoto = it },
                        label = "Student Avatar Photo (Supported by Cloudinary)",
                        allowedMimeType = "image/*"
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (formFullName.isEmpty() || formStudentId.isEmpty() || formMobile.isEmpty()) {
                            // Validation alert or ignore
                            return@Button
                        }
                        val finalStudent = StudentEntity(
                            id = studentToEdit?.id ?: 0,
                            studentId = formStudentId,
                            fullName = formFullName,
                            mobileNumber = formMobile,
                            parentName = formParentName,
                            parentMobileNumber = formParentMobile,
                            address = formAddress,
                            className = formClass,
                            section = formSection,
                            admissionDate = formAdmissionDate,
                            profilePhoto = formProfilePhoto,
                            status = studentToEdit?.status ?: "Active",
                            attendanceRate = studentToEdit?.attendanceRate ?: 0.92f,
                            pendingFees = studentToEdit?.pendingFees ?: 4500
                        )
                        viewModel.addOrUpdateStudent(finalStudent)
                        showAddDialog = false
                    }
                ) {
                    Text("Save Student")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // MODULAR SHEET FOR DETAILED VIEW (ATTENDANCE, FEES, GRADES, OPERATIONS)
    if (selectedStudentForDetail != null) {
        val student = selectedStudentForDetail!!
        AlertDialog(
            onDismissRequest = { selectedStudentForDetail = null },
            modifier = Modifier.widthIn(max = 500.dp),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Contact details icon",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text("Academic Ledger details", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(54.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                        ) {
                            if (student.profilePhoto.isNotEmpty()) {
                                AsyncImage(
                                    model = student.profilePhoto,
                                    contentDescription = "Student profile",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.clip(CircleShape)
                                )
                            } else {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Person, contentDescription = "Face", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(student.fullName, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("ID: ${student.studentId} | ${student.className} - Section ${student.section}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Detail Sheet Tabs
                    ScrollableTabRow(
                        selectedTabIndex = detailSheetTab,
                        edgePadding = 0.dp,
                        modifier = Modifier.height(40.dp)
                    ) {
                        listOf("Bio", "Attendance", "Fee Ledger", "Exam Grades").forEachIndexed { idx, text ->
                            Tab(
                                selected = detailSheetTab == idx,
                                onClick = { detailSheetTab = idx }
                            ) {
                                Text(text, fontSize = 12.sp, modifier = Modifier.padding(vertical = 8.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    when (detailSheetTab) {
                        0 -> { // General Bio Info
                            DetailField(label = "Mobile Phone", value = student.mobileNumber)
                            DetailField(label = "Parent/Guardian", value = "${student.parentName} (${student.parentMobileNumber})")
                            DetailField(label = "Residential Address", value = student.address)
                            DetailField(label = "Date Joined", value = student.admissionDate)
                            DetailField(
                                label = "System Access Status", 
                                value = student.status,
                                color = if (student.status == "Active") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Action buttons in ledger details sheet
                            Text("Direct Operations", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        viewModel.resetStudentPassword(student)
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Reset Password", fontSize = 11.sp)
                                }

                                Button(
                                    onClick = {
                                        viewModel.toggleStudentStatus(student)
                                        // Update local status mock in-sheet immediately to let changes reflect
                                        selectedStudentForDetail = student.copy(
                                            status = if (student.status == "Active") "Deactivated" else "Active"
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (student.status == "Active") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(if (student.status == "Active") "Deactivate" else "Activate", fontSize = 11.sp)
                                }
                            }
                        }
                        1 -> { // Attendance Records
                            val studentAttendance = attendanceList.filter { it.studentId == student.studentId }
                            Text("Mean Class Attendance: ${(student.attendanceRate * 100).toInt()}%", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.height(10.dp))
                            if (studentAttendance.isEmpty()) {
                                Text("No daily attendance recordings logged in database.", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(vertical = 12.dp))
                            } else {
                                studentAttendance.forEach { att ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(att.date, fontSize = 12.sp)
                                        Text(
                                            text = att.status,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (att.status) {
                                                "Present" -> MaterialTheme.colorScheme.secondary
                                                "Absent" -> MaterialTheme.colorScheme.error
                                                else -> MaterialTheme.colorScheme.tertiary
                                            },
                                            modifier = Modifier
                                                .background(
                                                    when (att.status) {
                                                        "Present" -> MaterialTheme.colorScheme.secondaryContainer
                                                        "Absent" -> MaterialTheme.colorScheme.errorContainer
                                                        else -> MaterialTheme.colorScheme.tertiaryContainer
                                                    }, RoundedCornerShape(4.dp)
                                                )
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                        2 -> { // Fee invoices
                            val studentInvoices = feesList.filter { it.studentId == student.studentId }
                            Text("Pending Balance Dues: ₹${student.pendingFees}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.height(10.dp))
                            if (studentInvoices.isEmpty()) {
                                Text("No financial fee structure configured.", fontSize = 12.sp, color = Color.Gray)
                            } else {
                                studentInvoices.forEach { invoice ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp)
                                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                            .padding(8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("Amount: ₹${invoice.amount}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text("Due Date: ${invoice.dueDate}", fontSize = 10.sp, color = Color.Gray)
                                        }

                                        Text(
                                            text = invoice.paymentStatus,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (invoice.paymentStatus == "Paid") Color(0xFF10B981) else Color(0xFFEF4444)
                                        )
                                    }
                                }
                            }
                        }
                        3 -> { // Exam Grades report card
                            val studentGrades = resultsList.filter { it.studentId == student.studentId }
                            if (studentGrades.isEmpty()) {
                                Text("No exam scores published on database registry yet.", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(vertical = 12.dp))
                            } else {
                                studentGrades.forEach { res ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp)
                                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                            .padding(8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(res.testTitle, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text("Published On: ${res.date}", fontSize = 10.sp, color = Color.Gray)
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Score: ${res.score}/${res.totalMarks}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            Text("Rank: #${res.rank}", fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { selectedStudentForDetail = null }) {
                    Text("OK")
                }
            }
        )
    }
}

// Student card rendering
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StudentCardItem(
    student: StudentEntity,
    onViewDetail: () -> Unit,
    onToggleStatus: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("student_item_card_${student.studentId}")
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
            // Profile photo container
            Surface(
                modifier = Modifier.size(50.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                if (student.profilePhoto.isNotEmpty()) {
                    AsyncImage(
                        model = student.profilePhoto,
                        contentDescription = "Student profile logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.clip(CircleShape)
                    )
                } else {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = student.fullName.take(2).uppercase(),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = student.fullName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = student.status,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (student.status == "Active") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .background(
                                (if (student.status == "Active") MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer).copy(alpha = 0.5f), 
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
                Text(
                    text = "ID: ${student.studentId} | ${student.className}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Prs: ${(student.attendanceRate * 100).toInt()}% • Due Fees: ₹${student.pendingFees}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            // Simple row actions
            Row {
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

@Composable
fun DetailField(label: String, value: String, color: Color = MaterialTheme.colorScheme.onSurface) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(label, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
        Text(value, fontSize = 13.sp, color = color)
        Divider(modifier = Modifier.padding(top = 4.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
    }
}
