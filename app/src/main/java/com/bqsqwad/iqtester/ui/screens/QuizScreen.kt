package com.bqsqwad.iqtester.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bqsqwad.iqtester.AppViewModel
import com.bqsqwad.iqtester.data.LIKERT
import com.bqsqwad.iqtester.ui.components.AuroraBackground
import com.bqsqwad.iqtester.ui.components.GhostButton
import com.bqsqwad.iqtester.ui.components.GlassCard
import com.bqsqwad.iqtester.ui.components.GradientButton
import com.bqsqwad.iqtester.ui.components.Pill
import com.bqsqwad.iqtester.ui.components.ProgressBar
import com.bqsqwad.iqtester.ui.components.ScoreRing
import com.bqsqwad.iqtester.ui.theme.C
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun QuizScreen(vm: AppViewModel, onExit: () -> Unit, onFinished: (String) -> Unit) {
    val s by vm.quiz.collectAsState()
    val state = s ?: run { LaunchedEffect(Unit) { onExit() }; return }
    val t = state.test
    val c1 = Color(t.accent); val c2 = Color(t.accent2)
    val scope = rememberCoroutineScope()
    var confirmExit by remember { mutableStateOf(false) }
    var submitting by remember { mutableStateOf(false) }
    var remaining by remember(t.id, state.startedAt) { mutableIntStateOf(t.minutes * 60) }

    fun finish() {
        if (submitting) return
        submitting = true
        scope.launch { onFinished(vm.submit()) }
    }

    LaunchedEffect(t.id, state.startedAt) {
        while (remaining > 0) { delay(1000); remaining-- }
        finish()
    }
    BackHandler { confirmExit = true }

    AuroraBackground(tint1 = c1, tint2 = c2) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 20.dp)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).clip(CircleShape).background(Color(0x14FFFFFF)).border(1.dp, C.Stroke, CircleShape).clickableNoRipple { confirmExit = true },
                    contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Close, "Exit", tint = C.Text) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(t.title, style = MaterialTheme.typography.titleSmall, color = C.Text, maxLines = 1)
                    Text("Question ${state.index + 1} of ${state.questions.size}", style = MaterialTheme.typography.bodySmall, color = C.Muted)
                }
                val low = remaining < 60
                Row(Modifier.clip(CircleShape).background(if (low) C.Pink.copy(alpha = 0.2f) else Color(0x14FFFFFF)).padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Timer, null, tint = if (low) C.Pink else C.Cyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(formatSecs(remaining), style = MaterialTheme.typography.labelLarge, color = if (low) C.Pink else C.Text)
                }
            }
            ProgressBar((state.index + 1f) / state.questions.size, brush = Brush.linearGradient(listOf(c1, c2)))
            Spacer(Modifier.height(18.dp))

            AnimatedContent(state.index, transitionSpec = {
                val dir = if (targetState > initialState) 1 else -1
                (slideInHorizontally(tween(320)) { it * dir / 3 } + fadeIn(tween(320))) togetherWith (slideOutHorizontally(tween(250)) { -it * dir / 3 } + fadeOut(tween(200)))
            }, modifier = Modifier.weight(1f), label = "q") { idx ->
                val q = state.questions[idx]
                var memorizing by remember(q.id) { mutableStateOf(q.memorize != null && state.answers[idx] == null) }
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    Pill(q.category.uppercase(), c2)
                    Spacer(Modifier.height(14.dp))
                    if (memorizing) {
                        MemorizeCard(q.memorize ?: "", c1, c2) { memorizing = false }
                    } else {
                        Text(q.prompt, style = MaterialTheme.typography.headlineMedium, color = C.Text)
                        Spacer(Modifier.height(22.dp))
                        val likert = q.options == LIKERT
                        q.options.forEachIndexed { i, o ->
                            OptionCard(
                                letter = if (likert) null else ('A' + i).toString(), text = o,
                                selected = state.answers[idx] == i, c1 = c1, c2 = c2,
                            ) {
                                vm.answer(i)
                                if (idx < state.questions.lastIndex) scope.launch { delay(380); if (vm.quiz.value?.index == idx) vm.next() }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (state.index > 0) GhostButton("Back", Modifier.weight(0.4f), Icons.AutoMirrored.Rounded.ArrowBack) { vm.prev() }
                val last = state.index == state.questions.lastIndex
                val answered = state.answers[state.index] != null
                GradientButton(
                    if (last) "Finish & see result" else "Next", Modifier.weight(1f),
                    brush = Brush.linearGradient(listOf(c1, c2)), enabled = answered, loading = submitting,
                    icon = if (last) Icons.Rounded.Flag else Icons.AutoMirrored.Rounded.ArrowForward,
                ) { if (last) finish() else vm.next() }
            }
        }
    }

    if (confirmExit) AlertDialog(
        onDismissRequest = { confirmExit = false },
        containerColor = C.Bg2, titleContentColor = C.Text, textContentColor = C.Muted,
        title = { Text("Leave the test?") },
        text = { Text("You've answered ${state.answeredCount} of ${state.questions.size}. Your progress on this attempt will be lost.") },
        confirmButton = { TextButton({ confirmExit = false; onExit() }) { Text("Leave", color = C.Pink) } },
        dismissButton = { TextButton({ confirmExit = false }) { Text("Keep going", color = C.Cyan) } },
    )
}

