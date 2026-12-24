package com.bqsqwad.iqtester.ui.screens

import android.app.Activity
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bqsqwad.iqtester.AppViewModel
import com.bqsqwad.iqtester.BuildConfig
import com.bqsqwad.iqtester.PayState
import com.bqsqwad.iqtester.data.Comment
import com.bqsqwad.iqtester.data.Insights
import com.bqsqwad.iqtester.data.QuestionBank
import com.bqsqwad.iqtester.data.ScoreKind
import com.bqsqwad.iqtester.data.TestDef
import com.bqsqwad.iqtester.data.TestResult
import com.bqsqwad.iqtester.ui.components.AuroraBackground
import com.bqsqwad.iqtester.ui.components.Confetti
import com.bqsqwad.iqtester.ui.components.GhostButton
import com.bqsqwad.iqtester.ui.components.GlassCard
import com.bqsqwad.iqtester.ui.components.GradientButton
import com.bqsqwad.iqtester.ui.components.IconBubble
import com.bqsqwad.iqtester.ui.components.Pill
import com.bqsqwad.iqtester.ui.components.ProgressBar
import com.bqsqwad.iqtester.ui.components.PulseOrb
import com.bqsqwad.iqtester.ui.components.ScoreRing
import com.bqsqwad.iqtester.ui.components.SectionTitle
import com.bqsqwad.iqtester.ui.components.Stars
import com.bqsqwad.iqtester.ui.components.StatTile
import com.bqsqwad.iqtester.ui.components.TopBar
import com.bqsqwad.iqtester.ui.theme.C
import kotlinx.coroutines.delay

@Composable
fun ResultScreen(vm: AppViewModel, resultId: String, onBack: () -> Unit, onRetake: (String) -> Unit, onLegal: (String) -> Unit) {
    val results by vm.results.collectAsState()
    val r = results.firstOrNull { it.id == resultId }
    var reveal by remember { mutableStateOf(false) }
    LaunchedEffect(resultId) { vm.unlockedEvents.collect { if (it == resultId) reveal = true } }
    if (r == null) { AuroraBackground {}; return }
    val t = QuestionBank.test(r.testId)
    AuroraBackground(tint1 = Color(t.accent), tint2 = Color(t.accent2)) {
        if (!r.unlocked) Paywall(vm, r, t, onBack, onLegal)
        else if (reveal) RevealBlink(r, t) { reveal = false }
        else FullResult(vm, r, t, results, onBack, onRetake)
    }
}

@Composable
private fun Paywall(vm: AppViewModel, r: TestResult, t: TestDef, onBack: () -> Unit, onLegal: (String) -> Unit) {
    val prices by vm.prices.collectAsState()
    val price = prices[com.bqsqwad.iqtester.billing.BillingManager.productFor(t.id)]
    val pay by vm.pay.collectAsState()
    val activity = LocalContext.current as? Activity
    val inf = rememberInfiniteTransition(label = "lock")
    val glow by inf.animateFloat(0.6f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "g")
    Column(Modifier.fillMaxSize()) {
        TopBar("Your result", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(230.dp), contentAlignment = Alignment.Center) {
                PulseOrb(Modifier.fillMaxSize(), Color(t.accent), Color(t.accent2))
                ScoreRing(0.78f, Modifier.size(170.dp).alpha(0.55f)) {}
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.Lock, null, tint = Color.White, modifier = Modifier.size(40.dp).scale(glow))
                    Text("${t.scoreLabel} ???", style = MaterialTheme.typography.titleLarge, color = Color.White)
                }
            }
            Pill("✓ ANALYSIS COMPLETE", C.Mint)
            Spacer(Modifier.height(14.dp))
            Text("Your result is ready!", style = MaterialTheme.typography.headlineLarge, color = C.Text, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text("You answered all ${r.total} questions. Unlock your personal ${t.scoreLabel} score and full report.",
                style = MaterialTheme.typography.bodyLarge, color = C.Muted, textAlign = TextAlign.Center)
            Spacer(Modifier.height(20.dp))
            GlassCard(Modifier.fillMaxWidth()) {
                listOf(
                    "Your exact ${t.scoreLabel} score and ranking",
                    "Strengths breakdown by skill area",
                    "Personal growth plan to boost your score",
                    "Progress tracking against every retest",
                    "Join the community and share your result",
                ).forEach {
                    Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(22.dp).clip(CircleShape).background(C.Primary), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(it, style = MaterialTheme.typography.bodyMedium, color = C.Text)
                    }
                }
            }
            AnimatedVisibility(pay is PayState.Message) {
                GlassCard(Modifier.fillMaxWidth().padding(top = 14.dp), brush = Brush.linearGradient(listOf(C.Pink.copy(alpha = 0.25f), C.Pink.copy(alpha = 0.08f))), onClick = { vm.dismissPayMessage() }) {
                    Text((pay as? PayState.Message)?.text ?: "", style = MaterialTheme.typography.bodyMedium, color = C.Text)
                }
            }
            Spacer(Modifier.height(20.dp))
        }
        Column(Modifier.navigationBarsPadding().padding(20.dp)) {
            GradientButton(
                "Unlock my result" + (price?.let { " · $it" } ?: ""), Modifier.fillMaxWidth(),
                brush = C.GoldBrush, textColor = Color(0xFF3B2200), icon = Icons.Rounded.LockOpen,
                loading = pay is PayState.Working,
            ) { activity?.let { vm.unlock(it, r.id, t.id) } }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Verified, null, tint = C.Mint, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text("One-time payment · Secured by ${com.bqsqwad.iqtester.BuildConfig.STORE_NAME}", style = MaterialTheme.typography.bodySmall, color = C.Muted)
            }
            Text("Terms apply", style = MaterialTheme.typography.bodySmall, color = C.Faint, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp).clickableNoRipple { onLegal("terms") })
            if (BuildConfig.DEBUG) {
                Text("Developer unlock (debug build only)", style = MaterialTheme.typography.labelMedium, color = C.Cyan,
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 10.dp).clickableNoRipple { vm.debugUnlock(r.id) })
            }
        }
    }
}

