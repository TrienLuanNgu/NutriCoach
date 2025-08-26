package com.fit2081.fit2081_ngutrienluan34347860_a1

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.AuthManager
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.patients.PatientViewModel
import java.io.BufferedReader
import java.io.InputStreamReader

class Dashboard : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel = ViewModelProvider(
                this@Dashboard,
                PatientViewModel.PatientViewModelFactory(this@Dashboard)
            )[PatientViewModel::class.java]
            HomeScreen(viewModel)
        }
    }
}

@Composable
fun AppBottomBar(currentContext: Context) {
    BottomAppBar(modifier = Modifier.height(60.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton(onClick = {
                if (currentContext !is Dashboard) {
                    val intent = Intent(currentContext, Dashboard::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP) // optional: avoids stacking
                    currentContext.startActivity(intent)
                }
            }) {
                Icon(Icons.Filled.Home, contentDescription = "Go Home")
            }

            IconButton(onClick = {
                if (currentContext !is Insight) {
                    val intent = Intent(currentContext, Insight::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    currentContext.startActivity(intent)
                }
            }) {
                Icon(Icons.Filled.Search, contentDescription = "Insights")
            }

            IconButton(onClick = {
                if (currentContext !is AICoach) {
                    val intent = Intent(currentContext, AICoach::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    currentContext.startActivity(intent)
                }
            }) {
                Icon(Icons.Filled.Build, contentDescription = "NutriCoach")
            }

            IconButton(onClick = {
                if (currentContext !is Setting) {
                    val intent = Intent(currentContext, Setting::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    currentContext.startActivity(intent)
                }
            }) {
                Icon(Icons.Filled.Settings, contentDescription = "Setting")
            }
        }
    }
}


@Composable
fun HomeScreen(viewModel: PatientViewModel) {
    val context = LocalContext.current
    val userId = AuthManager.getUserId() ?: ""
    val patient by viewModel.patient.collectAsState()
    val totalScore = patient?.patientScore?.firstOrNull()?.toFloatOrNull()
    LaunchedEffect(userId) {
        if (userId.isNotBlank()) {
            viewModel.getPatientById(userId)
        }
    }

    Scaffold(
        bottomBar = {
            AppBottomBar(currentContext = context)
        },

        ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Text(
                        text = "Hello, ",
                        fontSize = 24.sp
                    )
                    if (patient != null) {
                        Text(
                            text = patient!!.patientName,
                            fontSize = 24.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        )
                    }
                    Text(
                        text = "!",
                        fontSize = 24.sp
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "You already filled in your Food Intake Questionnaire, but you can change details here.",
                        modifier = Modifier.weight(1f),
                        fontSize = 16.sp
                    )
                    Button(
                        onClick = {
                            context.startActivity(Intent(context, Questionaire::class.java))
                        },
                        modifier = Modifier.padding(start = 16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = androidx.compose.ui.graphics.Color(0xFF4CAF50)
                        )
                    ) {
                        Text("Edit")
                    }
                }
            }
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.foodcircle),
                        contentDescription = "Food Circle",
                        modifier = Modifier.size(200.dp)
                    )
                }
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "My Score",
                            fontSize = 18.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        )
                        Text(
                            text = "View my score details",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            modifier = Modifier.clickable {
                                context.startActivity(Intent(context, Insight::class.java))
                            }
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {

                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Your Food Quality Score is ",
                                fontSize = 16.sp,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            )
                        }
                        Text(
                            text = if (totalScore != null) "${totalScore}/100" else "N/A",
                            fontSize = 16.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        )
                    }
                }
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp)
                ) {
                    Text(
                        text = "What is the Food Quality Score?",
                        fontSize = 18.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Text(
                        text = "Your Food Quality Score provides a snapshot of how well your eating patterns align with established food guidelines, helping you identify both strengths and opportunities for improvement in your diet.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Text(
                        text = "This personalized measurement considers various food groups including vegetables, fruits, whole grains, and proteins to give you practical insights for making healthier food choices.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}