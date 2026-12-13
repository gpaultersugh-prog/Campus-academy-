package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOutUser
import com.example.data.CampusRepository
import com.example.data.model.AcademicTrack
import com.example.data.model.LectureNote
import com.example.data.model.UiState
import com.example.ui.CampusViewModel
import com.example.ui.screens.CampusDestination
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LectureNoteReaderDialog
import com.example.ui.screens.PastQuestionsScreen
import com.example.ui.screens.PremiumCoursesScreen
import com.example.ui.screens.StudentLoginScreen
import com.example.ui.screens.StudentRegistrationScreen
import com.example.ui.screens.TrackCoursesScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.CampusAcademyTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CampusAcademyTheme {
                CampusAcademyApp()
            }
        }
    }
}

private enum class UnauthScreen {
    WELCOME,
    LOGIN,
    REGISTER
}

@Composable
fun CampusAcademyApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var autoSignInChecked by remember { mutableStateOf(Firebase.auth.currentUser != null) }
    var unauthScreen by remember { mutableStateOf(UnauthScreen.WELCOME) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                    autoSignInChecked = true
                },
                onUnauthenticated = {
                    autoSignInChecked = true
                },
                scope = scope
            )
        } else {
            autoSignInChecked = true
        }
    }

    val user = currentUser
    if (!autoSignInChecked) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
    } else if (user == null) {
        when (unauthScreen) {
            UnauthScreen.WELCOME -> WelcomeScreen(
                onNavigateToLogin = { unauthScreen = UnauthScreen.LOGIN },
                onNavigateToRegister = { unauthScreen = UnauthScreen.REGISTER }
            )
            UnauthScreen.LOGIN -> StudentLoginScreen(
                isRegistrationIntent = false,
                onBack = { unauthScreen = UnauthScreen.WELCOME },
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
            UnauthScreen.REGISTER -> StudentLoginScreen(
                isRegistrationIntent = true,
                onBack = { unauthScreen = UnauthScreen.WELCOME },
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        }
    } else {
        key(user.uid) {
            AuthenticatedCampusPortal(
                user = user,
                onSignOut = {
                    unauthScreen = UnauthScreen.WELCOME
                    signOutUser(
                        credentialManager = credentialManager,
                        scope = scope,
                        onSignOutComplete = { currentUser = null }
                    )
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedCampusPortal(
    user: FirebaseUser,
    onSignOut: () -> Unit
) {
    val uid = user.uid
    val campusViewModel: CampusViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                CampusViewModel(
                    repository = CampusRepository(db),
                    currentUserId = uid,
                    defaultDisplayName = user.displayName ?: "Campus Student",
                    defaultEmail = user.email ?: "student@campus.edu"
                )
            }
        }
    )

    val accountState by campusViewModel.studentAccountState.collectAsStateWithLifecycle()
    val coursesState by campusViewModel.coursesState.collectAsStateWithLifecycle()
    val notesState by campusViewModel.lectureNotesState.collectAsStateWithLifecycle()
    val questionsState by campusViewModel.examQuestionsState.collectAsStateWithLifecycle()
    val paymentsState by campusViewModel.paymentRecordsState.collectAsStateWithLifecycle()
    val attemptsState by campusViewModel.quizAttemptsState.collectAsStateWithLifecycle()
    val statusMessage by campusViewModel.statusMessage.collectAsStateWithLifecycle()
    val isBusy by campusViewModel.isBusy.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            campusViewModel.clearStatusMessage()
        }
    }

    val studentAccount = (accountState as? UiState.Success)?.data
    val courses = (coursesState as? UiState.Success)?.data.orEmpty()
    val notes = (notesState as? UiState.Success)?.data.orEmpty()
    val questions = (questionsState as? UiState.Success)?.data.orEmpty()
    val payments = (paymentsState as? UiState.Success)?.data.orEmpty()
    val attempts = (attemptsState as? UiState.Success)?.data.orEmpty()

    if (accountState is UiState.Loading) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
        return
    }

    if (accountState is UiState.Error) {
        val errorMsg = (accountState as UiState.Error).message
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Unable to load student account",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = errorMsg,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
                )
                TextButton(onClick = onSignOut) {
                    Text("Sign Out")
                }
            }
        }
        return
    }

    // Force initial Student Registration page if not completed yet
    if (studentAccount == null || !studentAccount.registrationCompleted) {
        StudentRegistrationScreen(
            initialName = studentAccount?.fullName ?: (user.displayName ?: ""),
            initialEmail = studentAccount?.email ?: (user.email ?: ""),
            initialTrack = studentAccount?.trackEnum ?: AcademicTrack.JAMB,
            initialInstitution = studentAccount?.institution ?: "",
            initialGoal = studentAccount?.studyGoal ?: "",
            isEditingExisting = false,
            isBusy = isBusy,
            onBack = null,
            onSubmit = { name, email, track, inst, goal ->
                campusViewModel.saveStudentRegistration(name, email, track, inst, goal)
            }
        )
        return
    }

    var destination by remember { mutableStateOf(CampusDestination.HOME) }
    var pastQuestionTrackFilter by remember { mutableStateOf<AcademicTrack?>(null) }
    var dashboardNoteToRead by remember { mutableStateOf<LectureNote?>(null) }
    var trackNoteToRead by remember { mutableStateOf<LectureNote?>(null) }
    var showAccountMenu by remember { mutableStateOf(false) }

    if (destination == CampusDestination.PROFILE_EDIT) {
        StudentRegistrationScreen(
            initialName = studentAccount.fullName,
            initialEmail = studentAccount.email,
            initialTrack = studentAccount.trackEnum,
            initialInstitution = studentAccount.institution,
            initialGoal = studentAccount.studyGoal,
            isEditingExisting = true,
            isBusy = isBusy,
            onBack = { destination = CampusDestination.HOME },
            onSubmit = { name, email, track, inst, goal ->
                campusViewModel.saveStudentRegistration(name, email, track, inst, goal) {
                    destination = CampusDestination.HOME
                }
            }
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 680.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = { Text(destination.title) },
                    navigationIcon = {
                        if (destination != CampusDestination.HOME) {
                            IconButton(
                                onClick = { destination = CampusDestination.HOME },
                                modifier = Modifier.testTag("top_back_home_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to dashboard"
                                )
                            }
                        }
                    },
                    actions = {
                        Box {
                            IconButton(
                                onClick = { showAccountMenu = true },
                                modifier = Modifier.testTag("account_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Account options"
                                )
                            }
                            DropdownMenu(
                                expanded = showAccountMenu,
                                onDismissRequest = { showAccountMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Edit Student Profile") },
                                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                    onClick = {
                                        showAccountMenu = false
                                        destination = CampusDestination.PROFILE_EDIT
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Sign Out") },
                                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                                    onClick = {
                                        showAccountMenu = false
                                        onSignOut()
                                    }
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar {
                        BottomNavItem(
                            selected = destination == CampusDestination.HOME,
                            icon = Icons.Default.Home,
                            label = "Home",
                            tag = "nav_home",
                            onClick = { destination = CampusDestination.HOME }
                        )
                        BottomNavItem(
                            selected = destination in listOf(
                                CampusDestination.JAMB,
                                CampusDestination.SECONDARY,
                                CampusDestination.UNIVERSITY,
                                CampusDestination.ENGINEERING
                            ),
                            icon = Icons.Default.School,
                            label = "Courses",
                            tag = "nav_courses",
                            onClick = {
                                destination = when (studentAccount.trackEnum) {
                                    AcademicTrack.SECONDARY -> CampusDestination.SECONDARY
                                    AcademicTrack.UNIVERSITY -> CampusDestination.UNIVERSITY
                                    AcademicTrack.ENGINEERING -> CampusDestination.ENGINEERING
                                    else -> CampusDestination.JAMB
                                }
                            }
                        )
                        BottomNavItem(
                            selected = destination == CampusDestination.PAST_QUESTIONS,
                            icon = Icons.Default.Quiz,
                            label = "Past Qs",
                            tag = "nav_past_questions",
                            onClick = {
                                pastQuestionTrackFilter = null
                                destination = CampusDestination.PAST_QUESTIONS
                            }
                        )
                        BottomNavItem(
                            selected = destination == CampusDestination.PREMIUM,
                            icon = Icons.Default.WorkspacePremium,
                            label = "Premium",
                            tag = "nav_premium",
                            onClick = { destination = CampusDestination.PREMIUM }
                        )
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail {
                        NavigationRailItem(
                            selected = destination == CampusDestination.HOME,
                            onClick = { destination = CampusDestination.HOME },
                            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                            label = { Text("Home") }
                        )
                        NavigationRailItem(
                            selected = destination in listOf(
                                CampusDestination.JAMB,
                                CampusDestination.SECONDARY,
                                CampusDestination.UNIVERSITY,
                                CampusDestination.ENGINEERING
                            ),
                            onClick = { destination = CampusDestination.JAMB },
                            icon = { Icon(Icons.Default.School, contentDescription = "Courses") },
                            label = { Text("Courses") }
                        )
                        NavigationRailItem(
                            selected = destination == CampusDestination.PAST_QUESTIONS,
                            onClick = {
                                pastQuestionTrackFilter = null
                                destination = CampusDestination.PAST_QUESTIONS
                            },
                            icon = { Icon(Icons.Default.Quiz, contentDescription = "Past Questions") },
                            label = { Text("Past Qs") }
                        )
                        NavigationRailItem(
                            selected = destination == CampusDestination.PREMIUM,
                            onClick = { destination = CampusDestination.PREMIUM },
                            icon = { Icon(Icons.Default.WorkspacePremium, contentDescription = "Premium") },
                            label = { Text("Premium") }
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (destination) {
                        CampusDestination.HOME -> HomeDashboardScreen(
                            student = studentAccount,
                            courses = courses,
                            notes = notes,
                            attempts = attempts,
                            onNavigate = { target ->
                                if (target == CampusDestination.PAST_QUESTIONS) {
                                    pastQuestionTrackFilter = null
                                }
                                destination = target
                            },
                            onOpenNote = { note -> dashboardNoteToRead = note }
                        )
                        CampusDestination.JAMB -> TrackCoursesScreen(
                            track = AcademicTrack.JAMB,
                            courses = courses,
                            notes = notes,
                            isBusy = isBusy,
                            onBackHome = { destination = CampusDestination.HOME },
                            onOpenPastQuestions = {
                                pastQuestionTrackFilter = AcademicTrack.JAMB
                                destination = CampusDestination.PAST_QUESTIONS
                            },
                            onToggleEnroll = campusViewModel::toggleCourseEnrollment,
                            onAdvanceLesson = campusViewModel::advanceCourseLesson,
                            onToggleBookmark = campusViewModel::toggleNoteBookmark,
                            onToggleCompleted = campusViewModel::toggleNoteCompleted,
                            onAddCustomNote = campusViewModel::addCustomLectureNote,
                            selectedNoteToRead = trackNoteToRead,
                            onSelectNoteToRead = { trackNoteToRead = it }
                        )
                        CampusDestination.SECONDARY -> TrackCoursesScreen(
                            track = AcademicTrack.SECONDARY,
                            courses = courses,
                            notes = notes,
                            isBusy = isBusy,
                            onBackHome = { destination = CampusDestination.HOME },
                            onOpenPastQuestions = {
                                pastQuestionTrackFilter = AcademicTrack.SECONDARY
                                destination = CampusDestination.PAST_QUESTIONS
                            },
                            onToggleEnroll = campusViewModel::toggleCourseEnrollment,
                            onAdvanceLesson = campusViewModel::advanceCourseLesson,
                            onToggleBookmark = campusViewModel::toggleNoteBookmark,
                            onToggleCompleted = campusViewModel::toggleNoteCompleted,
                            onAddCustomNote = campusViewModel::addCustomLectureNote,
                            selectedNoteToRead = trackNoteToRead,
                            onSelectNoteToRead = { trackNoteToRead = it }
                        )
                        CampusDestination.UNIVERSITY -> TrackCoursesScreen(
                            track = AcademicTrack.UNIVERSITY,
                            courses = courses,
                            notes = notes,
                            isBusy = isBusy,
                            onBackHome = { destination = CampusDestination.HOME },
                            onOpenPastQuestions = {
                                pastQuestionTrackFilter = AcademicTrack.UNIVERSITY
                                destination = CampusDestination.PAST_QUESTIONS
                            },
                            onToggleEnroll = campusViewModel::toggleCourseEnrollment,
                            onAdvanceLesson = campusViewModel::advanceCourseLesson,
                            onToggleBookmark = campusViewModel::toggleNoteBookmark,
                            onToggleCompleted = campusViewModel::toggleNoteCompleted,
                            onAddCustomNote = campusViewModel::addCustomLectureNote,
                            selectedNoteToRead = trackNoteToRead,
                            onSelectNoteToRead = { trackNoteToRead = it }
                        )
                        CampusDestination.ENGINEERING -> TrackCoursesScreen(
                            track = AcademicTrack.ENGINEERING,
                            courses = courses,
                            notes = notes,
                            isBusy = isBusy,
                            onBackHome = { destination = CampusDestination.HOME },
                            onOpenPastQuestions = {
                                pastQuestionTrackFilter = AcademicTrack.ENGINEERING
                                destination = CampusDestination.PAST_QUESTIONS
                            },
                            onToggleEnroll = campusViewModel::toggleCourseEnrollment,
                            onAdvanceLesson = campusViewModel::advanceCourseLesson,
                            onToggleBookmark = campusViewModel::toggleNoteBookmark,
                            onToggleCompleted = campusViewModel::toggleNoteCompleted,
                            onAddCustomNote = campusViewModel::addCustomLectureNote,
                            selectedNoteToRead = trackNoteToRead,
                            onSelectNoteToRead = { trackNoteToRead = it }
                        )
                        CampusDestination.PAST_QUESTIONS -> PastQuestionsScreen(
                            questions = questions,
                            attempts = attempts,
                            isBusy = isBusy,
                            initialTrackFilter = pastQuestionTrackFilter,
                            onBackHome = { destination = CampusDestination.HOME },
                            onSelectAnswer = campusViewModel::selectAnswer,
                            onResetQuestions = campusViewModel::resetTrackQuestions,
                            onSubmitAttempt = campusViewModel::submitQuizAttempt
                        )
                        CampusDestination.PREMIUM -> PremiumCoursesScreen(
                            courses = courses,
                            payments = payments,
                            isBusy = isBusy,
                            onBackHome = { destination = CampusDestination.HOME },
                            onPurchaseCourse = campusViewModel::purchasePremiumCourse
                        )
                        CampusDestination.PROFILE_EDIT -> Unit
                    }
                }
            }
        }
    }

    if (dashboardNoteToRead != null) {
        val currentNote = notes.firstOrNull { it.id == dashboardNoteToRead!!.id } ?: dashboardNoteToRead!!
        LectureNoteReaderDialog(
            note = currentNote,
            onDismiss = { dashboardNoteToRead = null },
            onToggleBookmark = { campusViewModel.toggleNoteBookmark(currentNote) },
            onToggleCompleted = { campusViewModel.toggleNoteCompleted(currentNote) }
        )
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.BottomNavItem(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tag: String,
    onClick: () -> Unit
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = { Icon(imageVector = icon, contentDescription = label) },
        label = { Text(label) },
        modifier = Modifier.testTag(tag)
    )
}
