package com.flatrock.famousquotequiz.debug

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// debug builds only a small switch that makes the mock server behave as if the device had no connection
@Composable
fun DebugOverlay(viewModel: DebugViewModel = hiltViewModel()) {
    val offline by viewModel.offline.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize().statusBarsPadding(), contentAlignment = Alignment.TopEnd) {
        Surface(
            tonalElevation = 4.dp,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
            modifier = Modifier.padding(4.dp),
        ) {
            Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Offline", style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
                Switch(
                    checked = offline,
                    onCheckedChange = viewModel::setOffline,
                    modifier = Modifier.padding(start = 4.dp),
                )
            }
        }
    }
}
