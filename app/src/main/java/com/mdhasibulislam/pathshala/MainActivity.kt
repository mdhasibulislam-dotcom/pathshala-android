package com.mdhasibulislam.pathshala

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AppState {
    var screen by mutableStateOf("login")
    val backStack = mutableStateListOf<String>()
    var userId by mutableStateOf(DEMO_STUDENT_ID)
    var userName by mutableStateOf("")
    var selectedCourseId by mutableStateOf("course-physics")
    var selectedClassId by mutableStateOf("cls-phy-4")
    var courseQuery by mutableStateOf("")
    var courseCategory by mutableStateOf<CourseCategory?>(null)
    val courses = mutableStateListOf<Course>().apply { addAll(demoCourses) }
    val classes = mutableStateListOf<ClassItem>().apply { addAll(demoClasses) }
    val payments = mutableStateListOf<Payment>().apply { addAll(demoPayments) }
    val students = mutableStateListOf<Student>().apply { addAll(demoStudents) }
    val questionBank = mutableStateListOf<Mcq>().apply {
        addAll(demoMcqs)
        add(Mcq("mcq-extra-1", "ভরবেগের মাত্রা কোনটি?", listOf("[MLT⁻¹]", "[MLT⁻²]", "[ML²T⁻¹]", "[ML⁻¹T]"), 0, "ভরবেগ p = mv, মাত্রা [MLT⁻¹]।", "পদার্থ · নিউটনীয়"))
        add(Mcq("mcq-extra-2", "0.01 M HCl দ্রবণের pH কত?", listOf("1", "2", "3", "12"), 1, "pH = -log(0.01) = 2।", "রসায়ন · pH"))
    }
    val enrolled = mutableStateListOf<String>()
    val completedClasses = mutableStateListOf<String>()
    val readNotices = mutableStateListOf<String>()
    val playbackPositions = mutableStateMapOf<String, Float>()
    var lastAnswers by mutableStateOf<List<Int>>(emptyList())
    var lastExamTitle by mutableStateOf("গুণগত রসায়ন — মডেল টেস্ট ২")
    var lastExamTotalMarks by mutableStateOf(demoMcqs.size)
    var examKind by mutableStateOf(ExamKind.LIVE)
    var examDurationMinutes by mutableStateOf(10)
    var examSessionId by mutableStateOf(0)
    // Wall-clock start of the current exam; persisted so process death
    // deducts the dead time from the countdown instead of pausing it.
    var examStartedAtMillis by mutableStateOf(0L)
    var playerExpanded by mutableStateOf(false)
    private val messageState = mutableStateOf<String?>(null)
    var messageSeq by mutableStateOf(0)
    var message: String?
        get() = messageState.value
        set(value) {
            messageState.value = value
            if (value != null) messageSeq++
        }

    // ---- navigation: real back stack ----
    fun navigate(target: String) {
        if (target == screen) return
        backStack.add(screen)
        screen = target
    }

    /** Switch root (bottom tabs / login / logout): stack resets. */
    fun replace(target: String) {
        backStack.clear()
        screen = target
    }

    /** Tab switch inside a section: keep the entry point below on the stack. */
    fun switchTab(target: String) {
        screen = target
    }

    /** Swap current screen without touching the stack (mcq -> result). */
    fun replaceCurrent(target: String) {
        screen = target
    }

    fun goBack(fallback: String = "home") {
        screen = if (backStack.isNotEmpty()) backStack.removeAt(backStack.lastIndex) else fallback
    }

    // ---- session ----
    fun startSession(name: String) {
        userId = DEMO_STUDENT_ID
        userName = name.ifBlank { "হাসিবুল ইসলাম" }
        enrolled.clear()
        enrolled.addAll(listOf("course-physics", "course-chemistry", "course-math"))
        completedClasses.clear()
        completedClasses.addAll(listOf("cls-phy-1", "cls-phy-2", "cls-phy-3"))
        readNotices.clear()
        playbackPositions.clear()
        examStartedAtMillis = 0L
        playerExpanded = false
        lastAnswers = emptyList()
        courseQuery = ""
        courseCategory = null
        selectedCourseId = "course-physics"
        selectedClassId = "cls-phy-4"
        replace("home")
    }

    fun logout() {
        userName = ""
        enrolled.clear()
        completedClasses.clear()
        readNotices.clear()
        playbackPositions.clear()
        examStartedAtMillis = 0L
        playerExpanded = false
        lastAnswers = emptyList()
        courseQuery = ""
        courseCategory = null
        replace("login")
    }

    // ---- lookups / derived data ----
    fun course(id: String): Course = courses.firstOrNull { it.id == id } ?: courses.first()
    fun classItem(id: String): ClassItem = classes.firstOrNull { it.id == id } ?: classes.first()
    fun classCount(courseId: String): Int = classes.count { it.courseId == courseId }
    fun examCount(courseId: String): Int = classes.count { it.courseId == courseId && it.type == ClassType.EXAM }

    fun isEnrolled(courseId: String): Boolean =
        enrolled.contains(courseId) ||
            payments.any { it.studentId == userId && it.courseId == courseId && it.status == PaymentStatus.APPROVED }

    fun hasPendingPayment(courseId: String): Boolean =
        payments.any { it.studentId == userId && it.courseId == courseId && it.status == PaymentStatus.PENDING }

    fun latestRejectedPayment(courseId: String): Payment? =
        payments.lastOrNull { it.studentId == userId && it.courseId == courseId && it.status == PaymentStatus.REJECTED }

    fun canAccess(item: ClassItem): Boolean = item.isFreePreview || isEnrolled(item.courseId)

    fun progressOf(courseId: String): Int {
        val items = classes.filter { it.courseId == courseId }
        if (items.isEmpty()) return 0
        val done = items.count { completedClasses.contains(it.id) }
        return done * 100 / items.size
    }

    fun startExam(title: String, kind: ExamKind, durationMinutes: Int, totalMarks: Int = demoMcqs.size, replaceCurrent: Boolean = false) {
        lastExamTitle = title
        examKind = kind
        examDurationMinutes = durationMinutes
        lastExamTotalMarks = totalMarks
        examStartedAtMillis = System.currentTimeMillis()
        examSessionId++
        if (replaceCurrent) screen = "mcq" else navigate("mcq")
    }

    fun openCourses(query: String = "", category: CourseCategory? = null) {
        courseQuery = query
        courseCategory = category
        navigate("courses")
    }
}

