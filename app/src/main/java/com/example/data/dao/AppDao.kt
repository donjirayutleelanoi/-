package com.example.data.dao

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    // --- Users ---
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)

    @Query("SELECT * FROM users ORDER BY xp DESC")
    fun getUsersLeaderboard(): Flow<List<User>>

    // --- Lessons ---
    @Query("SELECT * FROM lessons")
    fun getAllLessons(): Flow<List<Lesson>>

    @Query("SELECT * FROM lessons WHERE id = :id LIMIT 1")
    suspend fun getLessonById(id: String): Lesson?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLesson(lesson: Lesson)

    @Update
    suspend fun updateLesson(lesson: Lesson)

    @Delete
    suspend fun deleteLesson(lesson: Lesson)

    // --- Quizzes ---
    @Query("SELECT * FROM quizzes")
    fun getAllQuizzes(): Flow<List<QuizQuestion>>

    @Query("SELECT * FROM quizzes WHERE lessonId = :lessonId")
    fun getQuizzesByLesson(lessonId: String): Flow<List<QuizQuestion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizQuestion(question: QuizQuestion)

    @Update
    suspend fun updateQuizQuestion(question: QuizQuestion)

    @Query("DELETE FROM quizzes WHERE id = :id")
    suspend fun deleteQuizQuestionById(id: Int)

    // --- Quiz Scores ---
    @Query("SELECT * FROM quiz_scores ORDER BY timestamp DESC")
    fun getAllQuizScores(): Flow<List<QuizScore>>

    @Query("SELECT * FROM quiz_scores WHERE studentId = :studentId ORDER BY timestamp DESC")
    fun getQuizScoresByStudent(studentId: String): Flow<List<QuizScore>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizScore(score: QuizScore)

    // --- Progress ---
    @Query("SELECT * FROM progress WHERE studentId = :studentId")
    fun getProgressByStudent(studentId: String): Flow<List<LessonProgress>>

    @Query("SELECT * FROM progress WHERE studentId = :studentId AND lessonId = :lessonId LIMIT 1")
    suspend fun getLessonProgress(studentId: String, lessonId: String): LessonProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: LessonProgress)

    // --- Video Submissions ---
    @Query("SELECT * FROM video_submissions ORDER BY dateMillis DESC")
    fun getAllVideoSubmissions(): Flow<List<VideoSubmission>>

    @Query("SELECT * FROM video_submissions WHERE studentId = :studentId ORDER BY dateMillis DESC")
    fun getVideoSubmissionsByStudent(studentId: String): Flow<List<VideoSubmission>>

    @Query("SELECT * FROM video_submissions WHERE id = :id LIMIT 1")
    suspend fun getVideoSubmissionById(id: Int): VideoSubmission?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideoSubmission(submission: VideoSubmission)

    @Update
    suspend fun updateVideoSubmission(submission: VideoSubmission)

    // --- Announcements ---
    @Query("SELECT * FROM announcements ORDER BY dateMillis DESC")
    fun getAllAnnouncements(): Flow<List<Announcement>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(announcement: Announcement)

    @Delete
    suspend fun deleteAnnouncement(announcement: Announcement)

    // --- Messages ---
    @Query("SELECT * FROM messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<Message>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message)

    // --- Certificates ---
    @Query("SELECT * FROM certificates")
    fun getAllCertificates(): Flow<List<Certificate>>

    @Query("SELECT * FROM certificates WHERE studentId = :studentId")
    fun getCertificatesByStudent(studentId: String): Flow<List<Certificate>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCertificate(certificate: Certificate)

    // --- Logs ---
    @Query("SELECT * FROM logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<LogEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: LogEntry)
}
