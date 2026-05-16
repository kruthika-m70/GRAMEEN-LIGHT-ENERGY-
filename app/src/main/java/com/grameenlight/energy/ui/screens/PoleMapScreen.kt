package com.grameenlight.energy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.grameenlight.energy.model.Pole
import com.grameenlight.energy.model.PoleStatus
import com.grameenlight.energy.viewmodel.DashboardViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PoleMapScreen(
    viewModel: DashboardViewModel,
    onPoleClick: (String) -> Unit
) {
    val poles by viewModel.poles.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        GradientHeader("Pole Map", "Simulated village grid with live pole status")

        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Legend()

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                maxItemsInEachRow = 4
            ) {
                poles.forEach { pole ->
                    PoleTile(pole = pole, onClick = { onPoleClick(pole.poleId) })
                }
            }
        }
    }
}

@Composable
private fun PoleTile(pole: Pole, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .size(width = 78.dp, height = 92.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(modifier = Modifier.size(16.dp).background(poleColor(pole.status), CircleShape))
            Text("P-${pole.number}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(pole.ward, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun Legend() {
    Card(elevation = CardDefaults.cardElevation(1.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LegendItem("Working", PoleStatus.Working)
            LegendItem("Fused", PoleStatus.Fused)
            LegendItem("Day ON", PoleStatus.BurningInDay)
        }
    }
}

@Composable
private fun LegendItem(label: String, status: PoleStatus) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(modifier = Modifier.size(10.dp).background(poleColor(status), CircleShape))
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}
