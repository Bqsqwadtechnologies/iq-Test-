package com.bqsqwad.iqtester.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bqsqwad.iqtester.AppViewModel
import com.bqsqwad.iqtester.data.Insights
import com.bqsqwad.iqtester.data.QuestionBank
import com.bqsqwad.iqtester.ui.components.GlassCard
import com.bqsqwad.iqtester.ui.components.GradientButton
import com.bqsqwad.iqtester.ui.components.IconBubble
import com.bqsqwad.iqtester.ui.components.SectionTitle
import com.bqsqwad.iqtester.ui.components.testIcon
import com.bqsqwad.iqtester.ui.theme.C

@Composable
fun ProgressTab(vm: AppViewModel, onOpenResult: (String) -> Unit, onOpenTest: (String) -> Unit) {
    val results by vm.results.collectAsState()
    var filter by rememberSaveable { mutableStateOf("iq") }
    val test = QuestionBank.test(filter)
    val series = results.filter { it.testId == filter && it.unlocked }.sortedBy { it.timestamp }.map { Insights.score(test, it.ratio) }

    LazyColumn(Modifier.statusBarsPadding(), contentPadding = PaddingValues(bottom = 120.dp)) {
        item {
            Column(Modifier.padding(20.dp)) {
                Text("Your progress", style = MaterialTheme.typography.headlineMedium, color = C.Text)
                Text("Every retest makes you sharper. Track your growth here.", style = MaterialTheme.typography.bodyMedium, color = C.Muted)
            }
        }
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp)) {
                items(QuestionBank.tests) { t ->
                    val sel = t.id == filter
                    Box(Modifier.padding(end = 8.dp).clip(CircleShape)
                        .background(if (sel) Brush.linearGradient(listOf(Color(t.accent), Color(t.accent2))) else Brush.linearGradient(listOf(Color(0x14FFFFFF), Color(0x14FFFFFF))))
                        .clickableNoRipple { filter = t.id }.padding(horizontal = 14.dp, vertical = 9.dp)) {
                        Text(t.scoreLabel, style = MaterialTheme.typography.labelMedium, color = if (sel) Color.White else C.Muted)
                    }
                }
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth().padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(test.title, style = MaterialTheme.typography.titleSmall, color = C.Muted)
                        Text(series.lastOrNull()?.toString() ?: "—", style = MaterialTheme.typography.displayMedium, color = C.Text)
                    }
                    if (series.size >= 2) {
                        val d = series.last() - series.first()
                        Text(if (d >= 0) "▲ +$d" else "▼ $d", style = MaterialTheme.typography.titleMedium, color = if (d >= 0) C.Mint else C.Gold)
                    }
                }
                Spacer(Modifier.height(12.dp))
                if (series.size < 2) {
                    Box(Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.AutoMirrored.Rounded.ShowChart, null, tint = C.Faint, modifier = Modifier.size(36.dp))
                            Text("Take this test twice to see your growth chart.", style = MaterialTheme.typography.bodySmall, color = C.Muted, textAlign = TextAlign.Center)
                        }
                    }
                } else LineChart(series, Color(test.accent), Color(test.accent2))
            }
        }
        item {
            if (results.isEmpty()) {
                GlassCard(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                    Text("No tests yet", style = MaterialTheme.typography.titleMedium, color = C.Text)
                    Text("Take your first test to start tracking your mind.", style = MaterialTheme.typography.bodyMedium, color = C.Muted)
                    Spacer(Modifier.height(14.dp))
                    GradientButton("Take the IQ test", Modifier.fillMaxWidth()) { onOpenTest("iq") }
                }
            } else SectionTitle("History", Modifier.padding(horizontal = 20.dp, vertical = 6.dp))
        }
        items(results, key = { it.id }) { r ->
            val t = QuestionBank.test(r.testId)
            GlassCard(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 5.dp), corner = 20.dp, padding = 14.dp, onClick = { onOpenResult(r.id) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBubble(testIcon(t.icon), Color(t.accent), Color(t.accent2), 44.dp, 24.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(t.title, style = MaterialTheme.typography.titleSmall, color = C.Text)
                        Text(relTime(r.timestamp), style = MaterialTheme.typography.bodySmall, color = C.Faint)
                    }
                    if (r.unlocked) Text("${t.scoreLabel} ${Insights.score(t, r.ratio)}", style = MaterialTheme.typography.titleSmall, color = C.Cyan)
                    else Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Lock, null, tint = C.Gold, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp))
                        Text("Unlock", style = MaterialTheme.typography.labelMedium, color = C.Gold)
                    }
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = C.Faint, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun LineChart(values: List<Int>, c1: Color, c2: Color) {
    Canvas(Modifier.fillMaxWidth().height(160.dp)) {
        val min = (values.min() - 5).toFloat(); val max = (values.max() + 5).toFloat()
        val stepX = size.width / (values.size - 1)
        fun pt(i: Int) = Offset(i * stepX, size.height - (values[i] - min) / (max - min) * size.height)
        for (g in 0..3) { val y = size.height * g / 3; drawLine(Color(0x14FFFFFF), Offset(0f, y), Offset(size.width, y), 1f) }
        val path = Path().apply { moveTo(pt(0).x, pt(0).y); for (i in 1 until values.size) {
            val a = pt(i - 1); val b = pt(i); val mx = (a.x + b.x) / 2; cubicTo(mx, a.y, mx, b.y, b.x, b.y) } }
        val fill = Path().apply { addPath(path); lineTo(size.width, size.height); lineTo(0f, size.height); close() }
        drawPath(fill, Brush.verticalGradient(listOf(c1.copy(alpha = 0.35f), Color.Transparent)))
        drawPath(path, Brush.horizontalGradient(listOf(c1, c2)), style = Stroke(6f, cap = StrokeCap.Round))
        values.indices.forEach { drawCircle(Color.White, 7f, pt(it)); drawCircle(c2, 4f, pt(it)) }
    }
}
