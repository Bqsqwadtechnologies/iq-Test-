package com.bqsqwad.iqtester.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bqsqwad.iqtester.AppViewModel
import com.bqsqwad.iqtester.data.Insights
import com.bqsqwad.iqtester.data.QuestionBank
import com.bqsqwad.iqtester.data.TestDef
import com.bqsqwad.iqtester.ui.components.GlassCard
import com.bqsqwad.iqtester.ui.components.GradientButton
import com.bqsqwad.iqtester.ui.components.IconBubble
import com.bqsqwad.iqtester.ui.components.Pill
import com.bqsqwad.iqtester.ui.components.SectionTitle
import com.bqsqwad.iqtester.ui.components.StatTile
import com.bqsqwad.iqtester.ui.components.testIcon
import com.bqsqwad.iqtester.ui.theme.C
import java.util.Calendar

@Composable
fun HomeTab(vm: AppViewModel, onOpenTest: (String) -> Unit, onOpenResult: (String) -> Unit) {
    val name by vm.name.collectAsState()
    val results by vm.results.collectAsState()
    val iqTest = QuestionBank.test("iq")
    val bestIq = results.filter { it.testId == "iq" && it.unlocked }.maxOfOrNull { Insights.score(iqTest, it.ratio) }
    val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greet = when (hour) { in 5..11 -> "Good morning"; in 12..16 -> "Good afternoon"; else -> "Good evening" }

    LazyColumn(contentPadding = PaddingValues(bottom = 120.dp), modifier = Modifier.statusBarsPadding()) {
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("$greet${if (name.isNotBlank()) ", $name" else ""} 👋", style = MaterialTheme.typography.bodyMedium, color = C.Muted)
                    Text("Ready to train your brain?", style = MaterialTheme.typography.headlineMedium, color = C.Text)
                }
                Box(Modifier.size(48.dp).clip(CircleShape).background(C.Primary), contentAlignment = Alignment.Center) {
                    Text(name.firstOrNull()?.uppercase() ?: "B", style = MaterialTheme.typography.titleLarge, color = Color.White)
                }
            }
        }
        item { HeroCard(iqTest) { onOpenTest("iq") } }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile(bestIq?.toString() ?: "—", "Best IQ", Modifier.weight(1f), C.Cyan)
                StatTile(results.size.toString(), "Tests taken", Modifier.weight(1f), C.Pink)
                StatTile(results.map { it.testId }.distinct().size.toString() + "/" + com.bqsqwad.iqtester.data.QuestionBank.tests.size, "Areas tested", Modifier.weight(1f), C.Gold)
            }
        }
        item { DailyChallenge(day) }
        item {
            SectionTitle("Explore all tests", Modifier.padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 12.dp))
        }
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(QuestionBank.tests.drop(1)) { t -> TestTile(t, results.any { it.testId == t.id }) { onOpenTest(t.id) } }
            }
        }
        item { SectionTitle("All assessments", Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 4.dp)) }
        items(QuestionBank.tests) { t -> TestRow(t, results.count { it.testId == t.id }) { onOpenTest(t.id) } }
        item {
            GlassCard(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBubble(Icons.Rounded.TipsAndUpdates, C.Gold, Color(0xFFFF8A3D), 44.dp, 24.dp)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("BRAIN TIP OF THE DAY", style = MaterialTheme.typography.labelSmall, color = C.Gold)
                        Spacer(Modifier.height(4.dp))
                        Text(Insights.dailyTips[day % Insights.dailyTips.size], style = MaterialTheme.typography.bodyMedium, color = C.Text)
                    }
                }
            }
        }
        item { Footer() }
    }
}

