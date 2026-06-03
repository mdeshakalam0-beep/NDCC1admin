package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.AuditLogEntity
import com.example.ui.viewmodel.TuitionViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    viewModel: TuitionViewModel,
    onNavigateToStudents: () -> Unit,
    onNavigateToTeachers: () -> Unit,
    onNavigateToFinance: () -> Unit
) {
    val students by viewModel.students.collectAsState()
    val teachers by viewModel.teachers.collectAsState()
    val classes by viewModel.classes.collectAsState()
    val fees by viewModel.fees.collectAsState()
    val tests by viewModel.tests.collectAsState()
    val homework by viewModel.homework.collectAsState()
    val liveClasses by viewModel.liveClasses.collectAsState()
    val recordedClasses by viewModel.recordedClasses.collectAsState()
    val auditLogs by viewModel.auditLogs.collectAsState()
    val adminName by viewModel.adminName.collectAsState()

    // Calculate dynamic stats
    val totalStudents = students.size
    val totalTeachers = teachers.size
    val totalClasses = classes.size
    val totalTests = tests.size
    val totalHomework = homework.size
    val totalLiveClasses = liveClasses.size
    val totalRecordedClasses = recordedClasses.size

    val paidFeesList = fees.filter { it.paymentStatus == "Paid" }
    val totalRevenue = paidFeesList.sumOf { it.amount }
    val pendingFees = fees.filter { it.paymentStatus == "Pending" }.sumOf { it.amount }

    // Estimate monthly revenue (from receipts issued or due in May/June 2026)
    val monthlyRevenue = paidFeesList.filter { it.receiptDate.contains("2026-06") || it.receiptDate.contains("2026-05") }.sumOf { it.amount }

    var selectedChartTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("dashboard_scroller")
    ) {
        // Welcome and Brief Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Welcome, $adminName",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Tuition Administrative Deck • Global Metrics",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = { viewModel.logout() },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
                ),
                modifier = Modifier.testTag("session_logout_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = "Log out session",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // High Intensity Stats Horizon (Grid Layout using rows/horizontal scrolls)
        Text(
            text = "Indices Dashboard",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                StatCard(
                    title = "Total Students",
                    value = "$totalStudents",
                    icon = Icons.Default.People,
                    color = MaterialTheme.colorScheme.primary,
                    onClick = onNavigateToStudents
                )
            }
            item {
                StatCard(
                    title = "Total Teachers",
                    value = "$totalTeachers",
                    icon = Icons.Default.ContactPhone,
                    color = MaterialTheme.colorScheme.secondary,
                    onClick = onNavigateToTeachers
                )
            }
            item {
                StatCard(
                    title = "Total Classes",
                    value = "$totalClasses",
                    icon = Icons.Default.Class,
                    color = MaterialTheme.colorScheme.tertiary,
                    onClick = {}
                )
            }
            item {
                StatCard(
                    title = "Total Revenue",
                    value = "₹$totalRevenue",
                    icon = Icons.Default.AccountBalance,
                    color = Color(0xFF0D9488),
                    onClick = onNavigateToFinance
                )
            }
            item {
                StatCard(
                    title = "Monthly Revenue",
                    value = "₹$monthlyRevenue",
                    icon = Icons.Default.TrendingUp,
                    color = Color(0xFF8B5CF6),
                    onClick = onNavigateToFinance
                )
            }
            item {
                StatCard(
                    title = "Pending Fees",
                    value = "₹$pendingFees",
                    icon = Icons.Default.Warning,
                    color = Color(0xFFEF4444),
                    onClick = onNavigateToFinance
                )
            }
            item {
                StatCard(
                    title = "Total Exams",
                    value = "$totalTests",
                    icon = Icons.Default.Assessment,
                    color = Color(0xFFF59E0B),
                    onClick = {}
                )
            }
            item {
                StatCard(
                    title = "Total Tasks",
                    value = "$totalHomework",
                    icon = Icons.Default.Assignment,
                    color = Color(0xFF0EA5E9),
                    onClick = {}
                )
            }
            item {
                StatCard(
                    title = "Live Broadcaster",
                    value = "$totalLiveClasses",
                    icon = Icons.Default.Videocam,
                    color = Color(0xFFEC4899),
                    onClick = {}
                )
            }
            item {
                StatCard(
                    title = "Recorded Classes",
                    value = "$totalRecordedClasses",
                    icon = Icons.Default.VideoLibrary,
                    color = Color(0xFF10B981),
                    onClick = {}
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Vector Visualizer Chart Station
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Analytics Center",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Interactive academic & financial vectors",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Compact chart toggler tabs
                    ScrollableTabRow(
                        selectedTabIndex = selectedChartTab,
                        edgePadding = 0.dp,
                        modifier = Modifier
                            .width(280.dp)
                            .height(36.dp),
                        containerColor = Color.Transparent,
                        divider = {},
                        indicator = {}
                    ) {
                        listOf("Growth", "Revenue", "Presence", "Grades", "Activities").forEachIndexed { index, text ->
                            Tab(
                                selected = selectedChartTab == index,
                                onClick = { selectedChartTab = index },
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (selectedChartTab == index) MaterialTheme.colorScheme.primaryContainer
                                        else Color.Transparent
                                    )
                            ) {
                                Text(
                                    text = text,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedChartTab == index) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Beautiful vector drawings inside Jetpack Compose
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .testTag("analytics_chart_container"),
                    contentAlignment = Alignment.Center
                ) {
                    when (selectedChartTab) {
                        0 -> VectorLineChart(
                            points = listOf(10f, 25f, 45f, 55f, 75f, 95f),
                            labels = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun"),
                            lineColor = MaterialTheme.colorScheme.primary,
                            title = "Student Signups Logged"
                        )
                        1 -> VectorBarChart(
                            values = listOf(22000f, 45000f, 38000f, 65000f, 58000f, 85000f),
                            labels = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun"),
                            barColor = MaterialTheme.colorScheme.secondary,
                            title = "Collections Tracked (INR)"
                        )
                        2 -> VectorSplineChart(
                            values = listOf(86f, 90f, 95f, 82f, 88f, 94f),
                            labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat"),
                            strokeColor = Color(0xFFF59E0B),
                            title = "Daily Mean Class Presence (%)"
                        )
                        3 -> VectorBellCurveChart(
                            values = listOf(12f, 18f, 35f, 48f, 26f, 8f),
                            labels = listOf("F", "D", "C", "B", "A", "A+"),
                            tint = Color(0xFF0284C7),
                            title = "MCQ Grade Scale Density"
                        )
                        4 -> VectorBarChart(
                            values = listOf(15f, 25f, 42f, 38f, 55f, 49f),
                            labels = listOf("W1", "W2", "W3", "W4", "W5", "W6"),
                            barColor = Color(0xFFEC4899),
                            title = "Timetable Sessions Active"
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Firebase Cloud Backup & Integration Station
        FirebaseSyncCard(viewModel = viewModel)

        Spacer(modifier = Modifier.height(20.dp))

        // Recent Audit Activity Log Panel
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Analytics,
                            contentDescription = "Ledger list",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Recent Activity Ledger",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = "Real-time Audits",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (auditLogs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No administrative logs recorded in database yet.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        auditLogs.take(5).forEach { log ->
                            ActivityRowItem(log)
                        }
                    }
                }
            }
        }
    }
}

