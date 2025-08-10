package com.example.businify.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.airbnb.lottie.compose.*
import com.example.businify.ui.components.FactorsDetails
import com.example.businify.ui.components.FeasibilityRing
import com.example.businify.ui.components.SuggestionsList
import com.example.businify.viewmodel.PlanViewModel
import com.example.businify.viewmodel.PlanViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeasibilityScreen(
    navController: NavController,
    planViewModel: PlanViewModel = viewModel(factory = PlanViewModelFactory())
) {
    val uiState by planViewModel.feasibilityState.collectAsState()
    val planState by planViewModel.planDetailState.collectAsState()

    LaunchedEffect(Unit) {
        planViewModel.runAnalysis()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Feasibility Analysis") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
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
                uiState.isLoading -> LoadingState()
                uiState.error != null -> Text(
                    "Error: ${uiState.error}",
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
                uiState.result != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        FeasibilityRing(score = uiState.result!!.successScore)
                        FactorsDetails(factors = uiState.result!!.feasibilityFactors)
                        SuggestionsList(suggestions = uiState.result!!.suggestions)
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingState() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val composition by rememberLottieComposition(LottieCompositionSpec.Url("https://assets3.lottiefiles.com/packages/lf20_r82h9ycr.json"))
        val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)
        LottieAnimation(
            composition = composition,
            progress = { progress },
            modifier = Modifier.size(250.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("Our AI is analyzing your plan...", style = MaterialTheme.typography.titleLarge)
    }
}
