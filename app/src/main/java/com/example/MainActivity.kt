package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.example.data.database.AppDatabase
import com.example.data.repository.TuitionRepository
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.TuitionViewModel

class MainActivity : ComponentActivity() {

    private val database by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "tuition_database"
        ).fallbackToDestructiveMigration().build()
    }

    private val repository by lazy {
        TuitionRepository(database.tuitionDao())
    }

    private val viewModelFactory by lazy {
        TuitionViewModelFactory(repository, applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: TuitionViewModel = ViewModelProvider(this, viewModelFactory)[TuitionViewModel::class.java]
            MyApplicationTheme {
                MainAppShell(viewModel)
            }
        }
    }
}

class TuitionViewModelFactory(
    private val repository: TuitionRepository,
    private val context: android.content.Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TuitionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TuitionViewModel(repository, context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

@Composable
fun MainAppShell(viewModel: TuitionViewModel) {
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    var currentTab by remember { mutableStateOf("Overview") }
    var showQuickActionDialog by remember { mutableStateOf(false) }

    if (!isLoggedIn) {
        LoginScreen(
            viewModel = viewModel,
            onLoginSuccess = {
                // Logged in successfully
            }
        )
    } else {
        Scaffold(
            bottomBar = {
                // High Density Theme bottom system bar configuration
                Surface(
                    modifier = Modifier.fillMaxWidth().testTag("app_bottom_nav"),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp,
                    border = BorderStroke(1.dp, Color(0xFFF1F5F9))
                ) {
                    Row(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .fillMaxWidth()
                            .padding(vertical = 4.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Overview Button
                        BottomNavItem(
                            title = "Dash",
                            icon = Icons.Default.Dashboard,
                            active = currentTab == "Overview",
                            onClick = { currentTab = "Overview" }
                        )

                        // Students Button
                        BottomNavItem(
                            title = "Students",
                            icon = Icons.Default.Groups,
                            active = currentTab == "Students",
                            onClick = { currentTab = "Students" }
                        )

                        // High Density Floating quick action Middle Button
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.offset(y = (-14).dp)
                        ) {
                            Button(
                                onClick = { showQuickActionDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFF59E0B)
                                ),
                                shape = CircleShape,
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier
                                    .size(52.dp)
                                    .testTag("floating_quick_action")
                            ) {
                                Text("+", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Light)
                            }
                        }

                        // Academic Button
                        BottomNavItem(
                            title = "Academic",
                            icon = Icons.Default.MenuBook,
                            active = currentTab == "Academic",
                            onClick = { currentTab = "Academic" }
                        )

                        // Staff Button
                        BottomNavItem(
                            title = "Staff",
                            icon = Icons.Default.Face,
                            active = currentTab == "Staff",
                            onClick = { currentTab = "Staff" }
                        )
                    }
                }
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Color(0xFFF6F8FC))
            ) {
                // Brand Styled Header Block matching index aesthetic specifications
                HeaderBlock(
                    currentTab = currentTab,
                    onTabClick = { currentTab = it },
                    onLogout = { viewModel.logout() }
                )

                // Navigation host box
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (currentTab) {
                        "Overview" -> {
                            DashboardScreen(
                                viewModel = viewModel,
                                onNavigateToStudents = { currentTab = "Students" },
                                onNavigateToTeachers = { currentTab = "Staff" },
                                onNavigateToFinance = { currentTab = "Students" }
                            )
                        }
                        "Students" -> StudentManagementScreen(viewModel = viewModel)
                        "Staff" -> TeacherManagementScreen(viewModel = viewModel)
                        "Academic" -> AcademicManagementScreen(viewModel = viewModel)
                        "Content" -> ContentManagementScreen(viewModel = viewModel)
                    }
                }
            }
        }

        if (showQuickActionDialog) {
            QuickActionsModal(
                onDismiss = { showQuickActionDialog = false },
                onChooseAction = { tab ->
                    showQuickActionDialog = false
                    currentTab = tab
                }
            )
        }
    }
}

@Composable
fun HeaderBlock(
    currentTab: String,
    onTabClick: (String) -> Unit,
    onLogout: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("app_header"),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFF1F5F9))
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(vertical = 10.dp, horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // EduAdmin Pro Logo
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1A237E)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "EA",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    Column {
                        Text(
                            text = "EduAdmin Pro",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFF0F172A),
                            lineHeight = 22.sp
                        )
                        Text(
                            text = "TUITION MANAGEMENT SYSTEM",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10B981),
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Quick alert notifications clicker
                    IconButton(
                        onClick = {},
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFFF1F5F9), CircleShape)
                    ) {
                        Box {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "System notifications",
                                tint = Color(0xFF475569),
                                modifier = Modifier.size(20.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFF59E0B))
                                    .align(Alignment.TopEnd)
                            )
                        }
                    }

                    // Logout/Profile AD Badge
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF59E0B))
                            .clickable { onLogout() }
                            .testTag("admin_profile_badge"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "AD",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Scrollable selector tabs conforming to the header outline specs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Overview", "Students", "Academic", "Content", "Staff").forEach { tab ->
                    val isSelected = currentTab == tab
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) Color(0xFF1A237E) else Color(0xFFF1F5F9))
                            .clickable { onTabClick(tab) }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .testTag("top_tab_$tab")
                    ) {
                        Text(
                            text = tab,
                            color = if (isSelected) Color.White else Color(0xFF475569),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RowScope.BottomNavItem(
    title: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .clickable { onClick() }
            .padding(vertical = 4.dp)
            .testTag("bottom_tab_$title"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (active) Color(0xFF1A237E) else Color(0xFF94A3B8),
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                color = if (active) Color(0xFF1A237E) else Color(0xFF94A3B8)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickActionsModal(
    onDismiss: () -> Unit,
    onChooseAction: (String) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Text(
                text = "EduAdmin Pro Quick Launch",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A237E),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                QuickActionItem(
                    label = "Overview",
                    icon = Icons.Default.Analytics,
                    color = Color(0xFF1A237E),
                    onClick = { onChooseAction("Overview") }
                )
                QuickActionItem(
                    label = "Students",
                    icon = Icons.Default.Groups,
                    color = Color(0xFF10B981),
                    onClick = { onChooseAction("Students") }
                )
                QuickActionItem(
                    label = "Academic",
                    icon = Icons.Default.Book,
                    color = Color(0xFFF59E0B),
                    onClick = { onChooseAction("Academic") }
                )
                QuickActionItem(
                    label = "Content",
                    icon = Icons.Default.VideoCall,
                    color = Color(0xFFEF4444),
                    onClick = { onChooseAction("Content") }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun QuickActionItem(
    label: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }.testTag("quick_action_$label")
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 11.sp, color = color, fontWeight = FontWeight.Bold)
    }
}
