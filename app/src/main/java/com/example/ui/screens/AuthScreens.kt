package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.theme.*

@Composable
fun AuthMainScreen(
    viewModel: MainViewModel,
    onLoginSuccess: (String) -> Unit
) {
    var isNewUser by remember { mutableStateOf(false) }
    var showOnboarding by remember { mutableStateOf(true) }

    if (showOnboarding) {
        OnboardingScreen(onDismiss = { showOnboarding = false })
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(SlateDarkBg, CrimsonSecondary.copy(alpha = 0.2f))
                    )
                )
        ) {
            if (isNewUser) {
                RegisterScreen(
                    viewModel = viewModel,
                    onBackToLogin = { isNewUser = false },
                    onRegisterSuccess = { role -> onLoginSuccess(role) }
                )
            } else {
                LoginScreen(
                    viewModel = viewModel,
                    onGoToRegister = { isNewUser = true },
                    onLoginSuccess = { role -> onLoginSuccess(role) }
                )
            }
        }
    }
}

@Composable
fun OnboardingScreen(onDismiss: () -> Unit) {
    var step by remember { mutableStateOf(1) }
    val scrollState = rememberScrollState()

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("onboarding_screen"),
        color = SlateDarkBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Logo Accents
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Sports,
                    contentDescription = "Martial Arts Icon",
                    tint = GoldPrimary,
                    modifier = Modifier.size(72.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "กระบี่กระบองไทย",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Krabi-Krabong Learning Platform",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Light,
                    color = TextSecondaryLight,
                    textAlign = TextAlign.Center
                )
            }

            // Body Card
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedContent(
                        targetState = step,
                        label = "OnboardingContent"
                    ) { currentStep ->
                        when (currentStep) {
                            1 -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "สืบสานภูมิพรรณไทย ⚔️",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = GoldPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "เรียนรู้ศิลปะป้องกันตัวโบราณด้วยระบบเทคโนโลยีทันสมัย ครอบคลุมตั้งแต่องค์ความรู้พื้นฐาน ท่ารุก ท่ารับ จนถึงการไหว้ครูเทพพนม",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimaryLight,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 22.sp
                                )
                            }
                            2 -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "ส่งวิดีโอประเมินด้วยระบบเกณฑ์รูบิค 📊",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = GoldPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "นักศึกษาสามารถอัดคลิปการซ้อมและส่งลิงก์เพื่อให้ผู้สอนวิเคราะห์และตัดเกรดผ่านรูบิคในแอป ได้รับคำแนะนำและข้อแก้ไขเพื่อยกระดับทักษะท่วงท่าแบบตัวต่อตัว",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimaryLight,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 22.sp
                                )
                            }
                            else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "สะสมความสำเร็จและ XP 🏆",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = GoldPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "เก็บคะแนนประสบการณ์ (XP) สะสมเหรียญตราเกียรติยศ (Badges) ไต่ระดับขึ้นเป็นยอดฝีมือกระบี่กระบองประจำสถาบันชั้นนำ",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimaryLight,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 22.sp
                                )
                            }
                        }
                    }
                }
            }

            // Controllers & Button Drawer
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 20.dp)
            ) {
                // Stepper Row indicator
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    repeat(3) { i ->
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .size(width = if (step == i + 1) 24.dp else 8.dp, height = 8.dp)
                                .clip(CircleShape)
                                .background(if (step == i + 1) GoldPrimary else SurfaceSecondary)
                        )
                    }
                }

                Button(
                    onClick = {
                        if (step < 3) step++ else onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonSecondary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("onboarding_next_button")
                ) {
                    Text(
                        text = if (step < 3) "ถัดไป" else "เริ่มต้นใช้งานวิชาเรียน",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                }

                if (step < 3) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Text("ข้ามศึกษา", color = TextSecondaryLight)
                    }
                }
            }
        }
    }
}

