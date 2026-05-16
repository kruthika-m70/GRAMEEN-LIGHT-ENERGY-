package com.grameenlight.energy.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.grameenlight.energy.model.Complaint
import com.grameenlight.energy.viewmodel.TrackerViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun ComplaintTrackerScreen(viewModel: TrackerViewModel) {
    val complaints by viewModel.complaints.collectAsState()
    val message by viewModel.syncMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        GradientHeader("Complaint Tracker", "Follow reports from submission to repair")
        SnackbarHost(snackbarHostState)
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = viewModel::syncOffline, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Sync, contentDescription = null)
                Text("  Sync Offline Reports")
            }

            if (complaints.isEmpty()) {
                EmptyState("No complaints yet", "Submitted complaints will appear here.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(complaints, key = { it.complaintId }) { complaint ->
                        ComplaintCard(complaint)
                    }
                }
            }
        }
    }
}

@Composable
private fun ComplaintCard(complaint: Complaint) {
    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(complaint.complaintId, fontWeight = FontWeight.Bold)
                StatusBadge(complaint.status.label, complaintColor(complaint.status))
            }
            Text("Pole: ${complaint.poleId}")
            Text("Issue: ${complaint.issueType.label}")
            if (complaint.description.isNotBlank()) Text(complaint.description)
            Text("Date: ${formatDate(complaint.timestamp)}")
            Text(if (complaint.synced) "Synced with Firebase" else "Stored offline")
        }
    }
}

@Composable
private fun EmptyState(title: String, subtitle: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(subtitle)
        }
    }
}

private fun formatDate(millis: Long): String {
    return DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")
        .withZone(ZoneId.systemDefault())
        .format(Instant.ofEpochMilli(millis))
}
