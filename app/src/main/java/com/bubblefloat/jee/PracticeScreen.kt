@file:OptIn(ExperimentalMaterial3Api::class)

package com.bubblefloat.jee

import android.content.Context
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.util.Locale

private val CorrectGreen = Color(0xFF2E7D32)
private val WrongRed = Color(0xFFB3261E)
private val TagOptions = listOf("Concept Gap", "Silly/Calc", "Sign/Unit", "Misread", "Time")

@Composable
fun PracticeScreen(allQuestions: List<Question>) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("jee_mvp", Context.MODE_PRIVATE) }

    var includeOos by remember { mutableStateOf(false) }
    val questions = remember(allQuestions, includeOos) {
        allQuestions.filter { includeOos || !it.isOutOfSyllabus }
    }
    if (questions.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(16.dp)) { Text("No questions match this filter.") }
        return
    }

    var index by remember { mutableIntStateOf(0) }
    val idx = index.coerceIn(0, questions.lastIndex)
    val q = questions[idx]

    // Session state, keyed by question id — survives Next/Prev.
    val answers = remember { mutableStateMapOf<String, Int>() }
    val hintStep = remember { mutableStateMapOf<String, Int>() }
    val mistakeTag = remember { mutableStateMapOf<String, String>() }
    val elapsed = remember { mutableStateMapOf<String, Int>() }
    var paused by remember { mutableStateOf(false) }
    var solTab by remember(q.id) { mutableIntStateOf(0) }

    // Personal note: auto-saved per question id, restored on revisit.
    var note by remember(q.id) { mutableStateOf(prefs.getString("note_${q.id}", "") ?: "") }
    var noteAsHint by remember { mutableStateOf(prefs.getBoolean("note_as_hint", false)) }

    LaunchedEffect(q.id, paused) {
        if (!paused) while (true) {
            delay(1_000)
            elapsed[q.id] = (elapsed[q.id] ?: 0) + 1
        }
    }

    val selected = answers[q.id]
    val answered = selected != null
    val isCorrect = selected == q.correctIndex
    val secs = elapsed[q.id] ?: 0

    val questionBlock: @Composable () -> Unit = {
        Column {
            Card(Modifier.fillMaxWidth()) {
                Text(q.prompt, fontSize = 16.sp, lineHeight = 22.sp, modifier = Modifier.padding(16.dp))
            }
            Spacer(Modifier.height(12.dp))
            q.options.forEachIndexed { i, opt ->
                val bg = when {
                    !answered -> MaterialTheme.colorScheme.surfaceVariant
                    i == q.correctIndex -> CorrectGreen
                    i == selected -> WrongRed
                    else -> MaterialTheme.colorScheme.surface
                }
                val fg = if (answered && (i == q.correctIndex || i == selected)) Color.White
                else MaterialTheme.colorScheme.onSurface
                Card(
                    onClick = { if (!answered) answers[q.id] = i },
                    colors = CardDefaults.cardColors(containerColor = bg, contentColor = fg),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${'A' + i}", fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 12.dp))
                        Text(opt, fontSize = 15.sp)
                    }
                }
            }
            if (answered) {
                Text(
                    if (isCorrect) "✓ Correct" else "✗ Incorrect — answer: ${'A' + q.correctIndex}",
                    color = if (isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { index = idx - 1 }, enabled = idx > 0) { Text("Prev") }
                Spacer(Modifier.weight(1f))
                Text("${idx + 1} / ${questions.size}", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.weight(1f))
                Button(onClick = { index = idx + 1 }, enabled = idx < questions.lastIndex) { Text("Next") }
            }
        }
    }

    val assistBlock: @Composable () -> Unit = {
        Column {
            // 1-tap mistake root tags — only after a wrong answer.
            if (answered && !isCorrect) {
                Text("Mistake root (1 tap):", style = MaterialTheme.typography.labelMedium)
                Row(
                    Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TagOptions.forEach { t ->
                        FilterChip(
                            selected = mistakeTag[q.id] == t,
                            onClick = { mistakeTag[q.id] = t },
                            label = { Text(t) },
                            modifier = Modifier.padding(end = 6.dp),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            // Note shown as a pre-solution hint.
            if (noteAsHint && note.isNotBlank()) {
                HintCard("Pre-solution hint · your note", note)
                Spacer(Modifier.height(8.dp))
            }

            // 3-tier hint ladder: Formula → First Step → Full Solution (Standard/Shortcut tabs).
            val step = hintStep[q.id] ?: 0
            if (step == 0) OutlinedButton(onClick = { hintStep[q.id] = 1 }) { Text("Hint 1 · Formula") }
            else HintCard("Hint 1 · Formula", q.hint1Formula)
            if (step >= 1) {
                Spacer(Modifier.height(6.dp))
                if (step == 1) OutlinedButton(onClick = { hintStep[q.id] = 2 }) { Text("Hint 2 · First Step") }
                else HintCard("Hint 2 · First Step", q.hint2FirstStep)
            }
            if (step >= 2) {
                Spacer(Modifier.height(6.dp))
                if (step == 2) OutlinedButton(onClick = { hintStep[q.id] = 3 }) { Text("Full Solution") }
                else {
                    TabRow(selectedTabIndex = solTab) {
                        listOf("Standard", "Shortcut").forEachIndexed { ti, label ->
                            Tab(selected = solTab == ti, onClick = { solTab = ti }, text = { Text(label) })
                        }
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    ) {
                        Text(
                            if (solTab == 0) q.solutionStandard else q.solutionShortcut,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = note,
                onValueChange = {
                    note = it
                    prefs.edit().putString("note_${q.id}", it).apply()
                },
                label = { Text("Personal note (auto-saved)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
            )
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                Text(
                    "Show note as pre-solution hint",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                )
                Switch(
                    checked = noteAsHint,
                    onCheckedChange = {
                        noteAsHint = it
                        prefs.edit().putBoolean("note_as_hint", it).apply()
                    },
                )
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        // Top bar: subject/chapter + pauseable timer + syllabus toggle.
        Surface(tonalElevation = 3.dp) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("${q.subject} · ${q.chapter}", fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text(
                        "JEE ${q.year}   ${idx + 1}/${questions.size}",
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
                if (q.isOutOfSyllabus) {
                    Text(
                        "OOS",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(end = 8.dp),
                    )
                }
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.surfaceVariant) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            String.format(Locale.US, "%02d:%02d", secs / 60, secs % 60),
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(start = 10.dp),
                        )
                        TextButton(onClick = { paused = !paused }) {
                            Text(if (paused) "Play" else "Pause", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                FilterChip(
                    selected = includeOos,
                    onClick = { includeOos = !includeOos },
                    label = { Text("OOS", style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.padding(start = 6.dp),
                )
            }
        }
        HorizontalDivider()

        // Responsive: wide screens split 60/40; portrait stacks vertically.
        BoxWithConstraints(Modifier.fillMaxSize().padding(12.dp)) {
            if (maxWidth > 840.dp) {
                Row(Modifier.fillMaxSize()) {
                    Column(
                        Modifier.weight(0.6f).padding(end = 12.dp).verticalScroll(rememberScrollState())
                    ) { questionBlock() }
                    Column(Modifier.weight(0.4f).verticalScroll(rememberScrollState())) { assistBlock() }
                }
            } else {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    questionBlock()
                    Spacer(Modifier.height(16.dp))
                    assistBlock()
                }
            }
        }
    }
}

@Composable
private fun HintCard(title: String, body: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Text(body, fontSize = 14.sp)
        }
    }
}
