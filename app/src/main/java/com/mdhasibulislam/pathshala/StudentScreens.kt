package com.mdhasibulislam.pathshala

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
private fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 14.dp),
        content = content
    )
}

// ---------- Login ----------
@Composable
fun LoginScreen(state: AppState) {
    var id by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var signup by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var otpDialog by remember { mutableStateOf(false) }
    var otp by remember { mutableStateOf("") }
    var forgotDialog by remember { mutableStateOf(false) }

    fun doLogin() {
        when {
            signup && name.trim().length < 3 -> error = "তোমার নাম লিখো"
            id.trim().length < 6 -> error = "সঠিক মোবাইল নম্বর / ইমেইল দাও"
            pass.length < 4 -> error = "পাসওয়ার্ড কমপক্ষে ৪ অক্ষরের হতে হবে"
            else -> {
                error = null
                state.startSession(if (signup) name.trim() else "হাসিবুল ইসলাম")
                state.message = if (signup) "অ্যাকাউন্ট তৈরি হয়েছে (demo)" else "স্বাগতম, ${state.userName} (demo login)"
            }
        }
    }

    ScreenColumn {
        Column(Modifier.fillMaxWidth().padding(top = 34.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Logo(62)
            Spacer(Modifier.height(16.dp))
            Text("পাঠশালা", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("ভর্তি ও HSC প্রস্তুতির সব ক্লাস, এক অ্যাপেই", fontSize = 13.5.sp, color = Muted, modifier = Modifier.padding(top = 5.dp))
        }
        Spacer(Modifier.height(36.dp))
        if (signup) {
            Field("তোমার নাম", name, { name = it }, "পুরো নাম লিখো")
            Spacer(Modifier.height(16.dp))
        }
        Field("মোবাইল নম্বর / ইমেইল", id, { id = it }, "01XXXXXXXXX", keyboard = KeyboardType.Email)
        Spacer(Modifier.height(16.dp))
        Field("পাসওয়ার্ড", pass, { pass = it }, "••••••••", password = true, showPassword = showPass,
            onTogglePassword = { showPass = !showPass }, keyboard = KeyboardType.Password)
        if (!signup) {
            Text("পাসওয়ার্ড ভুলে গেছো?", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = Green,
                modifier = Modifier.align(Alignment.End).clickable { forgotDialog = true }.padding(top = 11.dp, bottom = 4.dp))
        }
        error?.let {
            Text(it, color = Red, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
        }
        Spacer(Modifier.height(18.dp))
        PrimaryBtn(if (signup) "অ্যাকাউন্ট খোলো" else "লগইন করো", Modifier.fillMaxWidth()) { doLogin() }
        Row(Modifier.fillMaxWidth().padding(vertical = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(Modifier.weight(1f), color = BorderCol)
            Text("  অথবা  ", color = Faint, fontSize = 12.5.sp)
            HorizontalDivider(Modifier.weight(1f), color = BorderCol)
        }
        GhostBtn("OTP দিয়ে লগইন", Modifier.fillMaxWidth()) { otpDialog = true }
        Spacer(Modifier.height(28.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text(if (signup) "অ্যাকাউন্ট আছে? " else "অ্যাকাউন্ট নেই? ", color = Muted, fontSize = 14.5.sp)
            Text(if (signup) "লগইন করো" else "নতুন অ্যাকাউন্ট খোলো", color = Green, fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold, modifier = Modifier.clickable { signup = !signup; error = null })
        }
        Spacer(Modifier.height(18.dp))
        Text("Admin Panel (demo)", color = Faint, fontSize = 13.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally).heightIn(min = 48.dp)
                .clickable { state.navigate("adminDashboard") }.padding(horizontal = 12.dp, vertical = 14.dp))
        Text("Demo entry — release build-এ admin role login ছাড়া ঢোকা যাবে না",
            color = Faint, fontSize = 11.5.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
    }

    if (otpDialog) {
        AlertDialog(
            onDismissRequest = { otpDialog = false },
            title = { Text("OTP দিয়ে লগইন") },
            text = {
                Column {
                    Text("Demo: যেকোনো ৪ সংখ্যার কোড দিলেই চলবে। আসল OTP backend-এর সঙ্গে আসবে।", color = Muted, fontSize = 14.sp)
                    Spacer(Modifier.height(14.dp))
                    Field("OTP কোড", otp, { otp = it.filter { c -> c.isDigit() }.take(6) }, "1234", keyboard = KeyboardType.Number)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (otp.length >= 4) { otpDialog = false; state.startSession("হাসিবুল ইসলাম"); state.message = "OTP login সফল (demo)" }
                    else state.message = "৪ সংখ্যার OTP দাও"
                }) { Text("যাচাই করো", color = Green, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { otpDialog = false }) { Text("বাতিল", color = Muted) } }
        )
    }
    if (forgotDialog) {
        AlertDialog(
            onDismissRequest = { forgotDialog = false },
            title = { Text("পাসওয়ার্ড ভুলে গেছো?") },
            text = { Text("Demo version-এ password reset নেই। Backend চালু হলে মোবাইল/ইমেইলে reset link যাবে। আপাতত যেকোনো ৪+ অক্ষরের পাসওয়ার্ড দিয়ে লগইন করো।", color = Muted, fontSize = 14.sp) },
            confirmButton = { TextButton(onClick = { forgotDialog = false }) { Text("বুঝেছি", color = Green, fontWeight = FontWeight.Bold) } }
        )
    }
}

// ---------- Home ----------
@Composable
fun HomeScreen(state: AppState) {
    // Derived from data: live class = isLive-flagged item; continue =
    // in-progress enrolled class first, else first incomplete enrolled class.
    val liveItem = state.classes.firstOrNull { it.isLive && it.type == ClassType.VIDEO }
    val liveCourse = liveItem?.let { state.course(it.courseId) }
    val enrolledVideos = state.classes.filter {
        it.type == ClassType.VIDEO && state.isEnrolled(it.courseId) &&
            !state.completedClasses.contains(it.id)
    }
    val continueItem = enrolledVideos.firstOrNull {
        val pos = state.playbackPositions[it.id] ?: 0f
        pos > 0f && (it.durationSec <= 0 || pos < it.durationSec)
    } ?: enrolledVideos.firstOrNull()
    val continueCourse = continueItem?.let { state.course(it.courseId) }
    val nextExam = demoExams.firstOrNull { it.kind == ExamKind.LIVE }
        ?: demoExams.firstOrNull { it.kind == ExamKind.UPCOMING }
    ScreenColumn {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Logo(40)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("আসসালামু আলাইকুম", fontSize = 12.5.sp, color = Muted)
                Text(state.userName, fontSize = 16.5.sp, fontWeight = FontWeight.Bold, color = Ink)
            }
            Box(
                Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, BorderCol, RoundedCornerShape(12.dp))
                    .clickable { state.navigate("notices") },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Notifications, "Notices", tint = Ink, modifier = Modifier.size(19.dp))
                if (demoNotices.any { !state.readNotices.contains(it.id) })
                    Box(Modifier.align(Alignment.TopEnd).padding(9.dp).size(8.dp).clip(CircleShape).background(Red))
            }
        }
        Spacer(Modifier.height(16.dp))
        SearchField(state.courseQuery, { state.courseQuery = it }, "কোর্স বা ক্লাস খুঁজো")
        if (state.courseQuery.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            GhostBtn("“${state.courseQuery}” খুঁজো", Modifier.fillMaxWidth()) { state.openCourses(state.courseQuery) }
        }
        Spacer(Modifier.height(16.dp))
        if (liveItem != null && liveCourse != null) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Green).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Pill("LIVE", Red, Color.White)
                Spacer(Modifier.width(8.dp))
                Text(liveItem.liveScheduleLabel.ifBlank { "লাইভ ক্লাস" }, color = Color.White.copy(alpha = 0.85f), fontSize = 12.5.sp)
            }
            Text(liveItem.title, color = Color.White, fontSize = 18.sp,
                fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            Text("${liveCourse.title} · ${liveItem.chapter}", color = Color.White.copy(alpha = 0.85f), fontSize = 12.5.sp,
                modifier = Modifier.padding(top = 3.dp))
            Box(
                Modifier.fillMaxWidth().padding(top = 13.dp).clip(RoundedCornerShape(11.dp)).background(Color.White)
                    .clickable {
                        if (state.canAccess(liveItem)) {
                            state.selectedCourseId = liveItem.courseId; state.selectedClassId = liveItem.id
                            state.navigate("player")
                            state.message = "Demo player — আসল live class backend-এর সঙ্গে আসবে"
                        } else {
                            state.selectedCourseId = liveItem.courseId
                            state.navigate("courseDetails")
                            state.message = "Live class-এ যোগ দিতে আগে এই কোর্সে এনরোল করো"
                        }
                    }.padding(vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) { Text("ক্লাসে যোগ দাও", color = Green, fontWeight = FontWeight.Bold, fontSize = 14.5.sp) }
        }
        }
        Spacer(Modifier.height(19.dp))
        if (continueItem != null && continueCourse != null) {
        SectionHead("যেখানে থেমেছিলে", "সব দেখো") { state.replace("myCourses") }
        CardBox(Modifier.fillMaxWidth(), onClick = {
            state.selectedCourseId = continueItem.courseId; state.selectedClassId = continueItem.id; state.navigate("player")
        }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(86.dp, 58.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF123B31)),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.PlayArrow, null, tint = Color.White, modifier = Modifier.size(26.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(continueItem.title, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Ink)
                    val totalSec = if (continueItem.durationSec > 0) continueItem.durationSec else 50 * 60
                    val watchedSec = (state.playbackPositions[continueItem.id] ?: 0f).toInt()
                    val remainMin = ((totalSec - watchedSec).coerceAtLeast(0) + 59) / 60
                    Text("${bnNum(remainMin)} মিনিট বাকি · ${continueCourse.shortName}", fontSize = 12.5.sp, color = Muted, modifier = Modifier.padding(top = 2.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            ProgressBar(state.progressOf(continueItem.courseId) / 100f, Modifier.fillMaxWidth())
        }
        }
        Spacer(Modifier.height(19.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("আগামী পরীক্ষা", fontSize = 16.5.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
            Pill(nextExam?.scheduleLabel?.ifBlank { "শীঘ্রই" } ?: "শীঘ্রই", AmberBg, Amber)
        }
        Spacer(Modifier.height(11.dp))
        CardBox(Modifier.fillMaxWidth(), onClick = { state.replace("exams") }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBox(Icons.Filled.Description)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(nextExam?.title ?: "পরীক্ষা", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink)
                    Text("${bnNum(nextExam?.totalMarks ?: 0)} MCQ · ${bnNum(nextExam?.durationMinutes ?: 0)} মিনিট · ব্যাখ্যাসহ", fontSize = 12.5.sp, color = Muted)
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Faint)
            }
        }
        Spacer(Modifier.height(19.dp))
        SectionHead("জনপ্রিয় কোর্স", "সব কোর্স") { state.openCourses() }
        state.courses.filter { it.published }.take(2).forEach { course ->
            CourseCard(state, course) { state.selectedCourseId = course.id; state.navigate("courseDetails") }
            Spacer(Modifier.height(14.dp))
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun CourseCard(state: AppState, course: Course, onClick: () -> Unit) {
    CardBox(Modifier.fillMaxWidth(), onClick = onClick) {
        Box(Modifier.fillMaxWidth().height(104.dp).clip(RoundedCornerShape(14.dp)).background(courseColor(course)).padding(12.dp)) {
            Pill(course.tag, Color.White.copy(alpha = 0.92f), Ink)
            Text(course.shortName, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.BottomEnd))
        }
        Text(course.title, fontSize = 16.5.sp, fontWeight = FontWeight.Bold, color = Ink,
            modifier = Modifier.padding(top = 11.dp), maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text("${course.teacher} · ${bnNum(state.classCount(course.id))} ক্লাস · ${bnNum(state.examCount(course.id))} পরীক্ষা",
            fontSize = 13.5.sp, color = Muted, modifier = Modifier.padding(top = 3.dp))
        Row(Modifier.padding(top = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            if (course.price == 0) Text("ফ্রি", color = Green, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            else {
                Text(bnMoney(course.price), color = Green, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                if (course.oldPrice > course.price) {
                    Spacer(Modifier.width(8.dp))
                    Text(bnMoney(course.oldPrice), color = Faint, fontSize = 13.sp, textDecoration = TextDecoration.LineThrough)
                }
            }
            Spacer(Modifier.weight(1f))
            Icon(Icons.Filled.Star, null, tint = Amber, modifier = Modifier.size(15.dp))
            Text(" ${course.rating}", color = Amber, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// ---------- Course list ----------
@Composable
fun CourseListScreen(state: AppState) {
    val filtered = state.courses.filter { it.published }
        .filter { state.courseCategory == null || it.category == state.courseCategory }
        .filter {
            state.courseQuery.isBlank() ||
                it.title.contains(state.courseQuery, true) ||
                it.teacher.contains(state.courseQuery, true) ||
                it.shortName.contains(state.courseQuery, true)
        }
    ScreenColumn {
        TopBar("সব কোর্স", onBack = { state.courseQuery = ""; state.courseCategory = null; state.goBack("home") })
        SearchField(state.courseQuery, { state.courseQuery = it }, "কোর্স বা শিক্ষক খুঁজো")
        Spacer(Modifier.height(14.dp))
        ChipRow {
            Chip("সব", state.courseCategory == null) { state.courseCategory = null }
            CourseCategory.entries.forEach { c ->
                Chip(c.label, state.courseCategory == c) { state.courseCategory = c }
            }
        }
        Spacer(Modifier.height(16.dp))
        if (filtered.isEmpty()) {
            CardBox(Modifier.fillMaxWidth()) {
                Text("কোনো কোর্স পাওয়া যায়নি", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink)
                Text("অন্য নামে খুঁজে দেখো, অথবা category বদলাও।", color = Muted, fontSize = 13.5.sp, modifier = Modifier.padding(top = 4.dp))
                Spacer(Modifier.height(12.dp))
                GhostBtn("সব কোর্স দেখাও", Modifier.fillMaxWidth()) { state.courseQuery = ""; state.courseCategory = null }
            }
        } else {
            filtered.forEach { course ->
                CourseCard(state, course) { state.selectedCourseId = course.id; state.navigate("courseDetails") }
                Spacer(Modifier.height(14.dp))
            }
        }
        CardBox(Modifier.fillMaxWidth(), onClick = {
            state.selectedCourseId = "course-vector-free"; state.selectedClassId = "cls-vector-1"
            state.navigate("player")
        }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBox(Icons.Filled.PlayArrow)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("আজকের ফ্রি ক্লাস", fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Ink)
                    Text("ভেক্টর · ফ্রি সিরিজের প্রথম ক্লাস · সবার জন্য উন্মুক্ত", fontSize = 12.5.sp, color = Muted)
                }
                Pill("FREE", Green, Color.White)
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ---------- Course details + checkout ----------
@Composable
fun CourseDetailsScreen(state: AppState) {
    val course = state.course(state.selectedCourseId)
    var checkout by remember { mutableStateOf(false) }
    var method by remember { mutableStateOf(PaymentMethod.BKASH) }
    var sender by remember { mutableStateOf("") }
    var trx by remember { mutableStateOf("") }
    var trxError by remember { mutableStateOf<String?>(null) }
    val enrolled = state.isEnrolled(course.id)
    val pending = state.hasPendingPayment(course.id)
    val rejected = if (!enrolled && !pending) state.latestRejectedPayment(course.id) else null

    ScreenColumn {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(courseColor(course)).padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.14f))
                        .clickable { state.goBack("courses") },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(18.dp)) }
                Spacer(Modifier.weight(1f))
                Pill(course.tag + " ব্যাচ", Color.White.copy(alpha = 0.16f), Color.White)
            }
            Text(course.title, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 20.dp))
            Text("${course.teacher} · ঢাকা বিশ্ববিদ্যালয়", color = Color.White.copy(alpha = 0.85f),
                fontSize = 12.5.sp, modifier = Modifier.padding(top = 7.dp))
            Row(Modifier.padding(top = 15.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("▶ ${bnNum(state.classCount(course.id))} ক্লাস", color = Color.White, fontSize = 13.sp)
                Text("▤ ${bnNum(state.examCount(course.id))} পরীক্ষা", color = Color.White, fontSize = 13.sp)
                Text("★ ${course.rating}", color = Color(0xFFFFD98A), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(17.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (course.price == 0) Text("ফ্রি", color = Green, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            else {
                Text(bnMoney(course.price), color = Green, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                if (course.oldPrice > course.price) {
                    Spacer(Modifier.width(8.dp))
                    Text(bnMoney(course.oldPrice), color = Faint, fontSize = 14.sp, textDecoration = TextDecoration.LineThrough)
                    Spacer(Modifier.width(8.dp))
                    val off = ((course.oldPrice - course.price) * 100 / course.oldPrice)
                    Pill("${bnNum(off)}% ছাড়", AmberBg, Amber)
                }
            }
            Spacer(Modifier.weight(1f))
            Text(course.validityLabel, color = Muted, fontSize = 12.5.sp)
        }
        Spacer(Modifier.height(17.dp))
        Text("কোর্সে যা যা পাবে", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
        val features = listOf(
            Triple(Icons.Filled.PlayCircle, "সব অধ্যায়ের রেকর্ডেড ক্লাস", "লাইভ ক্লাসসহ, যেকোনো সময় দেখা যাবে"),
            Triple(Icons.Filled.Description, "Chapter-wise MCQ ও মডেল টেস্ট", "Instant result ও ব্যাখ্যা"),
            Triple(Icons.Filled.Download, "Lecture sheet PDF", "প্রতি ক্লাসের নোট ডাউনলোড")
        )
        features.forEach { (icon, t, d) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                IconBox(icon)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(t, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Ink)
                    Text(d, fontSize = 12.5.sp, color = Muted)
                }
            }
            HorizontalDivider(color = Color(0xFFEEF2F0))
        }
        Spacer(Modifier.height(14.dp))
        Text("সিলেবাসের অধ্যায়", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
        val chapters = state.classes.filter { it.courseId == course.id }.map { it.chapter }.distinct()
            .ifEmpty { listOf("অধ্যায় ১ · ভূমিকা", "অধ্যায় ২ · মূল ধারণা", "অধ্যায় ৩ · অনুশীলন") }
        chapters.forEach { ch ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 10.dp)
                    .clickable {
                        if (enrolled) state.navigate("classList")
                        else state.message = "অধ্যায় দেখতে আগে এনরোল করো"
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(if (enrolled) Icons.Filled.PlayCircle else Icons.Filled.Lock, null,
                    tint = if (enrolled) Green else Faint, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text(ch, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Faint)
            }
            HorizontalDivider(color = Color(0xFFEEF2F0))
        }
        rejected?.let {
            Spacer(Modifier.height(16.dp))
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFFDECEA)).padding(13.dp)
            ) {
                Text("আগের পেমেন্টটি Reject হয়েছে", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Red)
                Text(it.rejectReason ?: "TrxID বা amount মেলেনি। সঠিক তথ্য দিয়ে আবার জমা দাও।",
                    fontSize = 12.5.sp, color = Muted, modifier = Modifier.padding(top = 3.dp))
            }
        }
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GhostBtn("ফ্রি ক্লাস দেখো", Modifier.weight(1f)) {
                val preview = state.classes.firstOrNull { it.courseId == course.id && it.isFreePreview }
                if (preview != null) {
                    state.selectedClassId = preview.id
                    state.navigate(if (preview.type == ClassType.PDF) "pdf" else "player")
                } else state.message = "এই কোর্সে ফ্রি preview ক্লাস নেই"
            }
            when {
                enrolled -> PrimaryBtn("ক্লাসে যাও ›", Modifier.weight(1.2f)) { state.navigate("classList") }
                pending -> PrimaryBtn("পেমেন্ট যাচাই চলছে…", Modifier.weight(1.2f)) {
                    state.message = "Admin যাচাই করলেই কোর্স খুলে যাবে (demo)"
                }
                course.price == 0 -> PrimaryBtn("ফ্রি এনরোল করো", Modifier.weight(1.2f)) {
                    if (!state.enrolled.contains(course.id)) state.enrolled.add(course.id); state.message = "এনরোল সম্পন্ন (demo)"; state.navigate("classList")
                }
                else -> PrimaryBtn("এনরোল করো", Modifier.weight(1.2f)) { checkout = true }
            }
        }
        Spacer(Modifier.height(16.dp))
    }

    if (checkout) {
        AlertDialog(
            onDismissRequest = { checkout = false },
            title = { Text("পেমেন্ট করে এনরোল করো") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(course.title, fontWeight = FontWeight.Bold, color = Ink, fontSize = 15.sp)
                    Text("মোট: ${bnMoney(course.price)}", color = Green, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                        modifier = Modifier.padding(vertical = 6.dp))
                    Text("নিচের নম্বরে Send Money করে Transaction ID (TrxID) বসাও। Admin যাচাই করলেই কোর্স খুলে যাবে।",
                        color = Muted, fontSize = 13.5.sp)
                    Spacer(Modifier.height(14.dp))
                    ChipRow {
                        PaymentMethod.entries.forEach { m ->
                            Chip(m.label, method == m) { method = m }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    CardBox(Modifier.fillMaxWidth()) {
                        Text("${method.label} নম্বর (demo)", fontSize = 12.5.sp, color = Muted)
                        Text("01XXXXXXXXX", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
                    }
                    Spacer(Modifier.height(14.dp))
                    Field("যে নম্বর থেকে পাঠিয়েছো", sender,
                        { sender = asciiDigits(it).take(11) }, "01XXXXXXXXX", keyboard = KeyboardType.Phone)
                    Spacer(Modifier.height(14.dp))
                    Field("Transaction ID (TrxID)", trx, { trx = it.uppercase().filter { c -> c.isLetterOrDigit() } }, "যেমন: BKX8H2K9LM")
                    trxError?.let { Text(it, color = Red, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp)) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    when {
                        sender.length != 11 || !sender.startsWith("01") ->
                            trxError = "সঠিক ১১ সংখ্যার মোবাইল নম্বর দাও (01 দিয়ে শুরু)"
                        trx.trim().length < 6 -> trxError = "সঠিক TrxID দাও (কমপক্ষে ৬ অক্ষর)"
                        state.payments.any { it.trxId.equals(trx.trim(), true) } ->
                            trxError = "এই TrxID আগেই ব্যবহার হয়েছে"
                        else -> {
                            state.payments.add(0, Payment(
                                id = "pay-" + System.currentTimeMillis(),
                                studentId = state.userId,
                                studentName = state.userName,
                                courseId = course.id,
                                courseTitle = course.title,
                                method = method,
                                senderNumber = sender,
                                trxId = trx.trim(),
                                amount = course.price,
                                status = PaymentStatus.PENDING
                            ))
                            checkout = false
                            sender = ""; trx = ""; trxError = null
                            state.message = "পেমেন্ট জমা হয়েছে — Admin যাচাইয়ের অপেক্ষায় (demo)"
                        }
                    }
                }) { Text("জমা দাও", color = Green, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { checkout = false }) { Text("বাতিল", color = Muted) } }
        )
    }
}

// ---------- My courses ----------
@Composable
fun MyCoursesScreen(state: AppState) {
    val mine = state.courses.filter { state.isEnrolled(it.id) }
    ScreenColumn {
        Text("আমার কোর্স", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("${bnNum(mine.size)}টি কোর্সে এনরোল করা আছে", fontSize = 13.5.sp, color = Muted, modifier = Modifier.padding(top = 3.dp))
        Spacer(Modifier.height(18.dp))
        if (mine.isEmpty()) {
            CardBox(Modifier.fillMaxWidth()) {
                Text("এখনো কোনো কোর্সে এনরোল করোনি", fontWeight = FontWeight.Bold, color = Ink, fontSize = 15.sp)
                Spacer(Modifier.height(12.dp))
                PrimaryBtn("কোর্স দেখো", Modifier.fillMaxWidth()) { state.openCourses() }
            }
        }
        mine.forEach { course ->
            val p = state.progressOf(course.id)
            CardBox(Modifier.fillMaxWidth(), onClick = {
                state.selectedCourseId = course.id; state.navigate("classList")
            }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Thumb(course.shortName, courseColor(course), 64, 64, 14)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(course.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink, maxLines = 2)
                        Text(course.validityLabel, fontSize = 12.5.sp, color = Muted, modifier = Modifier.padding(top = 2.dp))
                    }
                }
                Spacer(Modifier.height(13.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProgressBar(p / 100f, Modifier.weight(1f))
                    Spacer(Modifier.width(10.dp))
                    Text("${bnNum(p)}%", color = Green, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${bnNum(state.classes.count { it.courseId == course.id && state.completedClasses.contains(it.id) })}/${bnNum(state.classCount(course.id))} ক্লাস শেষ",
                        fontSize = 12.5.sp, color = Muted, modifier = Modifier.weight(1f))
                    Text("চালিয়ে যাও ›", color = Green, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(14.dp))
        }
        CardBox(Modifier.fillMaxWidth(), onClick = { state.openCourses() }) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("নতুন কোর্স খুঁজছো?", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink)
                Text("ভর্তি ও HSC-র সব ব্যাচ এক জায়গায়", fontSize = 12.5.sp, color = Muted, modifier = Modifier.padding(vertical = 6.dp))
                Chip("কোর্স দেখো", true) { state.openCourses() }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ---------- Chapter / class list ----------
@Composable
fun ClassListScreen(state: AppState) {
    val course = state.course(state.selectedCourseId)
    val items = state.classes.filter { it.courseId == course.id }
    val p = state.progressOf(course.id)
    ScreenColumn {
        TopBar(course.title, onBack = { state.goBack("myCourses") })
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProgressBar(p / 100f, Modifier.weight(1f))
            Spacer(Modifier.width(10.dp))
            Text("${bnNum(p)}% শেষ", color = Green, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(16.dp))
        if (items.isEmpty()) {
            CardBox(Modifier.fillMaxWidth()) {
                Text("এই কোর্সে এখনো ক্লাস যোগ হয়নি", fontWeight = FontWeight.Bold, color = Ink, fontSize = 15.sp)
                Text("Admin panel থেকে ক্লাস যোগ করলে এখানে দেখা যাবে (demo)।", color = Muted, fontSize = 13.5.sp,
                    modifier = Modifier.padding(top = 4.dp))
            }
        }
        items.groupBy { it.chapter }.forEach { (chapter, chapterItems) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(chapter, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
                Pill("${bnNum(chapterItems.size)}টি আইটেম", SoftGreen, Green)
            }
            Spacer(Modifier.height(6.dp))
            chapterItems.forEach { item ->
                val done = state.completedClasses.contains(item.id)
                val accessible = state.canAccess(item)
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable {
                        if (!accessible) {
                            state.message = "এই ক্লাসটি এনরোল করা student-দের জন্য — ফ্রি preview ক্লাসটি সবার জন্য খোলা"
                        } else {
                            state.selectedClassId = item.id
                            when (item.type) {
                                ClassType.PDF -> state.navigate("pdf")
                                ClassType.EXAM -> state.startExam(item.title, ExamKind.LIVE, item.durationSec / 60, item.questionCount)
                                ClassType.VIDEO -> state.navigate("player")
                            }
                        }
                    }.padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconBox(
                        when {
                            !accessible -> Icons.Filled.Lock
                            item.type == ClassType.PDF -> Icons.Filled.Description
                            item.type == ClassType.EXAM -> Icons.Filled.TrackChanges
                            else -> Icons.Filled.PlayArrow
                        },
                        bg = if (done) SoftGreen else Color(0xFFEEF1F0),
                        fg = if (done) Green else Color(0xFF44534C)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.title, fontWeight = FontWeight.Bold, fontSize = 14.5.sp,
                            color = if (done) Faint else Ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(item.durationLabel + if (item.isFreePreview && !state.isEnrolled(course.id)) " · ফ্রি preview" else "", fontSize = 12.5.sp, color = Muted)
                    }
                    if (done) Icon(Icons.Filled.Check, "Done", tint = Green, modifier = Modifier.size(19.dp))
                    else Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Faint, modifier = Modifier.size(17.dp))
                }
                HorizontalDivider(color = Color(0xFFEEF2F0))
            }
            Spacer(Modifier.height(14.dp))
        }
        CardBox(Modifier.fillMaxWidth(), onClick = { state.message = "আগের অধ্যায় শেষ করলে এই অধ্যায় খুলবে" }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBox(Icons.Filled.Lock, bg = Color(0xFFEEF1F0), fg = Faint)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("পরের অধ্যায় · শীঘ্রই আসছে", fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Ink)
                    Text("আগের অধ্যায় শেষ করলে খুলবে", fontSize = 12.5.sp, color = Muted)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
