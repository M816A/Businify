package com.example.businify.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.businify.domain.model.BusinessPlan
import com.example.businify.ui.components.CircularScore
import com.example.businify.viewmodel.PlanViewModel
import com.example.businify.viewmodel.PlanViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanDetailScreen(
    navController: NavController,
    planId: String,
    planViewModel: PlanViewModel = viewModel(factory = PlanViewModelFactory())
) {
    val uiState by planViewModel.planDetailState.collectAsState()
    val refineState by planViewModel.refineState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showRefineDialog by remember { mutableStateOf(false) }

    LaunchedEffect(planId) {
        planViewModel.getPlanDetails(planId)
    }

    // Show a snackbar on successful refinement
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    LaunchedEffect(refineState.refinedPlan) {
        refineState.refinedPlan?.let {
            snackbarHostState.showSnackbar("Plan successfully refined!")
            planViewModel.refinementCompleted()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.plan?.name ?: "Plan Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        uiState.plan?.let { plan ->
                            scope.launch {
                                val result = planViewModel.exportPlanToPdf(plan)
                                result.onSuccess { message ->
                                    snackbarHostState.showSnackbar(message)
                                }.onFailure { error ->
                                    snackbarHostState.showSnackbar("Error exporting PDF: ${error.message}")
                                }
                            }
                        }
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Export to PDF")
                    }
                    IconButton(onClick = { showRefineDialog = true }) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Refine Plan")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Plan")
                    }
                }
            )
        },
        floatingActionButton = {
            uiState.plan?.let { plan ->
                ExtendedFloatingActionButton(
                    onClick = { navController.navigate("feasibility/${plan.planId}") },
                    icon = { Icon(Icons.Default.Analytics, "Analyze") },
                    text = { Text("Analyze Feasibility") }
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.isLoading -> CircularProgressIndicator()
                uiState.error != null -> Text("Error: ${uiState.error}")
                uiState.plan != null -> {
                    PlanDetailContent(uiState.plan!!)
                }
                else -> Text("Plan not found.")
            }

            if (refineState.isLoading) {
                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }
    }

    if (showRefineDialog) {
        RefineDialog(
            onDismiss = { showRefineDialog = false },
            onConfirm = { goal ->
                planViewModel.refinePlan(goal)
                showRefineDialog = false
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Plan") },
            text = { Text("Are you sure you want to permanently delete this business plan?") },
            confirmButton = {
                Button(
                    onClick = {
                        planViewModel.deletePlan(planId)
                        showDeleteDialog = false
                        navController.popBackStack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                Button(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun RefineDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    val goals = listOf("Reduce cost", "Scale faster", "Reach Gen Z", "Focus on remote")
    var selectedGoal by remember { mutableStateOf(goals[0]) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Refine Business Plan") },
        text = {
            Column {
                Text("Choose a goal to refine your plan with our AI coach.")
                Spacer(modifier = Modifier.height(16.dp))
                goals.forEach { goal ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { selectedGoal = goal }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = (goal == selectedGoal), onClick = { selectedGoal = goal })
                        Text(goal, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(selectedGoal) }) {
                Text("Refine")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun PlanDetailContent(plan: BusinessPlan) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(plan.name, style = MaterialTheme.typography.headlineLarge)
            CircularScore(score = plan.successScore)
        }
        Spacer(modifier = Modifier.height(16.dp))

        DetailSection("Your Core Idea", plan.idea)
        DetailSection("Vision Statement", plan.vision)
        DetailSection("Mission Statement", plan.mission)
        DetailSection("Minimum Viable Product (MVP)", plan.mvp)
        DetailSection("Revenue Model", plan.revenueModel)
        DetailSection("Cost Structure", plan.costStructure)
        DetailSection("Monetization Strategy", plan.monetizationStrategy)
        DetailSection("Go-to-Market Plan", plan.goToMarketPlan)
        ListDetailSection("Suggested Tools", plan.suggestedTools)
        ListDetailSection("Suggested Tech Stack", plan.techStack)
    }
}

@Composable
private fun DetailSection(title: String, content: String) {
    if (content.isNotBlank()) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Divider(modifier = Modifier.padding(vertical = 4.dp))
            Text(content, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun ListDetailSection(title: String, items: List<String>) {
    if (items.isNotEmpty()) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Divider(modifier = Modifier.padding(vertical = 4.dp))
            items.forEach { item ->
                Text("• $item", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}
