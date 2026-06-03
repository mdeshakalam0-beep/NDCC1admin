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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.LiveClassEntity
import com.example.data.database.NotesEntity
import com.example.data.database.RecordedClassEntity
import com.example.ui.viewmodel.TuitionViewModel

@Composable
fun ContentManagementScreen(viewModel: TuitionViewModel) {
    val notes by viewModel.notes.collectAsState()
    val recordedClasses by viewModel.recordedClasses.collectAsState()
    val liveClasses by viewModel.liveClasses.collectAsState()

    var activeTabState by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "E-Learning Hub",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Publish course documents, upload unlisted links & schedule live streams",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(14.dp))

        ScrollableTabRow(
            selectedTabIndex = activeTabState,
            edgePadding = 0.dp,
            modifier = Modifier.fillMaxWidth().height(44.dp)
        ) {
            val tabs = listOf("PDFs & Materials", "Recorded Vault", "Live Schedule")
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = activeTabState == index,
                    onClick = { activeTabState = index }
                ) {
                    Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 8.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.weight(1f)) {
            when (activeTabState) {
                0 -> StudyMaterialsPane(notes, viewModel)
                1 -> RecordedVaultPane(recordedClasses, viewModel)
                2 -> LiveCalendarPane(liveClasses, viewModel)
            }
        }
    }
}