class AppViewModel : ViewModel() {
    val state = AppState()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Green, onPrimary = Color.White,
                    background = Color.White, surface = Color.White,
                    onBackground = Ink, onSurface = Ink
                )
            ) { PathshalaApp() }
        }
    }
}

@Composable
fun PathshalaApp() {
    // ViewModel keeps AppState across rotation; rememberSaveable below keeps
    // navigation/session essentials across process death.
    val vm: AppViewModel = viewModel()
    val state = vm.state
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var savedScreen by rememberSaveable { mutableStateOf(state.screen) }
    var savedStack by rememberSaveable { mutableStateOf<ArrayList<String>>(arrayListOf()) }
    var savedUserName by rememberSaveable { mutableStateOf(state.userName) }
    var savedCourseId by rememberSaveable { mutableStateOf(state.selectedCourseId) }
    var savedClassId by rememberSaveable { mutableStateOf(state.selectedClassId) }
    var savedEnrolled by rememberSaveable { mutableStateOf<ArrayList<String>>(arrayListOf()) }
    var savedCompleted by rememberSaveable { mutableStateOf<ArrayList<String>>(arrayListOf()) }
    var savedRead by rememberSaveable { mutableStateOf<ArrayList<String>>(arrayListOf()) }
    var savedAnswers by rememberSaveable { mutableStateOf<ArrayList<Int>>(arrayListOf()) }
    var savedExamTitle by rememberSaveable { mutableStateOf(state.lastExamTitle) }
    var savedExamSession by rememberSaveable { mutableStateOf(0) }
    var savedExamKind by rememberSaveable { mutableStateOf(state.examKind.name) }
    var savedExamDuration by rememberSaveable { mutableStateOf(state.examDurationMinutes) }
    var savedExamTotalMarks by rememberSaveable { mutableStateOf(state.lastExamTotalMarks) }
    var savedExamStartedAt by rememberSaveable { mutableStateOf(0L) }
    // Playback positions encoded "classId=seconds" (demo-scale list).
    var savedPlayback by rememberSaveable { mutableStateOf<ArrayList<String>>(arrayListOf()) }

    // Restore once after process death (fresh ViewModel + restored bundle).
    remember {
        if (state.screen == "login" && savedScreen != "login" && savedUserName.isNotBlank()) {
            state.userName = savedUserName
            state.selectedCourseId = savedCourseId
            state.selectedClassId = savedClassId
            state.enrolled.clear(); state.enrolled.addAll(savedEnrolled)
            state.completedClasses.clear(); state.completedClasses.addAll(savedCompleted)
            state.readNotices.clear(); state.readNotices.addAll(savedRead)
            state.lastAnswers = savedAnswers.toList()
            state.lastExamTitle = savedExamTitle
            state.examSessionId = savedExamSession
            state.examKind = runCatching { ExamKind.valueOf(savedExamKind) }.getOrDefault(ExamKind.LIVE)
            state.examDurationMinutes = savedExamDuration.coerceAtLeast(1)
            state.lastExamTotalMarks = savedExamTotalMarks
            state.examStartedAtMillis = savedExamStartedAt
            state.playbackPositions.clear()
            savedPlayback.forEach { entry ->
                val sep = entry.lastIndexOf('=')
                if (sep > 0) entry.substring(sep + 1).toFloatOrNull()?.let { pos ->
                    state.playbackPositions[entry.substring(0, sep)] = pos
                }
            }
            state.backStack.clear(); state.backStack.addAll(savedStack)
            state.screen = savedScreen
        }
        true
    }
    SideEffect {
        savedScreen = state.screen
        savedStack = ArrayList(state.backStack)
        savedUserName = state.userName
        savedCourseId = state.selectedCourseId
        savedClassId = state.selectedClassId
        savedEnrolled = ArrayList(state.enrolled)
        savedCompleted = ArrayList(state.completedClasses)
        savedRead = ArrayList(state.readNotices)
        savedAnswers = ArrayList(state.lastAnswers)
        savedExamTitle = state.lastExamTitle
        savedExamSession = state.examSessionId
        savedExamKind = state.examKind.name
        savedExamDuration = state.examDurationMinutes
        savedExamTotalMarks = state.lastExamTotalMarks
        savedExamStartedAt = state.examStartedAtMillis
    }
    // Playback map changes don't recompose this screen; observe it directly
    // so saved state stays current for process-death restore.
    LaunchedEffect(state) {
        snapshotFlow { state.playbackPositions.toMap() }.collectLatest { positions ->
            savedPlayback = ArrayList(positions.map { (id, pos) -> "$id=$pos" })
        }
    }

    LaunchedEffect(state.messageSeq) {
        state.message?.let {
            scope.launch {
                snackbar.currentSnackbarData?.dismiss()
                snackbar.showSnackbar(it)
            }
        }
    }

    val studentMain = setOf("home", "courses", "myCourses", "exams", "notices", "profile")
    val adminMain = setOf("adminDashboard", "adminCourses", "adminStudents", "adminPayments", "adminMore")
    val adminSub = setOf("adminAddClass", "adminQuestions")

    // MCQ screen installs its own BackHandler (exit confirm); don't fight it.
    BackHandler(enabled = state.screen != "login" && state.screen != "home" && state.screen != "mcq") {
        state.goBack()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = Color.White,
        bottomBar = {
            when (state.screen) {
                in studentMain -> BottomTabs(
                    studentTabs,
                    selected = when (state.screen) {
                        "home", "courses" -> "Home"
                        "myCourses" -> "My Courses"
                        "exams" -> "Exams"
                        "notices" -> "Notices"
                        else -> "Profile"
                    }
                ) { tab ->
                    state.replace(
                        when (tab) {
                            "Home" -> "home"; "My Courses" -> "myCourses"; "Exams" -> "exams"
                            "Notices" -> "notices"; else -> "profile"
                        }
                    )
                }
                in adminMain, in adminSub -> BottomTabs(
                    adminTabs,
                    selected = when (state.screen) {
                        "adminDashboard" -> "Dashboard"
                        "adminCourses", "adminAddClass" -> "Courses"
                        "adminStudents" -> "Students"
                        "adminPayments" -> "Payments"
                        else -> "More"
                    }
                ) { tab ->
                    state.switchTab(
                        when (tab) {
                            "Dashboard" -> "adminDashboard"; "Courses" -> "adminCourses"
                            "Students" -> "adminStudents"; "Payments" -> "adminPayments"; else -> "adminMore"
                        }
                    )
                }
            }
        }
    ) { padding ->
        val immersivePlayer = state.screen == "player" && state.playerExpanded
        Box(
            Modifier.fillMaxSize().background(Color.White)
                .then(if (immersivePlayer) Modifier else Modifier.padding(bottom = padding.calculateBottomPadding()).statusBarsPadding())
                .then(if (immersivePlayer || state.screen in studentMain || state.screen in adminMain || state.screen in adminSub) Modifier else Modifier.navigationBarsPadding())
        ) {
            when (state.screen) {
                "login" -> LoginScreen(state)
                "home" -> HomeScreen(state)
                "courses" -> CourseListScreen(state)
                "courseDetails" -> CourseDetailsScreen(state)
                "myCourses" -> MyCoursesScreen(state)
                "classList" -> ClassListScreen(state)
                "player" -> PlayerScreen(state)
                "pdf" -> PdfScreen(state)
                "exams" -> ExamListScreen(state)
                "mcq" -> McqScreen(state)
                "result" -> ResultScreen(state)
                "notices" -> NoticesScreen(state)
                "profile" -> ProfileScreen(state)
                "adminDashboard" -> AdminDashboardScreen(state)
                "adminCourses" -> AdminCoursesScreen(state)
                "adminAddClass" -> AdminAddClassScreen(state)
                "adminStudents" -> AdminStudentsScreen(state)
                "adminPayments" -> AdminPaymentsScreen(state)
                "adminQuestions" -> AdminQuestionsScreen(state)
                "adminMore" -> AdminMoreScreen(state)
                else -> HomeScreen(state)
            }
        }
    }
}
