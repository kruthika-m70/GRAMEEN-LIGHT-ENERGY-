package com.grameenlight.energy.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.grameenlight.energy.model.IssueType
import com.grameenlight.energy.viewmodel.ReportViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickReportScreen(viewModel: ReportViewModel) {
    val state by viewModel.uiState.collectAsState()
    val poles by viewModel.poles.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var poleMenuOpen by remember { mutableStateOf(false) }
    var issueMenuOpen by remember { mutableStateOf(false) }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        GradientHeader("Quick Report", "Tell the Panchayat what needs attention")
        SnackbarHost(snackbarHostState)

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ExposedDropdownMenuBox(
                expanded = poleMenuOpen,
                onExpandedChange = { poleMenuOpen = !poleMenuOpen }
            ) {
                OutlinedTextField(
                    value = state.selectedPoleId.ifBlank { "Select pole number" },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Pole number") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = poleMenuOpen) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = poleMenuOpen, onDismissRequest = { poleMenuOpen = false }) {
                    poles.forEach { pole ->
                        DropdownMenuItem(
                            text = { Text("Pole ${pole.number} - ${pole.ward}") },
                            onClick = {
                                viewModel.selectPole(pole.poleId)
                                poleMenuOpen = false
                            }
                        )
                    }
                }
            }

            ExposedDropdownMenuBox(
                expanded = issueMenuOpen,
                onExpandedChange = { issueMenuOpen = !issueMenuOpen }
            ) {
                OutlinedTextField(
                    value = state.selectedIssue.label,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Issue type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = issueMenuOpen) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = issueMenuOpen, onDismissRequest = { issueMenuOpen = false }) {
                    IssueType.entries.forEach { issue ->
                        DropdownMenuItem(
                            text = { Text(issue.label) },
                            onClick = {
                                viewModel.selectIssue(issue)
                                issueMenuOpen = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = state.description,
                onValueChange = viewModel::updateDescription,
                label = { Text("Description optional") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = viewModel::submit,
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.loading
            ) {
                if (state.loading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Icon(Icons.Default.Send, contentDescription = null)
                    Text("  Submit Report")
                }
            }
        }
    }
}
