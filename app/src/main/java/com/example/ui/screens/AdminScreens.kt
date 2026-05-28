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
import com.example.data.model.LogEntry
import com.example.data.model.User
import com.example.ui.MainViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminDashboardScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val user by viewModel.currentUser.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val logs by viewModel.allLogs.collectAsState()

    var activeTab by remember { mutableStateOf("users") }
    val u = user ?: return

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateDarkBg)
    ) {
        // Admin Header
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
                        Text(text = "ผู้ดูแลระบบดูแล (Admin Management)", fontSize = 11.sp, color = GoldPrimary, fontWeight = FontWeight.Bold)
                        Text(text = u.fullName, fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                    IconButton(onClick = { viewModel.logout() }) {
                        Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "", tint = Color.White)
                    }
                }
            }
        }

        // Body Router
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (activeTab) {
                "users" -> AdminUsersTab(
                    users = allUsers,
                    onToggleStatus = { viewModel.toggleUserStatus(it) },
                    onChangeRole = { userRef, role -> viewModel.changeUserRole(userRef, role) },
                    onResetPass = { userRef, pass -> viewModel.resetUserPassword(userRef, pass) }
                )
                "logs" -> AdminLogsTab(logs = logs)
                "tools" -> AdminToolsTab(viewModel = viewModel)
            }
        }

        // Admin Bottom tab bar
        NavigationBar(
            containerColor = SurfaceDark,
            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            NavigationBarItem(
                selected = activeTab == "users",
                onClick = { activeTab = "users" },
                label = { Text("จัดการผู้ใช้", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.People, contentDescription = "") },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.Black,
                    selectedTextColor = GoldPrimary,
                    indicatorColor = GoldPrimary,
                    unselectedIconColor = TextSecondaryLight,
                    unselectedTextColor = TextSecondaryLight
                )
            )
            NavigationBarItem(
                selected = activeTab == "logs",
                onClick = { activeTab = "logs" },
                label = { Text("ประวัติใช้งาน", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.ReceiptLong, contentDescription = "") },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.Black,
                    selectedTextColor = GoldPrimary,
                    indicatorColor = GoldPrimary,
                    unselectedIconColor = TextSecondaryLight,
                    unselectedTextColor = TextSecondaryLight
                )
            )
            NavigationBarItem(
                selected = activeTab == "tools",
                onClick = { activeTab = "tools" },
                label = { Text("เครื่องมือซ่อม", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.BuildCircle, contentDescription = "") },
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

@Composable
fun AdminUsersTab(
    users: List<User>,
    onToggleStatus: (User) -> Unit,
    onChangeRole: (User, String) -> Unit,
    onResetPass: (User, String) -> Unit
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = "👤 รายชื่อผู้ใช้ทั้งหมดในระบบ", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldPrimary, modifier = Modifier.padding(bottom = 12.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(users) { u ->
                val isActive = u.status == "active"
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    border = BorderStroke(1.dp, if (isActive) Color.White.copy(alpha = 0.05f) else DangerRed.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = u.fullName, fontWeight = FontWeight.Bold, color = TextPrimaryLight, fontSize = 14.sp)
                                Text(text = "รหัสไอดี: ${u.id} • บทบาท: ${u.role.uppercase()}", fontSize = 11.sp, color = GoldPrimary)
                                Text(text = "สหัสผ่าน: ${u.passwordHash}", fontSize = 10.sp, color = TextSecondaryLight)
                            }
                            Badge(
                                containerColor = if (isActive) SuccessGreen else DangerRed,
                                contentColor = Color.White
                            ) {
                                Text(text = if (isActive) "ใช้งานอยู่" else "โดนระงับ", fontSize = 9.sp, modifier = Modifier.padding(horizontal = 4.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Controls Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Toggle active
                            Button(
                                onClick = { onToggleStatus(u) },
                                colors = ButtonDefaults.buttonColors(containerColor = if (isActive) DangerRed else SuccessGreen),
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.weight(1f).height(32.dp).testTag("toggle_status_button_${u.id}")
                            ) {
                                Text(if (isActive) "ระงับสิทธิ์" else "เปิดสิทธิ์", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }

                            // Change role to Student/Instructor toggle
                            Button(
                                onClick = {
                                    val nextRole = when (u.role) {
                                        "student" -> "instructor"
                                        "instructor" -> "admin"
                                        else -> "student"
                                    }
                                    onChangeRole(u, nextRole)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SurfaceSecondary),
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.weight(1f).height(32.dp)
                            ) {
                                Text("สลับบทบาท (${u.role})", fontSize = 10.sp, color = TextPrimaryLight)
                            }

                            // Reset password default
                            Button(
                                onClick = {
                                    onResetPass(u, "123456")
                                    Toast.makeText(context, "รีเซ็ตรหัสผ่านผู้เรียน ${u.fullName} เป็น '123456' แล้ว", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SurfaceSecondary),
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.weight(1f).height(32.dp)
                            ) {
                                Text("รีเซ็ต (123456)", fontSize = 10.sp, color = TextPrimaryLight)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminLogsTab(logs: List<LogEntry>) {
    val sdf = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = "📃 ล็อกจราจรประวัติผู้ใช้ (System Audit Logs)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldPrimary, modifier = Modifier.padding(bottom = 12.dp))

        if (logs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "ไม่มีประวัติล็อกระบบขณะนี้", color = TextSecondaryLight)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(logs) { log ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "ผู้ดำเนินการ: ${log.user}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoldPrimary)
                                Text(text = sdf.format(Date(log.timestamp)), fontSize = 9.sp, color = TextSecondaryLight)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = log.action, fontSize = 12.sp, color = TextPrimaryLight)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminToolsTab(viewModel: MainViewModel) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.SettingsSuggest,
            contentDescription = "DB System Repair",
            tint = GoldPrimary,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "แอดมินออปชัน / ซ่อมรหัสผ่านศึกษา",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = GoldPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = "หากบัญชีนักศึกษาหรืออาจารย์ผู้ตรวจเกิดรหัสระงับหรือไอดีหาย สามารถคืนชีพความพร้อมใช้งานพื้นฐาน (Admin, Teacher, Student) ทันทีหลังสัมผัสตรงนี้",
            fontSize = 12.sp,
            color = TextSecondaryLight,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        Button(
            onClick = {
                viewModel.repairLoginSystem()
                Toast.makeText(context, "ซ่อมสถานะผู้ใช้และรีบูตระบบฐานข้อมูลสัมฤทธิ์!", Toast.LENGTH_LONG).show()
            },
            colors = ButtonDefaults.buttonColors(containerColor = CrimsonSecondary),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .height(48.dp)
                .testTag("repair_system_login_button")
        ) {
            Text("ดำเนินการซ่อมระบบบัญชีล็อกอิน", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}
