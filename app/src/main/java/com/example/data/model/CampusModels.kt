package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AcademicTrack(
    val code: String,
    val label: String,
    val shortLabel: String,
    val subtitle: String
) {
    JAMB("JAMB", "JAMB Preparation", "JAMB", "UTME syllabus, drills & mock CBT"),
    SECONDARY("SECONDARY", "Secondary School Lessons", "Secondary", "JSS & SSS core subjects & WAEC prep"),
    UNIVERSITY("UNIVERSITY", "University Courses", "University", "Degree modules, CSC & Maths notes"),
    ENGINEERING("ENGINEERING", "Engineering Tutorials", "Engineering", "Thermodynamics, circuits & mechanics"),
    PREMIUM("PREMIUM", "Premium Courses", "Premium", "Intensive bootcamps & live mastery");

    companion object {
        fun fromCode(raw: String?): AcademicTrack =
            entries.firstOrNull { it.code == raw } ?: JAMB
    }
}

enum class PaymentMethod(val code: String, val label: String) {
    CARD("CARD", "Debit / Credit Card"),
    BANK_TRANSFER("BANK_TRANSFER", "Instant Bank Transfer"),
    USSD("USSD", "Mobile USSD (*737# / *901#)");

    companion object {
        fun fromCode(raw: String?): PaymentMethod =
            entries.firstOrNull { it.code == raw } ?: CARD
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class StudentAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val academicTrack: String = AcademicTrack.JAMB.code,
    val institution: String = "",
    val studyGoal: String = "",
    val registrationCompleted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val trackEnum: AcademicTrack get() = AcademicTrack.fromCode(academicTrack)
}

@Keep
@IgnoreExtraProperties
data class Course(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val code: String = "",
    val track: String = AcademicTrack.JAMB.code,
    val instructor: String = "",
    val summary: String = "",
    val lessonCount: Long = 1L,
    val completedLessons: Long = 0L,
    val premium: Boolean = false,
    val enrolled: Boolean = false,
    val priceNgn: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val trackEnum: AcademicTrack get() = AcademicTrack.fromCode(track)
    val progressFraction: Float
        get() = if (lessonCount <= 0L) 0f else (completedLessons.toFloat() / lessonCount.toFloat()).coerceIn(0f, 1f)
}

@Keep
@IgnoreExtraProperties
data class LectureNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val track: String = AcademicTrack.JAMB.code,
    val title: String = "",
    val topic: String = "",
    val content: String = "",
    val keyFormula: String = "",
    val readMinutes: Long = 5L,
    val bookmarked: Boolean = false,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val trackEnum: AcademicTrack get() = AcademicTrack.fromCode(track)
}

@Keep
@IgnoreExtraProperties
data class ExamQuestion(
    @DocumentId val id: String = "",
    val userId: String = "",
    val track: String = AcademicTrack.JAMB.code,
    val subject: String = "",
    val examBody: String = "",
    val year: Long = 2024L,
    val prompt: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val explanation: String = "",
    val selectedIndex: Long = -1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val trackEnum: AcademicTrack get() = AcademicTrack.fromCode(track)
    val isAnswered: Boolean get() = selectedIndex >= 0L
    val isCorrect: Boolean get() = selectedIndex == correctIndex
}

@Keep
@IgnoreExtraProperties
data class PaymentRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val amountNgn: Long = 0L,
    val paymentMethod: String = PaymentMethod.CARD.code,
    val referenceCode: String = "",
    val status: String = "PAID",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val methodEnum: PaymentMethod get() = PaymentMethod.fromCode(paymentMethod)
}

@Keep
@IgnoreExtraProperties
data class QuizAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val track: String = AcademicTrack.JAMB.code,
    val subject: String = "",
    val score: Long = 0L,
    val totalQuestions: Long = 1L,
    val durationSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val trackEnum: AcademicTrack get() = AcademicTrack.fromCode(track)
    val percentage: Int
        get() = if (totalQuestions <= 0L) 0 else ((score * 100) / totalQuestions).toInt()
}
