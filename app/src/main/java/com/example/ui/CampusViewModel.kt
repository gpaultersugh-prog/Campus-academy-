package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CampusRepository
import com.example.data.model.AcademicTrack
import com.example.data.model.Course
import com.example.data.model.ExamQuestion
import com.example.data.model.LectureNote
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentRecord
import com.example.data.model.QuizAttempt
import com.example.data.model.StudentAccount
import com.example.data.model.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CampusViewModel(
    private val repository: CampusRepository,
    private val currentUserId: String,
    defaultDisplayName: String,
    defaultEmail: String
) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureStudentInitialized(currentUserId, defaultDisplayName, defaultEmail)
                .onFailure { error ->
                    _statusMessage.value = error.localizedMessage ?: "Unable to sync Campus Academy starter content."
                }
        }
    }

    private fun <T> Flow<T>.asUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val studentAccountState: StateFlow<UiState<StudentAccount?>> =
        repository.observeStudentAccount(currentUserId).asUiState("student profile")

    val coursesState: StateFlow<UiState<List<Course>>> =
        repository.observeCourses(currentUserId).asUiState("courses")

    val lectureNotesState: StateFlow<UiState<List<LectureNote>>> =
        repository.observeLectureNotes(currentUserId).asUiState("lecture notes")

    val examQuestionsState: StateFlow<UiState<List<ExamQuestion>>> =
        repository.observeExamQuestions(currentUserId).asUiState("past questions")

    val paymentRecordsState: StateFlow<UiState<List<PaymentRecord>>> =
        repository.observePaymentRecords(currentUserId).asUiState("payment records")

    val quizAttemptsState: StateFlow<UiState<List<QuizAttempt>>> =
        repository.observeQuizAttempts(currentUserId).asUiState("quiz attempts")

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun saveStudentRegistration(
        fullName: String,
        email: String,
        track: AcademicTrack,
        institution: String,
        studyGoal: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveStudentRegistration(
                userId = currentUserId,
                fullName = fullName,
                email = email,
                track = track,
                institution = institution,
                studyGoal = studyGoal
            ).onSuccess {
                _statusMessage.value = "Student profile saved to Campus Academy."
                onSuccess()
            }.onFailure { error ->
                _statusMessage.value = error.localizedMessage ?: "Could not save profile."
            }
            _isBusy.value = false
        }
    }

    fun toggleCourseEnrollment(course: Course) {
        viewModelScope.launch {
            repository.toggleCourseEnrollment(currentUserId, course)
                .onSuccess {
                    _statusMessage.value = if (course.enrolled) {
                        "Unenrolled from ${course.code}"
                    } else {
                        "Enrolled in ${course.code}"
                    }
                }
                .onFailure { error ->
                    _statusMessage.value = error.localizedMessage ?: "Could not update enrollment."
                }
        }
    }

    fun advanceCourseLesson(course: Course) {
        viewModelScope.launch {
            repository.incrementCourseProgress(currentUserId, course)
                .onFailure { error ->
                    _statusMessage.value = error.localizedMessage ?: "Could not update progress."
                }
        }
    }

    fun toggleNoteBookmark(note: LectureNote) {
        viewModelScope.launch {
            repository.toggleNoteBookmark(currentUserId, note)
                .onFailure { error ->
                    _statusMessage.value = error.localizedMessage ?: "Could not update bookmark."
                }
        }
    }

    fun toggleNoteCompleted(note: LectureNote) {
        viewModelScope.launch {
            repository.toggleNoteCompleted(currentUserId, note)
                .onFailure { error ->
                    _statusMessage.value = error.localizedMessage ?: "Could not update note status."
                }
        }
    }

    fun addCustomLectureNote(
        course: Course,
        title: String,
        topic: String,
        content: String,
        keyFormula: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.addCustomLectureNote(
                userId = currentUserId,
                course = course,
                title = title,
                topic = topic,
                content = content,
                keyFormula = keyFormula
            ).onSuccess {
                _statusMessage.value = "Lecture note added to your library."
                onSuccess()
            }.onFailure { error ->
                _statusMessage.value = error.localizedMessage ?: "Could not save lecture note."
            }
            _isBusy.value = false
        }
    }

    fun selectAnswer(questionId: String, selectedIndex: Int) {
        viewModelScope.launch {
            repository.recordQuestionAnswer(currentUserId, questionId, selectedIndex)
                .onFailure { error ->
                    _statusMessage.value = error.localizedMessage ?: "Could not save answer."
                }
        }
    }

    fun resetTrackQuestions(questionIds: List<String>) {
        viewModelScope.launch {
            repository.resetQuestions(currentUserId, questionIds)
                .onSuccess {
                    _statusMessage.value = "Practice questions reset for a fresh attempt."
                }
                .onFailure { error ->
                    _statusMessage.value = error.localizedMessage ?: "Could not reset questions."
                }
        }
    }

    fun submitQuizAttempt(
        track: AcademicTrack,
        subject: String,
        score: Int,
        totalQuestions: Int,
        durationSeconds: Int
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveQuizAttempt(
                userId = currentUserId,
                track = track,
                subject = subject,
                score = score,
                totalQuestions = totalQuestions,
                durationSeconds = durationSeconds
            ).onSuccess {
                _statusMessage.value = "Quiz result saved: $score / $totalQuestions"
            }.onFailure { error ->
                _statusMessage.value = error.localizedMessage ?: "Could not save quiz attempt."
            }
            _isBusy.value = false
        }
    }

    fun purchasePremiumCourse(
        course: Course,
        paymentMethod: PaymentMethod,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.purchasePremiumCourse(currentUserId, course, paymentMethod)
                .onSuccess {
                    _statusMessage.value = "Payment recorded & ${course.title} unlocked!"
                    onSuccess()
                }
                .onFailure { error ->
                    _statusMessage.value = error.localizedMessage ?: "Payment failed."
                }
            _isBusy.value = false
        }
    }

    private companion object {
        const val TAG = "CampusViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