@Composable
fun LoginScreen(
    viewModel: MainViewModel,
    onGoToRegister: () -> Unit,
    onLoginSuccess: (String) -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loginErrorMsg by remember { mutableStateOf<String?>(null) }
    
    val loginErrorState by viewModel.loginError.collectAsState()
    val scrollState = rememberScrollState()

    LaunchedEffect(loginErrorState) {
        loginErrorMsg = loginErrorState
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Identity Header
        Icon(
            imageVector = Icons.Default.Sports,
            contentDescription = "App Logo",
            tint = GoldPrimary,
            modifier = Modifier.size(64.dp)
        )
        Text(
            text = "เข้าสู่ระบบการเรียนศึกษา",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = GoldPrimary,
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(
            text = "วิชากระบี่กระบอง (Krabi-Krabong)",
            fontSize = 14.sp,
            color = TextSecondaryLight,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Login Panel Card
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                // Username field
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("ชื่อผู้ใช้ / รหัสนักศึกษา", color = TextSecondaryLight) },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = "User", tint = GoldPrimary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimaryLight,
                        unfocusedTextColor = TextPrimaryLight,
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        cursorColor = GoldPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("username_input")
                )
                
                Spacer(modifier = Modifier.height(16.dp))

                // Password field
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("รหัสผ่าน", color = TextSecondaryLight) },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = GoldPrimary) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimaryLight,
                        unfocusedTextColor = TextPrimaryLight,
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        cursorColor = GoldPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_input")
                )

                if (loginErrorMsg != null) {
                    Text(
                        text = loginErrorMsg!!,
                        color = DangerRed,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action Login Button
                Button(
                    onClick = {
                        loginErrorMsg = null
                        viewModel.login(username, password) { role ->
                            onLoginSuccess(role)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonSecondary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("login_button")
                ) {
                    Text("เข้าสู่ระบบ", fontWeight = FontWeight.Bold, color = Color.White)
                }

                // Register Navigation Redirect
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ยังไม่มีรหัสวิชาเรียนใช่ไหม?", color = TextSecondaryLight, fontSize = 13.sp)
                    TextButton(onClick = onGoToRegister) {
                        Text("สมัครสมาชิกใหม่", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Bypass Buttons for Fast Evaluation
        Text(
            text = "⚡ ข้ามด่านเข้าระบบเพื่อตรวจประเมินผล (Instant Roles Logging)",
            fontSize = 12.sp,
            color = GoldPrimary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    username = "student"
                    password = "student"
                    viewModel.login("student", "student") { role -> onLoginSuccess(role) }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SurfaceSecondary),
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("quick_student_login")
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🙋 ผู้เรียน", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimaryLight)
                    Text("(student)", fontSize = 9.sp, color = TextSecondaryLight)
                }
            }

            Button(
                onClick = {
                    username = "teacher"
                    password = "teacher"
                    viewModel.login("teacher", "teacher") { role -> onLoginSuccess(role) }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SurfaceSecondary),
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("quick_instructor_login")
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("👨‍🏫 ผู้สอน", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
                    Text("(teacher)", fontSize = 9.sp, color = TextSecondaryLight)
                }
            }

            Button(
                onClick = {
                    username = "admin"
                    password = "admin"
                    viewModel.login("admin", "admin") { role -> onLoginSuccess(role) }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SurfaceSecondary),
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("quick_admin_login")
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🛠️ แอดมิน", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
                    Text("(admin)", fontSize = 9.sp, color = TextSecondaryLight)
                }
            }
        }
    }
}

@Composable
fun RegisterScreen(
    viewModel: MainViewModel,
    onBackToLogin: () -> Unit,
    onRegisterSuccess: (String) -> Unit
) {
    var studentId by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    
    var localErrorMsg by remember { mutableStateOf<String?>(null) }
    val loginErrorState by viewModel.loginError.collectAsState()
    val scrollState = rememberScrollState()

    LaunchedEffect(loginErrorState) {
        if (loginErrorState != null) {
            localErrorMsg = loginErrorState
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(
            onClick = onBackToLogin,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(bottom = 8.dp)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = GoldPrimary)
        }

        Text(
            text = "ลงทะเบียนศึกษาใหม่ 📝",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = GoldPrimary,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDark),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = studentId,
                    onValueChange = { studentId = it },
                    label = { Text("รหัสประจำตัวนักศึกษา (Student ID)", color = TextSecondaryLight) },
                    leadingIcon = { Icon(Icons.Default.Badge, contentDescription = "ID", tint = GoldPrimary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimaryLight,
                        unfocusedTextColor = TextPrimaryLight,
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("ชื่อผู้ใช้ล็อกอิน (Username)", color = TextSecondaryLight) },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = "User", tint = GoldPrimary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimaryLight,
                        unfocusedTextColor = TextPrimaryLight,
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = pass,
                    onValueChange = { pass = it },
                    label = { Text("รหัสผ่านผู้ใช้", color = TextSecondaryLight) },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Pass", tint = GoldPrimary) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimaryLight,
                        unfocusedTextColor = TextPrimaryLight,
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("ชื่อ-นามสกุล จริงนักศึกษา", color = TextSecondaryLight) },
                    leadingIcon = { Icon(Icons.Default.AssignmentInd, contentDescription = "Name", tint = GoldPrimary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimaryLight,
                        unfocusedTextColor = TextPrimaryLight,
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("อีเมลแจ้งเตือนศึกษา (Email)", color = TextSecondaryLight) },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = GoldPrimary) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimaryLight,
                        unfocusedTextColor = TextPrimaryLight,
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (localErrorMsg != null) {
                    Text(
                        text = localErrorMsg!!,
                        color = DangerRed,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        localErrorMsg = null
                        if (studentId.isBlank() || username.isBlank() || pass.isBlank() || fullName.isBlank() || email.isBlank()) {
                            localErrorMsg = "กรุณากรอกข้อมูลให้ครบสมบูรณ์"
                        } else {
                            viewModel.register(studentId, username, pass, fullName, email) { ok ->
                                if (ok) {
                                    onRegisterSuccess("student")
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonSecondary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("register_button")
                ) {
                    Text("ยืนยันการสมัครสมาชิก", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