/** The result "blinks" in: flashes, then the score lands with a pop. */
@Composable
private fun RevealBlink(r: TestResult, t: TestDef, onDone: () -> Unit) {
    val flash = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        repeat(3) {
            flash.animateTo(1f, tween(140)); flash.animateTo(0.1f, tween(220))
        }
        flash.animateTo(1f, tween(200)); delay(150); onDone()
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxSize().background(Brush.radialGradient(listOf(Color.White.copy(alpha = flash.value * 0.9f), Color(t.accent).copy(alpha = flash.value * 0.4f), Color.Transparent))))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.EmojiEvents, null, tint = C.Gold, modifier = Modifier.size(90.dp).scale(0.8f + flash.value * 0.4f))
            Text("UNLOCKED", style = MaterialTheme.typography.headlineLarge, color = Color.White, modifier = Modifier.alpha(flash.value))
        }
    }
}

@Composable
private fun FullResult(vm: AppViewModel, r: TestResult, t: TestDef, all: List<TestResult>, onBack: () -> Unit, onRetake: (String) -> Unit) {
    val ctx = LocalContext.current
    val score = Insights.score(t, r.ratio)
    val tier = Insights.tier(r.ratio)
    val prev = all.filter { it.testId == t.id && it.unlocked && it.timestamp < r.timestamp }.maxByOrNull { it.timestamp }
    val prevScore = prev?.let { Insights.score(t, it.ratio) }
    val attemptNo = all.count { it.testId == t.id && it.timestamp <= r.timestamp }
    val counter = remember { Animatable(if (t.kind == ScoreKind.IQ) 70f else 0f) }
    LaunchedEffect(r.id) { counter.animateTo(score.toFloat(), tween(1800, easing = FastOutSlowInEasing)) }
    val scoreText = "${t.scoreLabel} $score"

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            TopBar(t.title, onBack) {
                Box(Modifier.size(44.dp).clip(CircleShape).background(Color(0x14FFFFFF)).border(1.dp, C.Stroke, CircleShape).clickableNoRipple {
                    val text = "I scored $scoreText (${tier.title}) on the ${t.title} in BQIQ Tester by BQ Sqwad Technologies! 🧠 Can you beat me?\n${com.bqsqwad.iqtester.BuildConfig.STORE_URL}"
                    ctx.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), "Share your result"))
                }, contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Share, "Share", tint = C.Text) }
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                // Score hero
                GlassCard(Modifier.fillMaxWidth(), corner = 32.dp, brush = Brush.linearGradient(listOf(Color(t.accent).copy(alpha = 0.40f), Color(t.accent2).copy(alpha = 0.12f)))) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Pill(tier.badge, C.Gold)
                        Spacer(Modifier.height(14.dp))
                        ScoreRing(r.ratio.coerceAtLeast(0.62f), Modifier.size(210.dp), stroke = 18.dp, colors = listOf(Color(t.accent), Color(t.accent2), C.Gold, Color(t.accent))) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(t.scoreLabel.uppercase(), style = MaterialTheme.typography.labelSmall, color = C.Muted)
                                Text(counter.value.toInt().toString(), style = MaterialTheme.typography.displayLarge, color = Color.White)
                                if (prevScore != null) {
                                    val d = score - prevScore
                                    Text(if (d >= 0) "▲ +$d since last" else "Keep going!", style = MaterialTheme.typography.labelMedium, color = if (d >= 0) C.Mint else C.Gold)
                                }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(tier.title, style = MaterialTheme.typography.headlineMedium, color = C.Text)
                        Spacer(Modifier.height(6.dp))
                        Text(tier.headline, style = MaterialTheme.typography.bodyMedium, color = C.Muted, textAlign = TextAlign.Center)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatTile(if (t.kind == ScoreKind.IQ || t.bank.first().weights.count { it > 0 } == 1) "${r.correct}/${r.total}" else "${(r.ratio * 100).toInt()}%",
                        if (t.kind == ScoreKind.IQ || t.bank.first().weights.count { it > 0 } == 1) "Correct" else "Match", Modifier.weight(1f), C.Mint)
                    StatTile(formatSecs(r.seconds), "Time", Modifier.weight(1f), C.Cyan)
                    StatTile("#$attemptNo", "Attempt", Modifier.weight(1f), C.Pink)
                }
                // Motivation
                Spacer(Modifier.height(14.dp))
                GlassCard(Modifier.fillMaxWidth(), brush = Brush.linearGradient(listOf(C.Gold.copy(alpha = 0.22f), C.Pink.copy(alpha = 0.10f)))) {
                    Row(verticalAlignment = Alignment.Top) {
                        IconBubble(Icons.Rounded.EmojiEvents, C.Gold, Color(0xFFFF8A3D), 44.dp, 24.dp)
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text("A MESSAGE FOR YOU", style = MaterialTheme.typography.labelSmall, color = C.Gold)
                            Spacer(Modifier.height(4.dp))
                            Text(Insights.motivation(t, r.ratio), style = MaterialTheme.typography.bodyMedium, color = C.Text)
                        }
                    }
                }
                // Breakdown
                if (r.categoryScores.isNotEmpty()) {
                    SectionTitle("Your strengths", Modifier.padding(top = 24.dp, bottom = 10.dp))
                    GlassCard(Modifier.fillMaxWidth()) {
                        val strongest = Insights.strongest(r)
                        r.categoryScores.entries.sortedByDescending { it.value }.forEach { (cat, v) ->
                            Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(cat, style = MaterialTheme.typography.titleSmall, color = C.Text, modifier = Modifier.weight(1f))
                                if (cat == strongest) Pill("TOP SKILL", C.Mint)
                                Spacer(Modifier.width(8.dp))
                                Text("${(40 + v * 60).toInt()}", style = MaterialTheme.typography.titleSmall, color = C.Cyan, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(8.dp))
                            ProgressBar(0.4f + v * 0.6f, brush = Brush.linearGradient(listOf(Color(t.accent), Color(t.accent2))))
                            Spacer(Modifier.height(8.dp))
                        }
                        Insights.growthArea(r)?.let {
                            Text("Your next level-up: $it. A little daily practice here will lift your whole score.", style = MaterialTheme.typography.bodySmall, color = C.Muted, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                }
                // Growth plan
                SectionTitle("Your 7-day growth plan", Modifier.padding(top = 24.dp, bottom = 10.dp))
                GlassCard(Modifier.fillMaxWidth()) {
                    Insights.tips(t).forEachIndexed { i, tip ->
                        Row(Modifier.padding(vertical = 7.dp), verticalAlignment = Alignment.Top) {
                            Box(Modifier.size(28.dp).clip(RoundedCornerShape(9.dp)).background(Brush.linearGradient(listOf(Color(t.accent), Color(t.accent2)))), contentAlignment = Alignment.Center) {
                                Text("${i + 1}", style = MaterialTheme.typography.labelLarge, color = Color.White)
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(tip, style = MaterialTheme.typography.bodyMedium, color = C.Text, modifier = Modifier.padding(top = 3.dp))
                        }
                    }
                }
                // Retest
                Spacer(Modifier.height(14.dp))
                GlassCard(Modifier.fillMaxWidth(), brush = Brush.linearGradient(listOf(C.Violet.copy(alpha = 0.35f), C.Cyan.copy(alpha = 0.15f)))) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Rounded.TrendingUp, null, tint = C.Cyan, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Retest after 7 days", style = MaterialTheme.typography.titleSmall, color = C.Text)
                            Text("Follow your plan, then retake the test to watch your score climb.", style = MaterialTheme.typography.bodySmall, color = C.Muted)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    GradientButton("Retake test now", Modifier.fillMaxWidth(), icon = Icons.Rounded.Refresh) { onRetake(t.id) }
                }
                // Comments
                CommentsSection(vm, t, scoreText)
                Text("BQIQ Tester results are for self-reflection and entertainment and are not a clinical or professional psychological assessment.",
                    style = MaterialTheme.typography.bodySmall, color = C.Faint, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp))
                Footer()
                Spacer(Modifier.navigationBarsPadding())
            }
        }
        if (prevScore == null || score > prevScore) {
            var showConfetti by remember { mutableStateOf(true) }
            LaunchedEffect(Unit) { delay(4200); showConfetti = false }
            AnimatedVisibility(showConfetti, enter = fadeIn() + scaleIn()) { Confetti(Modifier.fillMaxSize()) }
        }
    }
}

