package com.fit2081.fit2081_ngutrienluan34347860_a1

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.AuthManager
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.patients.PatientViewModel
import com.fit2081.fit2081_ngutrienluan34347860_a1.ui.theme.FIT2081_NguTrienLuan34347860_A1Theme
import java.io.BufferedReader
import java.io.InputStreamReader

class Insight : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val viewModel = ViewModelProvider(
            this@Insight,
            PatientViewModel.PatientViewModelFactory(this@Insight)
        )[PatientViewModel::class.java]
        val userId = AuthManager.getUserId() ?: ""
        viewModel.getPatientById(userId)
        setContent {
            DetailsInformation(viewModel)
        }
    }
}

@Composable
fun DetailsInformation(viewModel: PatientViewModel){
    val patient by viewModel.patient.collectAsState()
    val context = LocalContext.current

    val labels = listOf(
        "Total Score",
        "Vegetables", "Fruits", "Grains & Cereals", "Whole Grains",
        "Meat & Alternatives", "Dairy", "Water", "Saturated Fats", "Unsaturated Fats",
        "Sodium", "Sugar", "Alcohol", "Discretionary Foods"
    )

    val maxScores = listOf(
        100,
        10, 10, 5, 5,
        10, 10, 5 ,5, 5,
        10, 10, 5, 10
    )

    val scoreList = patient?.patientScore ?: emptyList()

    val shareScores = buildString {
        append("My Food Score Summary:\n")
        labels.zip(scoreList.zip(maxScores)).forEach { (label, scores) ->
            val (score, max) = scores
            append("$label: $score/$max\n")
        }
    }
    Scaffold(
        bottomBar = {
            AppBottomBar(currentContext = context)
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(12.dp)
        ) {
            item {
                Text(
                    text = "Insight: Food Score",
                    fontSize = 24.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    textAlign = TextAlign.Center
                )
            }

            items(labels.zip(scoreList.zip(maxScores))) { (label, scores) ->
                val (scoreStr, max) = scores
                val score = scoreStr.toFloatOrNull() ?: 0f
                val progress = (score / max).coerceIn(0f, 1f)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(label, fontSize = 16.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)
                        Text("$scoreStr/$max", fontSize = 16.sp)
                    }

                    androidx.compose.material3.LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        color = androidx.compose.ui.graphics.Color(0xFF6A1B9A),
                        trackColor = androidx.compose.ui.graphics.Color.LightGray
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Button(onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareScores)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share your score via"))
                    }, colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(0xFF4CAF50))) {
                        Text("Share My Score")
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Button(onClick = {
                        val intent = Intent(context, AICoach::class.java)
                        context.startActivity(intent)
                    }, colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(0xFF4CAF50))) {
                        Text("Improve my Diet")
                    }
                }
            }
        }
    }
}