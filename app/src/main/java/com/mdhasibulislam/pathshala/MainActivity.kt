package com.mdhasibulislam.pathshala

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

class AppState {
    var screen by mutableStateOf("login")
    var userName by mutableStateOf("হাসিবুল ইসলাম")
    var selectedCourseId by mutableStateOf(1)
    var selectedClassId by mutableStateOf(4)
    var courseQuery by mutableStateOf("")
    var courseCategory by mutableStateOf("সব")
    val courses = mutableStateListOf<Course>().apply { addAll(demoCourses) }
    val classes = mutableStateListOf<ClassItem>().apply { addAll(demoClasses) }
    val payments = mutableStateListOf<Payment>().apply { addAll(demoPayments) }
    val students = mutableStateListOf<Student>().apply { addAll(demoStudents) }
    val questionBank = mutableStateListOf<String>().apply {
        addAll(demoMcqs.map { it.question })
        add("ভরবেগের মাত্রা কোনটি?")
        add("0.01 M HCl দ্রবণের pH কত?")
    }
    val enrolled = mutableStateListOf(1, 2, 3)
    val pendingEnroll = mutableStateListOf<Int>()
    val completedClasses = mutableStateListOf(1, 2, 3)
    val readNotices = mutableStateListOf<Int>()
    var lastAnswers by mutableStateOf<List<Int>>(emptyList())
    var lastExamTitle by mutableStateOf("গুণগত রসায়ন — মডেল টেস্ট ২")
    var message by mutableStateOf<String?>(null)

    fun course(id: Int): Course = courses.firstOrNull { it.id == id } ?: courses.first()
    fun classItem(id: Int): ClassItem = classes.firstOrNull { it.id == id } ?: classes.first()
    fun progressOf(courseId: Int): Int {
        val total = classes.count { it.courseId == courseId }
        if (total == 0) return 0
        val done = classes.count { it.courseId == courseId && completedClasses.contains(it.id) }
        // Demo baseline so preview percentages look alive before backend exists.
        val base = when (courseId) { 1 -> 62; 2 -> 28; 3 -> 8; else -> 0 }
        return (base + done * 2).coerceAtMost(100)
    }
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
    val state = remember { AppState() }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.message) {
        state.message?.let {
            scope.launch { snackbar.showSnackbar(it) }
            state.message = null
        }
    }

    val studentMain = setOf("home", "courses", "myCourses", "exams", "notices", "profile")
    val adminMain = setOf("adminDashboard", "adminCourses", "adminStudents", "adminPayments", "adminMore", "adminAddClass", "adminQuestions")

    fun backTarget(): String = when (state.screen) {
        "courseDetails" -> "courses"
        "classList" -> "myCourses"
        "player", "pdf" -> "classList"
        "mcq" -> "exams"
        "result" -> "exams"
        "adminAddClass", "adminQuestions" -> "adminMore"
        in adminMain -> "profile"
        in studentMain -> "home"
        else -> "login"
    }

    BackHandler(enabled = state.screen != "login" && state.screen != "home") {
        state.screen = backTarget()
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
                    state.screen = when (tab) {
                        "Home" -> "home"; "My Courses" -> "myCourses"; "Exams" -> "exams"
                        "Notices" -> "notices"; else -> "profile"
                    }
                }
                in adminMain -> BottomTabs(
                    adminTabs,
                    selected = when (state.screen) {
                        "adminDashboard" -> "Dashboard"
                        "adminCourses" -> "Courses"
                        "adminStudents" -> "Students"
                        "adminPayments" -> "Payments"
                        else -> "More"
                    }
                ) { tab ->
                    state.screen = when (tab) {
                        "Dashboard" -> "adminDashboard"; "Courses" -> "adminCourses"
                        "Students" -> "adminStudents"; "Payments" -> "adminPayments"; else -> "adminMore"
                    }
                }
            }
        }
    ) { padding ->
        Box(
            Modifier.fillMaxSize().background(Color.White)
                .padding(bottom = padding.calculateBottomPadding())
                .statusBarsPadding()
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
