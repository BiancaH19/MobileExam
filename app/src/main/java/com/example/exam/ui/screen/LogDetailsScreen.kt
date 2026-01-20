package com.example.exam.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.exam.ui.viewmodel.LogsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogDetailsScreen(
    logId: Int,
    onBack: () -> Unit,
    viewModel: LogsViewModel
) {
    val log by viewModel.currentLog.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(logId) { viewModel.fetchLogDetails(logId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Log Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            when {
                isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                error != null -> Column(modifier = Modifier.align(Alignment.Center)) {
                    Text(error!!)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = { viewModel.fetchLogDetails(logId) }) { Text("Retry") }
                }
                log != null -> Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("ID: ${log!!.id}")
                    Text("Date: ${log!!.date}")
                    Text("Type: ${log!!.type}")
                    Text("Category: ${log!!.category}")
                    Text("Amount: ${log!!.amount} kcal")
                    Text("Description: ${log!!.description}")
                }
            }
        }
    }
}
