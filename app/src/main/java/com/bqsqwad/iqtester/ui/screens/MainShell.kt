package com.bqsqwad.iqtester.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.bqsqwad.iqtester.AppViewModel
import com.bqsqwad.iqtester.ui.components.AuroraBackground
import com.bqsqwad.iqtester.ui.theme.C

private data class Tab(val label: String, val icon: ImageVector)
private val tabs = listOf(
    Tab("Home", Icons.Rounded.Home), Tab("Progress", Icons.AutoMirrored.Rounded.ShowChart),
    Tab("Community", Icons.Rounded.Forum), Tab("Profile", Icons.Rounded.Person),
)

@Composable
fun MainShell(vm: AppViewModel, onOpenTest: (String) -> Unit, onOpenResult: (String) -> Unit, onLegal: (String) -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    AuroraBackground {
        AnimatedContent(tab, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "tab") { t ->
            when (t) {
                0 -> HomeTab(vm, onOpenTest, onOpenResult)
                1 -> ProgressTab(vm, onOpenResult, onOpenTest)
                2 -> CommunityTab(vm)
                else -> ProfileTab(vm, onLegal)
            }
        }
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding().padding(horizontal = 18.dp, vertical = 12.dp)) {
            Row(
                Modifier.fillMaxWidth().height(70.dp).clip(RoundedCornerShape(26.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xF01A1745), Color(0xF0110F30))))
                    .border(1.dp, Color(0x30FFFFFF), RoundedCornerShape(26.dp)).padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEachIndexed { i, tb ->
                    val sel = i == tab
                    val col by animateColorAsState(if (sel) Color.White else C.Faint, label = "c")
                    Column(
                        Modifier.clip(RoundedCornerShape(18.dp))
                            .background(if (sel) Brush.linearGradient(listOf(C.Violet.copy(alpha = 0.45f), C.Cyan.copy(alpha = 0.25f))) else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)))
                            .clickableNoRipple { tab = i }.padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(tb.icon, tb.label, tint = col, modifier = Modifier.size(22.dp))
                        Text(tb.label, style = MaterialTheme.typography.labelSmall, color = col)
                    }
                }
            }
        }
    }
}
