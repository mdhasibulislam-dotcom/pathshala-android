package com.mdhasibulislam.pathshala

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Green = Color(0xFF0B6E4F)
val GreenDark = Color(0xFF14532D)
val Ink = Color(0xFF17211D)
val Muted = Color(0xFF5B6B64)
val Faint = Color(0xFF84938B)
val BorderCol = Color(0xFFE3E9E6)
val SoftGreen = Color(0xFFE4F2EC)
val SoftBg = Color(0xFFF6FAF8)
val Red = Color(0xFFD92D20)
val Amber = Color(0xFF9A6206)
val AmberBg = Color(0xFFFDF0DC)

private val coursePalette = listOf(
    Color(0xFF14532D), Color(0xFF7C4A12), Color(0xFF1D4E6B),
    Color(0xFF5B3A8E), Color(0xFF0B6E4F), Color(0xFF8E3A3A)
)

fun courseColor(course: Course): Color =
    coursePalette[(course.id.hashCode() and Int.MAX_VALUE) % coursePalette.size]

@Composable
fun Logo(size: Int = 44) {
    Box(
        Modifier.size(size.dp).clip(RoundedCornerShape((size * 0.3).dp)).background(Green),
        contentAlignment = Alignment.Center
    ) { Text("প", color = Color.White, fontSize = (size * 0.52).sp, fontWeight = FontWeight.Bold) }
}

@Composable
fun PrimaryBtn(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.heightIn(min = 52.dp).clip(RoundedCornerShape(14.dp)).background(Green).clickable { onClick() }
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) { Text(text, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold) }
}

@Composable
fun GhostBtn(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.heightIn(min = 52.dp).clip(RoundedCornerShape(14.dp)).border(1.5.dp, Color(0xFFCFE0D9), RoundedCornerShape(14.dp))
            .background(Color.White).clickable { onClick() }.padding(vertical = 13.dp),
        contentAlignment = Alignment.Center
    ) { Text(text, color = Green, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
}

@Composable
fun CardBox(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    var m = modifier.clip(RoundedCornerShape(18.dp)).border(1.dp, BorderCol, RoundedCornerShape(18.dp)).background(Color.White)
    if (onClick != null) m = m.clickable { onClick() }
    Column(m.padding(14.dp), content = content)
}

@Composable
fun Chip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(999.dp))
            .background(if (selected) Green else Color.White)
            .border(1.dp, if (selected) Green else Color(0xFFDCE5E0), RoundedCornerShape(999.dp))
            .clickable { onClick() }.padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = if (selected) Color.White else Color(0xFF44534C), fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ChipRow(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
fun Pill(text: String, bg: Color, fg: Color) {
    Box(Modifier.clip(RoundedCornerShape(999.dp)).background(bg).padding(horizontal = 9.dp, vertical = 3.dp)) {
        Text(text, color = fg, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun IconBox(icon: ImageVector, bg: Color = SoftGreen, fg: Color = Green) {
    Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(bg), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = fg, modifier = Modifier.size(21.dp))
    }
}

@Composable
fun ProgressBar(fraction: Float, modifier: Modifier = Modifier, track: Color = Color(0xFFE7EEEA)) {
    Box(modifier.height(7.dp).clip(RoundedCornerShape(99.dp)).background(track)) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(fraction.coerceIn(0f, 1f)).clip(RoundedCornerShape(99.dp)).background(Green))
    }
}

@Composable
fun TopBar(title: String, onBack: () -> Unit, trailing: @Composable (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, BorderCol, RoundedCornerShape(12.dp))
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Ink, modifier = Modifier.size(18.dp)) }
        Spacer(Modifier.width(12.dp))
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        if (trailing != null) trailing()
    }
}

