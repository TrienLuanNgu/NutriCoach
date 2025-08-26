package com.fit2081.fit2081_ngutrienluan34347860_a1

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.AuthManager
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.food_intakes.FoodIntakesViewModel
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.patients.PatientViewModel
import com.fit2081.fit2081_ngutrienluan34347860_a1.ui.theme.FIT2081_NguTrienLuan34347860_A1Theme

class LoginScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedPref = getSharedPreferences("user_info", Context.MODE_PRIVATE)
        val loggedIn = sharedPref.getBoolean("LOGGED_IN", false)
        val userId = AuthManager.getUserId() ?: ""
        if (loggedIn) {
            AuthManager.login(userId, this)
            startActivity(Intent(this, Dashboard::class.java))
            finish()
            return
        }
        enableEdgeToEdge()
        setContent {
            FIT2081_NguTrienLuan34347860_A1Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val viewModel = ViewModelProvider(
                        this@LoginScreen,
                        PatientViewModel.PatientViewModelFactory(this@LoginScreen)
                    )[PatientViewModel::class.java]

                    val foodIntakeviewModel = ViewModelProvider(
                        this@LoginScreen,
                        FoodIntakesViewModel.FoodIntakesViewModelFactory(this@LoginScreen)
                    )[FoodIntakesViewModel::class.java]

                    LoginScreenUI(
                        modifier = Modifier.padding(innerPadding),
                        viewModel = viewModel,
                        foodIntakeviewModel
                    )
                }
            }
        }
    }
}

@Composable
fun LoginScreenUI(modifier: Modifier = Modifier, viewModel: PatientViewModel, foodIntakeViewModel: FoodIntakesViewModel) {
    val context = LocalContext.current
    val patients by viewModel.allPatients.collectAsState(initial = emptyList())
    val userIds = patients.map { it.patientID }
    var userId by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.nutritrack_logo),
                contentDescription = "App Logo",
                modifier = Modifier.size(200.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            UserCredentialInput(
                selectedUserId = userId,
                onUserIdChange = { userId = it },
                password = password,
                onPasswordChange = { password = it },
                userIds = userIds
            )

            Spacer(modifier = Modifier.height(24.dp))
            LoginButton(userId = userId, password = password, context = context, viewModel = viewModel, foodIntakeViewModel)
            Spacer(modifier = Modifier.height(12.dp))
            RegisterButton(context = context)
        }
    }
}

@Composable
fun LoginButton(userId: String, password: String, context: Context, viewModel: PatientViewModel, foodIntakeViewModel: FoodIntakesViewModel) {
    Button(
        onClick = {
            viewModel.checkUserCredentials(userId, password) { isValid ->
                if (isValid) {

                    AuthManager.login(userId, context)
                    foodIntakeViewModel.getAnswers(userId)
                    Handler(Looper.getMainLooper()).postDelayed({
                        val existing = foodIntakeViewModel.answers.value
                        if (existing != null) {
                            context.startActivity(Intent(context, Dashboard::class.java))
                        } else {
                            context.startActivity(Intent(context, Questionaire::class.java))
                        }
                    }, 300)
                } else {
                    Toast.makeText(context, "Incorrect Credentials", Toast.LENGTH_LONG).show()
                }
            }
        },
        colors = ButtonDefaults.buttonColors(
            containerColor = androidx.compose.ui.graphics.Color(0xFF4CAF50)
        )
    ) {
        Text("Login")
    }
}

@Composable
fun RegisterButton(context: Context) {
    Button(
        onClick = {
            context.startActivity(Intent(context, SignUpScreen::class.java))
        },
        colors = ButtonDefaults.buttonColors(
            containerColor = androidx.compose.ui.graphics.Color(0xFF2196F3)
        )
    ) {
        Text("Register")
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserCredentialInput(
    selectedUserId: String,
    onUserIdChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    userIds: List<String>
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedUserId,
            onValueChange = {},
            readOnly = true,
            label = { Text("My ID (Provided by your Clinician)") },
            trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            userIds.forEach { userId ->
                DropdownMenuItem(
                    text = { Text(userId, style = TextStyle(fontSize = 16.sp)) },
                    onClick = {
                        onUserIdChange(userId)
                        expanded = false
                    }
                )
            }
        }
    }
    Spacer(modifier = Modifier.height(16.dp))

    OutlinedTextField(
        value = password,
        onValueChange = onPasswordChange,
        label = { Text("Password") },
        visualTransformation = PasswordVisualTransformation(),
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Password)
    )
}

