package com.fit2081.fit2081_ngutrienluan34347860_a1

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.patients.PatientViewModel
import com.fit2081.fit2081_ngutrienluan34347860_a1.genAI.GenAIViewModel
import com.fit2081.fit2081_ngutrienluan34347860_a1.genAI.UIState
import com.fit2081.fit2081_ngutrienluan34347860_a1.ui.theme.FIT2081_NguTrienLuan34347860_A1Theme

class ClinicalScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FIT2081_NguTrienLuan34347860_A1Theme {
                val context = LocalContext.current
                Scaffold(modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        AppBottomBar(currentContext = context)
                    }
                ) { innerPadding ->
                    val viewModel = ViewModelProvider(
                        this@ClinicalScreen,
                        PatientViewModel.PatientViewModelFactory(this@ClinicalScreen)
                    )[PatientViewModel::class.java]

                    val genAIViewModel = ViewModelProvider(
                        this@ClinicalScreen,
                        GenAIViewModel.GenAIViewModelFactory(this@ClinicalScreen)
                    )[GenAIViewModel::class.java]
                    ClinicalLoginScreen(modifier = Modifier.padding(innerPadding), viewModel, genAIViewModel)
                }
            }
        }
    }
}

@Composable
fun ClinicalLoginScreen(
    modifier: Modifier,
    viewModel: PatientViewModel,
    genAIViewModel: GenAIViewModel
) {
    var isClinicalUnlocked by remember { mutableStateOf(false) }
    var clinicalCode by remember { mutableStateOf("") }
    val context = LocalContext.current

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        if (isClinicalUnlocked) {
            AdminViewScreen(modifier = Modifier.padding(innerPadding), viewModel, genAIViewModel)
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Enter Clinical Code",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = clinicalCode,
                    onValueChange = { clinicalCode = it },
                    label = { Text("Admin Code") },
                    modifier = Modifier.fillMaxWidth(0.8f)
                )

                Button(
                    onClick = {
                        if (clinicalCode == "dollar-entry-apples") {
                            isClinicalUnlocked = true
                        } else {
                            Toast.makeText(context, "Incorrect code", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .padding(top = 24.dp)
                        .fillMaxWidth(0.8f)
                ) {
                    Text("Unlock Admin View")
                }
            }
        }
    }
}


@Composable
fun AdminViewScreen(
    modifier: Modifier = Modifier,
    viewModel: PatientViewModel,
    genAIViewModel: GenAIViewModel
) {
    val patients by viewModel.allPatients.collectAsState()
    val uiState by genAIViewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    val dataset = patients.joinToString(separator = "\n") { patient ->
        "Sex: ${patient.patientSex}, Scores: ${patient.patientScore}"
    }

    val prompt = """
        Below is a dataset of patients with their gender and their HEIFA scores.
        The 14 HEIFA scores are ordered as follows:
        HEIFA total score, Discretionary HEIFA score, Vegetables score, Fruit score, Grains and cereals score, 
        Wholegrains score, Meat and alternatives score, Dairy and alternatives score, Sodium score, Alcohol score, 
        Water score, Sugar score, Saturated Fat score, and Unsaturated Fat score.

        Dataset:
        $dataset

        Please analyze and summarize three key patterns or insights from this dataset, particularly focusing on gender differences and nutrition-related observations.
        And just need to include the answers
    """.trimIndent()

    val maleScores = patients.filter { it.patientSex == "Male" }
        .mapNotNull { it.patientScore.firstOrNull() }

    val femaleScores = patients.filter { it.patientSex == "Female" }
        .mapNotNull { it.patientScore.firstOrNull() }

    val avgMaleScore = maleScores.filterNotNull().map { it.toDouble() }.average()
    val avgFemaleScore = femaleScores.filterNotNull().map { it.toDouble() }.average()
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Clinician Dashboard",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        AverageScoreRow(label = "Average HEIFA (Male)", score = avgMaleScore)
        AverageScoreRow(label = "Average HEIFA (Female)", score = avgFemaleScore)
        Divider(modifier = Modifier.padding(vertical = 16.dp))
        Button(
            onClick = { genAIViewModel.sendPrompt(prompt, false) },
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .padding(vertical = 8.dp)
        ) {
            Text("🔍 Find Data Pattern")
        }
        Spacer(modifier = Modifier.height(16.dp))
        when (uiState) {
            is UIState.Loading -> {
                CircularProgressIndicator()
            }
            is UIState.Success -> {
                val output = (uiState as UIState.Success).outputText
                output.lines().filter { it.isNotBlank() }.forEach { line ->
                    InsightCard(text = line)
                }
            }
            is UIState.Error -> {
                InsightCard(text = "Error: ${(uiState as UIState.Error).errorMessage}", isError = true)
            }
            else -> {}
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun AverageScoreRow(label: String, score: Double) {
    OutlinedTextField(
        value = String.format("%.1f", score),
        onValueChange = {},
        label = { Text(label) },
        readOnly = true,
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .padding(vertical = 4.dp)
    )
}

@Composable
fun InsightCard(text: String, isError: Boolean = false) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Text(
            text = text,
            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(16.dp)
        )
    }
}