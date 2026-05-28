package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: String, // student ID, username, or email
    val username: String,
    val passwordHash: String, // stored password
    val role: String, // "student" | "instructor" | "admin"
    val fullName: String,
    val email: String,
    val avatarRes: String = "avatar_1", // avatar reference
    val status: String = "active", // "active" | "disabled"
    val xp: Int = 0,
    val level: Int = 1,
    val badges: String = "" // Comma-separated badge identifiers
)

@Entity(tableName = "lessons")
data class Lesson(
    @PrimaryKey val id: String,
    val title: String,
    val category: String, // ประวัติ, อุปกรณ์, ท่าพื้นฐาน, ท่ารุก, ท่ารับ, ไหว้ครู, คลังท่า
    val difficulty: String, // ง่าย, ปานกลาง, ยาก
    val details: String,
    val videoUrl: String,
    val documentUrl: String,
    val isPublished: Boolean = true
)

@Entity(tableName = "quizzes")
data class QuizQuestion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val lessonId: String,
    val question: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctAnswer: String, // "A" | "B" | "C" | "D"
    val explanation: String
)

@Entity(tableName = "quiz_scores")
data class QuizScore(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: String,
    val lessonId: String,
    val score: Int,
    val maxScore: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "progress", primaryKeys = ["studentId", "lessonId"])
data class LessonProgress(
    val studentId: String,
    val lessonId: String,
    val percentage: Int, // 0 - 100
    val status: String, // "learning" | "completed"
    val lastSeenMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "video_submissions")
data class VideoSubmission(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: String,
    val studentName: String,
    val lessonId: String,
    val lessonTitle: String,
    val videoUrl: String,
    val note: String,
    val status: String = "submitted", // "submitted" | "reviewed"
    val dateMillis: Long = System.currentTimeMillis(),
    val feedbackText: String = "",
    // Rubrics
    val rubScorePose: Int = 0, // 1 to 5
    val rubScoreRhythm: Int = 0, // 1 to 5
    val rubScoreSafety: Int = 0, // 1 to 5
    val rubScoreOverall: Int = 0 // 1 to 5
) {
    val totalScore: Int get() = rubScorePose + rubScoreRhythm + rubScoreSafety + rubScoreOverall
    val maxScore: Int get() = 20
}

@Entity(tableName = "announcements")
data class Announcement(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val authorName: String,
    val dateMillis: Long = System.currentTimeMillis(),
    val isGlobal: Boolean = false // Admin = Global, Instructor = Course
)

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderId: String,
    val senderName: String,
    val senderRole: String,
    val messageText: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "certificates")
data class Certificate(
    @PrimaryKey val id: String, // random verification code
    val studentId: String,
    val studentName: String,
    val issueDateMillis: Long = System.currentTimeMillis(),
    val verifyUrl: String
)

@Entity(tableName = "logs")
data class LogEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val user: String,
    val action: String,
    val timestamp: Long = System.currentTimeMillis()
)