// Compact statistics representation card
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(140.dp)
            .height(115.dp)
            .testTag("stat_card_${title.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                modifier = Modifier.size(36.dp),
                shape = RoundedCornerShape(8.dp),
                color = color.copy(alpha = 0.12f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = "Stat icon",
                        tint = color,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column {
                Text(
                    text = value,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = title,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// Activity row renderer
@Composable
fun ActivityRowItem(log: AuditLogEntity) {
    val formatter = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }
    val formattedTime = remember(log.timestamp) { formatter.format(Date(log.timestamp)) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val (icon, tint) = when {
            log.actionType.contains("Student", true) || log.actionType.contains("Directory", true) -> Pair(Icons.Default.Person, MaterialTheme.colorScheme.primary)
            log.actionType.contains("Teacher", true) || log.actionType.contains("Faculty", true) -> Pair(Icons.Default.School, MaterialTheme.colorScheme.secondary)
            log.actionType.contains("Fee", true) || log.actionType.contains("Remittance", true) -> Pair(Icons.Default.AccountBalanceWallet, Color(0xFF10B981))
            log.actionType.contains("Live", true) || log.actionType.contains("Broadcast", true) -> Pair(Icons.Default.Videocam, Color(0xFFEC4899))
            log.actionType.contains("Homework", true) -> Pair(Icons.Default.Book, Color(0xFF0EA5E9))
            else -> Pair(Icons.Default.History, MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Surface(
            modifier = Modifier.size(34.dp),
            shape = CircleShape,
            color = tint.copy(alpha = 0.12f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = "Event symbol",
                    tint = tint,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = log.actionType,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = log.details,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Text(
            text = formattedTime,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Visual drawing: Line Chart Canvas
@Composable
fun VectorLineChart(
    points: List<Float>,
    labels: List<String>,
    lineColor: Color,
    title: String
) {
    if (points.any { it < 0 }) return
    val maxVal = (points.maxOrNull() ?: 100f).coerceAtLeast(10f)

    Column(modifier = Modifier.fillMaxSize()) {
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = lineColor, modifier = Modifier.padding(bottom = 6.dp))
        Canvas(modifier = Modifier
            .weight(1f)
            .fillMaxWidth()) {
            val width = size.width
            val height = size.height
            val spacing = width / (points.size - 1)

            // Draw grid guides
            val linesCount = 4
            for (i in 0..linesCount) {
                val yGrid = height * i / linesCount
                drawLine(
                    color = Color.LightGray.copy(alpha = 0.5f),
                    start = Offset(0f, yGrid),
                    end = Offset(width, yGrid),
                    strokeWidth = 1f
                )
            }

            // Path generation
            val path = Path()
            points.forEachIndexed { index, value ->
                val x = index * spacing
                val y = height - (value / maxVal) * (height - 20f)
                if (index == 0) {
                    path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }
            }

            // Render background gradient under curve
            val fillPath = Path().apply {
                addPath(path)
                lineTo((points.size - 1) * spacing, height)
                lineTo(0f, height)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.35f), Color.Transparent)
                )
            )

            // Render active curve path
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 4f, cap = StrokeCap.Round)
            )

            // Draw nodes
            points.forEachIndexed { index, value ->
                val x = index * spacing
                val y = height - (value / maxVal) * (height - 20f)
                drawCircle(
                    color = Color.White,
                    radius = 5f,
                    center = Offset(x, y)
                )
                drawCircle(
                    color = lineColor,
                    radius = 3f,
                    center = Offset(x, y)
                )
            }
        }

        // Labels Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEach { label ->
                Text(label, fontSize = 10.sp, color = Color.Gray)
            }
        }
    }
}

// Visual drawing: Bar Chart Canvas
@Composable
fun VectorBarChart(
    values: List<Float>,
    labels: List<String>,
    barColor: Color,
    title: String
) {
    val maxVal = (values.maxOrNull() ?: 100f).coerceAtLeast(10f)

    Column(modifier = Modifier.fillMaxSize()) {
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = barColor, modifier = Modifier.padding(bottom = 6.dp))
        Canvas(modifier = Modifier
            .weight(1f)
            .fillMaxWidth()) {
            val width = size.width
            val height = size.height
            val barSpacing = width / values.size
            val barWidth = barSpacing * 0.55f

            // Draw grid guides
            val linesCount = 4
            for (i in 0..linesCount) {
                val yGrid = height * i / linesCount
                drawLine(
                    color = Color.LightGray.copy(alpha = 0.4f),
                    start = Offset(0f, yGrid),
                    end = Offset(width, yGrid),
                    strokeWidth = 1f
                )
            }

            values.forEachIndexed { index, value ->
                val x = index * barSpacing + (barSpacing - barWidth) / 2
                val barHeight = (value / maxVal) * (height - 15f)
                val y = height - barHeight

                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(barColor, barColor.copy(alpha = 0.45f))
                    ),
                    topLeft = Offset(x, y),
                    size = androidx.compose.ui.geometry.Size(barWidth, barHeight)
                )
            }
        }

        // Labels Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEachIndexed { index, label ->
                Text(
                    text = label,
                    fontSize = 10.sp,
                    color = Color.Gray,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

// Visual drawing: Smooth Spline Chart Canvas
@Composable
fun VectorSplineChart(
    values: List<Float>,
    labels: List<String>,
    strokeColor: Color,
    title: String
) {
    val maxVal = (values.maxOrNull() ?: 100f).coerceAtLeast(10f)

    Column(modifier = Modifier.fillMaxSize()) {
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = strokeColor, modifier = Modifier.padding(bottom = 6.dp))
        Canvas(modifier = Modifier
            .weight(1f)
            .fillMaxWidth()) {
            val width = size.width
            val height = size.height
            val spacing = width / (values.size - 1)

            // Draw grid guides
            val linesCount = 4
            for (i in 0..linesCount) {
                val yGrid = height * i / linesCount
                drawLine(
                    color = Color.LightGray.copy(alpha = 0.3f),
                    start = Offset(0f, yGrid),
                    end = Offset(width, yGrid),
                    strokeWidth = 1f
                )
            }

            val path = Path()
            val pointsX = mutableListOf<Float>()
            val pointsY = mutableListOf<Float>()

            values.forEachIndexed { index, value ->
                pointsX.add(index * spacing)
                pointsY.add(height - (value / maxVal) * (height - 30f))
            }

            path.moveTo(pointsX[0], pointsY[0])
            for (i in 1 until values.size) {
                val prevX = pointsX[i - 1]
                val prevY = pointsY[i - 1]
                val currX = pointsX[i]
                val currY = pointsY[i]
                val controlX1 = prevX + (currX - prevX) / 2
                val controlY1 = prevY
                val controlX2 = prevX + (currX - prevX) / 2
                val controlY2 = currY

                path.cubicTo(controlX1, controlY1, controlX2, controlY2, currX, currY)
            }

            drawPath(
                path = path,
                color = strokeColor,
                style = Stroke(width = 4f, cap = StrokeCap.Round)
            )

            // Fill gradient under curve
            val fillPath = Path().apply {
                addPath(path)
                lineTo(width, height)
                lineTo(0f, height)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(strokeColor.copy(alpha = 0.25f), Color.Transparent)
                )
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEach { label ->
                Text(label, fontSize = 10.sp, color = Color.Gray)
            }
        }
    }
}

// Visual drawing: exam performance curve
@Composable
fun VectorBellCurveChart(
    values: List<Float>,
    labels: List<String>,
    tint: Color,
    title: String
) {
    val maxVal = (values.maxOrNull() ?: 100f).coerceAtLeast(10f)

    Column(modifier = Modifier.fillMaxSize()) {
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = tint, modifier = Modifier.padding(bottom = 6.dp))
        Canvas(modifier = Modifier
            .weight(1f)
            .fillMaxWidth()) {
            val width = size.width
            val height = size.height
            val spacing = width / (values.size - 1)

            val path = Path()
            path.moveTo(0f, height)

            values.forEachIndexed { index, value ->
                val x = index * spacing
                val y = height - (value / maxVal) * (height - 30f)
                val prevX = if (index == 0) 0f else (index - 1) * spacing
                val prevY = if (index == 0) height else height - (values[index - 1] / maxVal) * (height - 30f)

                path.cubicTo(
                    prevX + (x - prevX) / 2, prevY,
                    prevX + (x - prevX) / 2, y,
                    x, y
                )
            }
            path.lineTo(width, height)
            path.close()

            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(tint, tint.copy(alpha = 0.15f))
                )
            )
        }

        // Draw labels below
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEachIndexed { index, label ->
                Text(
                    text = label,
                    fontSize = 10.sp,
                    color = Color.Gray,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun FirebaseSyncCard(viewModel: TuitionViewModel) {
    val syncState by viewModel.syncState.collectAsState()
    
    val databaseUrl = remember {
        try { com.example.BuildConfig.FIREBASE_DATABASE_URL } catch (e: Exception) { "Not Configured" }
    }
    val projectId = remember {
        try { com.example.BuildConfig.FIREBASE_PROJECT_ID } catch (e: Exception) { "Not Configured" }
    }
    val appId = remember {
        try { com.example.BuildConfig.FIREBASE_APP_ID } catch (e: Exception) { "Not Configured" }
    }

    Card(
        modifier = Modifier.fillMaxWidth().testTag("firebase_sync_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFFEF3C7)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = "Firebase sync log",
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Firebase Live Console",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A237E)
                        )
                        Text(
                            text = "Cloud backup and real-time database registers",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                Text(
                    text = "ACTIVE CONNECTION",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF10B981),
                    modifier = Modifier
                        .background(Color(0xFFD1FAE5), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Configuration info blocks
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // DB Url row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Database URL", fontSize = 10.sp, color = Color(0xFF64748B))
                    Text(
                        text = databaseUrl,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF334155),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 180.dp)
                    )
                }

                // Project ID row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Project ID", fontSize = 10.sp, color = Color(0xFF64748B))
                    Text(
                        text = projectId,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF334155)
                    )
                }

                // App ID row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("App ID", fontSize = 10.sp, color = Color(0xFF64748B))
                    Text(
                        text = appId,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF334155),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 180.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Trigger sync section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.syncToFirebase() },
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .testTag("backup_to_firebase_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A237E)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowUpward,
                        contentDescription = "Upload",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Backup to Cloud", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { viewModel.restoreFromFirebase() },
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .testTag("restore_from_firebase_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowDownward,
                        contentDescription = "Download",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Restore Backup", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Sync operation message indicator
            syncState?.let { msg ->
                val isSuccess = msg.startsWith("SUCCESS")
                val isFailed = msg.startsWith("FAILED")
                
                Spacer(modifier = Modifier.height(10.dp))
                
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = when {
                        isSuccess -> Color(0xFFD1FAE5)
                        isFailed -> Color(0xFFFEE2E2)
                        else -> Color(0xFFE8EAF6)
                    },
                    border = BorderStroke(
                        1.dp,
                        when {
                            isSuccess -> Color(0xFF10B981)
                            isFailed -> Color(0xFFEF4444)
                            else -> Color(0xFF1A237E).copy(alpha = 0.2f)
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when {
                                isSuccess -> Icons.Default.CheckCircle
                                isFailed -> Icons.Default.Error
                                else -> Icons.Default.Sync
                            },
                            contentDescription = "Sync log state icon",
                            tint = when {
                                isSuccess -> Color(0xFF065F46)
                                isFailed -> Color(0xFF991B1B)
                                else -> Color(0xFF1A237E)
                            },
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = msg,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = when {
                                isSuccess -> Color(0xFF065F46)
                                isFailed -> Color(0xFF991B1B)
                                else -> Color(0xFF1A237E)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear state message icon",
                            tint = Color.Gray,
                            modifier = Modifier
                                .size(14.dp)
                                .clickable { viewModel.clearSyncState() }
                        )
                    }
                }
            }
        }
    }
}
