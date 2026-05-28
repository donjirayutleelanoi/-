package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.MainViewModel
import com.example.ui.theme.*

@Composable
fun StudentDashboardScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val user by viewModel.currentUser.collectAsState()
    val lessons by viewModel.allLessons.collectAsState()
    val submissions by viewModel.allSubmissions.collectAsState()
    val announcements by viewModel.allAnnouncements.collectAsState()
    val isSyncing by viewModel.isSyncingWithSheets.collectAsState()
    val syncMsg by viewModel.syncMessage.collectAsState()

    var activeTab by remember { mutableStateOf("home") }
    var selectedLessonForView by remember { mutableStateOf<Lesson?>(null) }
    var showQuizSolverForLesson by remember { mutableStateOf<Lesson?>(null) }
    var showSubmissionFormForLesson by remember { mutableStateOf<Lesson?>(null) }
    var showSequenceSimulationForLesson by remember { mutableStateOf<Lesson?>(null) }

    val u = user ?: return

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateDarkBg)
    ) {
        // Upper Navigation & Student Statistics Profile Header
        StudentHeader(user = u, onSyncClick = { viewModel.syncWithGoogleSheets() }, isSyncing = isSyncing)

        if (syncMsg != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CrimsonSecondary),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(color = GoldPrimary, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = syncMsg!!, fontSize = 13.sp, color = Color.White)
                }
            }
        }

        // Action Content Switcher
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when {
                selectedLessonForView != null -> {
                    InteractiveLessonScreen(
                        lesson = selectedLessonForView!!,
                        viewModel = viewModel,
                        onBack = { selectedLessonForView = null },
                        onStartQuiz = {
                            showQuizSolverForLesson = selectedLessonForView
                            selectedLessonForView = null
                        },
                        onStartSubmission = {
                            showSubmissionFormForLesson = selectedLessonForView
                            selectedLessonForView = null
                        },
                        onStartSequence = {
                            showSequenceSimulationForLesson = selectedLessonForView
                            selectedLessonForView = null
                        }
                    )
                }
                showQuizSolverForLesson != null -> {
                    QuizSolverScreen(
                        lesson = showQuizSolverForLesson!!,
                        viewModel = viewModel,
                        onBack = {
                            selectedLessonForView = showQuizSolverForLesson
                            showQuizSolverForLesson = null
                        }
                    )
                }
                showSubmissionFormForLesson != null -> {
                    VideoSubmissionFormScreen(
                        lesson = showSubmissionFormForLesson!!,
                        viewModel = viewModel,
                        onBack = {
                            selectedLessonForView = showSubmissionFormForLesson
                            showSubmissionFormForLesson = null
                        }
                    )
                }
                showSequenceSimulationForLesson != null -> {
                    SequenceSimulationScreen(
                        lesson = showSequenceSimulationForLesson!!,
                        onBack = {
                            selectedLessonForView = showSequenceSimulationForLesson
                            showSequenceSimulationForLesson = null
                        },
                        onCompleteXp = { xpGained ->
                            // Done, award XP locally by re-routing
                            selectedLessonForView = showSequenceSimulationForLesson
                            showSequenceSimulationForLesson = null
                        }
                    )
                }
                else -> {
                    when (activeTab) {
                        "home" -> StudentHomeTab(
                            user = u,
                            lessons = lessons,
                            announcements = announcements,
                            viewModel = viewModel,
                            onLessonClick = { selectedLessonForView = it }
                        )
                        "lessons" -> CourseCatalogTab(
                            lessons = lessons,
                            viewModel = viewModel,
                            onLessonClick = { selectedLessonForView = it }
                        )
                        "submissions" -> StudentSubmissionsTab(
                            user = u,
                            submissions = submissions,
                            viewModel = viewModel
                        )
                        "leaderboard" -> LeaderboardTab(viewModel = viewModel)
                        "chat" -> StudentFeedbackChatTab(viewModel = viewModel)
                    }
                }
            }
        }

        // Beautiful Material Bottom Navigation Menu
        if (selectedLessonForView == null && showQuizSolverForLesson == null && showSubmissionFormForLesson == null && showSequenceSimulationForLesson == null) {
            NavigationBar(
                containerColor = SurfaceDark,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                NavigationBarItem(
                    selected = activeTab == "home",
                    onClick = { activeTab = "home" },
                    label = { Text("หน้าหลัก", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = GoldPrimary,
                        indicatorColor = GoldPrimary,
                        unselectedIconColor = TextSecondaryLight,
                        unselectedTextColor = TextSecondaryLight
                    )
                )
                NavigationBarItem(
                    selected = activeTab == "lessons",
                    onClick = { activeTab = "lessons" },
                    label = { Text("คลังท่ารำ", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Default.MenuBook, contentDescription = "Lessons") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = GoldPrimary,
                        indicatorColor = GoldPrimary,
                        unselectedIconColor = TextSecondaryLight,
                        unselectedTextColor = TextSecondaryLight
                    )
                )
                NavigationBarItem(
                    selected = activeTab == "submissions",
                    onClick = { activeTab = "submissions" },
                    label = { Text("ส่งวิดีโอ", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Default.VideoLibrary, contentDescription = "Submit") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = GoldPrimary,
                        indicatorColor = GoldPrimary,
                        unselectedIconColor = TextSecondaryLight,
                        unselectedTextColor = TextSecondaryLight
                    )
                )
                NavigationBarItem(
                    selected = activeTab == "leaderboard",
                    onClick = { activeTab = "leaderboard" },
                    label = { Text("อันดับฝีมือ", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Default.MilitaryTech, contentDescription = "Leaderboard") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = GoldPrimary,
                        indicatorColor = GoldPrimary,
                        unselectedIconColor = TextSecondaryLight,
                        unselectedTextColor = TextSecondaryLight
                    )
                )
                NavigationBarItem(
                    selected = activeTab == "chat",
                    onClick = { activeTab = "chat" },
                    label = { Text("ปรึกษาครู", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Default.Chat, contentDescription = "Direct Msg") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = GoldPrimary,
                        indicatorColor = GoldPrimary,
                        unselectedIconColor = TextSecondaryLight,
                        unselectedTextColor = TextSecondaryLight
                    )
                )
            }
        }
    }
}

