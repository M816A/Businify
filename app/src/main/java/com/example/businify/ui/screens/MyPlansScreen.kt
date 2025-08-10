package com.example.businify.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.businify.ui.components.PlanCard
import com.example.businify.viewmodel.PlanViewModel
import com.example.businify.viewmodel.PlanViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyPlansScreen(
    navController: NavController,
    planViewModel: PlanViewModel = viewModel(factory = PlanViewModelFactory())
) {
    val uiState by planViewModel.myPlansState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Business Plans") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator()
                }
                uiState.error != null -> {
                    Text(
                        text = "Error: ${uiState.error}",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
                uiState.plans.isEmpty() -> {
                    Text(
                        text = "You haven't created any business plans yet.\nGo to the Idea screen to generate one!",
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.plans, key = { it.planId }) { plan ->
                            PlanCard(
                                plan = plan,
                                onClick = {
                                    navController.navigate("plan_detail/${plan.planId}")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
