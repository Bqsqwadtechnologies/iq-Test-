package com.bqsqwad.iqtester.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bqsqwad.iqtester.ui.components.AuroraBackground
import com.bqsqwad.iqtester.ui.components.ProgressBar
import com.bqsqwad.iqtester.ui.components.PulseOrb
import com.bqsqwad.iqtester.ui.theme.C
import kotlinx.coroutines.delay

private val steps = listOf("Scoring your answers…", "Mapping your strengths…", "Comparing with thousands of minds…", "Building your growth plan…")

@Composable
fun AnalyzingScreen(onDone: () -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (step < steps.size) { delay(900); step++ }
        onDone()
    }
    AuroraBackground {
        Column(Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center) {
            Box(Modifier.size(240.dp)) { PulseOrb(Modifier.fillMaxSize()) }
            Spacer(Modifier.height(30.dp))
            Text("Analysing your mind", style = MaterialTheme.typography.headlineMedium, color = C.Text)
            Spacer(Modifier.height(10.dp))
            AnimatedContent(step.coerceAtMost(steps.lastIndex), transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "s") {
                Text(steps[it], style = MaterialTheme.typography.bodyLarge, color = C.Muted, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(26.dp))
            ProgressBar(step / steps.size.toFloat(), Modifier.fillMaxWidth(0.7f))
        }
    }
}
