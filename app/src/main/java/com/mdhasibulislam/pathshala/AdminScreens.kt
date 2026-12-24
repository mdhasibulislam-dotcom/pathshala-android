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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
private fun AdminColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 14.dp),
        content = content
    )
}

@Composable
private fun StatCard(value: String, label: String, sub: String, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).border(1.dp, BorderCol, RoundedCornerShape(16.dp))
            .background(Color.White).padding(12.dp)
    ) {
        Text(value, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text(label, fontSize = 12.sp, color = Faint, modifier = Modifier.padding(top = 2.dp))
        Text(sub, fontSize = 12.5.sp, color = Green, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 5.dp))
    }
}

// ---------- Admin dashboard ----------
@Composable
fun AdminDashboardScreen(state: AppState) {
    val pending = state.payments.count { it.status == PaymentStatus.PENDING }
    AdminColumn {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Logo(38)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("পাঠশালা Admin", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Ink)
                Text(todayLabelBn(), fontSize = 12.5.sp, color = Muted)
            }
            Box(
                Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, BorderCol, RoundedCornerShape(12.dp))
                    .clickable { state.switchTab("adminPayments") },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Notifications, "Alerts", tint = Ink, modifier = Modifier.size(19.dp))
                if (pending > 0) Box(Modifier.align(Alignment.TopEnd).padding(7.dp).size(8.dp).clip(CircleShape).background(Red))
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("১২,৪৮০", "মোট শিক্ষার্থী (demo)", "▲ এই সপ্তাহে +৩১২", Modifier.weight(1f))
            StatCard("৳৪.৮ লাখ", "এই মাসের আয় (demo)", "▲ আগের মাসের চেয়ে ১৮%", Modifier.weight(1f))
        }
        Spacer(Modifier.height(13.dp))
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                .border(1.dp, Color(0xFFF0DDB8), RoundedCornerShape(18.dp))
                .background(Color(0xFFFFFBF2)).clickable { state.switchTab("adminPayments") }.padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBox(Icons.Filled.AccountBalanceWallet, bg = AmberBg, fg = Amber)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("${bnNum(pending)}টি পেমেন্ট যাচাই বাকি", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink)
                    Text("bKash/Nagad TrxID অনুমোদনের অপেক্ষায়", fontSize = 12.5.sp, color = Muted)
                }
                Pill("দেখো ›", AmberBg, Amber)
            }
        }
        Spacer(Modifier.height(19.dp))
        Text("সাপ্তাহিক এনরোলমেন্ট", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(12.dp))
        CardBox(Modifier.fillMaxWidth()) {
            val bars = listOf(0.35f, 0.5f, 0.42f, 0.68f, 0.58f, 0.85f, 1f)
            val days = listOf("শনি", "রবি", "সোম", "মঙ্গল", "বুধ", "বৃহ", "শুক্র")
            Row(Modifier.fillMaxWidth().height(110.dp), verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceEvenly) {
                bars.forEachIndexed { i, f ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier.width(26.dp).height((84 * f).dp).clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp))
                                .background(if (i == bars.lastIndex) Green else Color(0xFFBFE0D2))
                                .clickable { state.message = "${days[i]}বার: ${bnNum((f * 120).toInt())} জন এনরোল (demo)" }
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(days[i], fontSize = 11.sp, color = Muted, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Spacer(Modifier.height(19.dp))
        Text("আজকের কার্যক্রম", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
        val acts = listOf(
            Triple(Icons.Filled.PlayCircle, "লাইভ ক্লাস আজ রাত ৯টা", "ভেক্টর · পদার্থবিজ্ঞান ভর্তি ব্যাচ"),
            Triple(Icons.Filled.Description, "মডেল টেস্ট চলমান", "গুণগত রসায়ন · ১,২৪০ জন অংশ নিয়েছে"),
            Triple(Icons.Filled.Groups, "নতুন শিক্ষার্থী আজ ৪৮ জন", "সবচেয়ে বেশি পদার্থবিজ্ঞান ব্যাচে")
        )
        acts.forEach { (icon, t, d) ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable {
                    when (t) {
                        acts[0].second -> state.navigate("adminAddClass")
                        acts[1].second -> state.navigate("adminQuestions")
                        else -> state.switchTab("adminStudents")
                    }
                }.padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconBox(icon)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(t, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Ink)
                    Text(d, fontSize = 12.5.sp, color = Muted)
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Faint, modifier = Modifier.size(17.dp))
            }
            HorizontalDivider(color = Color(0xFFEEF2F0))
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PrimaryBtn("+ নতুন ক্লাস", Modifier.weight(1f)) { state.navigate("adminAddClass") }
            GhostBtn("Notice পাঠাও", Modifier.weight(1f)) {
                state.message = "Push notice backend (FCM) চালু হলে যাবে — demo-তে বন্ধ"
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ---------- Admin course manager ----------
@Composable
fun AdminCoursesScreen(state: AppState) {
    var addDialog by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var teacher by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(CourseCategory.ADMISSION) }
    var error by remember { mutableStateOf<String?>(null) }

    AdminColumn {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("কোর্স ম্যানেজার", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("মোট ${bnNum(state.courses.size)}টি কোর্স", fontSize = 13.5.sp, color = Muted)
            }
            PrimaryBtn("+ কোর্স", Modifier.width(110.dp)) { addDialog = true }
        }
        Spacer(Modifier.height(16.dp))
        state.courses.forEach { course ->
            CardBox(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Thumb(course.shortName, courseColor(course), 56, 56, 13)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(course.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink,
                            maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text("${course.teacher} · ${bnNum(state.classCount(course.id))} ক্লাস · ${bnMoney(course.price)}",
                            fontSize = 12.5.sp, color = Muted, modifier = Modifier.padding(top = 2.dp))
                    }
                    Pill(if (course.published) "Published" else "Draft",
                        if (course.published) SoftGreen else Color(0xFFEEF1F0),
                        if (course.published) Green else Muted)
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GhostBtn("ক্লাস যোগ করো", Modifier.weight(1f)) {
                        state.selectedCourseId = course.id; state.navigate("adminAddClass")
                    }
                    GhostBtn(if (course.published) "Draft করো" else "Publish করো", Modifier.weight(1f)) {
                        val i = state.courses.indexOfFirst { it.id == course.id }
                        if (i >= 0) state.courses[i] = course.copy(published = !course.published)
                        state.message = if (course.published) "কোর্স Draft হলো — student-রা দেখবে না"
                        else "কোর্স Published হলো"
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        Spacer(Modifier.height(8.dp))
    }

    if (addDialog) {
        AlertDialog(
            onDismissRequest = { addDialog = false },
            title = { Text("নতুন কোর্স") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Field("কোর্সের নাম", title, { title = it }, "যেমন: জীববিজ্ঞান ভর্তি ব্যাচ ২০২৭")
                    Spacer(Modifier.height(12.dp))
                    Field("শিক্ষকের নাম", teacher, { teacher = it }, "যেমন: আরিফ স্যার")
                    Spacer(Modifier.height(12.dp))
                    Field("মূল্য (৳)", price, { price = it.filter { c -> c.isDigit() } }, "1499", keyboard = KeyboardType.Number)
                    Spacer(Modifier.height(12.dp))
                    Text("Category", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF44534C))
                    Spacer(Modifier.height(7.dp))
                    ChipRow {
                        CourseCategory.entries.forEach { c ->
                            Chip(c.label, category == c) { category = c }
                        }
                    }
                    error?.let { Text(it, color = Red, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp)) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val p = price.toIntOrNull()
                    when {
                        title.trim().length < 4 -> error = "কোর্সের নাম দাও"
                        teacher.trim().length < 3 -> error = "শিক্ষকের নাম দাও"
                        category != CourseCategory.FREE && (p == null || p <= 0) -> error = "সঠিক মূল্য দাও"
                        else -> {
                            state.courses.add(Course(
                                id = "course-" + System.currentTimeMillis(),
                                title = title.trim(),
                                teacher = teacher.trim(),
                                category = category,
                                price = if (category == CourseCategory.FREE) 0 else p!!,
                                oldPrice = if (category == CourseCategory.FREE) 0 else (p!! * 5 / 3),
                                rating = 5.0,
                                shortName = title.trim().substringBefore(" ").ifBlank { title.trim() },
                                validityLabel = "মেয়াদ: ১ বছর",
                                published = false
                            ))
                            addDialog = false; title = ""; teacher = ""; price = ""; error = null
                            state.message = "কোর্স তৈরি হয়েছে (Draft) — Publish করলে student-রা দেখবে"
                        }
                    }
                }) { Text("তৈরি করো", color = Green, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { addDialog = false }) { Text("বাতিল", color = Muted) } }
        )
    }
}

// ---------- Admin add class ----------
@Composable
fun AdminAddClassScreen(state: AppState) {
    var courseId by rememberSaveable { mutableStateOf(state.selectedCourseId) }
    var chapter by rememberSaveable { mutableStateOf("অধ্যায় ৩ · নিউটনীয় বলবিদ্যা") }
    var title by rememberSaveable { mutableStateOf("") }
    var duration by rememberSaveable { mutableStateOf("") }
    // Plain remember on purpose: the source link must not be written
    // into the saved-state Bundle (masking is visual only).
    var link by remember { mutableStateOf("") }
    var showLink by remember { mutableStateOf(false) }
    var type by rememberSaveable { mutableStateOf(ClassType.VIDEO) }
    var freePreview by rememberSaveable { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun validUrl(raw: String): Boolean {
        val u = raw.trim()
        if (u.contains(" ") || u.contains("\n")) return false
        val host = u.removePrefix("https://").removePrefix("http://")
        if (host == u) return false
        val domain = host.substringBefore("/").substringBefore("?")
        return domain.contains(".") && domain.length >= 4 && !domain.startsWith(".") && !domain.endsWith(".")
    }

    AdminColumn {
        TopBar("নতুন ক্লাস যোগ করো", onBack = { state.goBack("adminMore") })
        Text("কোর্স", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF44534C))
        Spacer(Modifier.height(7.dp))
        ChipRow {
            state.courses.forEach { c ->
                Chip(c.shortName, courseId == c.id) { courseId = c.id }
            }
        }
        Spacer(Modifier.height(16.dp))
        Field("অধ্যায়", chapter, { chapter = it }, "অধ্যায় ৩ · নিউটনীয় বলবিদ্যা")
        Spacer(Modifier.height(14.dp))
        Field("ক্লাসের শিরোনাম", title, { title = it }, "ক্লাস ৫ · কৌণিক ভরবেগ")
        Spacer(Modifier.height(14.dp))
        Text("ধরন", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF44534C))
        Spacer(Modifier.height(7.dp))
        ChipRow {
            Chip("Video class", type == ClassType.VIDEO) { type = ClassType.VIDEO }
            Chip("PDF sheet", type == ClassType.PDF) { type = ClassType.PDF }
            Chip("MCQ test", type == ClassType.EXAM) { type = ClassType.EXAM }
        }
        Spacer(Modifier.height(14.dp))
        Field(
            when (type) {
                ClassType.PDF -> "পৃষ্ঠা সংখ্যা"
                ClassType.EXAM -> "প্রশ্ন সংখ্যা ও সময় (মিনিট)"
                ClassType.VIDEO -> "সময়কাল (মিনিট)"
            },
            duration, { duration = it },
            when (type) {
                ClassType.PDF -> "যেমন: ১০"
                ClassType.EXAM -> "যেমন: ১০ প্রশ্ন, ১০ মিনিট"
                ClassType.VIDEO -> "যেমন: ৫০"
            }
        )
        if (type != ClassType.EXAM) {
            Spacer(Modifier.height(14.dp))
            Field(
                if (type == ClassType.PDF) "PDF link (শুধু Admin দেখবে)" else "Video link (শুধু Admin দেখবে)",
                link, { link = it },
                "https://… link এখানে বসাও", password = true, showPassword = showLink,
                onTogglePassword = { showLink = !showLink }, keyboard = KeyboardType.Uri
            )
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(SoftBg).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Lock, null, tint = Green, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(9.dp))
                Text("Student-রা এই link বা channel-এর নাম দেখতে পাবে না। Backend চালু হলে link database-এ থাকবে, student শুধু player-এ ক্লাস দেখবে।",
                    fontSize = 12.5.sp, color = Muted, lineHeight = 18.sp)
            }
        } else {
            Spacer(Modifier.height(8.dp))
            Text("MCQ test-এর প্রশ্ন Question Bank থেকে আসবে — এখানে link লাগবে না।",
                fontSize = 12.5.sp, color = Muted)
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("ফ্রি preview ক্লাস", fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Ink)
                Text("চালু থাকলে এনরোল ছাড়াই সবাই এই ক্লাস দেখতে পারবে",
                    fontSize = 12.5.sp, color = Muted)
            }
            Switch(
                checked = freePreview,
                onCheckedChange = { freePreview = it },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Green)
            )
        }
        error?.let { Text(it, color = Red, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp)) }
        Spacer(Modifier.height(18.dp))
        PrimaryBtn("ক্লাস Save করো", Modifier.fillMaxWidth()) {
            val numbers = duration.map { c ->
                when {
                    c.isDigit() -> c
                    c in '০'..'৯' -> '0' + (c - '০')
                    else -> ' '
                }
            }.joinToString("").split(Regex("\\s+")).filter { it.isNotEmpty() }
                .mapNotNull { it.toIntOrNull() }
            when {
                title.trim().length < 4 -> error = "ক্লাসের শিরোনাম দাও"
                chapter.trim().length < 3 -> error = "অধ্যায়ের নাম দাও"
                type == ClassType.VIDEO && !validUrl(link) ->
                    error = "সঠিক Video link বসাও (https:// দিয়ে শুরু হতে হবে)"
                type == ClassType.PDF && link.isNotBlank() && !validUrl(link) ->
                    error = "সঠিক PDF link বসাও (https:// দিয়ে শুরু হতে হবে)"
                else -> {
                    val minutes = numbers.getOrNull(if (type == ClassType.EXAM) 1 else 0) ?: 50
                    state.classes.add(ClassItem(
                        id = "cls-" + System.currentTimeMillis(),
                        courseId = courseId,
                        chapter = chapter.trim(),
                        title = title.trim(),
                        type = type,
                        teacher = state.course(courseId).teacher,
                        durationSec = if (type == ClassType.PDF) 0 else minutes * 60,
                        pageCount = if (type == ClassType.PDF) (numbers.firstOrNull() ?: 10) else 0,
                        questionCount = if (type == ClassType.EXAM) (numbers.firstOrNull() ?: 10) else 0,
                        isFreePreview = freePreview,
                        videoUrl = if (type == ClassType.VIDEO) link.trim() else null,
                        pdfUrl = if (type == ClassType.PDF) link.trim().ifBlank { null } else null
                    ))
                    state.selectedCourseId = courseId
                    title = ""; link = ""; duration = ""; freePreview = false; error = null
                    state.message = "ক্লাস যোগ হয়েছে — student side-এ class list-এ দেখা যাবে (demo)"
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("সাম্প্রতিক যোগ করা ক্লাস", fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = Ink)
        state.classes.takeLast(4).reversed().forEach { item ->
            Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                IconBox(when (item.type) {
                    ClassType.PDF -> Icons.Filled.Description
                    ClassType.EXAM -> Icons.Filled.TrackChanges
                    ClassType.VIDEO -> Icons.Filled.PlayArrow
                })
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(item.title, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Ink,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${state.course(item.courseId).shortName} · ${item.chapter}" +
                        if (item.videoUrl != null || item.pdfUrl != null) " · link save আছে (লুকানো)" else "",
                        fontSize = 12.5.sp, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (item.isFreePreview) {
                    Pill("FREE", Green, Color.White)
                    Spacer(Modifier.width(6.dp))
                }
                Pill(item.type.label, SoftGreen, Green)
            }
            HorizontalDivider(color = Color(0xFFEEF2F0))
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ---------- Admin students ----------
@Composable
fun AdminStudentsScreen(state: AppState) {
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Student?>(null) }
    val filtered = state.students.filter {
        query.isBlank() || it.name.contains(query, true) || it.id.contains(query, true) || it.courseTitle.contains(query, true)
    }
    AdminColumn {
        Text("শিক্ষার্থী", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("মোট ১২,৪৮০ জন · demo-তে ${bnNum(state.students.size)} জন দেখাচ্ছে",
            fontSize = 13.5.sp, color = Muted, modifier = Modifier.padding(top = 3.dp))
        Spacer(Modifier.height(16.dp))
        SearchField(query, { query = it }, "নাম, ID বা কোর্স দিয়ে খুঁজো")
        Spacer(Modifier.height(14.dp))
        if (filtered.isEmpty()) {
            CardBox(Modifier.fillMaxWidth()) {
                Text("কোনো শিক্ষার্থী পাওয়া যায়নি", fontWeight = FontWeight.Bold, color = Ink, fontSize = 15.sp)
                Spacer(Modifier.height(10.dp))
                GhostBtn("Search মুছো", Modifier.fillMaxWidth()) { query = "" }
            }
        }
        filtered.forEach { student ->
            CardBox(Modifier.fillMaxWidth(), onClick = { selected = student }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(student.name.take(2), 46)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(student.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink)
                        Text("${student.id} · ${student.courseTitle}", fontSize = 12.5.sp, color = Muted,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Pill(if (student.access) "Active" else "Blocked",
                        if (student.access) SoftGreen else Color(0xFFFDECEA),
                        if (student.access) Green else Red)
                }
                Spacer(Modifier.height(11.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProgressBar(student.progress / 100f, Modifier.weight(1f))
                    Spacer(Modifier.width(10.dp))
                    Text("${bnNum(student.progress)}%", color = Green, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        Spacer(Modifier.height(8.dp))
    }

    selected?.let { student ->
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text(student.name) },
            text = {
                Column {
                    Text("ID: ${student.id}\nমোবাইল: ${student.phone}\nকোর্স: ${student.courseTitle}\nProgress: ${bnNum(student.progress)}%\nDevice: ১টি (demo)",
                        color = Muted, fontSize = 14.sp, lineHeight = 22.sp)
                    Spacer(Modifier.height(14.dp))
                    GhostBtn("Device reset করো", Modifier.fillMaxWidth()) {
                        state.message = "${student.name}-এর device reset হলো (demo)"; selected = null
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val i = state.students.indexOfFirst { it.id == student.id }
                    if (i >= 0) {
                        val updated = student.copy(access = !student.access)
                        state.students[i] = updated
                        state.message = if (updated.access) "Access চালু হলো" else "Access বন্ধ হলো"
                    }
                    selected = null
                }) {
                    Text(if (student.access) "Access বন্ধ করো" else "Access চালু করো",
                        color = if (student.access) Red else Green, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { selected = null }) { Text("বন্ধ", color = Muted) } }
        )
    }
}

// ---------- Admin payments ----------
@Composable
fun AdminPaymentsScreen(state: AppState) {
    var filter by rememberSaveable { mutableStateOf<PaymentStatus?>(PaymentStatus.PENDING) }
    val filtered = state.payments.filter { filter == null || it.status == filter }
    AdminColumn {
        Text("পেমেন্ট যাচাই", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("${bnNum(state.payments.count { it.status == PaymentStatus.PENDING })}টি যাচাইয়ের অপেক্ষায়",
            fontSize = 13.5.sp, color = Muted, modifier = Modifier.padding(top = 3.dp))
        Spacer(Modifier.height(16.dp))
        ChipRow {
            Chip("Pending", filter == PaymentStatus.PENDING) { filter = PaymentStatus.PENDING }
            Chip("Approved", filter == PaymentStatus.APPROVED) { filter = PaymentStatus.APPROVED }
            Chip("Rejected", filter == PaymentStatus.REJECTED) { filter = PaymentStatus.REJECTED }
            Chip("সব", filter == null) { filter = null }
        }
        Spacer(Modifier.height(14.dp))
        if (filtered.isEmpty()) {
            CardBox(Modifier.fillMaxWidth()) {
                Text("এই তালিকায় কোনো পেমেন্ট নেই", fontWeight = FontWeight.Bold, color = Ink, fontSize = 15.sp)
                Text("Student পেমেন্ট জমা দিলে এখানে আসবে।", color = Muted, fontSize = 13.5.sp, modifier = Modifier.padding(top = 4.dp))
            }
        }
        filtered.forEach { payment ->
            CardBox(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBox(Icons.Filled.AccountBalanceWallet,
                        bg = if (payment.method == PaymentMethod.BKASH) Color(0xFFFDE7F1) else Color(0xFFFFEDE3),
                        fg = if (payment.method == PaymentMethod.BKASH) Color(0xFFD6336C) else Color(0xFFE8590C))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(payment.studentName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink)
                        Text(payment.courseTitle, fontSize = 12.5.sp, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text(bnMoney(payment.amount), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Green)
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Pill(payment.method.label, Color(0xFFEEF1F0), Muted)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text("TrxID: ${payment.trxId}", fontSize = 13.sp, color = Muted, fontWeight = FontWeight.Bold)
                        Text("পাঠিয়েছে: ${payment.senderNumber} · ${payment.studentId}",
                            fontSize = 12.sp, color = Faint)
                    }
                    Pill(payment.status.label,
                        when (payment.status) {
                            PaymentStatus.APPROVED -> SoftGreen
                            PaymentStatus.REJECTED -> Color(0xFFFDECEA)
                            PaymentStatus.PENDING -> AmberBg
                        },
                        when (payment.status) {
                            PaymentStatus.APPROVED -> Green
                            PaymentStatus.REJECTED -> Red
                            PaymentStatus.PENDING -> Amber
                        })
                }
                if (payment.status == PaymentStatus.REJECTED && payment.rejectReason != null) {
                    Text(payment.rejectReason, fontSize = 12.5.sp, color = Red,
                        modifier = Modifier.padding(top = 8.dp))
                }
                if (payment.status == PaymentStatus.PENDING) {
                    Spacer(Modifier.height(13.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GhostBtn("Reject", Modifier.weight(1f)) {
                            val i = state.payments.indexOfFirst { it.id == payment.id }
                            if (i >= 0) state.payments[i] = payment.copy(
                                status = PaymentStatus.REJECTED,
                                rejectReason = "TrxID বা amount যাচাইয়ে মেলেনি। সঠিক তথ্য দিয়ে আবার জমা দাও।"
                            )
                            // Pending state is derived from payments, so rejecting
                            // immediately frees the student to resubmit.
                            state.message = "পেমেন্ট Reject হলো — student আবার জমা দিতে পারবে (demo)"
                        }
                        PrimaryBtn("Approve", Modifier.weight(1f)) {
                            val i = state.payments.indexOfFirst { it.id == payment.id }
                            if (i >= 0) state.payments[i] = payment.copy(status = PaymentStatus.APPROVED)
                            // Unlock by stable IDs, never by name/title strings.
                            if (payment.studentId == state.userId &&
                                state.courses.any { it.id == payment.courseId } &&
                                !state.enrolled.contains(payment.courseId)
                            ) state.enrolled.add(payment.courseId)
                            state.message = "Approve হয়েছে — ${payment.studentName}-এর কোর্স খুলে গেছে (demo)"
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        Spacer(Modifier.height(8.dp))
    }
}

// ---------- Admin question bank (structured Mcq: options + answer + tag) ----------
@Composable
fun AdminQuestionsScreen(state: AppState) {
    var query by rememberSaveable { mutableStateOf("") }
    var addDialog by remember { mutableStateOf(false) }
    var importDialog by remember { mutableStateOf(false) }
    var newQ by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctIdx by remember { mutableStateOf(0) }
    var tag by remember { mutableStateOf("ভর্তি") }
    var explanation by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }
    var importText by remember { mutableStateOf("") }
    val filtered = state.questionBank.filter {
        query.isBlank() || it.question.contains(query, true) || it.tag.contains(query, true)
    }

    AdminColumn {
        TopBar("Question Bank", onBack = { state.goBack("adminMore") })
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PrimaryBtn("+ প্রশ্ন যোগ", Modifier.weight(1f)) { addDialog = true }
            GhostBtn("Bulk import", Modifier.weight(1f)) { importDialog = true }
        }
        Spacer(Modifier.height(14.dp))
        SearchField(query, { query = it }, "প্রশ্ন বা tag খুঁজো")
        Spacer(Modifier.height(8.dp))
        Text("মোট ${bnNum(state.questionBank.size)}টি প্রশ্ন (demo)", fontSize = 12.5.sp, color = Muted)
        Spacer(Modifier.height(8.dp))
        if (filtered.isEmpty()) {
            CardBox(Modifier.fillMaxWidth()) {
                Text("কোনো প্রশ্ন পাওয়া যায়নি", fontWeight = FontWeight.Bold, color = Ink, fontSize = 15.sp)
            }
        }
        filtered.forEachIndexed { index, mcq ->
            Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(SoftGreen),
                    contentAlignment = Alignment.Center
                ) { Text(bnNum(index + 1), color = Green, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(mcq.question, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Ink,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text("${mcq.tag} · সঠিক: ${listOf("ক", "খ", "গ", "ঘ").getOrElse(mcq.correct) { "?" }}. ${mcq.options.getOrElse(mcq.correct) { "" }}",
                        fontSize = 12.sp, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = {
                    state.questionBank.removeAll { it.id == mcq.id }
                    state.message = "প্রশ্ন মুছে ফেলা হলো (demo)"
                }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Delete, "Delete question", tint = Faint, modifier = Modifier.size(19.dp))
                }
            }
            HorizontalDivider(color = Color(0xFFEEF2F0))
        }
        Spacer(Modifier.height(16.dp))
    }

    if (addDialog) {
        AlertDialog(
            onDismissRequest = { addDialog = false },
            title = { Text("নতুন প্রশ্ন") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Field("প্রশ্ন", newQ, { newQ = it }, "প্রশ্ন লিখো", singleLine = false, minLines = 2)
                    Spacer(Modifier.height(12.dp))
                    Field("Option ক", optA, { optA = it }, "প্রথম option")
                    Spacer(Modifier.height(10.dp))
                    Field("Option খ", optB, { optB = it }, "দ্বিতীয় option")
                    Spacer(Modifier.height(10.dp))
                    Field("Option গ", optC, { optC = it }, "তৃতীয় option")
                    Spacer(Modifier.height(10.dp))
                    Field("Option ঘ", optD, { optD = it }, "চতুর্থ option")
                    Spacer(Modifier.height(12.dp))
                    Text("সঠিক উত্তর", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF44534C))
                    Spacer(Modifier.height(7.dp))
                    ChipRow {
                        listOf("ক", "খ", "গ", "ঘ").forEachIndexed { i, k ->
                            Chip(k, correctIdx == i) { correctIdx = i }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Field("Tag / অধ্যায়", tag, { tag = it }, "যেমন: পদার্থ · ভেক্টর")
                    Spacer(Modifier.height(12.dp))
                    Field("ব্যাখ্যা", explanation, { explanation = it }, "কেন এই উত্তর সঠিক", singleLine = false, minLines = 2)
                    formError?.let {
                        Text(it, color = Red, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 10.dp))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val options = listOf(optA, optB, optC, optD).map { it.trim() }
                    when {
                        newQ.trim().length < 5 -> formError = "প্রশ্ন লিখো"
                        options.any { it.isEmpty() } -> formError = "৪টি option-ই দাও"
                        options.distinct().size < 4 -> formError = "Option-গুলো আলাদা হতে হবে"
                        else -> {
                            state.questionBank.add(0, Mcq(
                                id = "mcq-" + System.currentTimeMillis(),
                                question = newQ.trim(),
                                options = options,
                                correct = correctIdx,
                                explanation = explanation.trim().ifBlank { "ব্যাখ্যা পরে যোগ হবে।" },
                                tag = tag.trim().ifBlank { "ভর্তি" }
                            ))
                            newQ = ""; optA = ""; optB = ""; optC = ""; optD = ""
                            explanation = ""; formError = null; addDialog = false
                            state.message = "প্রশ্ন যোগ হয়েছে (demo)"
                        }
                    }
                }) { Text("যোগ করো", color = Green, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { addDialog = false }) { Text("বাতিল", color = Muted) } }
        )
    }
    if (importDialog) {
        AlertDialog(
            onDismissRequest = { importDialog = false },
            title = { Text("Bulk import") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text("প্রতি লাইনে: প্রশ্ন | option ক | option খ | option গ | option ঘ | সঠিক নম্বর (১-৪) | tag",
                        color = Muted, fontSize = 13.5.sp, lineHeight = 20.sp)
                    Spacer(Modifier.height(12.dp))
                    Field("", importText, { importText = it },
                        "কাজের একক কোনটি? | ওয়াট | নিউটন | জুল | প্যাসকেল | ৩ | পদার্থ",
                        singleLine = false, minLines = 5)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    var added = 0; var skipped = 0
                    val parsed = mutableListOf<Mcq>()
                    importText.lines().map { it.trim() }.filter { it.isNotEmpty() }.forEach { line ->
                        val parts = line.split("|").map { it.trim() }
                        val correctNum = parts.getOrNull(5)?.let { asciiDigits(it).toIntOrNull() }
                        if (parts.size >= 6 && parts[0].length >= 5 &&
                            parts.subList(1, 5).all { it.isNotEmpty() } &&
                            correctNum != null && correctNum in 1..4
                        ) {
                            parsed.add(Mcq(
                                id = "mcq-" + System.currentTimeMillis() + "-" + added,
                                question = parts[0],
                                options = parts.subList(1, 5),
                                correct = correctNum - 1,
                                explanation = "ব্যাখ্যা পরে যোগ হবে।",
                                tag = parts.getOrNull(6)?.ifBlank { "ভর্তি" } ?: "ভর্তি"
                            ))
                            added++
                        } else skipped++
                    }
                    if (parsed.isNotEmpty()) {
                        state.questionBank.addAll(0, parsed)
                        importText = ""; importDialog = false
                        state.message = "${bnNum(added)}টি প্রশ্ন import হলো" +
                            if (skipped > 0) ", ${bnNum(skipped)}টি লাইন বাদ গেছে (format মেলেনি)" else " (demo)"
                    } else state.message = "Format মেলেনি — উদাহরণের মতো করে বসাও"
                }) { Text("Import", color = Green, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { importDialog = false }) { Text("বাতিল", color = Muted) } }
        )
    }
}

// ---------- Admin more ----------
@Composable
fun AdminMoreScreen(state: AppState) {
    var infoDialog by remember { mutableStateOf<Pair<String, String>?>(null) }
    AdminColumn {
        Text("আরো", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(16.dp))
        val items = listOf(
            Triple(Icons.Filled.PlayCircle, "নতুন ক্লাস যোগ করো", "Video link শুধু Admin দেখবে") to "adminAddClass",
            Triple(Icons.Filled.TrackChanges, "Question Bank", "${bnNum(state.questionBank.size)}টি প্রশ্ন · bulk import") to "adminQuestions",
            Triple(Icons.Filled.Notifications, "Notice / Push পাঠাও", "FCM backend চালু হলে যাবে") to "",
            Triple(Icons.Filled.BarChart, "Analytics", "Enrollment, আয়, exam report") to "",
            Triple(Icons.Filled.Settings, "App সেটিংস", "নাম, রং, payment নম্বর") to "",
            Triple(Icons.Filled.Shield, "Roles ও Audit log", "কে কখন কী বদলেছে") to ""
        )
        items.forEach { (item, target) ->
            val (icon, t, d) = item
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable {
                    if (target.isNotEmpty()) state.navigate(target)
                    else infoDialog = t to "এই অংশটা backend round-এ আসবে। Frontend-এ এখন শুধু জায়গা রাখা আছে, যাতে পরে design বদলাতে না হয়।"
                }.padding(vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconBox(icon)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(t, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink)
                    Text(d, fontSize = 12.5.sp, color = Muted)
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Faint, modifier = Modifier.size(17.dp))
            }
            HorizontalDivider(color = Color(0xFFEEF2F0))
        }
        Spacer(Modifier.height(18.dp))
        GhostBtn("Student side-এ ফিরে যাও", Modifier.fillMaxWidth()) { state.replace("home") }
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier.align(Alignment.CenterHorizontally).heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp)).clickable { state.logout() }
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) { Text("লগআউট", color = Red, fontWeight = FontWeight.Bold, fontSize = 15.sp) }
    }
    infoDialog?.let { (title, body) ->
        AlertDialog(
            onDismissRequest = { infoDialog = null },
            title = { Text(title) },
            text = { Text(body, color = Muted, fontSize = 14.sp, lineHeight = 21.sp) },
            confirmButton = {
                TextButton(onClick = { infoDialog = null }) { Text("বুঝেছি", color = Green, fontWeight = FontWeight.Bold) }
            }
        )
    }
}

private fun todayLabelBn(): String {
    val days = listOf("সোমবার", "মঙ্গলবার", "বুধবার", "বৃহস্পতিবার", "শুক্রবার", "শনিবার", "রবিবার")
    val months = listOf("জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর")
    val today = java.time.LocalDate.now()
    return "${days[today.dayOfWeek.value - 1]}, ${bnNum(today.dayOfMonth)} ${months[today.monthValue - 1]}"
}