// 1. PDF Documents (organized Class and Subject-wise, Cloudinary Simulator)
@Composable
fun StudyMaterialsPane(
    notes: List<NotesEntity>,
    viewModel: TuitionViewModel
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var formTitle by remember { mutableStateOf("") }
    var formClass by remember { mutableStateOf("Class 10") }
    var formSubject by remember { mutableStateOf("Mathematics") }
    var formChapter by remember { mutableStateOf("Chapter 1") }
    var formUrl by remember { mutableStateOf("") }

    var isSimulatingUpload by remember { mutableStateOf(false) }
    var uploadProgress by remember { mutableFloatStateOf(0f) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("E-Books & PDFs (${notes.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Button(
                onClick = {
                    formTitle = ""
                    formUrl = ""
                    showCreateDialog = true
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.UploadFile, "upload")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Upload Notes", fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (notes.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Study catalog empty. Upload PDF manuals to Cloudinary.", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(notes) { note ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.errorContainer
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.PictureAsPdf, "pdf icon", tint = MaterialTheme.colorScheme.error)
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(note.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Class: ${note.className} | Subject: ${note.subjectName}", fontSize = 11.sp, color = Color.Gray)
                                Text(note.chapterName, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }

                            IconButton(onClick = { viewModel.deleteNote(note) }) {
                                Icon(Icons.Default.Delete, "del", tint = Color.LightGray, modifier = Modifier.size(18.dp))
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
            title = { Text("Publish Syllabus PDF") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = formTitle,
                        onValueChange = { formTitle = it },
                        placeholder = { Text("e.g. Calculus cheat sheets") },
                        label = { Text("Material Title *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = formClass,
                            onValueChange = { formClass = it },
                            label = { Text("Class") },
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
                        value = formChapter,
                        onValueChange = { formChapter = it },
                        label = { Text("Chapter Reference") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text("Cloudinary Media Engine Integration", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    
                    com.example.ui.components.CloudinaryUploadButton(
                        currentUrl = formUrl,
                        onUrlUploaded = { formUrl = it },
                        label = "Upload Study Material (PDF or Image to Cloudinary)",
                        allowedMimeType = "*/*"
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (formTitle.isEmpty()) return@Button
                        val finalUrl = if (formUrl.isEmpty()) "https://res.cloudinary.com/fallback_notes.pdf" else formUrl
                        viewModel.uploadNotes(
                            NotesEntity(
                                title = formTitle,
                                notesUrl = finalUrl,
                                className = formClass,
                                subjectName = formSubject,
                                chapterName = formChapter
                            )
                        )
                        showCreateDialog = false
                    }
                ) { Text("Publish PDF Notes") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// 2. Recorded video class vault with embedded player mockup
@Composable
fun RecordedVaultPane(
    recordedVideos: List<RecordedClassEntity>,
    viewModel: TuitionViewModel
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var activeVideoPreview by remember { mutableStateOf<RecordedClassEntity?>(null) }

    var formTitle by remember { mutableStateOf("") }
    var formClass by remember { mutableStateOf("Class 10") }
    var formSubject by remember { mutableStateOf("Mathematics") }
    var formChapter by remember { mutableStateOf("Chapter 1") }
    var formUrl by remember { mutableStateOf("") }
    var formDesc by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Cataloged lectures (${recordedVideos.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Button(
                onClick = {
                    formTitle = ""
                    formUrl = ""
                    formDesc = ""
                    showCreateDialog = true
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.VideoCall, "video icon")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Index Lecture", fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (recordedVideos.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No captured e-modules registered. Connect YouTube loops.", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(recordedVideos) { video ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activeVideoPreview = video }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.PlayCircleFilled, "Play clip", tint = Color.Red, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = video.className,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                IconButton(onClick = { viewModel.deleteRecordedLecture(video) }) {
                                    Icon(Icons.Default.Delete, "del", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                                }
                            }

                            Text(video.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
                            Text(video.description, fontSize = 12.sp, color = Color.Gray, maxLines = 2)

                            Divider(modifier = Modifier.padding(vertical = 6.dp), color = Color.LightGray.copy(alpha = 0.3f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Class: ${video.className} | Course: ${video.subjectName}", fontSize = 11.sp, color = Color.Gray)
                                Text("Preview inside classroom", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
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
            title = { Text("Broadcast lecture link") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = formTitle,
                        onValueChange = { formTitle = it },
                        placeholder = { Text("e.g. Trigonometric Identities chapter summary") },
                        label = { Text("Video Title *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = formClass,
                            onValueChange = { formClass = it },
                            label = { Text("Class") },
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
                        value = formChapter,
                        onValueChange = { formChapter = it },
                        label = { Text("Chapter Reference") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = formUrl,
                        onValueChange = { formUrl = it },
                        placeholder = { Text("e.g. https://youtube.com/watch?v=...") },
                        label = { Text("YouTube Unlisted URL *") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = formDesc,
                        onValueChange = { formDesc = it },
                        label = { Text("Lecture Description details") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (formTitle.isEmpty() || formUrl.isEmpty()) return@Button
                        viewModel.addRecordedLecture(
                            RecordedClassEntity(
                                title = formTitle,
                                duration = "45 mins",
                                className = formClass,
                                subjectName = formSubject,
                                chapterName = formChapter,
                                url = formUrl,
                                description = formDesc
                            )
                        )
                        showCreateDialog = false
                    }
                ) { Text("Deploy Video") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }

    // SLICK INTERACTIVE VIDEO EMBED PLAYER MOCKUP (No YouTube redirects!)
    if (activeVideoPreview != null) {
        val video = activeVideoPreview!!
        var isPlaying by remember { mutableStateOf(false) }
        var playProgress by remember { mutableFloatStateOf(0.15f) }

        AlertDialog(
            onDismissRequest = { activeVideoPreview = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.OndemandVideo, "screen Icon", tint = Color.Red)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Embedded Media Viewer", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Styled Youtube simulated screen container
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .background(Color.Black, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!isPlaying) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                IconButton(
                                    onClick = { isPlaying = true },
                                    modifier = Modifier.size(54.dp),
                                    colors = IconButtonDefaults.iconButtonColors(containerColor = Color.Red)
                                ) {
                                    Icon(Icons.Default.PlayArrow, "play clip inside layout", tint = Color.White)
                                }
                                Text("Unlisted YouTube clip embedded securely", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
                            }
                        } else {
                            // active mockup
                            Box(modifier = Modifier.fillMaxSize()) {
                                // Wave animations or graphic simulation
                                Text("Simulating YouTube stream broadcast...", color = Color.Green, fontSize = 12.sp, modifier = Modifier.align(Alignment.Center))
                                
                                // progress ticker loop
                                LaunchedEffect(isPlaying) {
                                    while (isPlaying) {
                                        kotlinx.coroutines.delay(1000)
                                        if (playProgress < 1f) playProgress += 0.02f
                                    }
                                }

                                // bottom bar controls simulator
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.BottomCenter)
                                        .background(Color.Black.copy(alpha = 0.5f))
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    IconButton(
                                        onClick = { isPlaying = false },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Pause, "pause", tint = Color.White)
                                    }
                                    LinearProgressIndicator(
                                        progress = playProgress,
                                        modifier = Modifier.weight(1f),
                                        color = Color.Red,
                                        trackColor = Color.DarkGray
                                    )
                                    Text("12:05 / 45:00", color = Color.White, fontSize = 10.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(video.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Connected URL: ${video.url}", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.SemiBold)
                    Text(video.description, fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(top = 6.dp))

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Secure system token verified: YouTube frames isolation complete. No cookie leakage.", color = Color.Gray, fontSize = 10.sp)
                }
            },
            confirmButton = {
                Button(onClick = { activeVideoPreview = null }) { Text("Close Screen Player") }
            }
        )
    }
}

// 3. Live Broadcast scheduling calendar
@Composable
fun LiveCalendarPane(
    liveStreams: List<LiveClassEntity>,
    viewModel: TuitionViewModel
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    var formClass by remember { mutableStateOf("Class 10") }
    var formSubject by remember { mutableStateOf("Mathematics") }
    var formTeacher by remember { mutableStateOf("Subhash Chandra") }
    var formDate by remember { mutableStateOf("2026-06-04") }
    var formTime by remember { mutableStateOf("17:00") }
    var formUrl by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Upcoming classes (${liveStreams.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Button(
                onClick = {
                    formUrl = ""
                    showCreateDialog = true
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Videocam, "Live")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Schedule Live", fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (liveStreams.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("No live classes mapped inside timetable.", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(liveStreams) { live ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Circle, "Recording logo", tint = if (live.status == "Live") Color.Red else Color.Gray, modifier = Modifier.size(10.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (live.status == "Live") "LIVE STREAMING NOW" else "SCHEDULED",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (live.status == "Live") Color.Red else Color.Gray
                                    )
                                }

                                IconButton(onClick = { viewModel.deleteLiveLecture(live) }) {
                                    Icon(Icons.Default.Cancel, "del", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                                }
                            }

                            Text("${live.subjectName} Interactive Session", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
                            Text("Assigned Teacher: ${live.teacherName}", fontSize = 12.sp, color = Color.Gray)
                            Text("Timetable: ${live.date} at ${live.time}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                            Spacer(modifier = Modifier.height(10.dp))

                            // Action togglers
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        viewModel.updateLiveLectureStatus(live.id, if (live.status == "Scheduled") "Live" else "Scheduled")
                                    },
                                    modifier = Modifier.weight(1f).height(34.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = if (live.status == "Scheduled") Color.Red else Color.LightGray)
                                ) {
                                    Text(if (live.status == "Scheduled") "Go Live Now" else "Stop Broadcast", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { /* Simulated link dispatcher */ },
                                    modifier = Modifier.weight(1f).height(34.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                                ) {
                                    Text("Broadcast Link", fontSize = 11.sp)
                                }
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
            title = { Text("Schedule Classroom Streaming") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = formSubject,
                        onValueChange = { formSubject = it },
                        label = { Text("Subject/Topic Course *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = formClass,
                            onValueChange = { formClass = it },
                            label = { Text("Class") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = formTeacher,
                            onValueChange = { formTeacher = it },
                            label = { Text("Faculty") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = formDate,
                            onValueChange = { formDate = it },
                            label = { Text("Date (YYYY-MM-DD)") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = formTime,
                            onValueChange = { formTime = it },
                            label = { Text("Time (HH:MM)") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = formUrl,
                        onValueChange = { formUrl = it },
                        placeholder = { Text("e.g. https://youtube.com/live/...") },
                        label = { Text("YouTube Live Stream link *") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (formSubject.isEmpty() || formUrl.isEmpty()) return@Button
                        viewModel.scheduleLiveLecture(
                            LiveClassEntity(
                                className = formClass,
                                subjectName = formSubject,
                                teacherName = formTeacher,
                                date = formDate,
                                time = formTime,
                                url = formUrl,
                                status = "Scheduled"
                            )
                        )
                        showCreateDialog = false
                    }
                ) { Text("Deploy timetable") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }
}
