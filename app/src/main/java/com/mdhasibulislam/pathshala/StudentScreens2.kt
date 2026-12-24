package com.mdhasibulislam.pathshala

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay

@Composable
private fun ScreenColumn2(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 14.dp),
        content = content
    )
}

private fun fmtTime(sec: Int): String {
    val m = sec / 60; val s = sec % 60
    return "${bnNum(m).padStart(2, '০')}:${bnNum(s).padStart(2, '০')}"
}

// ---------- Video player (UI demo, no streaming, no external branding) ----------
@Composable
fun PlayerScreen(state: AppState) {
    val item = state.classItem(state.selectedClassId)
    // Guard lives in the wrapper; content hooks are never conditional.
    if (!state.canAccess(item)) {
        LockedClassScreen(state, item)
    } else {
        PlayerContentScreen(state, item)
    }
}

@Composable
private fun LockedClassScreen(state: AppState, item: ClassItem) {
    val course = state.course(item.courseId)
    run {
        ScreenColumn2 {
            TopBar("ক্লাসটি লক করা", onBack = { state.goBack("courseDetails") })
            CardBox(Modifier.fillMaxWidth()) {
                IconBox(Icons.Filled.Lock, bg = Color(0xFFEEF1F0), fg = Faint)
                Spacer(Modifier.height(12.dp))
                Text("এই ক্লাসটি এনরোল করা student-দের জন্য", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Ink)
                Text("ফ্রি preview ক্লাসটি সবার জন্য খোলা আছে। বাকি ক্লাস দেখতে কোর্সে এনরোল করো।",
                    color = Muted, fontSize = 13.5.sp, modifier = Modifier.padding(top = 5.dp))
                Spacer(Modifier.height(14.dp))
                PrimaryBtn("কোর্স দেখো", Modifier.fillMaxWidth()) {
                    state.selectedCourseId = course.id
                    state.navigate("courseDetails")
                }
            }
        }
    }
}

