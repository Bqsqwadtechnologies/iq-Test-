package com.bqsqwad.iqtester.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bqsqwad.iqtester.AppViewModel
import com.bqsqwad.iqtester.ui.components.GlassCard
import com.bqsqwad.iqtester.ui.components.Pill
import com.bqsqwad.iqtester.ui.theme.C

@Composable
fun CommunityTab(vm: AppViewModel) {
    val local by vm.localComments.collectAsState()
    val community by vm.community.collectAsState()
    LaunchedEffect(Unit) { vm.refreshCommunity() }
    val list = (local + community.filter { c -> local.none { it.id == c.id } }).sortedByDescending { it.timestamp }
    LazyColumn(Modifier.statusBarsPadding(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 120.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(vertical = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Community", style = MaterialTheme.typography.headlineMedium, color = C.Text)
                    Text("What brilliant minds are saying", style = MaterialTheme.typography.bodyMedium, color = C.Muted)
                }
                if (vm.communityOnline) Icon(Icons.Rounded.Refresh, "Refresh", tint = C.Cyan, modifier = Modifier.size(26.dp).clickableNoRipple { vm.refreshCommunity() })
            }
            if (!vm.communityOnline) Pill("YOUR COMMENTS ARE SAVED ON THIS DEVICE", C.Cyan, Modifier.padding(bottom = 12.dp))
        }
        if (list.isEmpty()) item {
            GlassCard(Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.Forum, null, tint = C.Violet, modifier = Modifier.size(36.dp))
                Spacer(Modifier.height(10.dp))
                Text("No comments yet", style = MaterialTheme.typography.titleMedium, color = C.Text)
                Text("Finish a test and unlock your result to leave the first comment.", style = MaterialTheme.typography.bodyMedium, color = C.Muted)
            }
        }
        items(list, key = { it.id }) { c -> CommentCard(c) { vm.deleteComment(c.id) } }
    }
}
