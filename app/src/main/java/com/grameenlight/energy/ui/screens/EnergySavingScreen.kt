package com.grameenlight.energy.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.grameenlight.energy.ui.theme.FieldGreen
import com.grameenlight.energy.ui.theme.ServiceBlue
import com.grameenlight.energy.ui.theme.WarningAmber
import com.grameenlight.energy.viewmodel.DashboardViewModel

@Composable
fun EnergySavingScreen(viewModel: DashboardViewModel) {
    val stats by viewModel.stats.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        GradientHeader("Energy Savings", "Estimated impact from citizen reports")
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            StatCard("Estimated energy saved", "${stats.energySavedKwh} kWh", FieldGreen, Modifier.fillMaxWidth())
            ProgressCard(
                title = "Reports this month",
                value = stats.reportsThisMonth,
                target = 40,
                colorName = "community activity",
                color = ServiceBlue
            )
            ProgressCard(
                title = "Daytime wastage prevented",
                value = stats.daytimeWastagePrevented,
                target = 12,
                colorName = "daytime alerts",
                color = WarningAmber
            )
            ProgressCard(
                title = "Repaired poles",
                value = stats.repairedPoles,
                target = 20,
                colorName = "repair completion",
                color = FieldGreen
            )
        }
    }
}

@Composable
private fun ProgressCard(title: String, value: Int, target: Int, colorName: String, color: androidx.compose.ui.graphics.Color) {
    val progress = (value.toFloat() / target).coerceIn(0f, 1f)
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = color
            )
            Text("$value of $target $colorName target")
        }
    }
}
