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
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 14.dp),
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
    val pending = state.payments.count { it.status == "Pending" }
    AdminColumn {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Logo(38)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("পাঠশালা Admin", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Ink)
                Text("বৃহস্পতিবার, ২৪ ডিসেম্বর", fontSize = 12.5.sp, color = Muted)
            }
            Box(
                Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, BorderCol, RoundedCornerShape(12.dp))
                    .clickable { state.screen = "adminPayments" },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Notifications, "Alerts", tint = Ink, modifier = Modifier.size(19.dp))
                if (pending > 0) Box(Modifier.align(Alignment.TopEnd).padding(7.dp).size(8.dp).clip(CircleShape).background(Red))
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("১২,৪৮০", "মোট শিক্ষার্থী", "▲ এই সপ্তাহে +৩১২", Modifier.weight(1f))
            StatCard("৳৪.৮ লাখ", "এই মাসের আয়", "▲ আগের মাসের চেয়ে ১৮%", Modifier.weight(1f))
        }
        Spacer(Modifier.height(13.dp))
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                .border(1.dp, Color(0xFFF0DDB8), RoundedCornerShape(18.dp))
                .background(Color(0xFFFFFBF2)).clickable { state.screen = "adminPayments" }.padding(14.dp)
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
                Modifier.fillMaxWidth().clickable {
                    state.screen = when (t) {
                        acts[0].second -> "adminAddClass"
                        acts[1].second -> "adminQuestions"
                        else -> "adminStudents"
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
            PrimaryBtn("+ নতুন ক্লাস", Modifier.weight(1f)) { state.screen = "adminAddClass" }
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
    var category by remember { mutableStateOf("ভর্তি") }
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
                    Thumb(course.shortName, course.color, 56, 56, 13)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(course.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink,
                            maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text("${course.teacher} · ${bnNum(course.totalClasses)} ক্লাস · ${bnMoney(course.price)}",
                            fontSize = 12.5.sp, color = Muted, modifier = Modifier.padding(top = 2.dp))
                    }
                    Pill(if (course.published) "Published" else "Draft",
                        if (course.published) SoftGreen else Color(0xFFEEF1F0),
                        if (course.published) Green else Muted)
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GhostBtn("ক্লাস যোগ করো", Modifier.weight(1f)) {
                        state.selectedCourseId = course.id; state.screen = "adminAddClass"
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("ভর্তি", "HSC", "SSC", "ফ্রি").forEach { c ->
                            Chip(c, category == c) { category = c }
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
                        category != "ফ্রি" && (p == null || p <= 0) -> error = "সঠিক মূল্য দাও"
                        else -> {
                            val newId = (state.courses.maxOfOrNull { it.id } ?: 0) + 1
                            state.courses.add(Course(
                                newId, title.trim(), teacher.trim(), category, category,
                                if (category == "ফ্রি") 0 else p!!, if (category == "ফ্রি") 0 else (p!! * 5 / 3),
                                0, 0, "5.0", GreenDark, title.trim().take(6), "মেয়াদ: ১ বছর", published = false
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
    var courseId by remember { mutableStateOf(state.selectedCourseId) }
    var chapter by remember { mutableStateOf("অধ্যায় ৩ · নিউটনীয় বলবিদ্যা") }
    var title by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var link by remember { mutableStateOf("") }
    var showLink by remember { mutableStateOf(false) }
    var type by remember { mutableStateOf("video") }
    var error by remember { mutableStateOf<String?>(null) }

    AdminColumn {
        TopBar("নতুন ক্লাস যোগ করো", onBack = { state.screen = "adminMore" })
        Text("কোর্স", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF44534C))
        Spacer(Modifier.height(7.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.courses.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { c ->
                        Chip(c.shortName, courseId == c.id) { courseId = c.id }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Field("অধ্যায়", chapter, { chapter = it }, "অধ্যায় ৩ · নিউটনীয় বলবিদ্যা")
        Spacer(Modifier.height(14.dp))
        Field("ক্লাসের শিরোনাম", title, { title = it }, "ক্লাস ৫ · কৌণিক ভরবেগ")
        Spacer(Modifier.height(14.dp))
        Text("ধরন", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF44534C))
        Spacer(Modifier.height(7.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Chip("Video class", type == "video") { type = "video" }
            Chip("PDF sheet", type == "pdf") { type = "pdf" }
            Chip("MCQ test", type == "exam") { type = "exam" }
        }
        Spacer(Modifier.height(14.dp))
        Field(if (type == "pdf") "পৃষ্ঠা সংখ্যা" else "সময়কাল", duration, { duration = it },
            if (type == "pdf") "PDF · ১০ পৃষ্ঠা" else "৫০ মিনিট")
        Spacer(Modifier.height(14.dp))
        Field(
            "Video link (শুধু Admin দেখবে)", link, { link = it },
            "link এখানে বসাও", password = true, showPassword = showLink,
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
        error?.let { Text(it, color = Red, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp)) }
        Spacer(Modifier.height(18.dp))
        PrimaryBtn("ক্লাস Save করো", Modifier.fillMaxWidth()) {
            when {
                title.trim().length < 4 -> error = "ক্লাসের শিরোনাম দাও"
                chapter.trim().length < 3 -> error = "অধ্যায়ের নাম দাও"
                type == "video" && link.trim().length < 8 -> error = "Video link বসাও (demo-তে যেকোনো link চলবে)"
                else -> {
                    val newId = (state.classes.maxOfOrNull { it.id } ?: 0) + 1
                    state.classes.add(ClassItem(
                        newId, courseId, chapter.trim(), title.trim(),
                        duration.ifBlank { if (type == "pdf") "PDF" else "৫০ মিনিট" }, type,
                        state.course(courseId).teacher
                    ))
                    state.selectedCourseId = courseId
                    title = ""; link = ""; error = null
                    state.message = "ক্লাস যোগ হয়েছে — student side-এ class list-এ দেখা যাবে (demo)"
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("সাম্প্রতিক যোগ করা ক্লাস", fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = Ink)
        state.classes.takeLast(4).reversed().forEach { item ->
            Row(Modifier.fillMaxWidth().padding(vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                IconBox(when (item.type) {
                    "pdf" -> Icons.Filled.Description; "exam" -> Icons.Filled.TrackChanges; else -> Icons.Filled.PlayArrow
                })
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(item.title, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Ink,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${state.course(item.courseId).shortName} · ${item.chapter}", fontSize = 12.5.sp, color = Muted,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Pill(item.type, SoftGreen, Green)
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
        query.isBlank() || it.name.contains(query, true) || it.id.contains(query, true) || it.course.contains(query, true)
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
                        Text("${student.id} · ${student.course}", fontSize = 12.5.sp, color = Muted,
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
                    Text("ID: ${student.id}\nমোবাইল: ${student.phone}\nকোর্স: ${student.course}\nProgress: ${bnNum(student.progress)}%\nDevice: ১টি (demo)",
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
    var filter by remember { mutableStateOf("Pending") }
    val filtered = state.payments.filter { filter == "সব" || it.status == filter }
    AdminColumn {
        Text("পেমেন্ট যাচাই", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("${bnNum(state.payments.count { it.status == "Pending" })}টি যাচাইয়ের অপেক্ষায়",
            fontSize = 13.5.sp, color = Muted, modifier = Modifier.padding(top = 3.dp))
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Pending", "Approved", "Rejected", "সব").forEach { f ->
                Chip(f, filter == f) { filter = f }
            }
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
                        bg = if (payment.method == "bKash") Color(0xFFFDE7F1) else Color(0xFFFFEDE3),
                        fg = if (payment.method == "bKash") Color(0xFFD6336C) else Color(0xFFE8590C))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(payment.student, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink)
                        Text(payment.course, fontSize = 12.5.sp, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Text(bnMoney(payment.amount), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Green)
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Pill(payment.method, Color(0xFFEEF1F0), Muted)
                    Spacer(Modifier.width(8.dp))
                    Text("TrxID: ${payment.trxId}", fontSize = 13.sp, color = Muted, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Pill(payment.status,
                        when (payment.status) { "Approved" -> SoftGreen; "Rejected" -> Color(0xFFFDECEA); else -> AmberBg },
                        when (payment.status) { "Approved" -> Green; "Rejected" -> Red; else -> Amber })
                }
                if (payment.status == "Pending") {
                    Spacer(Modifier.height(13.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GhostBtn("Reject", Modifier.weight(1f)) {
                            val i = state.payments.indexOfFirst { it.id == payment.id }
                            if (i >= 0) state.payments[i] = payment.copy(status = "Rejected")
                            state.message = "পেমেন্ট Reject হলো — student-কে জানানো হবে (demo)"
                        }
                        PrimaryBtn("Approve", Modifier.weight(1f)) {
                            val i = state.payments.indexOfFirst { it.id == payment.id }
                            if (i >= 0) state.payments[i] = payment.copy(status = "Approved")
                            // If this was the demo student's own pending enrollment, unlock it.
                            val course = state.courses.firstOrNull { it.title == payment.course }
                            if (course != null && payment.student == state.userName) {
                                if (!state.enrolled.contains(course.id)) state.enrolled.add(course.id)
                                state.pendingEnroll.remove(course.id)
                            }
                            state.message = "Approve হয়েছে — ${payment.student}-এর কোর্স খুলে গেছে (demo)"
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        Spacer(Modifier.height(8.dp))
    }
}

// ---------- Admin question bank ----------
@Composable
fun AdminQuestionsScreen(state: AppState) {
    var query by remember { mutableStateOf("") }
    var addDialog by remember { mutableStateOf(false) }
    var importDialog by remember { mutableStateOf(false) }
    var newQ by remember { mutableStateOf("") }
    var importText by remember { mutableStateOf("") }
    val filtered = state.questionBank.filter { query.isBlank() || it.contains(query, true) }

    AdminColumn {
        TopBar("Question Bank", onBack = { state.screen = "adminMore" })
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PrimaryBtn("+ প্রশ্ন যোগ", Modifier.weight(1f)) { addDialog = true }
            GhostBtn("Bulk import", Modifier.weight(1f)) { importDialog = true }
        }
        Spacer(Modifier.height(14.dp))
        SearchField(query, { query = it }, "প্রশ্ন খুঁজো")
        Spacer(Modifier.height(8.dp))
        Text("মোট ${bnNum(state.questionBank.size)}টি প্রশ্ন (demo)", fontSize = 12.5.sp, color = Muted)
        Spacer(Modifier.height(8.dp))
        if (filtered.isEmpty()) {
            CardBox(Modifier.fillMaxWidth()) {
                Text("কোনো প্রশ্ন পাওয়া যায়নি", fontWeight = FontWeight.Bold, color = Ink, fontSize = 15.sp)
            }
        }
        filtered.forEachIndexed { index, q ->
            Row(Modifier.fillMaxWidth().padding(vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(SoftGreen),
                    contentAlignment = Alignment.Center
                ) { Text(bnNum(index + 1), color = Green, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(q, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text("ভর্তি · MCQ · মাঝারি", fontSize = 12.sp, color = Muted)
                }
                IconButton(onClick = {
                    state.questionBank.remove(q)
                    state.message = "প্রশ্ন মুছে ফেলা হলো (demo)"
                }) { Icon(Icons.Filled.Delete, "Delete", tint = Faint, modifier = Modifier.size(19.dp)) }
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
                Column {
                    Field("প্রশ্ন", newQ, { newQ = it }, "প্রশ্ন লিখো", singleLine = false, minLines = 2)
                    Spacer(Modifier.height(8.dp))
                    Text("Demo: শুধু প্রশ্নের লেখা save হবে। Option/সঠিক উত্তর/ব্যাখ্যার পুরো editor backend round-এ আসবে।",
                        color = Muted, fontSize = 12.5.sp, lineHeight = 18.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newQ.trim().length >= 5) {
                        state.questionBank.add(0, newQ.trim()); newQ = ""; addDialog = false
                        state.message = "প্রশ্ন যোগ হয়েছে (demo)"
                    } else state.message = "প্রশ্ন লিখো"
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
                Column {
                    Text("প্রতি লাইনে একটি করে প্রশ্ন বসাও (demo)। Backend round-এ Excel/CSV import আসবে।",
                        color = Muted, fontSize = 13.5.sp, lineHeight = 20.sp)
                    Spacer(Modifier.height(12.dp))
                    Field("", importText, { importText = it }, "প্রশ্ন ১\nপ্রশ্ন ২\nপ্রশ্ন ৩", singleLine = false, minLines = 5)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val lines = importText.lines().map { it.trim() }.filter { it.length >= 5 }
                    if (lines.isNotEmpty()) {
                        state.questionBank.addAll(0, lines); importText = ""; importDialog = false
                        state.message = "${bnNum(lines.size)}টি প্রশ্ন import হলো (demo)"
                    } else state.message = "কমপক্ষে একটি প্রশ্ন বসাও"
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
                Modifier.fillMaxWidth().clickable {
                    if (target.isNotEmpty()) state.screen = target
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
        GhostBtn("Student side-এ ফিরে যাও", Modifier.fillMaxWidth()) { state.screen = "home" }
        Spacer(Modifier.height(10.dp))
        Text("লগআউট", color = Red, fontWeight = FontWeight.Bold, fontSize = 15.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally).clickable { state.screen = "login" }.padding(14.dp))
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