@Composable
private fun PlayerContentScreen(state: AppState, item: ClassItem) {
    val course = state.course(item.courseId)
    val siblings = state.classes.filter {
        it.courseId == item.courseId && it.type == ClassType.VIDEO && state.canAccess(it)
    }
    val idx = siblings.indexOfFirst { it.id == item.id }
    val totalSec = if (item.durationSec > 0) item.durationSec else 50 * 60
    var playing by rememberSaveable(item.id) { mutableStateOf(false) }
    var position by rememberSaveable(item.id) {
        mutableStateOf(state.playbackPositions[item.id] ?: 0f)
    }
    var speed by rememberSaveable { mutableStateOf(1.25f) }
    var quality by rememberSaveable { mutableStateOf("720p") }
    var showSpeed by remember { mutableStateOf(false) }
    var showQuality by remember { mutableStateOf(false) }
    var expanded by state::playerExpanded
    val done = state.completedClasses.contains(item.id)
    val context = LocalContext.current
    val activity = context as? Activity

    LaunchedEffect(position, item.id) { state.playbackPositions[item.id] = position }
    LaunchedEffect(playing, speed, item.id) {
        while (playing && position < totalSec) {
            delay(250)
            position = (position + speed * 0.25f).coerceAtMost(totalSec.toFloat())
            if (position >= totalSec) playing = false
        }
    }
    LaunchedEffect(expanded) {
        activity?.requestedOrientation =
            if (expanded) ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            else ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.window?.let { window ->
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            if (expanded) {
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            state.playerExpanded = false
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            activity?.window?.let { window ->
                WindowCompat.getInsetsController(window, window.decorView)
                    .show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }
    BackHandler(enabled = expanded) { expanded = false }

    @Composable
    fun PlayerBox(modifier: Modifier) {
        Box(modifier.background(Color(0xFF0E1512))) {
            Box(
                Modifier.fillMaxSize().background(
                    androidx.compose.ui.graphics.Brush.radialGradient(
                        listOf(Color(0xFF1E3A30), Color(0xFF0E1512))
                    )
                )
            )
            Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { if (expanded) expanded = false else state.goBack("classList") },
                    modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.weight(1f))
                Box {
                    Box(
                        Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.16f))
                            .clickable { showQuality = true }
                            .semantics { contentDescription = "Video quality $quality" }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) { Text(quality, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    DropdownMenu(expanded = showQuality, onDismissRequest = { showQuality = false }) {
                        listOf("1080p", "720p", "480p", "360p", "240p", "Audio only").forEach { q ->
                            DropdownMenuItem(
                                text = { Text(q, fontWeight = if (q == quality) FontWeight.Bold else FontWeight.Normal) },
                                onClick = { quality = q; showQuality = false; state.message = "Quality: $q (demo)" }
                            )
                        }
                    }
                }
            }
            Text(
                "ID: ${state.userId}", color = Color.White.copy(alpha = 0.45f), fontSize = 11.sp,
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 64.dp, end = 16.dp)
            )
            Box(
                Modifier.align(Alignment.Center).size(64.dp).clip(CircleShape).background(Green)
                    .clickable { playing = !playing }
                    .semantics { contentDescription = if (playing) "Pause" else "Play" },
                contentAlignment = Alignment.Center
            ) {
                Icon(if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    null, tint = Color.White, modifier = Modifier.size(30.dp))
            }
            if (!playing) {
                Text("Demo player — আসল streaming backend-এর সঙ্গে আসবে",
                    color = Color.White.copy(alpha = 0.65f), fontSize = 11.5.sp,
                    modifier = Modifier.align(Alignment.Center).padding(top = 96.dp))
            }
            Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
                Slider(
                    value = position,
                    onValueChange = { position = it },
                    valueRange = 0f..totalSec.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White, activeTrackColor = Green,
                        inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.fillMaxWidth().height(32.dp)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { position = (position - 10f).coerceAtLeast(0f) },
                        modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Replay10, "১০ সেকেন্ড পেছনে", tint = Color.White, modifier = Modifier.size(21.dp))
                    }
                    IconButton(onClick = { position = (position + 10f).coerceAtMost(totalSec.toFloat()) },
                        modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Forward10, "১০ সেকেন্ড সামনে", tint = Color.White, modifier = Modifier.size(21.dp))
                    }
                    Text("${fmtTime(position.toInt())} / ${fmtTime(totalSec)}", color = Color.White, fontSize = 12.5.sp)
                    Spacer(Modifier.weight(1f))
                    Box {
                        Box(
                            Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(10.dp))
                                .clickable { showSpeed = true }
                                .semantics { contentDescription = "Playback speed ${speed}x" }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) { Text("${speed}x", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                        DropdownMenu(expanded = showSpeed, onDismissRequest = { showSpeed = false }) {
                            listOf(0.75f, 1f, 1.25f, 1.5f, 2f).forEach { s ->
                                DropdownMenuItem(
                                    text = { Text("${s}x", fontWeight = if (s == speed) FontWeight.Bold else FontWeight.Normal) },
                                    onClick = { speed = s; showSpeed = false }
                                )
                            }
                        }
                    }
                    IconButton(onClick = { expanded = !expanded }, modifier = Modifier.size(48.dp)) {
                        Icon(if (expanded) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                            if (expanded) "Fullscreen বন্ধ করো" else "Fullscreen", tint = Color.White,
                            modifier = Modifier.size(21.dp))
                    }
                }
            }
        }
    }

    if (expanded) {
        PlayerBox(Modifier.fillMaxSize())
        return
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        PlayerBox(Modifier.fillMaxWidth().height(252.dp))
        Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
            Pill("${course.shortName} · ${item.chapter.substringBefore("·").trim()}", SoftGreen, Green)
            Text(item.title, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink,
                modifier = Modifier.padding(top = 9.dp))
            Text("${item.teacher} · ${item.durationLabel}", fontSize = 13.5.sp, color = Muted,
                modifier = Modifier.padding(top = 4.dp))
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GhostBtn("আগের ক্লাস", Modifier.weight(1f)) {
                    if (idx > 0) state.selectedClassId = siblings[idx - 1].id
                    else state.message = "এটাই প্রথম ক্লাস"
                }
                PrimaryBtn("পরের ক্লাস ›", Modifier.weight(1f)) {
                    if (idx in 0 until siblings.size - 1) state.selectedClassId = siblings[idx + 1].id
                    else state.message = if (state.isEnrolled(course.id)) "এটাই শেষ ক্লাস"
                    else "পরের ক্লাসগুলো এনরোল করা student-দের জন্য"
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("ক্লাসের ফাইল", fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = Ink)
            val pdfItem = state.classes.firstOrNull {
                it.courseId == item.courseId && it.type == ClassType.PDF && it.chapter == item.chapter
            } ?: state.classes.firstOrNull { it.courseId == item.courseId && it.type == ClassType.PDF }
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable {
                    when {
                        pdfItem == null -> state.message = "এই ক্লাসের Lecture sheet এখনো যোগ হয়নি"
                        state.canAccess(pdfItem) -> { state.selectedClassId = pdfItem.id; state.navigate("pdf") }
                        else -> state.message = "Lecture sheet এনরোল করা student-দের জন্য"
                    }
                }.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconBox(Icons.Filled.Description)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(pdfItem?.title ?: "Lecture sheet", fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(pdfItem?.durationLabel ?: "PDF", fontSize = 12.5.sp, color = Muted)
                }
                IconButton(onClick = { state.message = "PDF download backend-এর সঙ্গে আসবে (demo)" },
                    modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Download, "Download", tint = Green, modifier = Modifier.size(20.dp))
                }
            }
            HorizontalDivider(color = Color(0xFFEEF2F0))
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable {
                    if (state.isEnrolled(course.id) || course.price == 0)
                        state.startExam("এই ক্লাসের MCQ প্র্যাকটিস", ExamKind.PRACTICE, 10)
                    else state.message = "MCQ প্র্যাকটিস এনরোল করা student-দের জন্য"
                }.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconBox(Icons.Filled.TrackChanges)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("এই ক্লাসের MCQ প্র্যাকটিস", fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Ink)
                    Text("${bnNum(demoMcqs.size)} প্রশ্ন · ১০ মিনিট · ব্যাখ্যাসহ", fontSize = 12.5.sp, color = Muted)
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Faint, modifier = Modifier.size(17.dp))
            }
            Spacer(Modifier.height(14.dp))
            if (done) {
                PrimaryBtn("✓ ক্লাস শেষ হয়েছে — আবার অসম্পূর্ণ করো", Modifier.fillMaxWidth()) {
                    state.completedClasses.remove(item.id)
                    state.message = "ক্লাস অসম্পূর্ণ হিসেবে চিহ্নিত হলো"
                }
            } else {
                GhostBtn("✓ ক্লাস শেষ হিসেবে চিহ্ন দাও", Modifier.fillMaxWidth()) {
                    state.completedClasses.add(item.id)
                    state.message = "অভিনন্দন! ক্লাস শেষ — progress আপডেট হয়েছে"
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

// ---------- PDF viewer (demo pages) ----------
@Composable
fun PdfScreen(state: AppState) {
    val item = state.classItem(state.selectedClassId)
    if (!state.canAccess(item)) {
        LockedPdfScreen(state, item)
    } else {
        PdfContentScreen(state, item)
    }
}

@Composable
private fun LockedPdfScreen(state: AppState, item: ClassItem) {
    run {
        ScreenColumn2 {
            TopBar("Lecture sheet লক করা", onBack = { state.goBack("classList") })
            CardBox(Modifier.fillMaxWidth()) {
                IconBox(Icons.Filled.Lock, bg = Color(0xFFEEF1F0), fg = Faint)
                Spacer(Modifier.height(12.dp))
                Text("এই Lecture sheet এনরোল করা student-দের জন্য",
                    fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Ink)
                Spacer(Modifier.height(14.dp))
                PrimaryBtn("কোর্স দেখো", Modifier.fillMaxWidth()) {
                    state.selectedCourseId = item.courseId
                    state.navigate("courseDetails")
                }
            }
        }
    }
}

@Composable
private fun PdfContentScreen(state: AppState, item: ClassItem) {
    val totalPages = if (item.pageCount > 0) item.pageCount else 12
    var page by rememberSaveable(item.id) { mutableStateOf(1) }
    var zoom by rememberSaveable { mutableStateOf(false) }
    val isNewtonChapter = item.chapter.contains("নিউটনীয়")
    val topics = if (!isNewtonChapter) listOf(
        item.chapter.substringAfter("·").trim().ifBlank { item.title } to
            "এই পৃষ্ঠায় ${item.title}-এর মূল ধারণা, সূত্র আর উদাহরণ ধাপে ধাপে সাজানো আছে (demo content — আসল PDF backend থেকে আসবে)।",
        "গুরুত্বপূর্ণ পয়েন্ট" to
            "${item.chapter}-এর যেসব জায়গা থেকে বারবার MCQ আসে, সেগুলো এখানে আলাদা করে চিহ্নিত করা আছে। ক্লাসের ভিডিওর সঙ্গে মিলিয়ে পড়ো।",
        "অনুশীলনী" to
            "পৃষ্ঠার শেষের প্রশ্নগুলো নিজে সমাধান করে তারপর ক্লাসের MCQ প্র্যাকটিসে যাও। ভুল হলে ব্যাখ্যা দেখে আবার চেষ্টা করো।"
    ) else listOf(
        "বল ও নিউটনের সূত্র" to "বস্তুর ওপর প্রযুক্ত বল F = ma। প্রথম সূত্র জড়তার, দ্বিতীয় সূত্র বলের পরিমাপের, তৃতীয় সূত্র ক্রিয়া-প্রতিক্রিয়ার কথা বলে।",
        "ভরবেগ ও ঘাত বল" to "ভরবেগ p = mv। ঘাত বল J = FΔt = Δp। সংঘর্ষে মোট ভরবেগ সংরক্ষিত থাকে।",
        "কেন্দ্রমুখী বল" to "বৃত্তাকার পথে গতিশীল বস্তুর ওপর কেন্দ্রের দিকে যে বল ক্রিয়া করে, তাকে কেন্দ্রমুখী বল বলে।",
        "ঘর্ষণ বল" to "ঘর্ষণ বল f = μN। স্থির ঘর্ষণ সর্বোচ্চ μsN পর্যন্ত বাড়তে পারে, গতীয় ঘর্ষণ তুলনামূলক কম।"
    )
    val (title, body) = topics[(page - 1) % topics.size]
    ScreenColumn2 {
        TopBar("Lecture sheet", onBack = { state.goBack("classList") }) {
            Row {
                IconButton(onClick = { zoom = !zoom }, modifier = Modifier.size(48.dp)) {
                    Icon(if (zoom) Icons.Filled.ZoomOut else Icons.Filled.ZoomIn,
                        if (zoom) "Zoom out" else "Zoom in", tint = Green)
                }
                IconButton(onClick = { state.message = "PDF download backend-এর সঙ্গে আসবে (demo)" },
                    modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Download, "Download", tint = Green)
                }
            }
        }
        Text("${item.title} · পৃষ্ঠা ${bnNum(page)} / ${bnNum(totalPages)}",
            fontSize = 13.5.sp, color = Muted, modifier = Modifier.padding(bottom = 14.dp))
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                .border(1.dp, BorderCol, RoundedCornerShape(16.dp)).background(Color(0xFFFDFDFB)).padding(20.dp)
        ) {
            Text(title, fontSize = if (zoom) 21.sp else 17.sp, fontWeight = FontWeight.Bold, color = Green)
            Box(Modifier.padding(vertical = 10.dp).width(52.dp).height(2.dp).background(Green))
            Text(body, fontSize = if (zoom) 17.sp else 14.5.sp, color = Color(0xFF33413A), lineHeight = 26.sp)
            Column(
                Modifier.fillMaxWidth().padding(vertical = 16.dp).clip(RoundedCornerShape(13.dp))
                    .background(Color(0xFFEFF7F3)).padding(15.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(if (isNewtonChapter) "F = mv² / r" else item.chapter, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text(if (isNewtonChapter) "m = ভর · v = বেগ · r = ব্যাসার্ধ" else item.title, fontSize = 12.5.sp, color = Muted, modifier = Modifier.padding(top = 4.dp))
            }
            Text(if (isNewtonChapter) "মনে রাখো: কেন্দ্রমুখী বল আলাদা কোনো বল নয় — টান, ঘর্ষণ বা মহাকর্ষই এই ভূমিকা পালন করে।"
                else "মনে রাখো: সূত্র মুখস্থ না করে কোন শর্তে কোনটা প্রযোজ্য, সেটা বুঝে প্রয়োগ করো।",
                fontSize = if (zoom) 16.sp else 14.5.sp, color = Color(0xFF33413A), lineHeight = 25.sp)
            Row(
                Modifier.fillMaxWidth().padding(top = 16.dp).clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFFDF6E9)).padding(14.dp)
            ) {
                Box(Modifier.width(3.dp).height(52.dp).background(Color(0xFFE8A33D)))
                Spacer(Modifier.width(12.dp))
                Text(if (isNewtonChapter) "MCQ ফাঁদ: বেগ দ্বিগুণ হলে বল হবে চার গুণ, দুই গুণ নয়।"
                    else "MCQ ফাঁদ: একক আর শর্ত না দেখে সরাসরি সূত্র বসালে উত্তর ভুল হতে পারে।",
                    fontSize = 13.5.sp, color = Ink, lineHeight = 21.sp)
            }
            Spacer(Modifier.height(18.dp))
            ProgressBar(page / totalPages.toFloat(), Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GhostBtn("‹ আগের পৃষ্ঠা", Modifier.weight(1f)) {
                if (page > 1) page-- else state.message = "এটাই প্রথম পৃষ্ঠা"
            }
            PrimaryBtn("পরের পৃষ্ঠা ›", Modifier.weight(1f)) {
                if (page < totalPages) page++ else state.message = "এটাই শেষ পৃষ্ঠা"
            }
        }
        Spacer(Modifier.height(10.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items((1..totalPages).toList()) { p ->
                Box(
                    Modifier.size(48.dp).clip(RoundedCornerShape(12.dp))
                        .background(if (p == page) Green else Color(0xFFEEF1F0))
                        .clickable { page = p }
                        .semantics { contentDescription = "পৃষ্ঠা ${bnNum(p)}" },
                    contentAlignment = Alignment.Center
                ) {
                    Text(bnNum(p), fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        color = if (p == page) Color.White else Muted)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ---------- Exam list ----------
@Composable
fun ExamListScreen(state: AppState) {
    var tab by rememberSaveable { mutableStateOf("চলমান") }
    ScreenColumn2 {
        Text("পরীক্ষা", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(14.dp))
        ChipRow {
            listOf("চলমান", "আসন্ন", "প্র্যাকটিস", "আগের").forEach { t ->
                Chip(t, tab == t) { tab = t }
            }
        }
        Spacer(Modifier.height(14.dp))
        when (tab) {
            "চলমান" -> {
                demoExams.filter { it.kind == ExamKind.LIVE }.forEach { exam ->
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                            .border(1.dp, Color(0xFFF3C6C2), RoundedCornerShape(18.dp))
                            .background(Color(0xFFFFF9F8)).padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Pill("LIVE EXAM", Red, Color.White)
                            Spacer(Modifier.width(8.dp))
                            Text(exam.scheduleLabel, fontSize = 12.5.sp, color = Muted)
                        }
                        Text(exam.title, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                            color = Ink, modifier = Modifier.padding(top = 9.dp))
                        Text("${bnNum(exam.totalMarks)} MCQ · ${bnNum(exam.durationMinutes)} মিনিট · ব্যাখ্যাসহ",
                            fontSize = 12.5.sp, color = Muted, modifier = Modifier.padding(top = 3.dp))
                        Spacer(Modifier.height(13.dp))
                        PrimaryBtn("পরীক্ষা শুরু করো", Modifier.fillMaxWidth()) {
                            state.startExam(exam.title, exam.kind, exam.durationMinutes, exam.totalMarks)
                        }
                    }
                    Spacer(Modifier.height(11.dp))
                }
            }
            "আসন্ন" -> {
                demoExams.filter { it.kind == ExamKind.UPCOMING }.forEach { exam ->
                    CardBox(Modifier.fillMaxWidth(), onClick = {
                        state.message = "পরীক্ষা শুরুর আগে push reminder যাবে (demo)"
                    }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(exam.title, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Ink)
                                Text("${bnNum(exam.totalMarks)} MCQ · ${bnNum(exam.durationMinutes)} মিনিট",
                                    fontSize = 12.5.sp, color = Muted, modifier = Modifier.padding(top = 3.dp))
                            }
                            Pill(exam.scheduleLabel, AmberBg, Amber)
                        }
                    }
                    Spacer(Modifier.height(11.dp))
                }
            }
            "প্র্যাকটিস" -> {
                demoExams.filter { it.kind == ExamKind.PRACTICE }.forEach { exam ->
                    CardBox(Modifier.fillMaxWidth(), onClick = {
                        state.startExam(exam.title, exam.kind, exam.durationMinutes, exam.totalMarks)
                    }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBox(Icons.Filled.TrackChanges)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(exam.title, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Ink)
                                Text("${bnNum(exam.totalMarks)} প্রশ্ন · ${bnNum(exam.durationMinutes)} মিনিট · ব্যাখ্যাসহ",
                                    fontSize = 12.5.sp, color = Muted)
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Faint)
                        }
                    }
                    Spacer(Modifier.height(11.dp))
                }
            }
            else -> {
                demoExams.filter { it.kind == ExamKind.PAST }.forEach { exam ->
                    CardBox(Modifier.fillMaxWidth(), onClick = {
                        val score = exam.pastScore ?: 0
                        state.lastAnswers = demoMcqs.mapIndexed { i, q ->
                            if (i < score) q.correct else (q.correct + 1) % q.options.size
                        }
                        state.lastExamTitle = exam.title
                        state.lastExamTotalMarks = exam.totalMarks
                        state.navigate("result")
                    }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(exam.title, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Ink)
                                Text("${bnNum(exam.pastScore ?: 0)}/${bnNum(exam.totalMarks)} নম্বর",
                                    fontSize = 12.5.sp, color = Green, fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 3.dp))
                            }
                            Pill(exam.scheduleLabel, Color(0xFFEEF1F0), Muted)
                        }
                    }
                    Spacer(Modifier.height(11.dp))
                }
            }
        }
        Spacer(Modifier.height(13.dp))
        val past = demoExams.filter { it.kind == ExamKind.PAST && it.pastScore != null }
        val avgPercent = if (past.isEmpty()) 0
            else past.sumOf { (it.pastScore ?: 0) * 100 / it.totalMarks } / past.size
        CardBox(Modifier.fillMaxWidth(), onClick = { state.replace("profile") }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBox(Icons.Filled.BarChart)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("তোমার গড় স্কোর ${bnNum(avgPercent)}%", fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Ink)
                    Text("আগের ${bnNum(past.size)} পরীক্ষা থেকে হিসাব (demo)", fontSize = 12.5.sp, color = Muted)
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Faint)
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ---------- MCQ exam (timer always runs, including practice) ----------
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun McqScreen(state: AppState) {
    val questions = demoMcqs
    val session = state.examSessionId
    var current by rememberSaveable(session) { mutableStateOf(0) }
    var answers by rememberSaveable(session) {
        mutableStateOf<ArrayList<Int>>(ArrayList(List(questions.size) { -1 }))
    }
    // Deadline from the persisted wall-clock start: time spent dead
    // (process killed) is deducted, not paused. Legacy restore without a
    // start stamp falls back to the saved secondsLeft.
    val deadlineMillis = remember(session) {
        if (state.examStartedAtMillis > 0L)
            state.examStartedAtMillis + state.examDurationMinutes * 60_000L
        else 0L
    }
    var secondsLeft by rememberSaveable(session) {
        mutableStateOf(
            if (deadlineMillis > 0L)
                ((deadlineMillis - System.currentTimeMillis() + 999) / 1000)
                    .toInt().coerceAtLeast(0)
            else state.examDurationMinutes * 60
        )
    }
    var confirmSubmit by rememberSaveable(session) { mutableStateOf(false) }
    var submitted by rememberSaveable(session) { mutableStateOf(false) }

    fun submit() {
        if (submitted) return
        submitted = true
        state.lastAnswers = answers.toList()
        state.lastExamTotalMarks = questions.size
        state.replaceCurrent("result")
    }

    // System Back must not silently discard answers; while the confirm
    // dialog is open, Back dismisses the dialog instead (dialog default).
    BackHandler(enabled = !confirmSubmit) { confirmSubmit = true }

    LaunchedEffect(session, submitted) {
        // Correct a restored secondsLeft immediately (dead time deducted).
        if (!submitted && deadlineMillis > 0L) {
            secondsLeft = ((deadlineMillis - System.currentTimeMillis() + 999) / 1000)
                .toInt().coerceAtLeast(0)
        }
        while (!submitted && secondsLeft > 0) {
            delay(250)
            secondsLeft = if (deadlineMillis > 0L)
                ((deadlineMillis - System.currentTimeMillis() + 999) / 1000)
                    .toInt().coerceAtLeast(0)
            else (secondsLeft - 1).coerceAtLeast(0)
            if (deadlineMillis == 0L) delay(750)
        }
        if (!submitted && secondsLeft <= 0) {
            state.message = "সময় শেষ — উত্তর জমা হয়ে গেছে"
            submit()
        }
    }

    val q = questions[current.coerceIn(0, questions.lastIndex)]
    val answered = answers.count { it >= 0 }
    ScreenColumn2 {
        TopBar(state.lastExamTitle, onBack = { confirmSubmit = true }) {
            Pill("সময় বাকি ${fmtTime(secondsLeft)}", AmberBg, Amber)
        }
        if (state.examKind == ExamKind.PRACTICE) {
            Text("প্র্যাকটিস পরীক্ষা · ${bnNum(questions.size)} প্রশ্ন · সময় ${bnNum(state.examDurationMinutes)} মিনিট",
                fontSize = 12.5.sp, color = Muted, modifier = Modifier.padding(bottom = 10.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("প্রশ্ন ${bnNum(current + 1)} / ${bnNum(questions.size)}",
                fontSize = 13.sp, color = Muted, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("উত্তর দিয়েছো ${bnNum(answered)}টি", fontSize = 12.5.sp, color = Muted)
        }
        Spacer(Modifier.height(9.dp))
        ProgressBar((current + 1) / questions.size.toFloat(), Modifier.fillMaxWidth())
        Text(q.question, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink,
            lineHeight = 27.sp, modifier = Modifier.padding(top = 22.dp))
        Spacer(Modifier.height(18.dp))
        val keys = listOf("ক", "খ", "গ", "ঘ")
        q.options.forEachIndexed { i, opt ->
            val sel = answers.getOrElse(current) { -1 } == i
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .border(1.5.dp, if (sel) Green else Color(0xFFDCE5E0), RoundedCornerShape(15.dp))
                    .background(if (sel) Color(0xFFEFF7F3) else Color.White)
                    .clickable {
                        val next = ArrayList(answers)
                        next[current] = if (sel) -1 else i
                        answers = next
                    }
                    .padding(horizontal = 15.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(30.dp).clip(CircleShape)
                        .background(if (sel) Green else Color.Transparent)
                        .border(1.5.dp, if (sel) Green else Color(0xFFC9D6CF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(keys[i], fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        color = if (sel) Color.White else Muted)
                }
                Spacer(Modifier.width(11.dp))
                Text(opt, fontSize = 15.5.sp, color = Ink, modifier = Modifier.weight(1f))
                if (sel) Icon(Icons.Filled.Check, "Selected", tint = Green, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(11.dp))
        }
        Spacer(Modifier.height(11.dp))
        // Question palette wraps on small screens; 48dp targets.
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            questions.indices.forEach { i ->
                val isCurrent = i == current
                val isAnswered = answers.getOrElse(i) { -1 } >= 0
                Box(
                    Modifier.size(48.dp).clip(RoundedCornerShape(12.dp))
                        .background(if (isAnswered) Green else Color(0xFFEEF1F0))
                        .border(if (isCurrent) 2.dp else 0.dp, Green, RoundedCornerShape(12.dp))
                        .clickable { current = i }
                        .semantics {
                            contentDescription = "প্রশ্ন ${bnNum(i + 1)}" +
                                if (isAnswered) ", উত্তর দেওয়া হয়েছে" else ", উত্তর দেওয়া হয়নি"
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(bnNum(i + 1), fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        color = when { isAnswered -> Color.White; isCurrent -> Green; else -> Faint })
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GhostBtn("‹ আগের", Modifier.weight(1f)) {
                if (current > 0) current-- else state.message = "এটাই প্রথম প্রশ্ন"
            }
            if (current < questions.size - 1) {
                PrimaryBtn("পরের প্রশ্ন ›", Modifier.weight(1.4f)) { current++ }
            } else {
                PrimaryBtn("জমা দাও", Modifier.weight(1.4f)) { confirmSubmit = true }
            }
        }
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier.align(Alignment.CenterHorizontally).heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp)).clickable { confirmSubmit = true }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) { Text("পরীক্ষা জমা দাও", color = Red, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(10.dp))
    }

    if (confirmSubmit) {
        AlertDialog(
            onDismissRequest = { confirmSubmit = false },
            title = { Text("পরীক্ষা জমা দেবে?") },
            text = {
                Text(
                    "${bnNum(questions.size)}টির মধ্যে ${bnNum(answered)}টির উত্তর দিয়েছো। " +
                        "প্রতিটি সঠিক উত্তরে ১ নম্বর। জমা দিলে আর বদলানো যাবে না।",
                    color = Muted, fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { confirmSubmit = false; submit() }) {
                    Text("জমা দাও", color = Green, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmSubmit = false }) { Text("আরো উত্তর দিই", color = Muted) }
            }
        )
    }
}

// ---------- Result + merit (score = correct count) ----------
@Composable
fun ResultScreen(state: AppState) {
    val answers = state.lastAnswers.ifEmpty { demoMcqs.map { -1 } }
    var correct = 0; var wrong = 0; var skipped = 0
    demoMcqs.forEachIndexed { i, q ->
        val a = answers.getOrElse(i) { -1 }
        when { a < 0 -> skipped++; a == q.correct -> correct++; else -> wrong++ }
    }
    val total = demoMcqs.size
    val score = correct
    var showExplanation by rememberSaveable { mutableStateOf(false) }
    val fraction = (score / total.toFloat()).coerceIn(0f, 1f)

    // Merit rank computed from the demo cohort, competition ranking.
    val cohort = demoMeritCohort.map { (name, s) -> MeritRow(0, name, s, false) } +
        MeritRow(0, "তুমি (${state.userName.substringBefore(" ")})", score, true)
    val ranked = cohort.sortedByDescending { it.score }.map { row ->
        row.copy(rank = 1 + cohort.count { it.score > row.score })
    }
    val myRank = ranked.first { it.me }.rank
    val meritToShow = buildList {
        addAll(ranked.take(2))
        val me = ranked.first { it.me }
        if (none { it.me }) add(me)
    }

    ScreenColumn2 {
        TopBar("পরীক্ষার ফলাফল", onBack = { state.goBack("exams") })
        Text(state.lastExamTitle, fontSize = 14.sp, color = Muted, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(14.dp))
        Box(Modifier.size(128.dp).align(Alignment.CenterHorizontally), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                drawArc(Color(0xFFE7EEEA), -90f, 360f, false,
                    style = Stroke(width = 26f, cap = StrokeCap.Round))
                drawArc(Green, -90f, 360f * fraction, false,
                    style = Stroke(width = 26f, cap = StrokeCap.Round))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${bnNum(score)}/${bnNum(total)}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("মোট নম্বর", fontSize = 12.5.sp, color = Muted)
            }
        }
        Spacer(Modifier.height(14.dp))
        Box(Modifier.align(Alignment.CenterHorizontally)) {
            Pill("মেরিট অবস্থান: ${bnNum(myRank)} / ${bnNum(ranked.size)} জন (demo)", SoftGreen, Green)
        }
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
                Triple(bnNum(correct), "সঠিক", Green),
                Triple(bnNum(wrong), "ভুল", Red),
                Triple(bnNum(skipped), "বাদ", Ink)
            ).forEach { (n, l, c) ->
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                        .border(1.dp, BorderCol, RoundedCornerShape(16.dp)).padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(n, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = c)
                    Text(l, fontSize = 12.sp, color = Muted, modifier = Modifier.padding(top = 2.dp))
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("মেরিট লিস্ট (demo)", fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = Ink)
        meritToShow.forEach { row ->
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp).clip(RoundedCornerShape(13.dp))
                    .background(if (row.me) Color(0xFFEFF7F3) else Color.White)
                    .border(1.dp, if (row.me) Color(0xFFCFE0D9) else Color(0xFFEEF2F0), RoundedCornerShape(13.dp))
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(34.dp).clip(CircleShape).background(if (row.me) Green else Color(0xFFEEF1F0)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(bnNum(row.rank), fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        color = if (row.me) Color.White else Ink)
                }
                Spacer(Modifier.width(12.dp))
                Text(row.name, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
                Text("${bnNum(row.score)}/${bnNum(total)}", fontWeight = FontWeight.Bold, color = Ink)
            }
        }
        if (showExplanation) {
            Spacer(Modifier.height(20.dp))
            Text("উত্তর ও ব্যাখ্যা", fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = Ink)
            demoMcqs.forEachIndexed { i, q ->
                val a = answers.getOrElse(i) { -1 }
                CardBox(Modifier.fillMaxWidth().padding(top = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            when { a < 0 -> Icons.Filled.RemoveCircle; a == q.correct -> Icons.Filled.CheckCircle; else -> Icons.Filled.Cancel },
                            when { a < 0 -> "বাদ"; a == q.correct -> "সঠিক"; else -> "ভুল" },
                            tint = when { a < 0 -> Faint; a == q.correct -> Green; else -> Red },
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("প্রশ্ন ${bnNum(i + 1)}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Muted)
                    }
                    Text(q.question, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink,
                        modifier = Modifier.padding(top = 8.dp))
                    Text("সঠিক উত্তর: ${q.options[q.correct]}", color = Green, fontSize = 14.sp,
                        fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                    if (a >= 0 && a != q.correct) {
                        Text("তোমার উত্তর: ${q.options[a]}", color = Red, fontSize = 14.sp, modifier = Modifier.padding(top = 3.dp))
                    }
                    Text(q.explanation, color = Muted, fontSize = 13.5.sp, lineHeight = 20.sp, modifier = Modifier.padding(top = 6.dp))
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GhostBtn(if (showExplanation) "ব্যাখ্যা লুকাও" else "ব্যাখ্যা দেখো", Modifier.weight(1f)) {
                showExplanation = !showExplanation
            }
            PrimaryBtn("আবার প্র্যাকটিস", Modifier.weight(1f)) {
                state.startExam(state.lastExamTitle, ExamKind.PRACTICE, state.examDurationMinutes, total, replaceCurrent = true)
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ---------- Notices ----------
@Composable
fun NoticesScreen(state: AppState) {
    var expandedId by rememberSaveable { mutableStateOf<String?>(null) }
    ScreenColumn2 {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("নোটিশ", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
            val unread = demoNotices.count { !state.readNotices.contains(it.id) }
            if (unread > 0) Pill("${bnNum(unread)}টি নতুন", Red, Color.White)
        }
        Spacer(Modifier.height(16.dp))
        demoNotices.forEach { notice ->
            val read = state.readNotices.contains(notice.id)
            val expanded = expandedId == notice.id
            CardBox(Modifier.fillMaxWidth(), onClick = {
                expandedId = if (expanded) null else notice.id
                if (!read) state.readNotices.add(notice.id)
            }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBox(Icons.Filled.Notifications,
                        bg = if (read) Color(0xFFEEF1F0) else SoftGreen,
                        fg = if (read) Faint else Green)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Pill(notice.tag, SoftGreen, Green)
                            Spacer(Modifier.width(8.dp))
                            Text(notice.time, fontSize = 12.sp, color = Faint)
                            if (!read) {
                                Spacer(Modifier.width(8.dp))
                                Box(Modifier.size(8.dp).clip(CircleShape).background(Red))
                            }
                        }
                        Text(notice.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink,
                            modifier = Modifier.padding(top = 6.dp))
                    }
                    Icon(if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, tint = Faint)
                }
                if (expanded) {
                    Text(notice.body, fontSize = 14.sp, color = Muted, lineHeight = 21.sp,
                        modifier = Modifier.padding(top = 10.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        GhostBtn("সব পড়া হয়েছে হিসেবে চিহ্ন দাও", Modifier.fillMaxWidth()) {
            demoNotices.forEach { if (!state.readNotices.contains(it.id)) state.readNotices.add(it.id) }
            state.message = "সব নোটিশ পড়া হয়েছে"
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ---------- Profile ----------
@Composable
fun ProfileScreen(state: AppState) {
    var editDialog by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf(state.userName) }
    var infoDialog by remember { mutableStateOf<Pair<String, String>?>(null) }
    var logoutDialog by remember { mutableStateOf(false) }
    var reminderOn by remember { mutableStateOf(true) }

    ScreenColumn2 {
        Text("প্রোফাইল", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(16.dp))
        CardBox(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(state.userName.take(2), 58)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(state.userName, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Ink)
                    Text("ভর্তি প্রস্তুতি · বিজ্ঞান বিভাগ", fontSize = 12.5.sp, color = Muted, modifier = Modifier.padding(top = 2.dp))
                    Text("ID: ${state.userId} · 01XXXXXXXXX", fontSize = 12.5.sp, color = Muted)
                }
                Text("Edit", color = Green, fontSize = 13.5.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.heightIn(min = 48.dp).clickable { editName = state.userName; editDialog = true }.padding(horizontal = 8.dp, vertical = 12.dp))
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val pastExams = demoExams.filter { it.kind == ExamKind.PAST && it.pastScore != null }
                val avgPercent = if (pastExams.isEmpty()) 0
                    else pastExams.sumOf { (it.pastScore ?: 0) * 100 / it.totalMarks } / pastExams.size
                listOf(
                    bnNum(state.courses.count { state.isEnrolled(it.id) }) to "কোর্স",
                    bnNum(state.completedClasses.size) to "ক্লাস শেষ",
                    "${bnNum(avgPercent)}%" to "গড় স্কোর"
                ).forEach { (n, l) ->
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                            .border(1.dp, BorderCol, RoundedCornerShape(16.dp)).padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(n, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Text(l, fontSize = 12.sp, color = Muted, modifier = Modifier.padding(top = 2.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        val menus = listOf(
            Triple(Icons.Filled.BarChart, "আমার অগ্রগতি", "অধ্যায়ভিত্তিক রিপোর্ট"),
            Triple(Icons.Filled.AccountBalanceWallet, "পেমেন্ট ও ইনভয়েস", "${bnNum(state.payments.count { it.studentId == state.userId && it.status == PaymentStatus.APPROVED })}টি পেমেন্ট সম্পন্ন"),
            Triple(Icons.Filled.Download, "ডাউনলোড করা ক্লাস", "Offline ক্লাস (backend-এর সঙ্গে আসবে)"),
            Triple(Icons.Filled.Settings, "সেটিংস ও সাপোর্ট", "ভিডিও কোয়ালিটি, ভাষা, সাহায্য")
        )
        menus.forEach { (icon, t, d) ->
            Row(
                Modifier.fillMaxWidth().clickable {
                    infoDialog = t to when (t) {
                        "আমার অগ্রগতি" -> "পদার্থবিজ্ঞান ${bnNum(state.progressOf("course-physics"))}% · রসায়ন ${bnNum(state.progressOf("course-chemistry"))}% · গণিত ${bnNum(state.progressOf("course-math"))}%\n\nWeak topic: গুণগত রসায়ন (demo report)"
                        "পেমেন্ট ও ইনভয়েস" -> state.payments
                            .filter { it.studentId == state.userId }
                            .joinToString("\n") {
                                "${it.courseTitle} — ${bnMoney(it.amount)} · ${it.method.label} · ${it.status.label}"
                            }
                            .ifEmpty { "এখনো কোনো পেমেন্ট জমা দাওনি। কোর্সে এনরোল করলে এখানে invoice দেখা যাবে।" }
                        "ডাউনলোড করা ক্লাস" -> "Offline download backend চালু হলে আসবে। তখন encrypted download ও মেয়াদসহ থাকবে।"
                        else -> "ভিডিও কোয়ালিটি: Auto (720p)\nভাষা: বাংলা\nসাপোর্ট: demo version-এ বন্ধ আছে, backend-এর সঙ্গে চালু হবে।"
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
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconBox(Icons.Filled.Notifications)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("নোটিফিকেশন সেটিংস", fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Ink)
                Text(if (reminderOn) "ক্লাস রিমাইন্ডার চালু আছে" else "ক্লাস রিমাইন্ডার বন্ধ আছে",
                    fontSize = 12.5.sp, color = Muted)
            }
            Switch(
                checked = reminderOn,
                onCheckedChange = {
                    reminderOn = it
                    state.message = if (it) "ক্লাস রিমাইন্ডার চালু হলো (push backend-এর সঙ্গে আসবে)"
                    else "ক্লাস রিমাইন্ডার বন্ধ হলো"
                },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Green)
            )
        }
        HorizontalDivider(color = Color(0xFFEEF2F0))
        Spacer(Modifier.height(16.dp))
        GhostBtn("Admin Panel (demo)", Modifier.fillMaxWidth()) { state.navigate("adminDashboard") }
        Text("Demo entry — release build-এ admin role login ছাড়া ঢোকা যাবে না",
            color = Faint, fontSize = 11.5.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 6.dp))
        Box(
            Modifier.align(Alignment.CenterHorizontally).heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp)).clickable { logoutDialog = true }
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) { Text("লগআউট", color = Red, fontWeight = FontWeight.Bold, fontSize = 15.sp) }
    }

    if (editDialog) {
        AlertDialog(
            onDismissRequest = { editDialog = false },
            title = { Text("প্রোফাইল Edit") },
            text = { Field("তোমার নাম", editName, { editName = it }, "পুরো নাম") },
            confirmButton = {
                TextButton(onClick = {
                    if (editName.trim().length >= 3) {
                        state.userName = editName.trim()
                        val i = state.students.indexOfFirst { it.id == state.userId }
                        if (i >= 0) state.students[i] = state.students[i].copy(name = state.userName)
                        editDialog = false; state.message = "নাম আপডেট হয়েছে"
                    } else state.message = "সঠিক নাম দাও"
                }) { Text("Save", color = Green, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { editDialog = false }) { Text("বাতিল", color = Muted) } }
        )
    }
    infoDialog?.let { (title, body) ->
        AlertDialog(
            onDismissRequest = { infoDialog = null },
            title = { Text(title) },
            text = { Text(body, color = Muted, fontSize = 14.sp, lineHeight = 21.sp) },
            confirmButton = {
                TextButton(onClick = { infoDialog = null }) { Text("বন্ধ করো", color = Green, fontWeight = FontWeight.Bold) }
            }
        )
    }
    if (logoutDialog) {
        AlertDialog(
            onDismissRequest = { logoutDialog = false },
            title = { Text("লগআউট করবে?") },
            text = { Text("লগআউট করলে এই session-এর তথ্য মুছে যাবে। আবার লগইন করে ক্লাসে ফিরতে পারবে।", color = Muted, fontSize = 14.sp) },
            confirmButton = {
                TextButton(onClick = { logoutDialog = false; state.logout() }) {
                    Text("লগআউট", color = Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { logoutDialog = false }) { Text("থাক", color = Muted) } }
        )
    }
}
