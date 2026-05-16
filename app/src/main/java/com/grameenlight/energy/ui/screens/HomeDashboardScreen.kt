package com.grameenlight.energy.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Report
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.grameenlight.energy.ui.theme.AlertRed
import com.grameenlight.energy.ui.theme.FieldGreen
import com.grameenlight.energy.ui.theme.ServiceBlue
import com.grameenlight.energy.ui.theme.WarningAmber
import com.grameenlight.energy.viewmodel.DashboardViewModel

@Composable
fun HomeDashboardScreen(
    viewModel: DashboardViewModel,
    onReportClick: () -> Unit,
    onMapClick: () -> Unit,
    onTrackerClick: () -> Unit,
    onEnergyClick: () -> Unit
) {
    val stats by viewModel.stats.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        GradientHeader(
            title = "Grameen-Light",
            subtitle = "Village streetlight monitoring for faster repairs and less energy waste"
        )

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Total poles", stats.totalPoles.toString(), ServiceBlue, Modifier.weight(1f))
                StatCard("Working", stats.workingPoles.toString(), FieldGreen, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Faulty", stats.faultyPoles.toString(), AlertRed, Modifier.weight(1f))
                StatCard("Saved this month", "${stats.energySavedKwh} kWh", WarningAmber, Modifier.weight(1f))
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Smart action center", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Submit reports, inspect the pole map, and track complaint resolution from one place.",
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Button(onClick = onReportClick, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Report, contentDescription = null)
                        Text("  Report Issue")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = onMapClick, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Map, contentDescription = null)
                            Text("  Map")
                        }
                        OutlinedButton(onClick = onTrackerClick, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Assignment, contentDescription = null)
                            Text("  Tracker")
                        }
                    }
                }
            }

            EnergyCallout(
                reports = stats.reportsThisMonth,
                saved = stats.energySavedKwh,
                onClick = onEnergyClick
            )
        }
    }
}

@Composable
private fun EnergyCallout(reports: Int, saved: Int, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Energy impact", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("$reports reports this month have helped estimate $saved kWh saved.")
            Icon(Icons.Default.Bolt, contentDescription = null, tint = WarningAmber)
        }
    }
}
