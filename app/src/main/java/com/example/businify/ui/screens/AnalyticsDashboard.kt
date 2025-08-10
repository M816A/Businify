package com.example.businify.ui.screens

import android.graphics.Color
import android.graphics.Typeface
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.businify.data.repository.PlanCreationDataPoint
import com.example.businify.ui.components.CircularScore
import com.example.businify.ui.components.PlanCard
import com.example.businify.viewmodel.AnalyticsViewModel
import com.example.businify.viewmodel.AnalyticsViewModelFactory
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsDashboard(
    navController: NavController,
    analyticsViewModel: AnalyticsViewModel = viewModel(factory = AnalyticsViewModelFactory())
) {
    val uiState by analyticsViewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Analytics Dashboard") })
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                DashboardCard(title = "Average Feasibility Score") {
                    CircularScore(score = uiState.averageScore.toInt(), size = 120.dp)
                }

                DashboardCard(title = "Idea Creation Trend") {
                    LineChartComposable(data = uiState.planTrend)
                }

                DashboardCard(title = "Top 3 Plans") {
                    if (uiState.topPlans.isEmpty()) {
                        Text("No scored plans yet.")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.topPlans.forEach { plan ->
                                PlanCard(plan = plan, onClick = { navController.navigate("plan_detail/${plan.planId}") })
                            }
                        }
                    }
                }

                DashboardCard(title = "Most Common Industries") {
                    if (uiState.commonIndustries.isEmpty()) {
                        Text("No industries specified yet.")
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.commonIndustries.forEach { industry ->
                                SuggestionChip(onClick = {}, label = { Text(industry) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardCard(title: String, content: @Composable () -> Unit) {
    Column {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
fun LineChartComposable(data: List<PlanCreationDataPoint>) {
    val context = LocalContext.current
    val chartColor = MaterialTheme.colorScheme.primary.hashCode()

    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        factory = { ctx ->
            LineChart(ctx).apply {
                description.isEnabled = false
                legend.isEnabled = false

                xAxis.position = XAxis.XAxisPosition.BOTTOM
                xAxis.setDrawGridLines(false)
                xAxis.textColor = chartColor
                xAxis.typeface = Typeface.DEFAULT_BOLD
                xAxis.valueFormatter = object : ValueFormatter() {
                    private val dateFormat = SimpleDateFormat("MMM d", Locale.getDefault())
                    override fun getFormattedValue(value: Float): String {
                        return dateFormat.format(Date(value.toLong()))
                    }
                }

                axisLeft.setDrawGridLines(false)
                axisLeft.textColor = chartColor
                axisLeft.typeface = Typeface.DEFAULT_BOLD
                axisLeft.axisMinimum = 0f

                axisRight.isEnabled = false
            }
        },
        update = { chart ->
            val entries = data.map { Entry(it.timestamp.toFloat(), it.count.toFloat()) }
            val dataSet = LineDataSet(entries, "Plans").apply {
                color = chartColor
                valueTextColor = chartColor
                setCircleColor(chartColor)
                circleHoleColor = chartColor
                setDrawCircleHole(false)
                lineWidth = 2f
                valueTextSize = 10f
                valueTypeface = Typeface.DEFAULT_BOLD
            }
            chart.data = LineData(dataSet)
            chart.invalidate()
        }
    )
}
