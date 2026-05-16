package com.grameenlight.energy.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Report
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.grameenlight.energy.viewmodel.DashboardViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun PoleDetailScreen(
    poleId: String,
    viewModel: DashboardViewModel,
    onReportClick: (String) -> Unit
) {
    val poles by viewModel.poles.collectAsState()
    val pole = poles.firstOrNull { it.poleId == poleId }

    Column(modifier = Modifier.fillMaxSize()) {
        GradientHeader("Pole Details", pole?.ward ?: "Village map")
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (pole == null) {
                Text("Pole not found", style = MaterialTheme.typography.titleMedium)
            } else {
                Card {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Pole ${pole.number}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        StatusBadge(pole.status.label, poleColor(pole.status))
                        Text("Pole ID: ${pole.poleId}")
                        Text("Last checked: ${formatDate(pole.lastChecked)}")
                    }
                }
                Button(onClick = { onReportClick(pole.poleId) }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Report, contentDescription = null)
                    Text("  Report this pole")
                }
            }
        }
    }
}

private fun formatDate(millis: Long): String {
    return DateTimeFormatter.ofPattern("dd MMM, hh:mm a")
        .withZone(ZoneId.systemDefault())
        .format(Instant.ofEpochMilli(millis))
}
