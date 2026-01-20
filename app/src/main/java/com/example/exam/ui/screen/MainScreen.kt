package com.example.exam.ui.screen

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.exam.ui.viewmodel.AppViewModelProvider
import com.example.exam.ui.viewmodel.LogsViewModel

@Composable
fun MainScreen(
    viewModel: LogsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    var selectedId by remember { mutableStateOf<Int?>(null) }
    var isAdding by remember { mutableStateOf(false) }

    when {
        selectedId != null -> LogDetailsScreen(
            logId = selectedId!!,
            onBack = { selectedId = null },
            viewModel = viewModel
        )
        isAdding -> AddLogScreen(
            onBack = { isAdding = false },
            viewModel = viewModel
        )
        else -> LogsListScreen(
            onAdd = { isAdding = true },
            onSelect = { selectedId = it },
            viewModel = viewModel
        )
    }
}
