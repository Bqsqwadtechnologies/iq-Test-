package com.bqsqwad.iqtester.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bqsqwad.iqtester.AppViewModel
import com.bqsqwad.iqtester.data.QuestionBank
import com.bqsqwad.iqtester.ui.components.AuroraBackground
import com.bqsqwad.iqtester.ui.components.GlassCard
import com.bqsqwad.iqtester.ui.components.GradientButton
import com.bqsqwad.iqtester.ui.components.PulseOrb
import com.bqsqwad.iqtester.ui.components.TopBar
import com.bqsqwad.iqtester.ui.components.testIcon
import com.bqsqwad.iqtester.ui.theme.C

@Composable
fun TestIntroScreen(vm: AppViewModel, id: String, onBack: () -> Unit, onStart: () -> Unit) {
    val t = QuestionBank.test(id)
    val results by vm.results.collectAsState()
    val attempts = results.count { it.testId == id }
    val c1 = Color(t.accent); val c2 = Color(t.accent2)
    AuroraBackground(tint1 = c1, tint2 = c2) {
        Column(Modifier.fillMaxSize()) {
            TopBar("", onBack)
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(200.dp), contentAlignment = Alignment.Center) {
                    PulseOrb(Modifier.fillMaxSize(), c1, c2)
                    Icon(testIcon(t.icon), null, tint = Color.White, modifier = Modifier.size(60.dp))
                }
                Spacer(Modifier.height(12.dp))
                Text(t.tagline.uppercase(), style = MaterialTheme.typography.labelSmall, color = c2, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(t.title, style = MaterialTheme.typography.headlineLarge, color = C.Text, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                Text(t.description, style = MaterialTheme.typography.bodyLarge, color = C.Muted, textAlign = TextAlign.Center)
                Spacer(Modifier.height(24.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Info(Icons.AutoMirrored.Rounded.HelpOutline, "${t.questionsPerAttempt}", "Questions", Modifier.weight(1f), c2)
                    Info(Icons.Rounded.Timer, "${t.minutes} min", "Time limit", Modifier.weight(1f), c2)
                    Info(Icons.Rounded.WorkspacePremium, if (attempts == 0) "New" else "×$attempts", "Attempts", Modifier.weight(1f), c2)
                }
                Spacer(Modifier.height(18.dp))
                GlassCard(Modifier.fillMaxWidth()) {
                    Text("Before you start", style = MaterialTheme.typography.titleSmall, color = C.Text)
                    Spacer(Modifier.height(10.dp))
                    listOf(
                        "Find a quiet place and give it your full focus.",
                        if (t.id == "memory") "Each item shows for a few seconds. Memorise it, then answer." else "Answer honestly; your first instinct is often right.",
                        "You can go back and change answers before you finish.",
                        "Questions change each time, so every retest is fresh.",
                    ).forEach {
                        Row(Modifier.padding(vertical = 4.dp)) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = C.Mint, modifier = Modifier.size(18.dp).padding(top = 2.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(it, style = MaterialTheme.typography.bodyMedium, color = C.Muted)
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
            GradientButton("Begin test", Modifier.fillMaxWidth().navigationBarsPadding().padding(20.dp),
                brush = androidx.compose.ui.graphics.Brush.linearGradient(listOf(c1, c2)), icon = Icons.AutoMirrored.Rounded.ArrowForward, onClick = onStart)
        }
    }
}

@Composable
private fun Info(icon: androidx.compose.ui.graphics.vector.ImageVector, value: String, label: String, modifier: Modifier, tint: Color) {
    GlassCard(modifier, corner = 20.dp, padding = 14.dp) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(8.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, color = C.Text)
        Text(label, style = MaterialTheme.typography.bodySmall, color = C.Muted)
    }
}
