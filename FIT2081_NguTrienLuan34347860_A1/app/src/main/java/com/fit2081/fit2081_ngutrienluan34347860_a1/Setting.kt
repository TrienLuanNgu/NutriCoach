package com.fit2081.fit2081_ngutrienluan34347860_a1

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.AuthManager
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.patients.PatientViewModel
import com.fit2081.fit2081_ngutrienluan34347860_a1.ui.theme.FIT2081_NguTrienLuan34347860_A1Theme

class Setting : ComponentActivity() {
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
                        this@Setting,
                        PatientViewModel.PatientViewModelFactory(this@Setting)
                    )[PatientViewModel::class.java]
                    val userId = AuthManager.getUserId() ?: ""
                    SettingUI(
                        modifier = Modifier.padding(innerPadding),
                        userId,
                        viewModel
                    )
                }
            }
        }
    }

    @Composable
    fun SettingUI(modifier: Modifier, userId: String, viewModel: PatientViewModel) {
        val context = LocalContext.current
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                item {
                    myAccountUI(modifier, context, viewModel)
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ClinicalLoginButton(context)
                        LogoutButton(context)
                    }
                }
            }
        }
    }

    @Composable
    fun LogoutButton(context: Context) {
        Button(
            onClick = {
                AuthManager.logout(context)

                context.startActivity(Intent(context, LoginScreen::class.java))
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = androidx.compose.ui.graphics.Color(0xFF4CAF50)
            )
        ) {
            Text("Log Out")
        }
    }

    @Composable
    fun myAccountUI(modifier: Modifier, context: Context, viewModel: PatientViewModel) {
        val userId = AuthManager.getUserId() ?: ""
        val patient by viewModel.patient.collectAsState()

        LaunchedEffect(userId) {
            if (userId.isNotBlank()) {
                viewModel.getPatientById(userId)
            }
        }
        Column(
            modifier = modifier
                .fillMaxWidth()
        ) {
            androidx.compose.material3.Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                elevation = CardDefaults.cardElevation(6.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "My Account",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    if (patient != null) {
                        LabeledText(label = "Name", value = patient!!.patientName)
                        Spacer(modifier = Modifier.height(12.dp))
                        LabeledText(label = "Phone", value = patient!!.patientPhoneNo)
                        Spacer(modifier = Modifier.height(12.dp))
                        LabeledText(label = "User ID", value = patient!!.patientID)
                    } else {
                        Text("Loading user data...", fontSize = 16.sp)
                    }
                }
            }
        }
    }


    @Composable
    fun LabeledText(label: String, value: String) {
        Column {
            Text(
                text = label.uppercase(),
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.labelMedium
            )
            Text(
                text = value,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }

    @Composable
    fun ClinicalLoginButton(context: Context) {
        Button(
            onClick = {
                context.startActivity(Intent(context, ClinicalScreen::class.java))
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = androidx.compose.ui.graphics.Color(0xFF1976D2)
            )
        ) {
            Text("Clinical Login")
        }
    }

}