@Composable
private fun CommentsSection(vm: AppViewModel, t: TestDef, scoreText: String) {
    val local by vm.localComments.collectAsState()
    val community by vm.community.collectAsState()
    var text by remember { mutableStateOf("") }
    var rating by remember { mutableIntStateOf(5) }
    var posted by remember { mutableStateOf(false) }
    val list = (local + community.filter { c -> local.none { it.id == c.id } }).filter { it.testId == t.id }.sortedByDescending { it.timestamp }

    SectionTitle("Comments", Modifier.padding(top = 24.dp, bottom = 10.dp))
    GlassCard(Modifier.fillMaxWidth()) {
        Text("How was your experience?", style = MaterialTheme.typography.titleSmall, color = C.Text)
        Spacer(Modifier.height(8.dp))
        Stars(rating, 28.dp) { rating = it }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            text, { if (it.length <= 500) text = it }, Modifier.fillMaxWidth(), minLines = 2, maxLines = 5,
            placeholder = { Text("Share your thoughts or your score…", color = C.Faint) },
            shape = RoundedCornerShape(16.dp), colors = fieldColors(),
        )
        Spacer(Modifier.height(12.dp))
        GradientButton(if (posted) "Posted ✓" else "Post comment", Modifier.fillMaxWidth(), icon = Icons.AutoMirrored.Rounded.Send, enabled = text.isNotBlank()) {
            vm.postComment(text, rating, t.id, scoreText); text = ""; posted = true
        }
    }
    Spacer(Modifier.height(10.dp))
    if (list.isEmpty()) Text("Be the first to comment on this test.", style = MaterialTheme.typography.bodySmall, color = C.Muted, modifier = Modifier.padding(8.dp))
    list.take(30).forEach { CommentCard(it) { vm.deleteComment(it.id) } }
}

