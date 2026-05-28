package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.dao.AppDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class KrabiKrabongRepository(private val appDao: AppDao) {

    // --- Observable Flows ---
    val allUsers: Flow<List<User>> = appDao.getAllUsers()
    val leaderboard: Flow<List<User>> = appDao.getUsersLeaderboard()
    val allLessons: Flow<List<Lesson>> = appDao.getAllLessons()
    val allQuizzes: Flow<List<QuizQuestion>> = appDao.getAllQuizzes()
    val allQuizScores: Flow<List<QuizScore>> = appDao.getAllQuizScores()
    val allSubmissions: Flow<List<VideoSubmission>> = appDao.getAllVideoSubmissions()
    val allAnnouncements: Flow<List<Announcement>> = appDao.getAllAnnouncements()
    val allMessages: Flow<List<Message>> = appDao.getAllMessages()
    val allCertificates: Flow<List<Certificate>> = appDao.getAllCertificates()
    val allLogs: Flow<List<LogEntry>> = appDao.getAllLogs()

    // --- Specific Query Methods ---
    fun getQuizzesByLesson(lessonId: String): Flow<List<QuizQuestion>> = appDao.getQuizzesByLesson(lessonId)
    fun getQuizScoresByStudent(studentId: String): Flow<List<QuizScore>> = appDao.getQuizScoresByStudent(studentId)
    fun getProgressByStudent(studentId: String): Flow<List<LessonProgress>> = appDao.getProgressByStudent(studentId)
    fun getSubmissionsByStudent(studentId: String): Flow<List<VideoSubmission>> = appDao.getVideoSubmissionsByStudent(studentId)
    fun getCertificatesByStudent(studentId: String): Flow<List<Certificate>> = appDao.getCertificatesByStudent(studentId)

    suspend fun getUserById(id: String): User? = appDao.getUserById(id)
    suspend fun getLessonById(id: String): Lesson? = appDao.getLessonById(id)
    suspend fun getLessonProgress(studentId: String, lessonId: String): LessonProgress? = appDao.getLessonProgress(studentId, lessonId)
    suspend fun getVideoSubmissionById(id: Int): VideoSubmission? = appDao.getVideoSubmissionById(id)

    // --- Data Insertion & Deletes (All suspended for thread safety) ---
    suspend fun insertUser(user: User) {
        appDao.insertUser(user)
        insertLog(user.id, "เพิ่ม/อัปเดตผู้ใช้งาน ${user.fullName} (${user.role})")
    }

    suspend fun updateUser(user: User) {
        appDao.updateUser(user)
        insertLog(user.id, "อัปเดตโปรไฟล์ผู้ใช้งาน ${user.fullName}")
    }

    suspend fun deleteUser(user: User) {
        appDao.deleteUser(user)
        insertLog("SYSTEM", "ลบผู้ใช้งาน ${user.fullName}")
    }

    suspend fun insertLesson(lesson: Lesson) {
        appDao.insertLesson(lesson)
        insertLog("SYSTEM", "เพิ่ม/อัปเดตบทเรียน: ${lesson.title}")
    }

    suspend fun updateLesson(lesson: Lesson) {
        appDao.updateLesson(lesson)
        insertLog("SYSTEM", "แก้ไขระบุบทเรียน: ${lesson.title}")
    }

    suspend fun deleteLesson(lesson: Lesson) {
        appDao.deleteLesson(lesson)
        insertLog("SYSTEM", "ลบบทเรียน ID: ${lesson.id}")
    }

    suspend fun insertQuizQuestion(question: QuizQuestion) {
        appDao.insertQuizQuestion(question)
        insertLog("SYSTEM", "เพิ่มข้อคำถามสำหรับบทเรียน ${question.lessonId}")
    }

    suspend fun updateQuizQuestion(question: QuizQuestion) {
        appDao.updateQuizQuestion(question)
    }

    suspend fun deleteQuizQuestionById(id: Int) {
        appDao.deleteQuizQuestionById(id)
    }

    suspend fun insertQuizScore(score: QuizScore) {
        appDao.insertQuizScore(score)
        val user = appDao.getUserById(score.studentId)
        if (user != null) {
            // Add some XP for completing quiz! (e.g., 50 XP per correct point)
            val gainedXp = score.score * 50
            val newXp = user.xp + gainedXp
            val newLevel = 1 + (newXp / 1000)
            val currentBadgesList = user.badges.split(",").filter { it.isNotEmpty() }.toMutableList()
            if (newLevel >= 3 && !currentBadgesList.contains("level_3")) {
                currentBadgesList.add("level_3")
            }
            if (score.score == score.maxScore && !currentBadgesList.contains("quiz_master")) {
                currentBadgesList.add("quiz_master")
            }
            val updatedUser = user.copy(
                xp = newXp,
                level = newLevel,
                badges = currentBadgesList.joinToString(",")
            )
            appDao.updateUser(updatedUser)
            insertLog(score.studentId, "ทำแบบทดสอบวิชากระบี่กระบอง ได้คะแนน ${score.score}/${score.maxScore} XP +$gainedXp")
        }
    }

    suspend fun updateProgress(progress: LessonProgress) {
        appDao.insertProgress(progress)
        val user = appDao.getUserById(progress.studentId)
        if (user != null && progress.percentage == 100) {
            val progressList = appDao.getProgressByStudent(progress.studentId).first()
            val completedCount = progressList.count { it.percentage == 100 }
            
            val currentBadges = user.badges.split(",").filter { it.isNotEmpty() }.toMutableList()
            if (completedCount >= 3 && !currentBadges.contains("knowledge_seeker")) {
                currentBadges.add("knowledge_seeker")
                
                val updatedUser = user.copy(
                    xp = user.xp + 300,
                    badges = currentBadges.joinToString(",")
                )
                appDao.updateUser(updatedUser)
                insertLog(progress.studentId, "เรียนจบครบ 3 บทเรียน ได้รับเหรียญความสำเร็จผู้ใฝ่รู้ XP +300")
            }
        }
    }

    suspend fun insertVideoSubmission(submission: VideoSubmission) {
        appDao.insertVideoSubmission(submission)
        insertLog(submission.studentId, "ส่งวิดีโอฝึกซ้อมวิชา: ${submission.lessonTitle}")
    }

    suspend fun updateVideoSubmission(submission: VideoSubmission) {
        appDao.updateVideoSubmission(submission)
        // Check if reviewed and add XP to Student
        if (submission.status == "reviewed") {
            val user = appDao.getUserById(submission.studentId)
            if (user != null) {
                val rubricsLog = "ตรวจงานและบันทึกคะแนนปฏิบัติ: ${submission.totalScore}/${submission.maxScore}"
                // Base XP for reviewing + score contribution
                val gotXp = 100 + (submission.totalScore * 40)
                val newXp = user.xp + gotXp
                val newLevel = 1 + (newXp / 1000)
                val currentBadges = user.badges.split(",").filter { it.isNotEmpty() }.toMutableList()
                if (submission.totalScore >= 18 && !currentBadges.contains("practicum_master")) {
                    currentBadges.add("practicum_master")
                }
                appDao.updateUser(user.copy(
                    xp = newXp,
                    level = newLevel,
                    badges = currentBadges.joinToString(",")
                ))
                insertLog("INSTRUCTOR", "อาจารย์ตรวจวิดีโอวิชา ${submission.lessonTitle} ขอนักศึกษา ${submission.studentName} คะแนน ${submission.totalScore}")
                insertLog(submission.studentId, "ได้รับการรีวิวและประเมินทักษะวิดีโอปฏิบัติ: $rubricsLog (XP +$gotXp)")
            }
        }
    }

    suspend fun insertAnnouncement(announcement: Announcement) {
        appDao.insertAnnouncement(announcement)
        insertLog("SYSTEM", "สร้างข่าวประกาศ: ${announcement.title}")
    }

    suspend fun deleteAnnouncement(announcement: Announcement) {
        appDao.deleteAnnouncement(announcement)
    }

    suspend fun insertMessage(message: Message) {
        appDao.insertMessage(message)
    }

    suspend fun insertCertificate(certificate: Certificate) {
        appDao.insertCertificate(certificate)
        insertLog(certificate.studentId, "รับใบรับรองการผ่านหลักสูตร รหัสตรวจสอบ: ${certificate.id}")
    }

    suspend fun insertLog(user: String, action: String) {
        appDao.insertLog(LogEntry(user = user, action = action))
    }

    // --- DB Seed Helper ---
    suspend fun seedInitialDataIfNecessary() {
        Log.d("KrabiKrabongRepo", "Checking if seeding is required...")
        val users = allUsers.first()
        if (users.isEmpty()) {
            Log.d("KrabiKrabongRepo", "Seeding default Krabi-Krabong users, lessons, templates, and quiz questions...")

            // 1. Seed Accounts
            val adminUser = User("admin", "admin", "admin", "admin", "แอดมินใจดี (ผู้ดูแลระบบ)", "admin@krabikrabong.go.th", "avatar_admin", "active")
            val instructorUser = User("teacher", "teacher", "teacher", "instructor", "อาจารย์ศักดา คงกระพัน", "teacher@krabikrabong.go.th", "avatar_teacher", "active")
            val student1 = User("student", "student", "student", "student", "มนัสชัย ศรีชลบุรี", "student@krabikrabong.go.th", "avatar_student_1", "active", 1450, 2, "badge_starter,badge_fighter")
            val student2 = User("student2", "student2", "student2", "student", "เกรียงไกร เกียรติกรุงเทพ", "student2@krabikrabong.go.th", "avatar_student_2", "active", 3200, 4, "badge_starter,badge_fighter,badge_master")
            val student3 = User("student3", "student3", "student3", "student", "กิตติเดช มงกุฎสยาม", "student3@krabikrabong.go.th", "avatar_student_3", "active", 450, 1, "badge_starter")

            appDao.insertUser(adminUser)
            appDao.insertUser(instructorUser)
            appDao.insertUser(student1)
            appDao.insertUser(student2)
            appDao.insertUser(student3)

            // 2. Seed Lessons (6 Lessons matching Thai martial styles)
            val l1 = Lesson("L1", "ประวัติและความเป็นมา", "ประวัติศาสตร์", "ง่าย",
                "วิชากระบี่กระบองเป็นศิลปะการต่อสู้ป้องกันตัวโบราณของไทย ซึ่งใช้ประกอบอาวุธที่สร้างขึ้นมาทดแทนการใช้อาวุธจริงในสนามรบ เช่น ดาบ ง้าว ทวน หอก พลอง ศิลปะการต่อสู้นี้สืบทอดมาตั้งแต่กรุงสุโขทัย อยุธยา ธนบุรี และรัตนโกสินทร์ ถือเป็นรากเหง้าภูมิปัญญาที่สำคัญของบรรพบุรุษไทย",
                "https://www.youtube.com/watch?v=g9aepzbyE-k", "https://th.wikipedia.org/wiki/กระบี่กระบอง")

            val l2 = Lesson("L2", "อุปกรณ์และการป้องกันอันตราย", "อุปกรณ์และความปลอดภัย", "ง่าย",
                "การจัดเตรียมหวาย ดาบ ซ้อมกั้น และการประครองกำลัง ป้องกันด้วยหน้ากากครอบ สนับศอก สนับท่อ และวิธีสบัดปลายอาวุธเพื่อหลีกเลี่ยงจุดล่อแหลม เพื่อความปลอดภัยสูงในการฝีกซ้อม",
                "https://www.youtube.com/watch?v=F3aUoHegK-o", "https://example.com/safety_guide.pdf")

            val l3 = Lesson("L3", "ท่ายืนคุมรำและการเดินสามขุม", "ท่าพื้นฐาน", "ง่าย",
                "ท่าคุมรำเป็นท่ารักษาความมั่นคง ทักษะสำคัญคือการย่อเข่า ทรงตัวบนส้นเท้า ควงอาวุธด้วยการงอข้อมือเบาๆ และเยื้องก้าวขาในโครงสร้าง 'สามขุมสามเหลี่ยม' หรือ 'จตุรทิศ' เพื่อชิงจังหวะรับร่ายรุกโต้",
                "https://www.youtube.com/watch?v=X03b9PWh_iQ", "https://example.com/stances.pdf")

            val l4 = Lesson("L4", "ท่ารุกจู่โจมและการคัดฟันไม้สี่", "ท่ารุก", "ปานกลาง",
                "เรียนรู้การเคลื่อนหน้าจู่โจมด้วยค่ายกระบี่ การควงฟันแฉลบเฉียงสะบัด ฟันไหล่ซ้ายและขวา คัดฟันหลัง การก้าวกดแรงหมุนให้หน้าฟันสะกดอาวุธคู่ต่อสู้ลงพื้นเพื่อกระชั้นตัวฟันซ้ำ",
                "https://www.youtube.com/watch?v=Tndg2n6U3hU", "https://example.com/attacking_manual.pdf")

            val l5 = Lesson("L5", "ท่ารับปิดป้องและเบี่ยงอาวุธ", "ท่ารับ", "ปานกลาง",
                "ทักษะป้องกันและหลบหลีกอาวุธจากคู่ต่อสู้ การรับกระทังดาบ 45 องศาเพื่อถ่ายแรงกระแทกจากปลายดาบรุก การหลบก้าวด้านข้างเบี่ยงแนวโจมตีแล้วตวัดสวนกลับทันที",
                "https://www.youtube.com/watch?v=m7N0Yg5i3Gg", "https://example.com/defense_guide.pdf")

            val l6 = Lesson("L6", "ศิลปะการรำไหว้ครูเทพพนม", "ไหว้ครู", "ยาก",
                "ขนบธรรมเนียมที่ขาดไม่ได้ก่อนเริ่มต่อสู้เพื่อระลึกถึงพระคุณครูบาอาจารย์และรวบรวมสติสมาธิ ท่าเทพนมรำคู่ ท่ากราบเบญจางคประดิษฐ์พร้อมดาบ และการรำคึกเหิมสะกดทัพ",
                "https://www.youtube.com/watch?v=83pAsE-98yU", "https://example.com/wai_kru_art.pdf")

            appDao.insertLesson(l1)
            appDao.insertLesson(l2)
            appDao.insertLesson(l3)
            appDao.insertLesson(l4)
            appDao.insertLesson(l5)
            appDao.insertLesson(l6)

            // 3. Seed Quiz questions
            // Quizzes for L1
            appDao.insertQuizQuestion(QuizQuestion(0, "L1", "ศิลปะการต่อสู้กระบี่กระบองสืบทอดมาตั้งแต่ข้อใด?", "กรุงสุโขทัยเป็นต้นมา", "สมัยกรุงศรีอยุธยาเท่านั้น", "สมัยกรุงธนบุรีเท่านั้น", "เริ่มตั้งแต่รัตนโกสินทร์ตอนต้น", "A", "กระบี่กระบองสืบทอดมาอย่างยาวนานตั้งแต่สมัยสุโขทัย อยุธยา และธนบุรี"))
            appDao.insertQuizQuestion(QuizQuestion(0, "L1", "อุปกรณ์จำลองที่ใช้ซ้อมทำจากวัสดุธรรมชาติใดเป็นหลัก?", "ไม้บาก", "ต้นหวาย", "ไม้ไผ่หนา", "ไม้สักทอง", "B", "หวายมีความเหนียว ยืดหยุ่น และปลอดภัยสูง จึงนิยมใช้ทำอาวุธซ้อมกระบี่กระบอง"))
            appDao.insertQuizQuestion(QuizQuestion(0, "L1", "ข้อใดเป็นจุดมุ่งหมายสูงสุดของการไหว้ครูกระบี่กระบอง?", "รื่นเริงบันเทิงใจ", "ระลึกถึงพระคุณครูและเสริมสมาธิจิต", "อวดอ้างกลวิธีต่อสู้", "เต้นตามจังหวะเท่านั้น", "B", "การไหว้ครูมุ่งแสดงกตัญญูกระจายความสงบและสติสมาธิก่อนเริ่มทักษะ"))

            // Quizzes for L2
            appDao.insertQuizQuestion(QuizQuestion(0, "L2", "อุปกรณ์ชิ้นใดใช้กั้นหรือรับเพื่อความปลอดภัยในเวลาฝึกซ้อม?", "หน้ากากครอบและเกราะกันกระแทก", "เสื้อหนุ่มผ้าแพร", "ปลอกคลุมเข่าถักยาง", "ทุกข้อรวมกันเพื่อความปลอดภัยสากล", "D", "การฝึกซ้อมระดับสูงจำเป็นต้องมีเกราะ สนับ อุปกรณ์กั้น และการใส่ใจความปลอดภัยอย่างประณีต"))

            // Quizzes for L3
            appDao.insertQuizQuestion(QuizQuestion(0, "L3", "ทิศทางและการยกเท้าในการเดินเป็นรูปสามมุม เรียกว่าอะไร?", "เดินสามขุม", "เดินห้าเหลี่ยม", "โยกย้ายกิเลน", "แปดทิศเก้าแถว", "A", "การเคลื่อนเท้าเป็นโครงสามเหลี่ยมเพื่อรักษาศูนย์ถ่วงและชิงมุมเหลี่ยมต่อสู้เรียกว่า 'เดินสามขุม'"))

            // 4. Seed Initial progress
            appDao.insertProgress(LessonProgress("student", "L1", 100, "completed"))
            appDao.insertProgress(LessonProgress("student", "L2", 100, "completed"))
            appDao.insertProgress(LessonProgress("student", "L3", 50, "learning"))

            appDao.insertProgress(LessonProgress("student2", "L1", 100, "completed"))
            appDao.insertProgress(LessonProgress("student2", "L2", 100, "completed"))
            appDao.insertProgress(LessonProgress("student2", "L3", 100, "completed"))
            appDao.insertProgress(LessonProgress("student2", "L4", 100, "completed"))

            // 5. Seed Quiz scores
            appDao.insertQuizScore(QuizScore(0, "student", "L1", 3, 3))
            appDao.insertQuizScore(QuizScore(0, "student2", "L1", 3, 3))

            // 6. Seed Submissions for instructor to grade immediately!
            appDao.insertVideoSubmission(VideoSubmission(
                id = 0,
                studentId = "student",
                studentName = "มนัสชัย ศรีชลบุรี",
                lessonId = "L3",
                lessonTitle = "ท่ายืนคุมรำและการเดินสามขุม",
                videoUrl = "https://www.youtube.com/watch?v=X03b9PWh_iQ",
                note = "ส่งงานการเดินสามขุมครั้งแรกครับอาจารย์ รบกวนช่วยแนะแนวทางการกวดเท้าปาดด้วยครับ",
                status = "submitted"
            ))
            
            appDao.insertVideoSubmission(VideoSubmission(
                id = 0,
                studentId = "student2",
                studentName = "เกรียงไกร เกียรติกรุงเทพ",
                lessonId = "L4",
                lessonTitle = "ท่ารุกจู่โจมและการคัดฟันไม้สี่",
                videoUrl = "https://www.youtube.com/watch?v=Tndg2n6U3hU",
                note = "อาจารย์ช่วยตรวจสอบแนวระนาบตอนควงดาบฟันเฉียงครับ ผมรู้สึกแขนไม่ตึง",
                status = "reviewed",
                feedbackText = "ทำได้ใกล้เคียงมาตรฐานดีมาก! แนวตวัดเฉียงตึงไหล่กำลังพอดี แนะนำให้สลัดข้อมือจังหวะสุดท้ายให้คมเฉียบขึ้นอีกนิด และย่อสะโพกช่วยดัดทรงตัว",
                rubScorePose = 5,
                rubScoreRhythm = 4,
                rubScoreSafety = 5,
                rubScoreOverall = 4
            ))

            // 7. Seed Announcements
            appDao.insertAnnouncement(Announcement(0, "ยินดีต้อนรับเข้าสู่วิชากระบี่กระบองออนไลน์", "ยินดีต้อนรับนักศึกษามหาวิทยาลัยการกีฬาแห่งชาติทุกท่านเข้าสู่แพล็ตฟอร์มการฝึกและประเมินผลทักษะประจำปีการศึกษา 2026 นี้ ขอให้ทุกคนเข้าเรียนและฝึกซ้อมอย่างตั้งใจเพื่อการอนุรักษ์ประเพณีไทยชั้นเลิศ", "อาจารย์ศักดา คงกระพัน", System.currentTimeMillis() - 86400000 * 2, true))
            appDao.insertAnnouncement(Announcement(0, "กำหนดการส่งวิดีโอ การเดินสามขุมและการคุมรำ", "ขอชี้แจงกำหนดส่งผลงานปฏิบัติสำหรับบทเรียนสัปดาห์ที่ 3 ท่าเดินสามขุม ภายในวันศุกร์นี้ เพื่อให้อาจารย์วิเคราะห์ท่าและให้คะแนนตามตาราง Rubrics รหัส L3", "อาจารย์ศักดา คงกระพัน", System.currentTimeMillis() - 86400000 * 1, false))

            // 8. Seed Chat Messages
            appDao.insertMessage(Message(0, "student", "มนัสชัย ศรีชลบุรี", "student", "สวัสดีครับอาจารย์ ดาบหวายส่งซื้อตัวแทนได้ที่ไหนบ้างครับ"))
            appDao.insertMessage(Message(0, "teacher", "อาจารย์ศักดา คงกระพัน", "instructor", "สวัสดีครับมนัสชัย สั่งผ่านแผนกกองคลังของวิทยาเขตได้เลยสัปดาห์หน้า หรือหาซื้อตามร้านเวชภัณฑ์อุปกรณ์พละใกล้บ้านได้เลยครับ"))
            appDao.insertMessage(Message(0, "student", "มนัสชัย ศรีชลบุรี", "student", "ขอบคุณมากๆ ครับอาจารย์"))

            insertLog("SYSTEM", "Seeding default data successfully completed.")
        }
    }
}
