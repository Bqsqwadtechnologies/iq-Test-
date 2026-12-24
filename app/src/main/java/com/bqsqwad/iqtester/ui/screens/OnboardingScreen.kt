package com.bqsqwad.iqtester.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bqsqwad.iqtester.ui.components.AuroraBackground
import com.bqsqwad.iqtester.ui.components.GradientButton
import com.bqsqwad.iqtester.ui.components.PulseOrb
import com.bqsqwad.iqtester.ui.theme.C

private data class Page(val icon: ImageVector, val c1: Color, val c2: Color, val kicker: String, val title: String, val body: String)

private val pages = listOf(
    Page(Icons.Rounded.Psychology, C.Violet, C.Cyan, "WELCOME TO BQIQ TESTER", "Discover how brilliant your mind really is", "Ten science-inspired tests for IQ, emotional intelligence, mindset, leadership, memory and more."),
    Page(Icons.Rounded.Favorite, C.Pink, Color(0xFFFF9A62), "MORE THAN IQ", "Measure the whole you", "Logic, emotions, self-belief, focus and creativity. Every part of your mind gets a score."),
    Page(Icons.Rounded.Insights, C.Mint, C.Cyan, "GROW EVERY DAY", "Get a plan to level up", "Each result comes with your strengths, a personal growth plan and progress tracking for every retest."),
)

@Composable
fun OnboardingScreen(onDone: (String) -> Unit, onLegal: (String) -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    val last = step == pages.size
    val p = pages.getOrNull(step) ?: pages[0]
    AuroraBackground(tint1 = p.c1, tint2 = p.c2) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding().padding(24.dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("BQIQ", style = MaterialTheme.typography.titleLarge, color = C.Text)
                if (!last) Text("Skip", color = C.Muted, style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.clip(CircleShape).clickableNoRipple { step = pages.size }.padding(8.dp))
            }
            AnimatedContent(step, transitionSpec = { fadeIn() togetherWith fadeOut() }, modifier = Modifier.weight(1f), label = "ob") { s ->
                if (s < pages.size) {
                    val pg = pages[s]
                    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Box(Modifier.size(260.dp), contentAlignment = Alignment.Center) {
                            PulseOrb(Modifier.fillMaxSize(), pg.c1, pg.c2)
                            Icon(pg.icon, null, tint = Color.White, modifier = Modifier.size(72.dp))
                        }
                        Spacer(Modifier.height(36.dp))
                        Text(pg.kicker, style = MaterialTheme.typography.labelSmall, color = pg.c2)
                        Spacer(Modifier.height(10.dp))
                        Text(pg.title, style = MaterialTheme.typography.headlineLarge, color = C.Text, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(14.dp))
                        Text(pg.body, style = MaterialTheme.typography.bodyLarge, color = C.Muted, textAlign = TextAlign.Center)
                    }
                } else {
                    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
                        Text("ALMOST THERE", style = MaterialTheme.typography.labelSmall, color = C.Cyan)
                        Spacer(Modifier.height(10.dp))
                        Text("What should we call you?", style = MaterialTheme.typography.headlineLarge, color = C.Text)
                        Spacer(Modifier.height(10.dp))
                        Text("Your name appears on your results and comments.", style = MaterialTheme.typography.bodyLarge, color = C.Muted)
                        Spacer(Modifier.height(28.dp))
                        OutlinedTextField(
                            name, { if (it.length <= 30) name = it }, singleLine = true,
                            placeholder = { Text("Your first name", color = C.Faint) },
                            shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth(),
                            colors = fieldColors(),
                        )
                        Spacer(Modifier.height(18.dp))
                        Text(
                            "By continuing you agree to our Terms and Privacy Policy. BQIQ Tester is for self-reflection and entertainment and is not a clinical assessment.",
                            style = MaterialTheme.typography.bodySmall, color = C.Faint,
                        )
                        Row {
                            Text("Terms", color = C.Cyan, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 8.dp, end = 16.dp).clickableNoRipple { onLegal("terms") })
                            Text("Privacy Policy", color = C.Cyan, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 8.dp).clickableNoRipple { onLegal("privacy") })
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(bottom = 18.dp), horizontalArrangement = Arrangement.Center) {
                for (i in 0..pages.size) {
                    val w by animateDpAsState(if (i == step) 28.dp else 8.dp, label = "dot")
                    Box(Modifier.padding(3.dp).height(8.dp).width(w).clip(CircleShape)
                        .background(if (i == step) Brush.linearGradient(listOf(C.Violet, C.Cyan)) else Brush.linearGradient(listOf(Color(0x33FFFFFF), Color(0x33FFFFFF)))))
                }
            }
            GradientButton(
                if (last) "Start my journey" else "Continue", Modifier.fillMaxWidth(),
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
            ) { if (last) onDone(name) else step++ }
        }
    }
}

@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = C.Cyan, unfocusedBorderColor = C.Stroke, focusedTextColor = C.Text, unfocusedTextColor = C.Text,
    cursorColor = C.Cyan, focusedContainerColor = Color(0x12FFFFFF), unfocusedContainerColor = Color(0x0DFFFFFF),
)
