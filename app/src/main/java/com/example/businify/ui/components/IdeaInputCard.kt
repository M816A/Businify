package com.example.businify.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdeaInputCard(
    modifier: Modifier = Modifier,
    isLoading: Boolean,
    onGenerateClick: (idea: String, capital: String, industry: String, targetMarket: String, style: String, platform: String) -> Unit
) {
    var idea by remember { mutableStateOf("") }
    var industry by remember { mutableStateOf("") }
    var targetMarket by remember { mutableStateOf("") }

    val capitalOptions = listOf("No capital", "< $100", "$100 - $1,000", "$1,000 - $10,000", "$10,000+")
    var selectedCapital by remember { mutableStateOf(capitalOptions[0]) }

    val styleOptions = listOf("Formal", "Casual", "Enthusiastic", "Professional")
    var selectedStyle by remember { mutableStateOf(styleOptions[0]) }

    val platformOptions = listOf("Mobile App", "Website", "E-commerce Shop", "Physical Store", "Service-based")
    var selectedPlatform by remember { mutableStateOf(platformOptions[0]) }

    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Let's build your business", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = idea,
                onValueChange = { idea = it },
                label = { Text("What's your core business idea?") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                isError = idea.isBlank() && isLoading // A bit of validation feedback
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = industry, onValueChange = { industry = it }, label = { Text("Industry") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = targetMarket, onValueChange = { targetMarket = it }, label = { Text("Target Market") }, modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Dropdown for Capital
            SimpleDropdown(label = "Capital Range", options = capitalOptions, selectedOption = selectedCapital, onOptionSelected = { selectedCapital = it })
            Spacer(modifier = Modifier.height(8.dp))

            // Dropdown for Style
            SimpleDropdown(label = "Tone of Voice", options = styleOptions, selectedOption = selectedStyle, onOptionSelected = { selectedStyle = it })
            Spacer(modifier = Modifier.height(8.dp))

            // Dropdown for Platform
            SimpleDropdown(label = "Primary Platform", options = platformOptions, selectedOption = selectedPlatform, onOptionSelected = { selectedPlatform = it })

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    onGenerateClick(idea, selectedCapital, industry, targetMarket, selectedStyle, selectedPlatform)
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                enabled = !isLoading
            ) {
                Text("Generate Plan", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimpleDropdown(
    label: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedOption,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            colors = TextFieldDefaults.outlinedTextFieldColors()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