@Composable
fun StudentHeader(
    user: User,
    onSyncClick: () -> Unit,
    isSyncing: Boolean
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.2f)),
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left profile details
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(CrimsonSecondary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (user.fullName.isNotEmpty()) user.fullName.take(1) else "S",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = user.fullName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryLight
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Badge(containerColor = GoldPrimary, contentColor = Color.Black) {
                                Text("LEVEL ${user.level}", fontWeight = FontWeight.Black, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 4.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "รหัส: ${user.id}", fontSize = 11.sp, color = TextSecondaryLight)
                        }
                    }
                }

                // Sync to Google Sheets web service click
                IconButton(
                    onClick = onSyncClick,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SurfaceSecondary)
                        .testTag("sync_sheets_button")
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(color = GoldPrimary, modifier = Modifier.size(20.dp))
                    } else {
                        Icon(imageVector = Icons.Default.CloudSync, contentDescription = "Sync", tint = GoldPrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Progress bar to Level completion
            val xpNeededForNext = 1000
            val xpProgress = user.xp % 1000
            val percent = (xpProgress.toFloat() / xpNeededForNext.toFloat()).coerceIn(0f, 1f)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "คะแนนสะสม $xpProgress / $xpNeededForNext XP", fontSize = 11.sp, color = TextSecondaryLight)
                Text(text = "XP รวม: ${user.xp}", fontSize = 11.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
            }
            LinearProgressIndicator(
                progress = { percent },
                color = GoldPrimary,
                trackColor = SurfaceSecondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .height(6.dp)
                    .clip(CircleShape)
            )
        }
    }
}

