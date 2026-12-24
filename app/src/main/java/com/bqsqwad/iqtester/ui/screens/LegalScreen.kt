package com.bqsqwad.iqtester.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bqsqwad.iqtester.ui.components.AuroraBackground
import com.bqsqwad.iqtester.ui.components.GlassCard
import com.bqsqwad.iqtester.ui.components.TopBar
import com.bqsqwad.iqtester.ui.theme.C

private val privacy = listOf(
    "Effective date" to "1 January 2027. This policy explains how BQ Sqwad Technologies (\"we\") handles information in BQIQ Tester.",
    "What we collect" to "Your test answers, scores and display name are stored only on your device. If you post a comment and the community wall is switched on, your display name, comment, star rating, test name and score are sent to our comment server so other users can read them.",
    "Payments" to "Payments are processed by the app store you installed from (Google Play or Amazon Appstore). BQ Sqwad Technologies never sees or stores card details; the store shares only the purchase status with the app.",
    "What we don't do" to "We don't sell your data, show third-party ads, or track you across other apps. No account is required.",
    "Your choices" to "You can delete all data on your device at any time from Profile → Delete all my data. To delete a comment already shared with the community, delete it in the app or contact us.",
    "Children" to "BQIQ Tester is not directed at children under 13.",
    "Contact" to "Questions about privacy: $CONTACT_EMAIL",
)
private val terms = listOf(
    "Acceptance" to "By using BQIQ Tester you agree to these terms.",
    "Nature of the tests" to "All tests and scores are for self-reflection, education and entertainment. They are not a clinical, medical, psychological or professional assessment and must not be used for diagnosis, hiring or academic decisions.",
    "Purchases" to "Unlocking a result is a one-time in-app purchase (US$1.00 or the local equivalent per test) through Google Play or Amazon Appstore. Prices are shown before you pay. Refunds follow the store's refund policy.",
    "Community comments" to "Be respectful. Don't post hateful, abusive, illegal or personal information. We may remove any comment at our discretion.",
    "Intellectual property" to "The app, its design, questions and content are © BQ Sqwad Technologies. All rights reserved.",
    "Liability" to "The app is provided \"as is\" without warranties. BQ Sqwad Technologies is not liable for decisions made based on test results.",
    "Contact" to CONTACT_EMAIL,
)
private val about = listOf(
    "BQIQ Tester" to "A beautifully designed brain-training and self-discovery app with ten assessments: Core IQ, Emotional Intelligence, Mindset & Mental Strength, Self-Belief & Capability, Memory & Focus, Critical Thinking, Creativity, Leadership Potential, Stress & Calm and Decision Making.",
    "How scores work" to "IQ estimates are shown on a 100–145 scale and other tests on a 60–100 index, based on your answers in this app. They are designed to motivate growth and are not standardised psychometric scores.",
    "Built by" to "BQ Sqwad Technologies.\n© 2026 BQ Sqwad Technologies. All rights reserved.",
)

@Composable
fun LegalScreen(doc: String, onBack: () -> Unit) {
    val (title, sections) = when (doc) {
        "terms" -> "Terms of Use" to terms
        "about" -> "About" to about
        else -> "Privacy Policy" to privacy
    }
    AuroraBackground {
        Column(Modifier.fillMaxSize()) {
            TopBar(title, onBack)
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).navigationBarsPadding()) {
                sections.forEach { (h, b) ->
                    GlassCard(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Text(h, style = MaterialTheme.typography.titleSmall, color = C.Cyan)
                        Spacer(Modifier.height(6.dp))
                        Text(b, style = MaterialTheme.typography.bodyMedium, color = C.Text)
                    }
                }
                Footer()
            }
        }
    }
}