@Composable
fun CommentCard(c: Comment, onDelete: (() -> Unit)? = null) {
    GlassCard(Modifier.fillMaxWidth().padding(vertical = 5.dp), corner = 20.dp, padding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).clip(CircleShape).background(C.Primary), contentAlignment = Alignment.Center) {
                Text(c.author.firstOrNull()?.uppercase() ?: "A", style = MaterialTheme.typography.titleSmall, color = Color.White)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(c.author, style = MaterialTheme.typography.titleSmall, color = C.Text)
                    if (c.mine) { Spacer(Modifier.width(6.dp)); Pill("YOU", C.Cyan) }
                }
                Text(relTime(c.timestamp) + if (c.scoreText.isNotBlank()) " · ${c.scoreText}" else "", style = MaterialTheme.typography.bodySmall, color = C.Faint)
            }
            Stars(c.rating, 13.dp)
        }
        Spacer(Modifier.height(10.dp))
        Text(c.text, style = MaterialTheme.typography.bodyMedium, color = C.Text)
        if (c.mine && onDelete != null) {
            Text("Delete", style = MaterialTheme.typography.labelMedium, color = C.Faint, modifier = Modifier.align(Alignment.End).padding(top = 6.dp).clickableNoRipple(onDelete))
        }
    }
}
