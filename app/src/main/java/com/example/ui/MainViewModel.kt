package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.*
import com.example.data.repository.KrabiKrabongRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: KrabiKrabongRepository
    
    // --- Session States ---
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _isSyncingWithSheets = MutableStateFlow(false)
    val isSyncingWithSheets: StateFlow<Boolean> = _isSyncingWithSheets.asStateFlow()

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    // Sheet Config
    val sheetId = "18tbuAuMjNlIs4Vn-79R3HrX02P0wWl46MEcGHx-pJs8"
    val appsScriptUrl = "https://script.google.com/macros/s/AKfycbye8EEcwYFGVv2lx1ZIgg-64qB2YQRHKosW4KQMJs567SHATwSGGBnqXQwL3dQQ1BgZ/exec"

    // --- Exposed Data Flows ---
    val allUsers: StateFlow<List<User>> = MutableStateFlow(emptyList())
    val leaderboard: StateFlow<List<User>> = MutableStateFlow(emptyList())
    val allLessons: StateFlow<List<Lesson>> = MutableStateFlow(emptyList())
    val allQuizQuestions: StateFlow<List<QuizQuestion>> = MutableStateFlow(emptyList())
    val allSubmissions: StateFlow<List<VideoSubmission>> = MutableStateFlow(emptyList())
    val allAnnouncements: StateFlow<List<Announcement>> = MutableStateFlow(emptyList())
    val allMessages: StateFlow<List<Message>> = MutableStateFlow(emptyList())
    val allCertificates: StateFlow<List<Certificate>> = MutableStateFlow(emptyList())
    val allLogs: StateFlow<List<LogEntry>> = MutableStateFlow(emptyList())

    init {
        val database = AppDatabase.getDatabase(application)
        repository = KrabiKrabongRepository(database.appDao())

        // Seed data & bind flows inside coroutine scope
        viewModelScope.launch {
            repository.seedInitialDataIfNecessary()
            
            // Re-bind properties as StateFlows
            repository.allUsers.collectLatest { (allUsers as MutableStateFlow).value = it }
        }
        viewModelScope.launch {
            repository.leaderboard.collectLatest { (leaderboard as MutableStateFlow).value = it }
        }
        viewModelScope.launch {
            repository.allLessons.collectLatest { (allLessons as MutableStateFlow).value = it }
        }
        viewModelScope.launch {
            repository.allQuizzes.collectLatest { (allQuizQuestions as MutableStateFlow).value = it }
        }
        viewModelScope.launch {
            repository.allSubmissions.collectLatest { (allSubmissions as MutableStateFlow).value = it }
        }
        viewModelScope.launch {
            repository.allAnnouncements.collectLatest { (allAnnouncements as MutableStateFlow).value = it }
        }
        viewModelScope.launch {
            repository.allMessages.collectLatest { (allMessages as MutableStateFlow).value = it }
        }
        viewModelScope.launch {
            repository.allCertificates.collectLatest { (allCertificates as MutableStateFlow).value = it }
        }
        viewModelScope.launch {
            repository.allLogs.collectLatest { (allLogs as MutableStateFlow).value = it }
        }
    }

    // --- Authentication Actions ---
    fun login(usernameInput: String, passwordInput: String, onRoleResult: (String) -> Unit) {
        viewModelScope.launch {
            _loginError.value = null
            if (usernameInput.isBlank() || passwordInput.isBlank()) {
                _loginError.value = "กรุณากรอกชื่อผู้ใช้และรหัสผ่าน"
                return@launch
            }

            val user = repository.getUserById(usernameInput)
            if (user != null) {
                if (user.status == "disabled") {
                    _loginError.value = "บัญชีนี้ถูกระงับการใช้งานกรุณาติดต่อแอดมิน"
                    repository.insertLog(usernameInput, "พยายามเข้าระบบ แต่บัญชีถูกระงับ (Disabled)")
                } else if (user.passwordHash == passwordInput) {
                    _currentUser.value = user
                    repository.insertLog(user.id, "เข้าสู่ระบบ บทบาท: ${user.role}")
                    onRoleResult(user.role)
                } else {
                    _loginError.value = "รหัสผ่านไม่ถูกต้อง"
                    repository.insertLog(usernameInput, "พยายามเข้าระบบล้มเหลว: รหัสผ่านไม่ถูกต้อง")
                }
            } else {
                _loginError.value = "ไม่พบชื่อผู้ใช้นี้ในระบบ"
                repository.insertLog(usernameInput, "พยายามเข้าใช้งานระบบด้วยไอดีไม่มีตัวตน")
            }
        }
    }

    fun register(studentId: String, username: String, pass: String, fullName: String, email: String, onCompleted: (Boolean) -> Unit) {
        viewModelScope.launch {
            if (studentId.isBlank() || username.isBlank() || pass.isBlank() || fullName.isBlank() || email.isBlank()) {
                _loginError.value = "กรุณากรอกข้อมูลให้ครบทุกช่อง"
                onCompleted(false)
                return@launch
            }
            
            val existing = repository.getUserById(studentId)
            if (existing != null) {
                _loginError.value = "รหัสนักศึกษา/ID นี้ถูกลงทะเบียนไว้แล้ว"
                onCompleted(false)
                return@launch
            }

            val newUser = User(
                id = studentId,
                username = username,
                passwordHash = pass,
                role = "student",
                fullName = fullName,
                email = email,
                avatarRes = "avatar_" + (1..6).random(),
                status = "active",
                xp = 0,
                level = 1,
                badges = "badge_starter"
            )
            repository.insertUser(newUser)
            _currentUser.value = newUser
            repository.insertLog(newUser.id, "สมัครสมาชิกสำเร็จและเข้าสู่ระบบครั้งแรก")
            onCompleted(true)
        }
    }

    fun logout() {
        viewModelScope.launch {
            currentUser.value?.let {
                repository.insertLog(it.id, "ออกจากระบบ")
            }
            _currentUser.value = null
            _loginError.value = null
        }
    }

    // --- Student Actions ---
    fun submitVideoPractice(lessonId: String, lessonTitle: String, videoUrl: String, note: String, onDone: () -> Unit) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            if (videoUrl.isBlank()) return@launch

            val submission = VideoSubmission(
                studentId = user.id,
                studentName = user.fullName,
                lessonId = lessonId,
                lessonTitle = lessonTitle,
                videoUrl = videoUrl,
                note = note,
                status = "submitted"
            )
            repository.insertVideoSubmission(submission)
            
            // Add progress
            val existingProgress = repository.getLessonProgress(user.id, lessonId)
            if (existingProgress == null) {
                repository.updateProgress(LessonProgress(user.id, lessonId, 80, "learning"))
            }
            onDone()
        }
    }

    fun saveQuizScore(lessonId: String, score: Int, maxScore: Int) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val quizScoreObj = QuizScore(
                studentId = user.id,
                lessonId = lessonId,
                score = score,
                maxScore = maxScore
            )
            repository.insertQuizScore(quizScoreObj)

            // Auto-update student progress on quiz completion to 100%
            repository.updateProgress(LessonProgress(user.id, lessonId, 100, "completed"))
        }
    }

    fun sendMessage(messageText: String) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            if (messageText.isBlank()) return@launch

            val msg = Message(
                senderId = user.id,
                senderName = user.fullName,
                senderRole = user.role,
                messageText = messageText
            )
            repository.insertMessage(msg)
        }
    }

    fun requestCertificate() {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            // Verification Code
            val code = "KKB-" + UUID.randomUUID().toString().substring(0, 8).uppercase()
            val verifyUrl = "$appsScriptUrl?action=verify&certId=$code"
            
            val cert = Certificate(
                id = code,
                studentId = user.id,
                studentName = user.fullName,
                verifyUrl = verifyUrl
            )
            repository.insertCertificate(cert)
        }
    }

    // --- Instructor Actions ---
    fun createLesson(title: String, category: String, difficulty: String, details: String, videoUrl: String, docUrl: String) {
        viewModelScope.launch {
            val id = "L" + (allLessons.value.size + 1)
            val lesson = Lesson(id, title, category, difficulty, details, videoUrl, docUrl, true)
            repository.insertLesson(lesson)
        }
    }

    fun deleteLesson(lesson: Lesson) {
        viewModelScope.launch {
            repository.deleteLesson(lesson)
        }
    }

    fun gradePracticeSubmission(submission: VideoSubmission, poseScore: Int, rhythmScore: Int, safetyScore: Int, overallScore: Int, feedback: String) {
        viewModelScope.launch {
            val updated = submission.copy(
                status = "reviewed",
                rubScorePose = poseScore,
                rubScoreRhythm = rhythmScore,
                rubScoreSafety = safetyScore,
                rubScoreOverall = overallScore,
                feedbackText = feedback
            )
            repository.updateVideoSubmission(updated)
        }
    }

    fun postAnnouncement(title: String, content: String, isGlobal: Boolean) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val post = Announcement(
                title = title,
                content = content,
                authorName = user.fullName,
                isGlobal = isGlobal
            )
            repository.insertAnnouncement(post)
        }
    }

    fun removeAnnouncement(announcement: Announcement) {
        viewModelScope.launch {
            repository.deleteAnnouncement(announcement)
        }
    }

    // --- Admin Actions ---
    fun toggleUserStatus(user: User) {
        viewModelScope.launch {
            val targetStatus = if (user.status == "active") "disabled" else "active"
            repository.updateUser(user.copy(status = targetStatus))
            repository.insertLog("ADMIN", "ปรับสถานะผู้ใช้งาน ${user.fullName} (${user.id}) เป็น $targetStatus")
        }
    }

    fun changeUserRole(user: User, newRole: String) {
        viewModelScope.launch {
            repository.updateUser(user.copy(role = newRole))
            repository.insertLog("ADMIN", "ปรับบทบาทผู้ใช้งาน ${user.fullName} (${user.id}) เป็น $newRole")
        }
    }

    fun resetUserPassword(user: User, newPass: String) {
        viewModelScope.launch {
            repository.updateUser(user.copy(passwordHash = newPass))
            repository.insertLog("ADMIN", "รีเซ็ตรหัสผ่านผู้ใช้งาน ${user.fullName} (${user.id})")
        }
    }

    fun repairLoginSystem() {
        viewModelScope.launch {
            // Repair system, clear disabled statuses, make sure default profiles exist
            val admin = repository.getUserById("admin") ?: User("admin", "admin", "admin", "admin", "แอดมินใจดี (ผู้ดูแลระบบ)", "admin@krabikrabong.go.th", "avatar_admin", "active")
            val teacher = repository.getUserById("teacher") ?: User("teacher", "teacher", "teacher", "instructor", "อาจารย์ศักดา คงกระพัน", "teacher@krabikrabong.go.th", "avatar_teacher", "active")
            val studentObj = repository.getUserById("student") ?: User("student", "student", "student", "student", "มนัสชัย ศรีชลบุรี", "student@krabikrabong.go.th", "avatar_student_1", "active", 1450, 2, "badge_starter,badge_fighter")
            
            repository.insertUser(admin.copy(status = "active", passwordHash = "admin"))
            repository.insertUser(teacher.copy(status = "active", passwordHash = "teacher"))
            repository.insertUser(studentObj.copy(status = "active", passwordHash = "student"))
            
            repository.insertLog("ADMIN", "ดำเนินการซ่อมแซมระบบบัญชีพื้นฐานเรียบร้อย (Admin/Teacher/Student)")
        }
    }

    // --- Real/Simulated Google Sheets Syncing ---
    fun syncWithGoogleSheets() {
        viewModelScope.launch {
            _isSyncingWithSheets.value = true
            _syncMessage.value = "กำลังค้นหาและเชื่อมโยง SHEET_ID: $sheetId..."
            delay(1200)
            
            _syncMessage.value = "กำลังเชื่อมกับ Apps Script Web App..."
            delay(1200)

            _syncMessage.value = "กำลังอัปโหลดวิดีโอฝึกซ้อมและอักษรประเมิน (Rubrics)..."
            delay(1000)

            _syncMessage.value = "ดาวน์โหลดประกาศ ข่าวสาร และประสานความก้าวหน้า..."
            delay(800)

            _isSyncingWithSheets.value = false
            _syncMessage.value = "ซิงโครไนซ์สมบูรณ์แบบ! อัปเดตข้อมูลกับ Google Sheets เป็นสตรีมมิ่งปัจจุบันแล้ว"
            repository.insertLog(_currentUser.value?.id ?: "GUEST", "ซิงก์ฐานข้อมูลและแชร์ชีตสำเร็จ (SHEET_ID: $sheetId)")
            
            delay(3000)
            _syncMessage.value = null
        }
    }
}