@Composable
fun StudentHomeTab(
    user: User,
    lessons: List<Lesson>,
    announcements: List<Announcement>,
    viewModel: MainViewModel,
    onLessonClick: (Lesson) -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        // Welcome and Announcement banner
        if (announcements.isNotEmpty()) {
            Text(
                text = "📢 ประกาศข่าวสารล่าสุด",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = GoldPrimary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            val latest = announcements.first()
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = BorderStroke(1.dp, FlameOrange.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(text = latest.title, fontWeight = FontWeight.Bold, color = TextPrimaryLight, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = latest.content, color = TextSecondaryLight, fontSize = 12.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "ผู้ประกาศ: ${latest.authorName}", fontSize = 10.sp, color = GoldPrimary)
                        Text(text = "เมื่อเกล้าพรรษา", fontSize = 10.sp, color = TextSecondaryLight)
                    }
                }
            }
        }

        // Achievements Collection
        Text(
            text = "🏆 เหรียญรางวัลที่ได้รับ",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = GoldPrimary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        val userBadges = user.badges.split(",").filter { it.isNotEmpty() }
        if (userBadges.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
            ) {
                Text(
                    text = "ยังไม่ได้รับเหรียญรางวัล เริ่มเรียนรู้บทเรียนและทำแบบทดสอบเพื่อสะสมความภูมิใจ!",
                    color = TextSecondaryLight,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(16.dp),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyRow(
                modifier = Modifier.padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(userBadges) { badgeId ->
                    val (badgeTitle, iconEmoji) = when (badgeId) {
                        "badge_starter" -> "ผู้เริ่มต้นร่ายรำ" to "⚔️"
                        "badge_fighter" -> "นักสู้ดาบหวาย" to "🪵"
                        "badge_master" -> "ขุนศึกปัดป้อง" to "🛡️"
                        "level_3" -> "ปรมาจารย์ขั้นสาม" to "🥋"
                        "quiz_master" -> "จ้าวตำราบทสอบ" to "📝"
                        "knowledge_seeker" -> "ผู้ใฝ่รู้" to "📚"
                        else -> "เกียรติยศพิเศษ" to "🏅"
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.3f)),
                        modifier = Modifier.width(130.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = iconEmoji, fontSize = 28.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = badgeTitle, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldPrimary, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(text = "ปลดล็อคแล้ว", fontSize = 9.sp, color = SuccessGreen, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Recommended Lessons Catalog Preview
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "🔥 แนะนำบทเรียนใหม่", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
        }

        lessons.take(3).forEach { lesson ->
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .clickable { onLessonClick(lesson) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CrimsonSecondary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Sports, contentDescription = "Sword", tint = GoldPrimary)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = lesson.title, fontWeight = FontWeight.Bold, color = TextPrimaryLight, fontSize = 14.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = lesson.category, fontSize = 11.sp, color = GoldPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Badge(containerColor = SurfaceSecondary) {
                                Text(text = lesson.difficulty, fontSize = 9.sp, color = TextPrimaryLight, modifier = Modifier.padding(horizontal = 4.dp))
                            }
                        }
                    }
                    Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Next", tint = TextSecondaryLight)
                }
            }
        }
    }
}

