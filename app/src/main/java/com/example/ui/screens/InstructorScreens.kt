package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.MainViewModel
import com.example.ui.theme.*

@Composable
fun InstructorDashboardScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val user by viewModel.currentUser.collectAsState()
    val lessons by viewModel.allLessons.collectAsState()
    val submissions by viewModel.allSubmissions.collectAsState()
    val announcements by viewModel.allAnnouncements.collectAsState()

    var activeTab by remember { mutableStateOf("dashboard") }
    var selectedSubmissionForGrading by remember { mutableStateOf<VideoSubmission?>(null) }

    val u = user ?: return

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateDarkBg)
    ) {
        // Teacher Banner Header
        Card(
            colors = CardDefaults.cardColors(containerColor = CrimsonSecondary),
            shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "ผู้ฝึกสอนอาจารย์ผู้เชี่ยวชาญ", fontSize = 12.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                        Text(text = u.fullName, fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                    IconButton(onClick = { viewModel.logout() }) {
                        Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Logout", tint = Color.White)
                    }
                }
            }
        }

        // Active Tabs Content Router
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (selectedSubmissionForGrading != null) {
                RubricGradingScreen(
                    submission = selectedSubmissionForGrading!!,
                    onBack = { selectedSubmissionForGrading = null },
                    onComplete = { pose, rhythm, safety, overall, comment ->
                        viewModel.gradePracticeSubmission(selectedSubmissionForGrading!!, pose, rhythm, safety, overall, comment)
                        selectedSubmissionForGrading = null
                    }
                )
            } else {
                when (activeTab) {
                    "dashboard" -> InstructorOverviewTab(
                        lessons = lessons,
                        submissions = submissions,
                        onGoToGrade = { activeTab = "grading" }
                    )
                    "lessons" -> LessonManagementTab(
                        lessons = lessons,
                        onCreateLesson = { t, c, diff, det, u, doc ->
                            viewModel.createLesson(t, c, diff, det, u, doc)
                        },
                        onDeleteLesson = { viewModel.deleteLesson(it) }
                    )
                    "grading" -> VideoGradingTab(
                        submissions = submissions,
                        onSelectGrade = { selectedSubmissionForGrading = it }
                    )
                    "announcements" -> InstructorAnnouncementsTab(
                        announcements = announcements,
                        onPost = { t, c -> viewModel.postAnnouncement(t, c, false) },
                        onRemove = { viewModel.removeAnnouncement(it) }
                    )
                    "export" -> InstructorExportTab(
                        viewModel = viewModel
                    )
                }
            }
        }

        // Teacher Bottom Tabs
        if (selectedSubmissionForGrading == null) {
            NavigationBar(
                containerColor = SurfaceDark,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                NavigationBarItem(
                    selected = activeTab == "dashboard",
                    onClick = { activeTab = "dashboard" },
                    label = { Text("ภาพรวม", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.Analytics, contentDescription = "Dashboard") },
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
                    label = { Text("คลังบทเรียน", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.EditNote, contentDescription = "Lessons") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = GoldPrimary,
                        indicatorColor = GoldPrimary,
                        unselectedIconColor = TextSecondaryLight,
                        unselectedTextColor = TextSecondaryLight
                    )
                )
                NavigationBarItem(
                    selected = activeTab == "grading",
                    onClick = { activeTab = "grading" },
                    label = { Text("ตรวจงานวิดีโอ", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.RateReview, contentDescription = "Grading") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = GoldPrimary,
                        indicatorColor = GoldPrimary,
                        unselectedIconColor = TextSecondaryLight,
                        unselectedTextColor = TextSecondaryLight
                    )
                )
                NavigationBarItem(
                    selected = activeTab == "announcements",
                    onClick = { activeTab = "announcements" },
                    label = { Text("ลงประกาศ", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.Campaign, contentDescription = "Post") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = GoldPrimary,
                        indicatorColor = GoldPrimary,
                        unselectedIconColor = TextSecondaryLight,
                        unselectedTextColor = TextSecondaryLight
                    )
                )
                NavigationBarItem(
                    selected = activeTab == "export",
                    onClick = { activeTab = "export" },
                    label = { Text("ส่งออกรายงาน", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.IosShare, contentDescription = "Export") },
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
fun InstructorOverviewTab(
    lessons: List<Lesson>,
    submissions: List<VideoSubmission>,
    onGoToGrade: () -> Unit
) {
    val scrollState = rememberScrollState()
    val pendingCount = submissions.count { it.status == "submitted" }
    val reviewedCount = submissions.count { it.status == "reviewed" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        Text(text = "📊 สรุปรายงานประจำห้องสตรีม", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldPrimary, modifier = Modifier.padding(bottom = 12.dp))

        // Grid highlight counts
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                modifier = Modifier
                    .weight(1f)
                    .height(110.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text("บทเรียนทั้งหมด", fontSize = 11.sp, color = TextSecondaryLight)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("${lessons.size} บทเรียน", fontSize = 24.sp, fontWeight = FontWeight.Black, color = GoldPrimary)
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                modifier = Modifier
                    .weight(1f)
                    .height(110.dp)
                    .clickable { onGoToGrade() }
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text("งานค้างรอตรวจ", fontSize = 11.sp, color = TextSecondaryLight)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("$pendingCount คลิป", fontSize = 24.sp, fontWeight = FontWeight.Black, color = FlameOrange)
                    Text("คลิกเพื่อตรวจงาน", fontSize = 9.sp, color = GoldPrimary)
                }
            }
        }

        // Subsections
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "ตารางรายงานตรวจสำเร็จ", fontWeight = FontWeight.Bold, color = GoldPrimary, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("ประเมินเสร็จสิ้นแล้ว", fontSize = 12.sp, color = TextPrimaryLight)
                    Text("$reviewedCount ซ้อมปฏิบัติ", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = SuccessGreen)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("เปอร์เซ็นต์การเคลียร์คิว", fontSize = 12.sp, color = TextPrimaryLight)
                    val percent = if (submissions.isEmpty()) 0 else (reviewedCount * 100 / submissions.size)
                    Text("$percent%", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = GoldPrimary)
                }
            }
        }

        // Quick overview tip
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceSecondary),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Info, contentDescription = "", tint = GoldPrimary)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "เคล็ดการรักษาวิชา: ดาบกระบี่กระบองรุกรับขึ้นอยู่กับกำลังข้อมือเป็นหลัก นักศึกษาที่ส่งปฏิบัติควรมีการยกพงเหยียบปลายหวายที่ถูกสัดส่วน",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimaryLight,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun LessonManagementTab(
    lessons: List<Lesson>,
    onCreateLesson: (String, String, String, String, String, String) -> Unit,
    onDeleteLesson: (Lesson) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("ท่าพื้นฐาน") }
    var difficulty by remember { mutableStateOf("ปานกลาง") }
    var details by remember { mutableStateOf("") }
    var videoUrl by remember { mutableStateOf("") }
    var docUrl by remember { mutableStateOf("") }

    var expandedForm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "⚔️ จัดการบัญญัติบทเรียน", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
            Button(
                onClick = { expandedForm = !expandedForm },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonSecondary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(if (expandedForm) "ปิดฟอร์ม" else "เพิ่มบทเรียนใหม่", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (expandedForm) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .verticalScroll(rememberScrollState())
                    .weight(1f)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("ชื่อบทเรียนดาบกระบอง", color = TextSecondaryLight) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimaryLight, focusedBorderColor = GoldPrimary),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("หมวดหมู่ (e.g. ท่าพื้นฐาน / ประวัติ / ไหว้ครู)", color = TextSecondaryLight) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimaryLight, focusedBorderColor = GoldPrimary),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = difficulty,
                        onValueChange = { difficulty = it },
                        label = { Text("ระดับความยาก (ง่าย / ปานกลาง / ยาก)", color = TextSecondaryLight) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimaryLight, focusedBorderColor = GoldPrimary),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it },
                        label = { Text("รายละเอียดท่วงท่าและทิวทัศน์ฝึกซ้อม", color = TextSecondaryLight) },
                        minLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimaryLight, focusedBorderColor = GoldPrimary),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = videoUrl,
                        onValueChange = { videoUrl = it },
                        label = { Text("ลิงก์ URL วิดีโอสอน YouTube", color = TextSecondaryLight) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimaryLight, focusedBorderColor = GoldPrimary),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = docUrl,
                        onValueChange = { docUrl = it },
                        label = { Text("คลังแนบเอกสาร PDF (ถ้ามี)", color = TextSecondaryLight) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimaryLight, focusedBorderColor = GoldPrimary),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            if (title.isNotBlank() && details.isNotBlank() && videoUrl.isNotBlank()) {
                                onCreateLesson(title, category, difficulty, details, videoUrl, docUrl)
                                title = ""
                                details = ""
                                videoUrl = ""
                                docUrl = ""
                                expandedForm = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(44.dp)
                    ) {
                        Text("บันทึกเผยแพร่วิชาเรียน", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            // Lesson catalog list representation
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize().weight(1f)
            ) {
                items(lessons) { lesson ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = lesson.title, fontWeight = FontWeight.Bold, color = TextPrimaryLight, fontSize = 14.sp)
                                Text(text = "หมวด: ${lesson.category} • ความยาก: ${lesson.difficulty}", fontSize = 11.sp, color = GoldPrimary)
                            }
                            IconButton(onClick = { onDeleteLesson(lesson) }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = DangerRed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VideoGradingTab(
    submissions: List<VideoSubmission>,
    onSelectGrade: (VideoSubmission) -> Unit
) {
    var filterReviewed by remember { mutableStateOf(false) }
    val filtered = submissions.filter {
        if (filterReviewed) it.status == "reviewed" else it.status == "submitted"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "🎥 ประเมินทักษะปฏิบัติวิดีโอมอบ", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
            
            // Filter switch
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "ที่ตรวจแล้ว", fontSize = 11.sp, color = TextSecondaryLight)
                Switch(
                    checked = filterReviewed,
                    onCheckedChange = { filterReviewed = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = GoldPrimary, checkedTrackColor = CrimsonSecondary)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "ไม่มีวิดีโอฝึกซ้อมปฏิบัติคงเหลือในหมวดหมู่นี้", color = TextSecondaryLight)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered) { sub ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectGrade(sub) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "นศ. ${sub.studentName}", fontWeight = FontWeight.Bold, color = TextPrimaryLight, fontSize = 14.sp)
                                Text(text = "รหัส: ${sub.studentId}", fontSize = 11.sp, color = TextSecondaryLight)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "วิชา: ${sub.lessonTitle}", fontSize = 11.sp, color = GoldPrimary)
                            Text(text = "ข้อความฝาก: ${sub.note}", fontSize = 11.sp, color = TextSecondaryLight)

                            if (sub.status == "reviewed") {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(text = "คะแนนประเมินได้แล้ว: ${sub.totalScore} / 20", fontWeight = FontWeight.Bold, color = SuccessGreen, fontSize = 12.sp)
                            } else {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(FlameOrange)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("คลิกเพื่อเกณฑ์รูบิค", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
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
fun RubricGradingScreen(
    submission: VideoSubmission,
    onBack: () -> Unit,
    onComplete: (Int, Int, Int, Int, String) -> Unit
) {
    var scorePose by remember { mutableFloatStateOf(3f) }
    var scoreRhythm by remember { mutableFloatStateOf(3f) }
    var scoreSafety by remember { mutableFloatStateOf(3f) }
    var scoreOverall by remember { mutableFloatStateOf(3f) }
    var comments by remember { mutableStateOf("") }

    val totalRubric = scorePose.toInt() + scoreRhythm.toInt() + scoreSafety.toInt() + scoreOverall.toInt()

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
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "", tint = GoldPrimary)
            }
            Text(text = "ตัดเกรดการปฏิบัติ: Rubrics", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = GoldPrimary)
            Spacer(modifier = Modifier.size(48.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Student homework info banner
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(text = "นักศึกษา: ${submission.studentName} (${submission.studentId})", fontWeight = FontWeight.Bold, color = TextPrimaryLight, fontSize = 14.sp)
                Text(text = "หัวข้อสอน: ${submission.lessonTitle}", fontSize = 11.sp, color = GoldPrimary)
                Text(text = "ลิงก์ประกอบผล: ${submission.videoUrl}", fontSize = 11.sp, color = TextSecondaryLight)
                Text(text = "ฝากถาม: \"${submission.note}\"", fontSize = 11.sp, color = TextSecondaryLight)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Slide 1: Form Accuracy
        Text(text = "1) ความถูกต้องของแม่ท่าคุมรำเฆม (Pose Form): ${scorePose.toInt()} / 5 ดาว", fontSize = 11.sp, color = GoldPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
        Slider(
            value = scorePose,
            onValueChange = { scorePose = it },
            valueRange = 1f..5f,
            steps = 3,
            colors = SliderDefaults.colors(activeTrackColor = GoldPrimary, thumbColor = GoldPrimary),
            modifier = Modifier.fillMaxWidth()
        )

        // Slide 2: Rhythm & Fluidity
        Text(text = "2) จังหวะเคลื่อนไหวและความต่อเนื่อง (Rhythm Fluidity): ${scoreRhythm.toInt()} / 5 ดาว", fontSize = 11.sp, color = GoldPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
        Slider(
            value = scoreRhythm,
            onValueChange = { scoreRhythm = it },
            valueRange = 1f..5f,
            steps = 3,
            colors = SliderDefaults.colors(activeTrackColor = GoldPrimary, thumbColor = GoldPrimary),
            modifier = Modifier.fillMaxWidth()
        )

        // Slide 3: Safety Control
        Text(text = "3) ความปลอดภัยในการยั้งระยะอาวุธ (Safety Control): ${scoreSafety.toInt()} / 5 ดาว", fontSize = 11.sp, color = GoldPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
        Slider(
            value = scoreSafety,
            onValueChange = { scoreSafety = it },
            valueRange = 1f..5f,
            steps = 3,
            colors = SliderDefaults.colors(activeTrackColor = GoldPrimary, thumbColor = GoldPrimary),
            modifier = Modifier.fillMaxWidth()
        )

        // Slide 4: Overall Focus
        Text(text = "4) บุคลิกภาพ ความแข็งแกร่ง และสมาธิตามตำรา (Focus & Intent): ${scoreOverall.toInt()} / 5 ดาว", fontSize = 11.sp, color = GoldPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))
        Slider(
            value = scoreOverall,
            onValueChange = { scoreOverall = it },
            valueRange = 1f..5f,
            steps = 3,
            colors = SliderDefaults.colors(activeTrackColor = GoldPrimary, thumbColor = GoldPrimary),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Total score calculation display
        Text(
            text = "คะแนนประเมินเบื้องต้น: $totalRubric / 20",
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = GoldPrimary
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = comments,
            onValueChange = { comments = it },
            placeholder = { Text("กรอกคำติแนะวิเคราะห์ข้อบกพร่องให้นักศึกษา เช่น 'ปรับระดับกระบอกดาบระชับรักเร้ขึ้นอีกหน่อย'", color = TextSecondaryLight, fontSize = 12.sp) },
            minLines = 3,
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimaryLight, focusedBorderColor = GoldPrimary),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
                .testTag("grading_comment_field")
        )

        Button(
            onClick = {
                onComplete(
                    scorePose.toInt(),
                    scoreRhythm.toInt(),
                    scoreSafety.toInt(),
                    scoreOverall.toInt(),
                    comments
                )
            },
            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("confirm_grading_button")
        ) {
            Text("บันทึกตัดคะแนนและรีวิว", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun InstructorAnnouncementsTab(
    announcements: List<Announcement>,
    onPost: (String, String) -> Unit,
    onRemove: (Announcement) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = "📢 ลงข่าวสารรายวิชากระบี่กระบอง", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
        Spacer(modifier = Modifier.height(10.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("เขียนข้อความกระจายข่าวสารผู้เรียน:", fontSize = 12.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("หัวข้อประกาศ (เช่น กำหนดการสอบปฏิบัติกลางภาค)", color = TextSecondaryLight, fontSize = 12.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimaryLight, focusedBorderColor = GoldPrimary),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    placeholder = { Text("รายละเอียดความสำคัญการแจ้งเตือน...", color = TextSecondaryLight, fontSize = 12.sp) },
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = TextPrimaryLight, focusedBorderColor = GoldPrimary),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        if (title.isNotBlank() && content.isNotBlank()) {
                            onPost(title, content)
                            title = ""
                            content = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonSecondary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("เผยแพร่ข่าวคราวถึงผู้เรียน", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize().weight(1f)
        ) {
            items(announcements.filter { !it.isGlobal }) { ann ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = ann.title, fontWeight = FontWeight.Bold, color = TextPrimaryLight, fontSize = 13.sp)
                            Text(text = ann.content, fontSize = 11.sp, color = TextSecondaryLight)
                        }
                        IconButton(onClick = { onRemove(ann) }) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "", tint = DangerRed)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InstructorExportTab(
    viewModel: MainViewModel
) {
    val context = LocalContext.current
    val users by viewModel.allUsers.collectAsState()
    val submissions by viewModel.allSubmissions.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Download,
            contentDescription = "Download CSV",
            tint = GoldPrimary,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "ระบบส่งออกรายงานเกรดผ่านคลังชีต",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = GoldPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = "ดาวน์โหลดรายงานจัดโครงสร้างตาราง CSV สู่ระบบควบคุมข้อมูลนักศึกษาตามเงื่อนไขเพื่อความสะดวก",
            fontSize = 12.sp,
            color = TextSecondaryLight,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(text = "📊 ข้อมูลคงในระบบที่เตรียมส่งออก:", fontWeight = FontWeight.Bold, color = TextPrimaryLight, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "- รายชื่อนักศึกษากระบี่กระบอง: ${users.count { it.role == "student" }} คน", fontSize = 11.sp, color = TextSecondaryLight)
                Text(text = "- แฟ้มบันทึกข้อมูลคลิปซ้อมปฏิบัติ: ${submissions.size} วิดเจ็ต", fontSize = 11.sp, color = TextSecondaryLight)
            }
        }

        Button(
            onClick = {
                // Mock direct CSV write trigger as per specs
                Toast.makeText(context, "ส่งออกไฟล์รายงาน Krabi_Class_Report.csv สำเร็จ!", Toast.LENGTH_LONG).show()
                viewModel.syncWithGoogleSheets()
            },
            colors = ButtonDefaults.buttonColors(containerColor = CrimsonSecondary),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("download_csv_button")
        ) {
            Text("ส่งออกข้อมูลเป็น CSV (.csv)", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}
