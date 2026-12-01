package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SeedData
import com.example.model.DemoScenario
import com.example.ui.JobFlowViewModel
import com.example.ui.components.IOSButton
import com.example.ui.components.IOSInsetGroup
import com.example.ui.components.IOSTextButton
import com.example.ui.theme.*

@Composable
fun DemoGuideScreen(
    viewModel: JobFlowViewModel,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Header Group
            IOSInsetGroup(
                header = "Executive Summary",
                footer = "MOST JobFlow redesigns SME printing processes into a single unified digital record."
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "MOST JobFlow Evaluation",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Text(
                        text = "Proof-of-concept testing 6 core Malaysian SME printing scenarios with automatic rule quoting, intake duplicate screening, approval locks, and payment gates.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = IOSTextSecondaryLight,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    )
                }
            }
        }

        item {
            Text(
                text = "EVALUATION SCENARIOS",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = IOSTextSecondaryLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp
                ),
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }

        items(SeedData.demoScenarios, key = { it.id }) { scenario ->
            IOSScenarioCard(
                scenario = scenario,
                onLoad = { viewModel.loadScenario(scenario) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            IOSButton(
                text = "Reset All 13 Test Orders & State",
                onClick = { viewModel.resetDemoData() },
                isDestructive = true,
                modifier = Modifier.testTag("reset_demo_data_guide_button")
            )
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
private fun IOSScenarioCard(
    scenario: DemoScenario,
    onLoad: () -> Unit
) {
    IOSInsetGroup(header = scenario.id) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = scenario.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = scenario.recommendedRole.shortName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = IOSBlue,
                        fontSize = 11.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = scenario.subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = IOSTextSecondaryLight,
                    fontSize = 13.sp
                )
            )

            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "Steps to Test:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    scenario.instructions.forEachIndexed { i, step ->
                        Text(
                            text = "${i + 1}. $step",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = IOSTextSecondaryLight,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            IOSButton(
                text = "Load Scenario (${scenario.recommendedRole.shortName})",
                onClick = onLoad,
                modifier = Modifier.testTag("load_scenario_${scenario.id.lowercase()}")
            )
        }
    }
}