@Composable
private fun HeroCard(t: TestDef, onStart: () -> Unit) {
    Box(
        Modifier.padding(horizontal = 20.dp).fillMaxWidth().clip(RoundedCornerShape(30.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF5B2EFF), Color(0xFF8E4DFF), Color(0xFF00B4FF))))
            .border(1.dp, Color(0x40FFFFFF), RoundedCornerShape(30.dp))
    ) {
        // decorative rings
        androidx.compose.foundation.Canvas(Modifier.matchParentSize()) {
            drawCircle(Color.White.copy(alpha = 0.10f), size.width * 0.38f, androidx.compose.ui.geometry.Offset(size.width * 0.95f, size.height * 0.1f))
            drawCircle(Color.White.copy(alpha = 0.07f), size.width * 0.25f, androidx.compose.ui.geometry.Offset(size.width * 0.85f, size.height * 0.95f))
        }
        Column(Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Pill("★ MOST POPULAR", Color.White)
                Spacer(Modifier.width(8.dp))
                Pill("${t.questionsPerAttempt} QUESTIONS", Color.White)
            }
            Spacer(Modifier.height(18.dp))
            Text("How high is\nyour IQ?", style = MaterialTheme.typography.displayMedium, color = Color.White)
            Spacer(Modifier.height(10.dp))
            Text("Take the Core IQ Test and find out where your mind ranks.", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                GradientButton("Start IQ test", brush = Brush.linearGradient(listOf(Color.White, Color(0xFFE6E0FF))), textColor = Color(0xFF3A1AB8), icon = Icons.AutoMirrored.Rounded.ArrowForward, onClick = onStart)
                Spacer(Modifier.width(14.dp))
                Icon(Icons.Rounded.Timer, null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("~${t.minutes} min", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f))
            }
        }
    }
}

@Composable
private fun DailyChallenge(day: Int) {
    val q = QuestionBank.iq[day % QuestionBank.iq.size]
    var picked by remember(day) { mutableStateOf<Int?>(null) }
    GlassCard(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.AutoAwesome, null, tint = C.Gold, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("DAILY BRAIN CHALLENGE", style = MaterialTheme.typography.labelSmall, color = C.Gold, modifier = Modifier.weight(1f))
            Pill(q.category.uppercase(), C.Cyan)
        }
        Spacer(Modifier.height(12.dp))
        Text(q.prompt, style = MaterialTheme.typography.titleMedium, color = C.Text)
        Spacer(Modifier.height(12.dp))
        q.options.forEachIndexed { i, o ->
            val correct = i == q.correctIndex
            val bg = when {
                picked == null -> Color(0x10FFFFFF)
                correct -> C.Mint.copy(alpha = 0.22f)
                picked == i -> C.Pink.copy(alpha = 0.22f)
                else -> Color(0x08FFFFFF)
            }
            Row(
                Modifier.padding(vertical = 4.dp).fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(bg)
                    .clickableNoRipple { if (picked == null) picked = i }.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(o, style = MaterialTheme.typography.bodyMedium, color = C.Text, modifier = Modifier.weight(1f))
                if (picked != null && correct) Icon(Icons.Rounded.CheckCircle, null, tint = C.Mint, modifier = Modifier.size(18.dp))
            }
        }
        AnimatedVisibility(picked != null) {
            Text(
                (if (picked == q.correctIndex) "Brilliant! " else "Great try! ") + (q.explanation ?: ""),
                style = MaterialTheme.typography.bodySmall, color = C.Muted, modifier = Modifier.padding(top = 10.dp),
            )
        }
    }
}

@Composable
private fun TestTile(t: TestDef, done: Boolean, onClick: () -> Unit) {
    GlassCard(Modifier.width(168.dp).height(200.dp), corner = 26.dp, padding = 18.dp,
        brush = Brush.linearGradient(listOf(Color(t.accent).copy(alpha = 0.35f), Color(t.accent2).copy(alpha = 0.10f))), onClick = onClick) {
        IconBubble(testIcon(t.icon), Color(t.accent), Color(t.accent2))
        Spacer(Modifier.weight(1f))
        Text(t.title, style = MaterialTheme.typography.titleMedium, color = C.Text, maxLines = 2)
        Spacer(Modifier.height(4.dp))
        Text(if (done) "✓ Completed · retake" else "${t.questionsPerAttempt} questions", style = MaterialTheme.typography.bodySmall, color = C.Muted)
    }
}

@Composable
private fun TestRow(t: TestDef, attempts: Int, onClick: () -> Unit) {
    GlassCard(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp), corner = 22.dp, padding = 14.dp, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBubble(testIcon(t.icon), Color(t.accent), Color(t.accent2), 48.dp, 26.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(t.title, style = MaterialTheme.typography.titleSmall, color = C.Text)
                Text(t.tagline, style = MaterialTheme.typography.bodySmall, color = C.Muted)
            }
            if (attempts > 0) Text("×$attempts", style = MaterialTheme.typography.labelMedium, color = C.Mint, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = C.Faint, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun Footer() {
    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("BQIQ Tester", style = MaterialTheme.typography.titleSmall, color = C.Muted)
        Text("© ${Calendar.getInstance().get(Calendar.YEAR)} BQ Sqwad Technologies. All rights reserved.", style = MaterialTheme.typography.bodySmall, color = C.Faint)
    }
}
