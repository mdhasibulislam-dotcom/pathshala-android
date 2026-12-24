package com.mdhasibulislam.pathshala

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
private fun ScreenColumn2(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 14.dp),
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
    val course = state.course(item.courseId)
    val siblings = state.classes.filter { it.courseId == item.courseId && it.type == "video" }
    val idx = siblings.indexOfFirst { it.id == item.id }
    val totalSec = 50 * 60
    var playing by remember(item.id) { mutableStateOf(false) }
    var position by remember(item.id) { mutableStateOf(21 * 60 + 14) }
    var speed by remember { mutableStateOf(1.25f) }
    var quality by remember { mutableStateOf("720p") }
    var showSpeed by remember { mutableStateOf(false) }
    var showQuality by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    val done = state.completedClasses.contains(item.id)

    LaunchedEffect(playing, speed, item.id) {
        while (playing && position < totalSec) {
            delay(1000)
            position = (position + speed.toInt().coerceAtLeast(1)).coerceAtMost(totalSec)
            if (position >= totalSec) playing = false
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // Player area
        Box(
            Modifier.fillMaxWidth().height(if (expanded) 340.dp else 252.dp)
                .background(Color(0xFF0E1512))
        ) {
            Box(
                Modifier.fillMaxSize().background(
                    androidx.compose.ui.graphics.Brush.radialGradient(
                        listOf(Color(0xFF1E3A30), Color(0xFF0E1512))
                    )
                )
            )
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White,
                    modifier = Modifier.size(22.dp).clickable { state.screen = "classList" }.padding(2.dp))
                Spacer(Modifier.weight(1f))
                Box {
                    Pill(quality, Color.White.copy(alpha = 0.16f), Color.White)
                    Box(Modifier.matchParentSize().clickable { showQuality = true })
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
                "ID: ST-1042", color = Color.White.copy(alpha = 0.45f), fontSize = 11.sp,
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 58.dp, end = 16.dp)
            )
            Box(
                Modifier.align(Alignment.Center).size(62.dp).clip(CircleShape).background(Green)
                    .clickable { playing = !playing },
                contentAlignment = Alignment.Center
            ) {
                Icon(if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    if (playing) "Pause" else "Play", tint = Color.White, modifier = Modifier.size(30.dp))
            }
            if (!playing && position > 0) {
                Text("Demo player — আসল streaming backend-এর সঙ্গে আসবে",
                    color = Color.White.copy(alpha = 0.65f), fontSize = 11.5.sp,
                    modifier = Modifier.align(Alignment.Center).padding(top = 92.dp))
            }
            Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                Slider(
                    value = position.toFloat(),
                    onValueChange = { position = it.toInt() },
                    valueRange = 0f..totalSec.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White, activeTrackColor = Green,
                        inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.fillMaxWidth().height(24.dp)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { position = (position - 10).coerceAtLeast(0) }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Filled.Replay10, "-10s", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Text("${fmtTime(position)} / ${fmtTime(totalSec)}", color = Color.White, fontSize = 12.5.sp)
                    Spacer(Modifier.weight(1f))
                    Box {
                        Text("${speed}x", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { showSpeed = true }.padding(6.dp))
                        DropdownMenu(expanded = showSpeed, onDismissRequest = { showSpeed = false }) {
                            listOf(0.75f, 1f, 1.25f, 1.5f, 2f).forEach { s ->
                                DropdownMenuItem(
                                    text = { Text("${s}x", fontWeight = if (s == speed) FontWeight.Bold else FontWeight.Normal) },
                                    onClick = { speed = s; showSpeed = false }
                                )
                            }
                        }
                    }
                    IconButton(onClick = { expanded = !expanded }, modifier = Modifier.size(34.dp)) {
                        Icon(if (expanded) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                            "Fullscreen", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
        // Below player
        Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
            Pill("${course.shortName} · ${item.chapter.substringBefore("·").trim()}", SoftGreen, Green)
            Text(item.title, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink,
                modifier = Modifier.padding(top = 9.dp))
            Text("${item.teacher} · ${item.duration}", fontSize = 13.5.sp, color = Muted, modifier = Modifier.padding(top = 4.dp))
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GhostBtn("আগের ক্লাস", Modifier.weight(1f)) {
                    if (idx > 0) { state.selectedClassId = siblings[idx - 1].id }
                    else state.message = "এটাই প্রথম ক্লাস"
                }
                PrimaryBtn("পরের ক্লাস ›", Modifier.weight(1f)) {
                    if (idx in 0 until siblings.size - 1) state.selectedClassId = siblings[idx + 1].id
                    else state.message = "এটাই শেষ ক্লাস"
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("ক্লাসের ফাইল", fontSize = 15.5.sp, fontWeight = FontWeight.Bold, color = Ink)
            Row(
                Modifier.fillMaxWidth().clickable { state.screen = "pdf" }.padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconBox(Icons.Filled.Description)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Lecture sheet — ${item.title.substringAfter("·").trim()}", fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("PDF · ৮ পৃষ্ঠা", fontSize = 12.5.sp, color = Muted)
                }
                Icon(Icons.Filled.Download, "Download", tint = Green, modifier = Modifier.size(20.dp)
                    .clickable { state.message = "PDF download backend-এর সঙ্গে আসবে (demo)" })
            }
            HorizontalDivider(color = Color(0xFFEEF2F0))
            Row(
                Modifier.fillMaxWidth().clickable { state.screen = "mcq" }.padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconBox(Icons.Filled.TrackChanges)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("এই ক্লাসের MCQ প্র্যাকটিস", fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Ink)
                    Text("${bnNum(demoMcqs.size)} প্রশ্ন · ব্যাখ্যাসহ", fontSize = 12.5.sp, color = Muted)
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
    var page by remember { mutableStateOf(3) }
    val totalPages = 12
    var zoom by remember { mutableStateOf(false) }
    val topics = listOf(
        "বল ও নিউটনের সূত্র" to "বস্তুর ওপর প্রযুক্ত বল F = ma। প্রথম সূত্র জড়তার, দ্বিতীয় সূত্র বলের পরিমাপের, তৃতীয় সূত্র ক্রিয়া-প্রতিক্রিয়ার কথা বলে।",
        "ভরবেগ ও ঘাত বল" to "ভরবেগ p = mv। ঘাত বল J = FΔt = Δp। সংঘর্ষে মোট ভরবেগ সংরক্ষিত থাকে।",
        "কেন্দ্রমুখী বল" to "বৃত্তাকার পথে গতিশীল বস্তুর ওপর কেন্দ্রের দিকে যে বল ক্রিয়া করে, তাকে কেন্দ্রমুখী বল বলে।",
        "ঘর্ষণ বল" to "ঘর্ষণ বল f = μN। স্থির ঘর্ষণ সর্বোচ্চ μsN পর্যন্ত বাড়তে পারে, গতীয় ঘর্ষণ তুলনামূলক কম।"
    )
    val (title, body) = topics[(page - 1) % topics.size]
    ScreenColumn2 {
        TopBar("Lecture sheet", onBack = { state.screen = "classList" }) {
            Row {
                IconButton(onClick = { zoom = !zoom }) {
                    Icon(if (zoom) Icons.Filled.ZoomOut else Icons.Filled.ZoomIn, "Zoom", tint = Green)
                }
                IconButton(onClick = { state.message = "PDF download backend-এর সঙ্গে আসবে (demo)" }) {
                    Icon(Icons.Filled.Download, "Download", tint = Green)
                }
            }
        }
        Text("নিউটনীয় বলবিদ্যা · পৃষ্ঠা ${bnNum(page)} / ${bnNum(totalPages)}",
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
                Text("F = mv² / r", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("m = ভর · v = বেগ · r = ব্যাসার্ধ", fontSize = 12.5.sp, color = Muted, modifier = Modifier.padding(top = 4.dp))
            }
            Text("মনে রাখো: কেন্দ্রমুখী বল আলাদা কোনো বল নয় — টান, ঘর্ষণ বা মহাকর্ষই এই ভূমিকা পালন করে।",
                fontSize = if (zoom) 16.sp else 14.5.sp, color = Color(0xFF33413A), lineHeight = 25.sp)
            Row(
                Modifier.fillMaxWidth().padding(top = 16.dp).clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFFDF6E9)).padding(14.dp)
            ) {
                Box(Modifier.width(3.dp).height(52.dp).background(Color(0xFFE8A33D)))
                Spacer(Modifier.width(12.dp))
                Text("MCQ ফাঁদ: বেগ দ্বিগুণ হলে বল হবে চার গুণ, দুই গুণ নয়।",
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
        Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
            (1..totalPages).forEach { p ->
                Box(
                    Modifier.padding(2.dp).size(26.dp).clip(RoundedCornerShape(8.dp))
                        .background(if (p == page) Green else Color(0xFFEEF1F0))
                        .clickable { page = p },
                    contentAlignment = Alignment.Center
                ) {
                    Text(bnNum(p), fontSize = 11.sp, fontWeight = FontWeight.Bold,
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
    var tab by remember { mutableStateOf("চলমান") }
    ScreenColumn2 {
        Text("পরীক্ষা", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("চলমান", "আসন্ন", "প্র্যাকটিস", "আগের").forEach { t ->
                Chip(t, tab == t) { tab = t }
            }
        }
        Spacer(Modifier.height(14.dp))
        when (tab) {
            "চলমান" -> {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                        .border(1.dp, Color(0xFFF3C6C2), RoundedCornerShape(18.dp))
                        .background(Color(0xFFFFF9F8)).padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Pill("LIVE EXAM", Red, Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("শেষ হতে বাকি ৪২ মিনিট", fontSize = 12.5.sp, color = Muted)
                    }
                    Text("গুণগত রসায়ন — মডেল টেস্ট ২", fontWeight = FontWeight.Bold, fontSize = 16.sp,
                        color = Ink, modifier = Modifier.padding(top = 9.dp))
                    Text("${bnNum(demoMcqs.size)} MCQ · ${bnNum(demoMcqs.size)} নম্বর · নেগেটিভ -০.২৫",
                        fontSize = 12.5.sp, color = Muted, modifier = Modifier.padding(top = 3.dp))
                    Spacer(Modifier.height(13.dp))
                    PrimaryBtn("পরীক্ষা শুরু করো", Modifier.fillMaxWidth()) {
                        state.lastExamTitle = "গুণগত রসায়ন — মডেল টেস্ট ২"; state.screen = "mcq"
                    }
                }
            }
            "আসন্ন" -> {
                listOf(
                    Triple("ভেক্টর — অধ্যায়ভিত্তিক টেস্ট", "আগামীকাল ১০টা", "২০ MCQ · ২০ মিনিট"),
                    Triple("উচ্চতর গণিত — ম্যাট্রিক্স ও নির্ণায়ক", "শুক্রবার রাত ৯টা", "২৫ MCQ · ২৫ মিনিট"),
                    Triple("পদার্থবিজ্ঞান — সাপ্তাহিক মডেল টেস্ট", "রবিবার ১০টা", "৫০ MCQ · ৫০ মিনিট")
                ).forEach { (t, whenText, d) ->
                    CardBox(Modifier.fillMaxWidth(), onClick = { state.message = "পরীক্ষা শুরুর আগে push reminder যাবে (demo)" }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(t, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Ink)
                                Text(d, fontSize = 12.5.sp, color = Muted, modifier = Modifier.padding(top = 3.dp))
                            }
                            Pill(whenText, AmberBg, Amber)
                        }
                    }
                    Spacer(Modifier.height(11.dp))
                }
            }
            "প্র্যাকটিস" -> {
                listOf("পদার্থবিজ্ঞান অধ্যায়ভিত্তিক প্র্যাকটিস", "রসায়ন MCQ প্র্যাকটিস", "গণিত শর্টকাট প্র্যাকটিস").forEach { t ->
                    CardBox(Modifier.fillMaxWidth(), onClick = {
                        state.lastExamTitle = t; state.screen = "mcq"
                    }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBox(Icons.Filled.TrackChanges)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(t, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Ink)
                                Text("${bnNum(demoMcqs.size)} প্রশ্ন · ব্যাখ্যাসহ · সময় বাঁধা নেই", fontSize = 12.5.sp, color = Muted)
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Faint)
                        }
                    }
                    Spacer(Modifier.height(11.dp))
                }
            }
            else -> {
                listOf(
                    Triple("নিউটনীয় বলবিদ্যা — অধ্যায় টেস্ট", "২০.০০/২৫ · মেরিট ৮ম", "গত সপ্তাহে"),
                    Triple("গুণগত রসায়ন — মডেল টেস্ট ১", "১৮.৫০/২৫ · মেরিট ২১তম", "২ সপ্তাহ আগে")
                ).forEach { (t, score, whenText) ->
                    CardBox(Modifier.fillMaxWidth(), onClick = {
                        if (state.lastAnswers.isEmpty()) state.lastAnswers = demoMcqs.map { it.correct }
                        state.lastExamTitle = t; state.screen = "result"
                    }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(t, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Ink)
                                Text(score, fontSize = 12.5.sp, color = Green, fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 3.dp))
                            }
                            Pill(whenText, Color(0xFFEEF1F0), Muted)
                        }
                    }
                    Spacer(Modifier.height(11.dp))
                }
            }
        }
        Spacer(Modifier.height(13.dp))
        CardBox(Modifier.fillMaxWidth(), onClick = { state.screen = "profile" }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBox(Icons.Filled.BarChart)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("তোমার গড় স্কোর ৭৮%", fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = Ink)
                    Text("গত ৫ পরীক্ষা · সেরা মেরিট ১২তম", fontSize = 12.5.sp, color = Muted)
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Faint)
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ---------- MCQ exam ----------
@Composable
fun McqScreen(state: AppState) {
    val questions = demoMcqs
    var current by remember { mutableStateOf(0) }
    val answers = remember { mutableStateListOf<Int>().apply { repeat(questions.size) { add(-1) } } }
    var secondsLeft by remember { mutableStateOf(questions.size * 60) }
    var confirmSubmit by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }

    fun submit() {
        if (submitted) return
        submitted = true
        state.lastAnswers = answers.toList()
        state.screen = "result"
    }

    LaunchedEffect(Unit) {
        while (secondsLeft > 0 && !submitted) {
            delay(1000); secondsLeft--
        }
        if (secondsLeft == 0) { state.message = "সময় শেষ — উত্তর জমা হয়ে গেছে"; submit() }
    }

    val q = questions[current]
    val answered = answers.count { it >= 0 }
    ScreenColumn2 {
        TopBar(state.lastExamTitle, onBack = { confirmSubmit = true }) {
            Pill("সময় বাকি ${fmtTime(secondsLeft)}", AmberBg, Amber)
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
            val sel = answers[current] == i
            Row(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(15.dp))
                    .border(1.5.dp, if (sel) Green else Color(0xFFDCE5E0), RoundedCornerShape(15.dp))
                    .background(if (sel) Color(0xFFEFF7F3) else Color.White)
                    .clickable { answers[current] = if (sel) -1 else i }
                    .padding(horizontal = 15.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(27.dp).clip(CircleShape)
                        .background(if (sel) Green else Color.Transparent)
                        .border(1.5.dp, if (sel) Green else Color(0xFFC9D6CF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(keys[i], fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        color = if (sel) Color.White else Muted)
                }
                Spacer(Modifier.width(11.dp))
                Text(opt, fontSize = 15.5.sp, color = Ink, modifier = Modifier.weight(1f))
                if (sel) Icon(Icons.Filled.Check, null, tint = Green, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(11.dp))
        }
        Spacer(Modifier.height(11.dp))
        // Question palette
        Column {
            var rowStart = 0
            while (rowStart < questions.size) {
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    for (i in rowStart until minOf(rowStart + 7, questions.size)) {
                        val isCurrent = i == current
                        val isAnswered = answers[i] >= 0
                        Box(
                            Modifier.size(36.dp).clip(RoundedCornerShape(10.dp))
                                .background(when { isAnswered -> Green; else -> Color(0xFFEEF1F0) })
                                .border(if (isCurrent) 2.dp else 0.dp, Green, RoundedCornerShape(10.dp))
                                .clickable { current = i },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(bnNum(i + 1), fontSize = 12.5.sp, fontWeight = FontWeight.Bold,
                                color = when { isAnswered -> Color.White; isCurrent -> Green; else -> Faint })
                        }
                    }
                }
                Spacer(Modifier.height(7.dp))
                rowStart += 7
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
        Spacer(Modifier.height(10.dp))
        Text("পরীক্ষা জমা দাও", color = Red, fontSize = 14.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally).clickable { confirmSubmit = true }.padding(8.dp))
        Spacer(Modifier.height(10.dp))
    }

    if (confirmSubmit) {
        AlertDialog(
            onDismissRequest = { confirmSubmit = false },
            title = { Text("পরীক্ষা জমা দেবে?") },
            text = {
                Text(
                    "${bnNum(questions.size)}টির মধ্যে ${bnNum(answered)}টির উত্তর দিয়েছো। " +
                        "প্রতিটি ভুল উত্তরে -০.২৫ নম্বর কাটা যাবে। জমা দিলে আর বদলানো যাবে না।",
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

// ---------- Result + merit ----------
@Composable
fun ResultScreen(state: AppState) {
    val answers = state.lastAnswers.ifEmpty { demoMcqs.map { -1 } }
    var correct = 0; var wrong = 0; var skipped = 0
    demoMcqs.forEachIndexed { i, q ->
        val a = answers.getOrElse(i) { -1 }
        when { a < 0 -> skipped++; a == q.correct -> correct++; else -> wrong++ }
    }
    val score = correct - wrong * 0.25
    val scoreText = if (score % 1.0 == 0.0) bnNum(score.toInt()) else bnNum(score.toInt()) + "." + bnNum(((score % 1) * 100).toInt())
    var showExplanation by remember { mutableStateOf(false) }
    val fraction = (score / demoMcqs.size).toFloat().coerceIn(0f, 1f)

    ScreenColumn2 {
        TopBar("পরীক্ষার ফলাফল", onBack = { state.screen = "exams" })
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
                Text("$scoreText/${bnNum(demoMcqs.size)}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("মোট নম্বর", fontSize = 12.5.sp, color = Muted)
            }
        }
        Spacer(Modifier.height(14.dp))
        Box(Modifier.align(Alignment.CenterHorizontally)) {
            Pill("মেরিট অবস্থান: ৮ম / ১,২৪০ জন (demo)", SoftGreen, Green)
        }
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
                Triple(bnNum(correct), "সঠিক", Green),
                Triple(bnNum(wrong), "ভুল (-${bnNum(wrong * 25 / 100)}.${bnNum(wrong * 25 % 100)})", Red),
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
        val merit = listOf(
            Triple("১", "তানভীর হাসান", "৯.৫০", false),
            Triple("২", "সাদিয়া আফরিন", "৯.০০", false),
            Triple("৮", "তুমি (${state.userName.substringBefore(" ")})", scoreText, true)
        )
        merit.forEach { (rank, name, s, me) ->
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp).clip(RoundedCornerShape(13.dp))
                    .background(if (me) Color(0xFFEFF7F3) else Color.White)
                    .border(1.dp, if (me) Color(0xFFCFE0D9) else Color(0xFFEEF2F0), RoundedCornerShape(13.dp))
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(30.dp).clip(CircleShape).background(if (me) Green else Color(0xFFEEF1F0)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(rank, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (me) Color.White else Ink)
                }
                Spacer(Modifier.width(12.dp))
                Text(name, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
                Text(s, fontWeight = FontWeight.Bold, color = Ink)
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
                            null,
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
            PrimaryBtn("আবার প্র্যাকটিস", Modifier.weight(1f)) { state.screen = "mcq" }
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ---------- Notices ----------
@Composable
fun NoticesScreen(state: AppState) {
    var expandedId by remember { mutableStateOf<Int?>(null) }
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
                    Text("ID: ST-1042 · 01XXXXXXXXX", fontSize = 12.5.sp, color = Muted)
                }
                Text("Edit", color = Green, fontSize = 13.5.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { editName = state.userName; editDialog = true }.padding(6.dp))
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(
                    bnNum(state.enrolled.size) to "কোর্স",
                    bnNum(108 + state.completedClasses.size) to "ক্লাস শেষ",
                    "৭৮%" to "গড় স্কোর"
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
            Triple(Icons.Filled.AccountBalanceWallet, "পেমেন্ট ও ইনভয়েস", "${bnNum(state.payments.count { it.status == "Approved" })}টি পেমেন্ট সম্পন্ন"),
            Triple(Icons.Filled.Download, "ডাউনলোড করা ক্লাস", "Offline ক্লাস (backend-এর সঙ্গে আসবে)"),
            Triple(Icons.Filled.Settings, "সেটিংস ও সাপোর্ট", "ভিডিও কোয়ালিটি, ভাষা, সাহায্য")
        )
        menus.forEach { (icon, t, d) ->
            Row(
                Modifier.fillMaxWidth().clickable {
                    infoDialog = t to when (t) {
                        "আমার অগ্রগতি" -> "পদার্থবিজ্ঞান ${bnNum(state.progressOf(1))}% · রসায়ন ${bnNum(state.progressOf(2))}% · গণিত ${bnNum(state.progressOf(3))}%\n\nWeak topic: গুণগত রসায়ন (demo report)"
                        "পেমেন্ট ও ইনভয়েস" -> state.payments.joinToString("\n") {
                            "${it.course} — ${bnMoney(it.amount)} · ${it.method} · ${it.status}"
                        }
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
        GhostBtn("Admin Panel (demo)", Modifier.fillMaxWidth()) { state.screen = "adminDashboard" }
        Text("লগআউট", color = Red, fontWeight = FontWeight.Bold, fontSize = 15.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally).clickable { logoutDialog = true }.padding(16.dp))
    }

    if (editDialog) {
        AlertDialog(
            onDismissRequest = { editDialog = false },
            title = { Text("প্রোফাইল Edit") },
            text = { Field("তোমার নাম", editName, { editName = it }, "পুরো নাম") },
            confirmButton = {
                TextButton(onClick = {
                    if (editName.trim().length >= 3) {
                        state.userName = editName.trim(); editDialog = false; state.message = "নাম আপডেট হয়েছে"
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
            text = { Text("আবার লগইন করে ক্লাসে ফিরতে পারবে। তোমার progress demo state-এ থেকে যাবে।", color = Muted, fontSize = 14.sp) },
            confirmButton = {
                TextButton(onClick = { logoutDialog = false; state.screen = "login" }) {
                    Text("লগআউট", color = Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { logoutDialog = false }) { Text("থাক", color = Muted) } }
        )
    }
}