@Composable
fun CourseCatalogTab(
    lessons: List<Lesson>,
    viewModel: MainViewModel,
    onLessonClick: (Lesson) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("ทั้งหมด") }
    
    val categories = listOf("ทั้งหมด", "ประวัติศาสตร์", "อุปกรณ์และความปลอดภัย", "ท่าพื้นฐาน", "ท่ารุก", "ท่ารับ", "ไหว้ครู")
    
    val filteredLessons = lessons.filter {
        (selectedCategory == "ทั้งหมด" || it.category == selectedCategory) &&
        (it.title.contains(searchQuery, ignoreCase = true) || it.details.contains(searchQuery, ignoreCase = true))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Search bar input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("ค้นหาหัวข้อ ท่าจอง การรุกรับ...", color = TextSecondaryLight) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = GoldPrimary) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimaryLight,
                unfocusedTextColor = TextPrimaryLight,
                focusedBorderColor = GoldPrimary,
                unfocusedBorderColor = Color.White.copy(alpha = 0.1f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("catalog_search_bar")
        )

        // Category selection horizontal row
        LazyRow(
            modifier = Modifier.padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { cat ->
                val isSelected = cat == selectedCategory
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) GoldPrimary else SurfaceDark
                    ),
                    modifier = Modifier.clickable { selectedCategory = cat }
                ) {
                    Text(
                        text = cat,
                        color = if (isSelected) Color.Black else TextPrimaryLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // List representation
        if (filteredLessons.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "ไม่พบสื่อการเรียนรู้กระบี่กระบองในลักษณะหัวข้อนี้", color = TextSecondaryLight)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredLessons) { lesson ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.1f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLessonClick(lesson) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(CrimsonSecondary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(imageVector = Icons.Default.MenuBook, contentDescription = "BookIcon", tint = GoldPrimary)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = lesson.title, fontWeight = FontWeight.Bold, color = TextPrimaryLight, fontSize = 14.sp)
                                    Text(text = "หมวด: ${lesson.category} • ระดับ: ${lesson.difficulty}", fontSize = 11.sp, color = TextSecondaryLight)
                                }
                                Icon(imageVector = Icons.Default.ArrowForwardIos, contentDescription = "Arrow", tint = GoldPrimary, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = lesson.details, fontSize = 12.sp, color = TextSecondaryLight, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InteractiveLessonScreen(
    lesson: Lesson,
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onStartQuiz: () -> Unit,
    onStartSubmission: () -> Unit,
    onStartSequence: () -> Unit
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    var selectedHotspot by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        // Upper Back row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = GoldPrimary)
            }
            Text(text = "บทเรียน: ${lesson.title}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
            Spacer(modifier = Modifier.size(48.dp)) // Anchor balance
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Visual Mock Video Player Frame
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.Black),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Background simulated video thumbnail
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(imageVector = Icons.Default.PlayCircle, contentDescription = "Play", tint = GoldPrimary, modifier = Modifier.size(64.dp).clickable {
                        // Open external link
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(lesson.videoUrl))
                        context.startActivity(intent)
                    })
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "คลิกเพื่อชมวิดีโอสาธิตกระบี่กระบองบีเอฟเอส", fontSize = 12.sp, color = TextPrimaryLight)
                    Text(text = "URL: " + lesson.videoUrl, fontSize = 10.sp, color = TextSecondaryLight)
                }

                // Hotspots inside Video View for Interactive details
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "🎯 จุดวิเคราะห์การประดับ (Interactive View Click)",
                        color = GoldPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                            .padding(4.dp)
                    )
                }

                // Interactive hotspot indicators overlays!
                Box(modifier = Modifier.align(Alignment.CenterStart).padding(start = 24.dp)) {
                    IconButton(
                        onClick = { selectedHotspot = "การคุมด้ามจังหน้า: การป้องนิ้วก้อยด้านในหวาย ป้องกันอ้อมฝ่าดาบฟัน" },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(GoldPrimary.copy(alpha = 0.8f))
                    ) {
                        Text("1", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                Box(modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 24.dp, end = 24.dp)) {
                    IconButton(
                        onClick = { selectedHotspot = "การเยื้องขาแนวสามเหลี่ยม: ถอยหลัง 45 องศาทวนเข็มนาฬิกา ย่อศูนย์รับดาบตัดขา" },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(GoldPrimary.copy(alpha = 0.8f))
                    ) {
                        Text("2", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        if (selectedHotspot != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceSecondary),
                border = BorderStroke(1.dp, GoldPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = "Hotspot info", tint = GoldPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = selectedHotspot!!, fontSize = 12.sp, color = TextPrimaryLight, modifier = Modifier.weight(1f))
                    IconButton(onClick = { selectedHotspot = null }) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondaryLight)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Lesson Information details
        Text(text = "รายละเอียดบทเรียน", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
        Text(text = lesson.details, fontSize = 13.sp, color = TextPrimaryLight, modifier = Modifier.padding(vertical = 8.dp), lineHeight = 20.sp)

        HorizontalDivider(color = Color.White.copy(alpha = 0.05f), modifier = Modifier.padding(vertical = 16.dp))

        // Actions: 1) Game Sequence Training, 2) Quiz session, 3) Submit homework video
        Text(text = "กิจกรรมและการวัดผลทักษะปฏิบัติ", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
        Spacer(modifier = Modifier.height(12.dp))

        // Option 1: Sequence Game
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.15f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .clickable { onStartSequence() }
        ) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🧩", fontSize = 24.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "เกมจำลำดับท่าปฏิบัติ (Sequence Simulation)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimaryLight)
                    Text(text = "เรียงลำดับขั้นตอนแม่ท่าเพื่อรับสูงสุด +50 XP", fontSize = 11.sp, color = TextSecondaryLight)
                }
                Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = GoldPrimary)
            }
        }

        // Option 2: Quiz
        Card(
            colors = CardColors(containerColor = SurfaceDark, contentColor = TextPrimaryLight, disabledContainerColor = Color.Transparent, disabledContentColor = Color.Transparent),
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.15f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .clickable { onStartQuiz() }
        ) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(text = "📝", fontSize = 24.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "แบบทดสอบก่อน-หลังเรียน (Quiz Session)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimaryLight)
                    Text(text = "ตอบคำถามปรนัยเพื่อวัดความรู้ทฤษฎี", fontSize = 11.sp, color = TextSecondaryLight)
                }
                Icon(Icons.Default.Quiz, contentDescription = "Quiz", tint = GoldPrimary)
            }
        }

        // Option 3: Send practice video
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.15f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
                .clickable { onStartSubmission() }
        ) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🎥", fontSize = 24.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "ส่งวิดีโอฝึกซ้อมของนักศึกษา", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimaryLight)
                    Text(text = "กรอกลิงก์ YouTube ปรึกษาครูผู้ฝึกเพื่อตรวจรับคะแนนรูบิค", fontSize = 11.sp, color = TextSecondaryLight)
                }
                Icon(Icons.Default.Upload, contentDescription = "Upload", tint = GoldPrimary)
            }
        }
    }
}

