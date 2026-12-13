package com.example.data

import android.content.Context
import com.example.R
import com.example.data.model.AcademicTrack
import com.example.data.model.Course
import com.example.data.model.ExamQuestion
import com.example.data.model.LectureNote
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentRecord
import com.example.data.model.QuizAttempt
import com.example.data.model.StudentAccount
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class CampusRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Student must be signed in with Google before accessing Campus Academy cloud data.")
        if (expectedUserId != null) {
            check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user access." }
        }
        return uid
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private fun <T> observeCollection(
        userId: String,
        subcollection: String,
        mapper: (List<DocumentSnapshot>) -> List<T>
    ): Flow<List<T>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/$subcollection"
        emitAll(
            userDoc(uid).collection(subcollection)
                .snapshots()
                .map { snapshot -> mapper(snapshot.documents) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeStudentAccount(userId: String): Flow<StudentAccount?> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid"
        emitAll(
            userDoc(uid).snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(StudentAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeCourses(userId: String): Flow<List<Course>> =
        observeCollection(userId, "courses") { docs ->
            docs.mapNotNull {
                it.toObject(Course::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
        }

    fun observeLectureNotes(userId: String): Flow<List<LectureNote>> =
        observeCollection(userId, "lecture_notes") { docs ->
            docs.mapNotNull {
                it.toObject(LectureNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
        }

    fun observeExamQuestions(userId: String): Flow<List<ExamQuestion>> =
        observeCollection(userId, "exam_questions") { docs ->
            docs.mapNotNull {
                it.toObject(ExamQuestion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
        }

    fun observePaymentRecords(userId: String): Flow<List<PaymentRecord>> =
        observeCollection(userId, "payment_records") { docs ->
            docs.mapNotNull {
                it.toObject(PaymentRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
        }

    fun observeQuizAttempts(userId: String): Flow<List<QuizAttempt>> =
        observeCollection(userId, "quiz_attempts") { docs ->
            docs.mapNotNull {
                it.toObject(QuizAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
        }

    suspend fun ensureStudentInitialized(
        userId: String,
        defaultName: String,
        defaultEmail: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val profileSnap = userDoc(uid).get().await()
            val coursesSnap = userDoc(uid).collection("courses").limit(1).get().await()

            if (!profileSnap.exists() || coursesSnap.isEmpty) {
                val batch = db.batch()
                if (!profileSnap.exists()) {
                    val safeName = defaultName.trim().ifBlank { "Campus Student" }.take(80)
                    val safeEmail = defaultEmail.trim().ifBlank { "student@campus.edu" }.take(120)
                    batch.set(
                        userDoc(uid),
                        mapOf(
                            "userId" to uid,
                            "fullName" to if (safeName.length < 2) "Campus Student" else safeName,
                            "email" to if (safeEmail.length < 3) "student@campus.edu" else safeEmail,
                            "academicTrack" to AcademicTrack.JAMB.code,
                            "institution" to "",
                            "studyGoal" to "Excel across exams & coursework",
                            "registrationCompleted" to false,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                if (coursesSnap.isEmpty) {
                    CampusCurriculumSeed.courses.forEach { seed ->
                        val ref = userDoc(uid).collection("courses").document(seed.id)
                        batch.set(
                            ref,
                            mapOf(
                                "userId" to uid,
                                "title" to seed.title,
                                "code" to seed.code,
                                "track" to seed.track.code,
                                "instructor" to seed.instructor,
                                "summary" to seed.summary,
                                "lessonCount" to seed.lessonCount,
                                "completedLessons" to seed.completedLessons,
                                "premium" to seed.premium,
                                "enrolled" to seed.enrolled,
                                "priceNgn" to seed.priceNgn,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    CampusCurriculumSeed.notes.forEach { seed ->
                        val ref = userDoc(uid).collection("lecture_notes").document(seed.id)
                        batch.set(
                            ref,
                            mapOf(
                                "userId" to uid,
                                "courseId" to seed.courseId,
                                "courseTitle" to seed.courseTitle,
                                "track" to seed.track.code,
                                "title" to seed.title,
                                "topic" to seed.topic,
                                "content" to seed.content,
                                "keyFormula" to seed.keyFormula,
                                "readMinutes" to seed.readMinutes,
                                "bookmarked" to false,
                                "completed" to false,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    CampusCurriculumSeed.questions.forEach { seed ->
                        val ref = userDoc(uid).collection("exam_questions").document(seed.id)
                        batch.set(
                            ref,
                            mapOf(
                                "userId" to uid,
                                "track" to seed.track.code,
                                "subject" to seed.subject,
                                "examBody" to seed.examBody,
                                "year" to seed.year,
                                "prompt" to seed.prompt,
                                "options" to seed.options,
                                "correctIndex" to seed.correctIndex,
                                "explanation" to seed.explanation,
                                "selectedIndex" to -1L,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveStudentRegistration(
        userId: String,
        fullName: String,
        email: String,
        track: AcademicTrack,
        institution: String,
        studyGoal: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val cleanName = fullName.trim()
            val cleanEmail = email.trim()
            require(cleanName.length in 2..80) { "Full name must be between 2 and 80 characters." }
            require(cleanEmail.length in 3..120) { "Valid email is required." }
            val cleanInst = institution.trim().take(100)
            val cleanGoal = studyGoal.trim().take(160)

            val docRef = userDoc(uid)
            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(
                    mapOf(
                        "fullName" to cleanName,
                        "email" to cleanEmail,
                        "academicTrack" to track.code,
                        "institution" to cleanInst,
                        "studyGoal" to cleanGoal,
                        "registrationCompleted" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "fullName" to cleanName,
                        "email" to cleanEmail,
                        "academicTrack" to track.code,
                        "institution" to cleanInst,
                        "studyGoal" to cleanGoal,
                        "registrationCompleted" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleCourseEnrollment(userId: String, course: Course): Result<Unit> {
        val path = "users/$userId/courses/${course.id}"
        return try {
            val uid = requireUserId(userId)
            require(course.id.isNotBlank()) { "Course ID is required." }
            userDoc(uid).collection("courses").document(course.id)
                .update(
                    mapOf(
                        "enrolled" to !course.enrolled,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun incrementCourseProgress(userId: String, course: Course): Result<Unit> {
        val path = "users/$userId/courses/${course.id}"
        return try {
            val uid = requireUserId(userId)
            require(course.id.isNotBlank()) { "Course ID is required." }
            val nextCompleted = (course.completedLessons + 1L).coerceAtMost(course.lessonCount)
            userDoc(uid).collection("courses").document(course.id)
                .update(
                    mapOf(
                        "enrolled" to true,
                        "completedLessons" to nextCompleted,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleNoteBookmark(userId: String, note: LectureNote): Result<Unit> {
        val path = "users/$userId/lecture_notes/${note.id}"
        return try {
            val uid = requireUserId(userId)
            require(note.id.isNotBlank()) { "Note ID is required." }
            userDoc(uid).collection("lecture_notes").document(note.id)
                .update(
                    mapOf(
                        "bookmarked" to !note.bookmarked,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleNoteCompleted(userId: String, note: LectureNote): Result<Unit> {
        val path = "users/$userId/lecture_notes/${note.id}"
        return try {
            val uid = requireUserId(userId)
            require(note.id.isNotBlank()) { "Note ID is required." }
            userDoc(uid).collection("lecture_notes").document(note.id)
                .update(
                    mapOf(
                        "completed" to !note.completed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addCustomLectureNote(
        userId: String,
        course: Course,
        title: String,
        topic: String,
        content: String,
        keyFormula: String
    ): Result<Unit> {
        val path = "users/$userId/lecture_notes"
        return try {
            val uid = requireUserId(userId)
            val cleanTitle = title.trim()
            val cleanTopic = topic.trim().ifBlank { "Study Summary" }
            val cleanContent = content.trim()
            val cleanFormula = keyFormula.trim().take(300)

            require(cleanTitle.length in 2..140) { "Note title must be 2–140 characters." }
            require(cleanTopic.length in 2..80) { "Topic must be 2–80 characters." }
            require(cleanContent.length in 10..5000) { "Note content must be at least 10 characters." }

            val docRef = userDoc(uid).collection("lecture_notes").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "courseId" to course.id.ifBlank { "custom_course" },
                    "courseTitle" to course.title.take(120),
                    "track" to course.trackEnum.code,
                    "title" to cleanTitle,
                    "topic" to cleanTopic,
                    "content" to cleanContent,
                    "keyFormula" to cleanFormula,
                    "readMinutes" to ((cleanContent.length / 250L) + 2L).coerceIn(1L, 180L),
                    "bookmarked" to true,
                    "completed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordQuestionAnswer(
        userId: String,
        questionId: String,
        selectedIndex: Int
    ): Result<Unit> {
        val path = "users/$userId/exam_questions/$questionId"
        return try {
            val uid = requireUserId(userId)
            require(questionId.isNotBlank()) { "Question ID is required." }
            userDoc(uid).collection("exam_questions").document(questionId)
                .update(
                    mapOf(
                        "selectedIndex" to selectedIndex.toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun resetQuestions(userId: String, questionIds: List<String>): Result<Unit> {
        val path = "users/$userId/exam_questions"
        return try {
            val uid = requireUserId(userId)
            if (questionIds.isEmpty()) return Result.success(Unit)
            val batch = db.batch()
            questionIds.forEach { qId ->
                val ref = userDoc(uid).collection("exam_questions").document(qId)
                batch.update(
                    ref,
                    mapOf(
                        "selectedIndex" to -1L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveQuizAttempt(
        userId: String,
        track: AcademicTrack,
        subject: String,
        score: Int,
        totalQuestions: Int,
        durationSeconds: Int
    ): Result<Unit> {
        val path = "users/$userId/quiz_attempts"
        return try {
            val uid = requireUserId(userId)
            val safeTotal = totalQuestions.coerceIn(1, 200)
            val safeScore = score.coerceIn(0, safeTotal)
            val safeDuration = durationSeconds.coerceIn(0, 14400)
            val safeSubject = subject.trim().ifBlank { "Mixed Practice" }.take(80)

            userDoc(uid).collection("quiz_attempts").document()
                .set(
                    mapOf(
                        "userId" to uid,
                        "track" to track.code,
                        "subject" to safeSubject,
                        "score" to safeScore.toLong(),
                        "totalQuestions" to safeTotal.toLong(),
                        "durationSeconds" to safeDuration.toLong(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun purchasePremiumCourse(
        userId: String,
        course: Course,
        paymentMethod: PaymentMethod
    ): Result<Unit> {
        val path = "users/$userId/payment_records"
        return try {
            val uid = requireUserId(userId)
            require(course.id.isNotBlank()) { "Course ID is required." }
            val amount = course.priceNgn.coerceIn(100L, 1_000_000L)
            val refCode = "CA-${Random.nextInt(100000, 999999)}"

            val batch = db.batch()
            val payRef = userDoc(uid).collection("payment_records").document()
            batch.set(
                payRef,
                mapOf(
                    "userId" to uid,
                    "courseId" to course.id,
                    "courseTitle" to course.title.take(120),
                    "amountNgn" to amount,
                    "paymentMethod" to paymentMethod.code,
                    "referenceCode" to refCode,
                    "status" to "PAID",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val courseRef = userDoc(uid).collection("courses").document(course.id)
            batch.update(
                courseRef,
                mapOf(
                    "enrolled" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