@Composable
private fun OptionCard(letter: String?, text: String, selected: Boolean, c1: Color, c2: Color, onClick: () -> Unit) {
    val border by animateColorAsState(if (selected) c2 else C.Stroke, label = "b")
    val shape = RoundedCornerShape(20.dp)
    Row(
        Modifier.padding(vertical = 6.dp).fillMaxWidth().clip(shape)
            .background(if (selected) Brush.linearGradient(listOf(c1.copy(alpha = 0.40f), c2.copy(alpha = 0.22f))) else Brush.linearGradient(listOf(Color(0x14FFFFFF), Color(0x0AFFFFFF))))
            .border(if (selected) 2.dp else 1.dp, border, shape)
            .clickableNoRipple(onClick).padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (letter != null) {
            Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp))
                .background(if (selected) Brush.linearGradient(listOf(c1, c2)) else Brush.linearGradient(listOf(Color(0x1FFFFFFF), Color(0x1FFFFFFF)))),
                contentAlignment = Alignment.Center) { Text(letter, style = MaterialTheme.typography.titleSmall, color = Color.White) }
            Spacer(Modifier.width(14.dp))
        } else {
            Box(Modifier.size(22.dp).clip(CircleShape).border(2.dp, if (selected) c2 else C.Faint, CircleShape), contentAlignment = Alignment.Center) {
                if (selected) Box(Modifier.size(11.dp).clip(CircleShape).background(c2))
            }
            Spacer(Modifier.width(14.dp))
        }
        Text(text, style = MaterialTheme.typography.bodyLarge, color = C.Text, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun MemorizeCard(content: String, c1: Color, c2: Color, onDone: () -> Unit) {
    val total = 5
    var left by remember(content) { mutableIntStateOf(total) }
    LaunchedEffect(content) { while (left > 0) { delay(1000); left-- }; onDone() }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text("Memorise this", style = MaterialTheme.typography.headlineMedium, color = C.Text)
        Spacer(Modifier.height(6.dp))
        Text("It disappears in $left s", style = MaterialTheme.typography.bodyMedium, color = C.Muted)
        Spacer(Modifier.height(24.dp))
        GlassCard(Modifier.fillMaxWidth().height(180.dp), brush = Brush.linearGradient(listOf(c1.copy(alpha = 0.35f), c2.copy(alpha = 0.18f)))) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(content, style = MaterialTheme.typography.headlineMedium, color = Color.White, textAlign = TextAlign.Center)
            }
        }
        Spacer(Modifier.height(24.dp))
        ScoreRing(left / total.toFloat(), Modifier.size(72.dp), stroke = 7.dp, colors = listOf(c1, c2, c1)) {
            Text("$left", style = MaterialTheme.typography.titleLarge, color = C.Text)
        }
        Spacer(Modifier.height(16.dp))
        Text("I'm ready", color = c2, style = MaterialTheme.typography.labelLarge, modifier = Modifier.clickableNoRipple(onDone).padding(10.dp))
    }
}