@Composable
fun SequenceSimulationScreen(
    lesson: Lesson,
    onBack: () -> Unit,
    onCompleteXp: (Int) -> Unit
) {
    // A beautiful drag-and-order minigame specifically for Krabi-Krabong kata
    // Set 4 steps to reorder
    val sourceSteps = when (lesson.id) {
        "L1" -> listOf(
            "ตำนานศึกตอกสายทองสู้ศึกพม่าโบราณ",
            "การกำหนดอาวุธทดแทนวิชาซ้อมของนายทหารสยาม",
            "พระตำราบัญญัติวิชากระบี่กระบองประจำพระบรมโกศ",
            "การก่อตั้งมหาวิทยาลัยพละและสโมสรเพื่ออนุรักษ์ดาบสากล"
        )
        "L3" -> listOf(
            "หยิบอาวุธขึ้นประคองถือระดับแนวระนาบเอว",
            "ควงอาวุธกวาดแขนลงล่าง วาดมือซ้ายคุ้มขมับสอง",
            "สลัดข้อเท้าก้าวกระเถิบเข่า ข้ามแนวระเบียบสามเหลี่ยม",
            "บิดมือร่ายเทพนม ย่อข้อศอกลงรักษารัศมีท่ายืนคุมรำ"
        )
        else -> listOf(
            "ยกแขนประหลาดขวา เบนศูนย์แนวดาบหวายขนานอก",
            "เยื้องก้าวหลัง 45 องศาทิศขวางหลบปลายหอกรุก",
            "พลิกข้อมือกดฟันคัดดาบ สะกดอาวุธข้าศึกกดต่ำลงดิน",
            "บิดเอวส่งน้ำหนักควงดาบฟันเฉียงใต้ติ่งหูตลบสอง"
        )
    }

    var selectedSteps by remember { mutableStateOf(emptyList<String>()) }
    var scoreAwarded by remember { mutableStateOf<Boolean?>(null) }
    var xpMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = GoldPrimary)
            }
            Text(text = "เกมจำเรียงท่วงท่ารำดาบ", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
            Spacer(modifier = Modifier.size(48.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "จงจัดลำดับขั้นตอนและท่าป้องกันของ ${lesson.title} โดยเลือกกดแตะการทำงานจากลำดับ 1 ถึง 4 ให้เหมาะสมถูกต้อง:",
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimaryLight,
            textAlign = TextAlign.Start,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Selected Sequence Box
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            border = BorderStroke(1.dp, GoldPrimary),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(text = "ลำดับคำตอบที่ท่านเลือก:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = GoldPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                if (selectedSteps.isEmpty()) {
                    Text(text = "ยังไม่ได้เลือกขั้นตอนใด... กรุณากรอกด้านล่าง", color = TextSecondaryLight, fontSize = 12.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                } else {
                    selectedSteps.forEachIndexed { i, step ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Text(
                                text = "${i + 1}",
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(GoldPrimary),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = step, fontSize = 12.sp, color = TextPrimaryLight, modifier = Modifier.weight(1f))
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Remove",
                                tint = DangerRed,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { selectedSteps = selectedSteps - step }
                            )
                        }
                    }
                }
            }
        }

        // Available pool card lists
        Text(text = "คลังตัวเลือก (แตะเพื่อทำการเพิ่มลิสต์)", fontSize = 12.sp, color = TextSecondaryLight, modifier = Modifier.padding(bottom = 8.dp))
        val availableSteps = sourceSteps.filter { !selectedSteps.contains(it) }

        if (availableSteps.isEmpty() && selectedSteps.size < 4) {
            Text("ไม่มีประสงค์คงเหลือ", color = TextSecondaryLight)
        } else {
            availableSteps.forEach { step ->
                Card(
                    colors = CardColors(containerColor = SurfaceSecondary, contentColor = TextPrimaryLight, disabledContainerColor = Color.Transparent, disabledContentColor = Color.Transparent),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clickable {
                            if (selectedSteps.size < 4) {
                                selectedSteps = selectedSteps + step
                            }
                        }
                ) {
                    Text(text = step, modifier = Modifier.padding(12.dp), fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (scoreAwarded != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = if (scoreAwarded == true) SuccessGreen.copy(alpha = 0.2f) else DangerRed.copy(alpha = 0.2f)),
                border = BorderStroke(1.dp, if (scoreAwarded == true) SuccessGreen else DangerRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (scoreAwarded == true) "ถูกต้องทั้งหมด! 🎉" else "ยังไม่ถูกต้องนะลองเรียงใหม่... ❌",
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryLight
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = xpMessage, fontSize = 12.sp, color = TextPrimaryLight, textAlign = TextAlign.Center)
                }
            }
        }

        Button(
            onClick = {
                if (selectedSteps.size < 4) {
                    xpMessage = "กรุณาเรียงลำดับให้ครบทั้ง 4 ขั้นตอนก่อนตรวจสอบ"
                    scoreAwarded = false
                } else {
                    // Check order matching sourceSteps
                    val matches = selectedSteps == sourceSteps
                    if (matches) {
                        scoreAwarded = true
                        xpMessage = "เยี่ยมยอด! ท่านเข้าใจโครงสร้างท่วงท่าลำดับได้เป็นอย่างดี ปลดล็อคคะแนน XP +50 สู่ระบบนักสู้"
                        onCompleteXp(50)
                    } else {
                        scoreAwarded = false
                        xpMessage = "ลำดับท่าทางบางส่วนสลับหมุนทิศทางไม่ตรงตามพระตำราดาบหลวงลักขณา ลองใหม่อีกครั้ง"
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = CrimsonSecondary),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("verify_sequence_button")
        ) {
            Text("ตรวจสอบท่วงท่า", fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
fun QuizSolverScreen(
    lesson: Lesson,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val allQuestions by viewModel.allQuizQuestions.collectAsState()
    val quizzes = remember(allQuestions, lesson.id) {
        allQuestions.filter { it.lessonId == lesson.id }
    }

    var currentIdx by remember { mutableStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<String?>(null) }
    var quizCompleted by remember { mutableStateOf(false) }
    var scoreCount by remember { mutableStateOf(0) }
    var hasAnsweredCurrentQuestion by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Back Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = GoldPrimary)
            }
            Text(text = "แบบทดสอบก่อน-หลังเรียน", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
            Spacer(modifier = Modifier.size(48.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (quizzes.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = GoldPrimary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("กำลังโหลดคำถามประจำบทเรียน...", color = TextSecondaryLight)
                }
            }
        } else if (quizCompleted) {
            // Summary Screen
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = BorderStroke(1.dp, GoldPrimary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "🏆 จบการทำคำถามทฤษฎี", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "ท่านได้คะแนนรวม", fontSize = 14.sp, color = TextSecondaryLight)
                    Text(text = "$scoreCount / ${quizzes.size}", fontSize = 44.sp, fontWeight = FontWeight.Black, color = GoldPrimary)
                    Text(text = "คะแนนคิดเป็นเปอร์เซ็นต์ความก้าวหน้า +${(scoreCount.getPercent(quizzes.size))}%", fontSize = 13.sp, color = SuccessGreen)

                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            viewModel.saveQuizScore(lesson.id, scoreCount, quizzes.size)
                            onBack()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonSecondary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("submit_score_back_button")
                    ) {
                        Text("บันทึกคะแนนสะสมพัฒนา", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        } else {
            // Active Question Display
            val activeQuiz = quizzes[currentIdx]

            // Question Box
            Text(
                text = "คำถามข้อที่ ${currentIdx + 1} จาก ${quizzes.size}",
                fontSize = 12.sp,
                color = GoldPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Text(
                    text = activeQuiz.question,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryLight,
                    modifier = Modifier.padding(16.dp)
                )
            }

            // Options Choice Cards A, B, C, D
            val options = listOf(
                "A" to activeQuiz.optionA,
                "B" to activeQuiz.optionB,
                "C" to activeQuiz.optionC,
                "D" to activeQuiz.optionD
            )

            options.forEach { (code, text) ->
                val isSelected = selectedAnswer == code
                val isCorrect = code == activeQuiz.correctAnswer
                val cardBorder = when {
                    hasAnsweredCurrentQuestion && isCorrect -> BorderStroke(2.dp, SuccessGreen)
                    hasAnsweredCurrentQuestion && isSelected && !isCorrect -> BorderStroke(2.dp, DangerRed)
                    isSelected -> BorderStroke(1.5.dp, GoldPrimary)
                    else -> BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
                }
                val cardColor = when {
                    hasAnsweredCurrentQuestion && isCorrect -> SuccessGreen.copy(alpha = 0.1f)
                    hasAnsweredCurrentQuestion && isSelected && !isCorrect -> DangerRed.copy(alpha = 0.1f)
                    else -> SurfaceDark
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    border = cardBorder,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clickable(enabled = !hasAnsweredCurrentQuestion) { selectedAnswer = code }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) GoldPrimary else SurfaceSecondary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = code,
                                color = if (isSelected) Color.Black else TextPrimaryLight,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = text, fontSize = 13.sp, color = TextPrimaryLight, modifier = Modifier.weight(1f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Explanation & Review Area if answered
            if (hasAnsweredCurrentQuestion) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceSecondary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (selectedAnswer == activeQuiz.correctAnswer) "💡 ถูกต้องกอบสุขวิทยา!" else "💡 ตอบผิดนะตัวเลือกดั่งนี้:",
                            fontWeight = FontWeight.Bold,
                            color = if (selectedAnswer == activeQuiz.correctAnswer) SuccessGreen else GoldPrimary,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = activeQuiz.explanation, fontSize = 12.sp, color = TextPrimaryLight)
                    }
                }
            }

            // Navigation quiz validation button
            Button(
                onClick = {
                    if (!hasAnsweredCurrentQuestion) {
                        if (selectedAnswer != null) {
                            hasAnsweredCurrentQuestion = true
                            if (selectedAnswer == activeQuiz.correctAnswer) {
                                scoreCount++
                            }
                        }
                    } else {
                        // Go next question
                        if (currentIdx < quizzes.size - 1) {
                            currentIdx++
                            selectedAnswer = null
                            hasAnsweredCurrentQuestion = false
                        } else {
                            quizCompleted = true
                        }
                    }
                },
                enabled = selectedAnswer != null,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonSecondary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("quiz_action_button")
            ) {
                Text(
                    text = if (!hasAnsweredCurrentQuestion) "ตรวจคำตอบ" else if (currentIdx < quizzes.size - 1) "คำถามถัดไป" else "เสร็จสิ้นทำประวัติศาสตร์",
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

private fun Int.getPercent(max: Int): Int {
    if (max == 0) return 0
    return (this.toFloat() / max.toFloat() * 100f).toInt()
}

@Composable
fun VideoSubmissionFormScreen(
    lesson: Lesson,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    var videoUrlInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }
    var successAlert by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = GoldPrimary)
            }
            Text(text = "ส่งลิงก์วิดีโอปฏิบัติของคุณ", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
            Spacer(modifier = Modifier.size(48.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.2f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "📘 ดันส่งผลงาน: ${lesson.title}", fontWeight = FontWeight.Bold, color = TextPrimaryLight, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "กรุณาแนบลิงก์คลิปจำลองส่งงาน (เช่น ลิงก์ YouTube เผยแพร่แล้ว หรือ Google Drive ลิงก์ที่เปิดสิทธิ์ใครก็ได้มีลิงก์เข้าถึงได้) เพื่อประมวลผล", fontSize = 11.sp, color = TextSecondaryLight)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = videoUrlInput,
            onValueChange = { videoUrlInput = it },
            placeholder = { Text("ระบุลิงก์วิดีโอ (e.g. https://youtu.be/...)", color = TextSecondaryLight) },
            leadingIcon = { Icon(Icons.Default.Link, contentDescription = "Link", tint = GoldPrimary) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimaryLight,
                unfocusedTextColor = TextPrimaryLight,
                focusedBorderColor = GoldPrimary,
                unfocusedBorderColor = Color.White.copy(alpha = 0.1f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .testTag("submit_video_url")
        )

        OutlinedTextField(
            value = noteInput,
            onValueChange = { noteInput = it },
            placeholder = { Text("ระบุข้อความประกอบ/คำปรึกษาฝากถึงครูผู้ประเมิน...", color = TextSecondaryLight) },
            leadingIcon = { Icon(Icons.Default.Notes, contentDescription = "Note", tint = GoldPrimary) },
            minLines = 4,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextPrimaryLight,
                unfocusedTextColor = TextPrimaryLight,
                focusedBorderColor = GoldPrimary,
                unfocusedBorderColor = Color.White.copy(alpha = 0.1f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
                .testTag("submit_video_note")
        )

        if (successAlert) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SuccessGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
            ) {
                Text(
                    text = "ส่งลิงก์ผลเรียนของครูท่านในชั้นเรียบร้อยแล้ว! สามารถรอปรับรูบิค",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(12.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        Button(
            onClick = {
                if (videoUrlInput.isNotEmpty()) {
                    viewModel.submitVideoPractice(lesson.id, lesson.title, videoUrlInput, noteInput) {
                        successAlert = true
                        videoUrlInput = ""
                        noteInput = ""
                    }
                }
            },
            enabled = videoUrlInput.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = CrimsonSecondary),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("submit_practice_video_final_button")
        ) {
            Text("ยืนยันการบันทึกส่ง", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun StudentSubmissionsTab(
    user: User,
    submissions: List<VideoSubmission>,
    viewModel: MainViewModel
) {
    val mySubmissions = submissions.filter { it.studentId == user.id }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = "📬 ประวัติส่งมอบท่วงท่าซ้อม", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldPrimary, modifier = Modifier.padding(bottom = 12.dp))

        if (mySubmissions.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.Inbox, contentDescription = "Inbox", tint = TextSecondaryLight, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "ยังไม่มีประวัติดันส่งผลงานปฏิบัติในระบบของคุณขณะนี้", color = TextSecondaryLight, fontSize = 13.sp)
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(mySubmissions) { sub ->
                    val isReviewed = sub.status == "reviewed"
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                        border = BorderStroke(1.dp, if (isReviewed) GoldPrimary.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.05f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = sub.lessonTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimaryLight)
                                Badge(
                                    containerColor = if (isReviewed) SuccessGreen else SurfaceSecondary,
                                    contentColor = Color.White
                                ) {
                                    Text(
                                        text = if (isReviewed) "ตรวจให้คะแนนแล้ว" else "รอลำดับการรีวิว",
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "ลิงก์วิดีโอ: ${sub.videoUrl}", fontSize = 11.sp, color = GoldPrimary)
                            Text(text = "ข้อความฝาก: ${sub.note.ifBlank { '-' }}", fontSize = 11.sp, color = TextSecondaryLight)

                            if (isReviewed) {
                                HorizontalDivider(color = Color.White.copy(alpha = 0.05f), modifier = Modifier.padding(vertical = 10.dp))
                                Text(text = "📊 การตัดคะแนนตามเกณฑ์รูบิค (5 ดาวเต็มต่อส่วน):", fontSize = 11.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Column {
                                        Text("ความถูกต้องของท่า: ${sub.rubScorePose}/5", fontSize = 10.sp, color = TextPrimaryLight)
                                        Text("จังหวะต่อเนื่อง: ${sub.rubScoreRhythm}/5", fontSize = 10.sp, color = TextPrimaryLight)
                                    }
                                    Column {
                                        Text("ความปลอดภัยร่วม: ${sub.rubScoreSafety}/5", fontSize = 10.sp, color = TextPrimaryLight)
                                        Text("บุคลิกภาพความมั่นใจ: ${sub.rubScoreOverall}/5", fontSize = 10.sp, color = TextPrimaryLight)
                                    }
                                }
                                Text(
                                    text = "คะแนนปฏิบัติรวม: ${sub.totalScore} / ${sub.maxScore}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GoldPrimary,
                                    modifier = Modifier.padding(top = 10.dp)
                                )
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = SurfaceSecondary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp)
                                ) {
                                    Text(
                                        text = "👨‍🏫 คำติแนะนำครู: \"${sub.feedbackText}\"",
                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                        fontSize = 11.sp,
                                        color = TextPrimaryLight,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LeaderboardTab(viewModel: MainViewModel) {
    val ranking by viewModel.leaderboard.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = "🏆 ตารางทำคะแนนฝีมือรวม (Leaderboard)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldPrimary, modifier = Modifier.padding(bottom = 12.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(ranking.filter { it.role == "student" }.sortedByDescending { it.xp }) { student ->
                val index = ranking.filter { it.role == "student" }.sortedByDescending { it.xp }.indexOf(student) + 1
                val medal = when (index) {
                    1 -> "🥇 "
                    2 -> "🥈 "
                    3 -> "🥉 "
                    else -> "$index "
                }
                Card(
                    colors = CardColors(containerColor = SurfaceDark, contentColor = TextPrimaryLight, disabledContainerColor = Color.Transparent, disabledContentColor = Color.Transparent),
                    border = BorderStroke(1.dp, if (index <= 3) GoldPrimary.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = medal, fontSize = 15.sp, fontWeight = FontWeight.Black, color = GoldPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(text = student.fullName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(text = "Level ${student.level}", fontSize = 10.sp, color = TextSecondaryLight)
                            }
                        }
                        Text(text = "${student.xp} XP", fontWeight = FontWeight.Bold, color = GoldPrimary, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun StudentFeedbackChatTab(viewModel: MainViewModel) {
    val messages by viewModel.allMessages.collectAsState()
    var inputChat by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = "💬 ข้อความแชทตรงปรึกษากับอาจารย์ผู้ดูแล", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldPrimary, modifier = Modifier.padding(bottom = 6.dp))
        Text(text = "สามารถส่งข้อสงสัยหรือแนวรำที่ติดลอยเพื่อให้อาจารย์มาช่วยตอบกระดานเสวนา", fontSize = 11.sp, color = TextSecondaryLight, modifier = Modifier.padding(bottom = 12.dp))

        // Chats History Box
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { msg ->
                    val isTeacher = msg.senderRole == "instructor"
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isTeacher) Alignment.Start else Alignment.End
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isTeacher) SurfaceSecondary else CrimsonSecondary.copy(alpha = 0.5f)
                            ),
                            border = BorderStroke(1.dp, if (isTeacher) GoldPrimary.copy(alpha = 0.3f) else Color.Transparent)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(text = msg.senderName, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
                                Text(text = msg.messageText, fontSize = 12.sp, color = TextPrimaryLight)
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputChat,
                onValueChange = { inputChat = it },
                placeholder = { Text("พิมพ์คุยกับอาจารย์ผู้ฝึก...", color = TextSecondaryLight, fontSize = 12.sp) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimaryLight,
                    unfocusedTextColor = TextPrimaryLight,
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f)
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field")
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (inputChat.isNotBlank()) {
                        viewModel.sendMessage(inputChat)
                        inputChat = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(CrimsonSecondary)
            ) {
                Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = Color.White)
            }
        }
    }
}