@Composable
fun Field(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    placeholder: String = "",
    password: Boolean = false,
    showPassword: Boolean = false,
    onTogglePassword: (() -> Unit)? = null,
    keyboard: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minLines: Int = 1
) {
    Column(Modifier.fillMaxWidth()) {
        if (label.isNotEmpty()) {
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF44534C))
            Spacer(Modifier.height(7.dp))
        }
        OutlinedTextField(
            value = value, onValueChange = onChange,
            placeholder = { Text(placeholder, color = Faint) },
            singleLine = singleLine, minLines = minLines,
            visualTransformation = if (password && !showPassword) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboard),
            trailingIcon = if (onTogglePassword != null) {
                {
                    IconButton(onClick = onTogglePassword) {
                        Icon(if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, if (showPassword) "Hide" else "Show", tint = Green)
                    }
                }
            } else null,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Green, unfocusedBorderColor = Color(0xFFDCE5E0),
                focusedContainerColor = Color(0xFFFBFCFB), unfocusedContainerColor = Color(0xFFFBFCFB),
                focusedTextColor = Ink, unfocusedTextColor = Ink
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun SearchField(value: String, onChange: (String) -> Unit, placeholder: String) {
    OutlinedTextField(
        value = value, onValueChange = onChange,
        placeholder = { Text(placeholder, color = Faint, fontSize = 15.sp) },
        leadingIcon = { Icon(Icons.Filled.Search, null, tint = Faint) },
        trailingIcon = if (value.isNotEmpty()) {
            { IconButton(onClick = { onChange("") }) { Icon(Icons.Filled.Close, "Clear search", tint = Faint) } }
        } else null,
        singleLine = true, shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Green, unfocusedBorderColor = Color(0xFFDCE5E0),
            focusedContainerColor = Color(0xFFFBFCFB), unfocusedContainerColor = Color(0xFFFBFCFB),
            focusedTextColor = Ink, unfocusedTextColor = Ink
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

data class TabItem(val label: String, val icon: ImageVector)

val studentTabs = listOf(
    TabItem("Home", Icons.Filled.Home),
    TabItem("My Courses", Icons.Filled.MenuBook),
    TabItem("Exams", Icons.Filled.Description),
    TabItem("Notices", Icons.Filled.Notifications),
    TabItem("Profile", Icons.Filled.Person)
)

val adminTabs = listOf(
    TabItem("Dashboard", Icons.Filled.BarChart),
    TabItem("Courses", Icons.Filled.MenuBook),
    TabItem("Students", Icons.Filled.Groups),
    TabItem("Payments", Icons.Filled.AccountBalanceWallet),
    TabItem("More", Icons.Filled.Settings)
)

@Composable
fun BottomTabs(tabs: List<TabItem>, selected: String, onSelect: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().background(Color.White)) {
        HorizontalDivider(color = BorderCol)
        Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 6.dp, vertical = 8.dp)) {
            tabs.forEach { tab ->
                val on = tab.label == selected
                Column(
                    Modifier.weight(1f).heightIn(min = 52.dp).clip(RoundedCornerShape(12.dp)).clickable { onSelect(tab.label) }.padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(tab.icon, tab.label, tint = if (on) Green else Faint, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.height(3.dp))
                    Text(tab.label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (on) Green else Faint, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun SectionHead(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = 16.5.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
        if (action != null) Box(
            Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(10.dp))
                .clickable { onAction?.invoke() }.padding(horizontal = 8.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) { Text(action, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Green) }
    }
}

@Composable
fun Avatar(initials: String, size: Int = 58) {
    Box(Modifier.size(size.dp).clip(CircleShape).background(Green), contentAlignment = Alignment.Center) {
        Text(initials, color = Color.White, fontSize = (size * 0.4).sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun Thumb(text: String, bg: Color, w: Int, h: Int, fontSize: Int = 15) {
    Box(
        Modifier.size(w.dp, h.dp).clip(RoundedCornerShape(14.dp)).background(bg),
        contentAlignment = Alignment.Center
    ) { Text(text, color = Color.White, fontSize = fontSize.sp, fontWeight = FontWeight.Bold) }
}
