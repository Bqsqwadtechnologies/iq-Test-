package com.bqsqwad.iqtester.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.bqsqwad.iqtester.AppViewModel
import com.bqsqwad.iqtester.BuildConfig
import com.bqsqwad.iqtester.data.Insights
import com.bqsqwad.iqtester.data.QuestionBank
import com.bqsqwad.iqtester.ui.components.GlassCard
import com.bqsqwad.iqtester.ui.components.StatTile
import com.bqsqwad.iqtester.ui.theme.C

const val CONTACT_EMAIL = "support@bqsquadtechnologies.com"
const val PLAY_URL = "https://play.google.com/store/apps/details?id=com.bqsqwad.iqtester"

@Composable
fun ProfileTab(vm: AppViewModel, onLegal: (String) -> Unit) {
    val ctx = LocalContext.current
    val name by vm.name.collectAsState()
    val results by vm.results.collectAsState()
    var editing by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }
    val unlocked = results.filter { it.unlocked }
    val avg = unlocked.takeIf { it.isNotEmpty() }?.map { Insights.score(QuestionBank.test(it.testId), it.ratio) }?.average()?.toInt()

    Column(Modifier.statusBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 120.dp)) {
        Spacer(Modifier.height(20.dp))
        GlassCard(Modifier.fillMaxWidth(), corner = 28.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(66.dp).clip(CircleShape).background(C.Primary), contentAlignment = Alignment.Center) {
                    Text(name.firstOrNull()?.uppercase() ?: "B", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(name.ifBlank { "Brilliant Mind" }, style = MaterialTheme.typography.titleLarge, color = C.Text)
                    Text("Member of the BQIQ community", style = MaterialTheme.typography.bodySmall, color = C.Muted)
                }
                Icon(Icons.Rounded.Edit, "Edit name", tint = C.Cyan, modifier = Modifier.clickableNoRipple { editing = true })
            }
        }
        Spacer(Modifier.height(12.dp))
        Row {
            StatTile(results.size.toString(), "Tests", Modifier.weight(1f), C.Cyan)
            Spacer(Modifier.width(12.dp))
            StatTile(unlocked.size.toString(), "Unlocked", Modifier.weight(1f), C.Gold)
            Spacer(Modifier.width(12.dp))
            StatTile(avg?.toString() ?: "—", "Avg score", Modifier.weight(1f), C.Mint)
        }
        Spacer(Modifier.height(20.dp))
        Text("APP", style = MaterialTheme.typography.labelSmall, color = C.Faint)
        Spacer(Modifier.height(8.dp))
        GlassCard(Modifier.fillMaxWidth(), padding = 6.dp) {
            SettingRow(Icons.Rounded.Star, "Rate BQIQ Tester") { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PLAY_URL))) }
            SettingRow(Icons.Rounded.Share, "Share with friends") {
                ctx.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, "Test your IQ, EQ and more with BQIQ Tester 🧠 $PLAY_URL"), "Share"))
            }
            SettingRow(Icons.Rounded.Mail, "Contact support") {
                ctx.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$CONTACT_EMAIL")).putExtra(Intent.EXTRA_SUBJECT, "BQIQ Tester support"))
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("LEGAL", style = MaterialTheme.typography.labelSmall, color = C.Faint)
        Spacer(Modifier.height(8.dp))
        GlassCard(Modifier.fillMaxWidth(), padding = 6.dp) {
            SettingRow(Icons.Rounded.Policy, "Privacy Policy") { onLegal("privacy") }
            SettingRow(Icons.Rounded.Description, "Terms of Use") { onLegal("terms") }
            SettingRow(Icons.Rounded.Info, "About & disclaimer") { onLegal("about") }
            SettingRow(Icons.Rounded.DeleteForever, "Delete all my data", danger = true) { confirmReset = true }
        }
        Spacer(Modifier.height(18.dp))
        Text("Version ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodySmall, color = C.Faint, modifier = Modifier.align(Alignment.CenterHorizontally))
        Footer()
    }

    if (editing) {
        var v by remember { mutableStateOf(name) }
        AlertDialog(onDismissRequest = { editing = false }, containerColor = C.Bg2, titleContentColor = C.Text,
            title = { Text("Your name") },
            text = { OutlinedTextField(v, { if (it.length <= 30) v = it }, singleLine = true, shape = RoundedCornerShape(14.dp), colors = fieldColors()) },
            confirmButton = { TextButton({ vm.setName(v); editing = false }) { Text("Save", color = C.Cyan) } },
            dismissButton = { TextButton({ editing = false }) { Text("Cancel", color = C.Muted) } })
    }
    if (confirmReset) AlertDialog(onDismissRequest = { confirmReset = false }, containerColor = C.Bg2, titleContentColor = C.Text, textContentColor = C.Muted,
        title = { Text("Delete all data?") },
        text = { Text("This removes your results, unlocked reports, comments saved on this device and your name. It can't be undone.") },
        confirmButton = { TextButton({ vm.resetAll(); confirmReset = false }) { Text("Delete", color = C.Pink) } },
        dismissButton = { TextButton({ confirmReset = false }) { Text("Cancel", color = C.Muted) } })
}

@Composable
private fun SettingRow(icon: ImageVector, label: String, danger: Boolean = false, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickableNoRipple(onClick).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = if (danger) C.Pink else C.Cyan, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = if (danger) C.Pink else C.Text, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = C.Faint, modifier = Modifier.size(16.dp))
    }
}
