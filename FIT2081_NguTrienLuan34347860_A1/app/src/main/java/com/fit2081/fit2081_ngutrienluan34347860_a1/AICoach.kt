package com.fit2081.fit2081_ngutrienluan34347860_a1

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.AuthManager
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.FruitRepository
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.food_intakes.FoodIntakesViewModel
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.networks.ResponseModel
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.nutri_coach_tips.NutriCoachTips
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.nutri_coach_tips.NutriCoachTipsViewModel
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.patients.PatientViewModel
import com.fit2081.fit2081_ngutrienluan34347860_a1.genAI.GenAIViewModel
import com.fit2081.fit2081_ngutrienluan34347860_a1.genAI.UIState
import com.fit2081.fit2081_ngutrienluan34347860_a1.ui.theme.FIT2081_NguTrienLuan34347860_A1Theme
import kotlinx.coroutines.launch

class AICoach : ComponentActivity() {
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
                    val genAIViewModel = ViewModelProvider(
                        this@AICoach,
                        GenAIViewModel.GenAIViewModelFactory(this@AICoach)
                    )[GenAIViewModel::class.java]

                    val nutriCoachViewModel = ViewModelProvider(
                        this@AICoach,
                        NutriCoachTipsViewModel.NutriCoachTipsViewModelFactory(this@AICoach)
                    )[NutriCoachTipsViewModel::class.java]

                    val patientViewModel = ViewModelProvider(
                        this@AICoach,
                        PatientViewModel.PatientViewModelFactory(this@AICoach)
                    )[PatientViewModel::class.java]

                    val foodIntakeViewModel = ViewModelProvider(
                        this@AICoach,
                        FoodIntakesViewModel.FoodIntakesViewModelFactory(this@AICoach)
                    )[FoodIntakesViewModel::class.java]

                    val userId = AuthManager.getUserId() ?: ""
                    var isPerfect by remember { mutableStateOf<Boolean?>(null) }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            patientViewModel.isFruitScorePerfect(userId) { result ->
                                isPerfect = result
                            }
                            if (isPerfect == true) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Text(
                                        text = "🎉 Congrats $, your HEIFA Fruit Score is optimal!",
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.padding(bottom = 16.dp)
                                    )
                                    Card(
                                        modifier = Modifier
                                            .padding(16.dp)
                                            .size(220.dp),
                                        elevation = CardDefaults.cardElevation(8.dp),
                                        shape = MaterialTheme.shapes.medium
                                    ) {
                                        loadPicScreen(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(8.dp)
                                        )
                                    }
                                }
                            } else {
                                FruitInformation(modifier = Modifier.padding(innerPadding))

                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(androidx.compose.ui.graphics.Color.Gray.copy(alpha = 0.3f))
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            GenAIScreen(genAIViewModel, nutriCoachViewModel, patientViewModel, foodIntakeViewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FruitInformation(modifier: Modifier){
    val repository: FruitRepository = FruitRepository()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var fruitInfo by remember { mutableStateOf(ResponseModel()) }
    var fruitName by remember { mutableStateOf("") }

    Box(
        modifier = Modifier.fillMaxSize()
            .padding(12.dp),
        contentAlignment = Alignment.TopStart
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = fruitName,
                    onValueChange = { fruitName = it },
                    label = { Text("Fruit Name") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Text),
                    trailingIcon = {
                        IconButton (
                            onClick = {
                                coroutineScope.launch {
                                    try {
                                        val result = repository.getInfo(fruitName)
                                        if (result != null) {
                                            fruitInfo = result
                                        } else {
                                            Toast.makeText(context, "Fruit not found!", Toast.LENGTH_SHORT).show()
                                        }
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "API Error: ${e.message}", Toast.LENGTH_LONG).show()
                                        e.printStackTrace()
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search"
                            )
                        }
                    }
                )
            }
            fruitInfo?.let { info ->
                Spacer(modifier = Modifier.height(16.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                ) {
                    TableRow("Family", fruitInfo.family.ifBlank { "—" })
                    TableRow("Calories", if (fruitInfo.nutritions.calories == 0f) "—" else fruitInfo.nutritions.calories.toString())
                    TableRow("Fat", if (fruitInfo.nutritions.fat == 0f) "—" else fruitInfo.nutritions.fat.toString())
                    TableRow("Sugar", if (fruitInfo.nutritions.sugar == 0f) "—" else fruitInfo.nutritions.sugar.toString())
                    TableRow("Carbohydrates", if (fruitInfo.nutritions.carbohydrates == 0f) "—" else fruitInfo.nutritions.carbohydrates.toString())
                    TableRow("Protein", if (fruitInfo.nutritions.protein == 0f) "—" else fruitInfo.nutritions.protein.toString())
                }
            }
        }
    }
}

@Composable
fun TableRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .border(1.dp, androidx.compose.ui.graphics.Color.LightGray)
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            color = androidx.compose.ui.graphics.Color.Black
        )
        Text(
            text = ": $value",
            modifier = Modifier.weight(1f),
            color = androidx.compose.ui.graphics.Color.Black
        )
    }
}

@Composable
fun GenAIScreen(
    genAIViewModel: GenAIViewModel, nutriCoachViewModel: NutriCoachTipsViewModel,patientViewModel: PatientViewModel,
    foodIntakeViewModel: FoodIntakesViewModel
) {
    // String resources to be used as placeholders for prompt and result text fields
    val placeholderPrompt = stringResource(R.string.prompt_placeholder)
    // Placeholder text for the result area
    val placeholderResult = stringResource(R.string.results_placeholder)

    // State to hold user input prompt, persisted across configuration changes
    var prompt by rememberSaveable { mutableStateOf(placeholderPrompt) }

    // State to hold the result text to display, persisted across configuration changes
    var result by rememberSaveable { mutableStateOf(placeholderResult) }

    // Observe the UI state from the ViewModel as a state that triggers recomposition when changed
    val uiState by genAIViewModel.uiState.collectAsState()

    val userId = AuthManager.getUserId() ?: ""
    LaunchedEffect(userId) {
        if (userId.isNotBlank()) {
            patientViewModel.getPatientById(userId)
            foodIntakeViewModel.getAnswers(userId)
        }
    }

    val patient by patientViewModel.patient.collectAsState()
    val foodIntake by foodIntakeViewModel.answers

    var showDialog by remember { mutableStateOf(false) }
    val allUserTips by nutriCoachViewModel.allUserTips.collectAsState()


    /**
     * Root column that contains all UI elements arranged vertically
     */
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        /**
         * App title text component
         */
        Text(
            text = stringResource(R.string.app_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(16.dp)
        )

        /**
         * Row containing the prompt input field and submit button
         */
        Row(
            modifier = Modifier.padding(all = 16.dp)
        ) {
            /**
             * Button to submit the prompt to the AI model
             * Disabled when prompt is empty
             */
            Button(
                onClick = {
                    // Send the current prompt text to the ViewModel for processing
                    val patientInfo = if (patient != null) {
                        """
                        Patient Info:
                        Name: ${patient!!.patientName}
                        Gender: ${patient!!.patientSex}
                        HEIFA Scores: ${patient!!.patientScore}, each of the numbers in the list are 
                        scores for HEIFA total score, Discretionary HEIFA score, Vegetables HEIFA score,
                        Fruit HEIFA score, Grains and cereals HEIFA score, Wholegrains HEIFA score,
                        Meat and alternatives HEIFA score, Dairy and alternatives HEIFA score,
                        Sodium HEIFA score, Alcohol HEIFA score, Water HEIFA score,
                        Sugar HEIFA score, Saturated Fat HEIFA score and Unsaturated Fat HEIFA score (respectively order)
                        """.trimIndent()
                    } else ""

                    val foodIntakeInfo = if (foodIntake != null) {
                        """
                        Food Intake Results:
                        Food Categories (Food that ${patient!!.patientName} eats): ${foodIntake!!.foodCategories}
                        ${patient!!.patientName} Persona: ${foodIntake!!.persona}
                        ${patient!!.patientName} Sleep Time: ${foodIntake!!.timeSleep}
                        ${patient!!.patientName} Wakeup Time: ${foodIntake!!.timeWakeUp}
                        ${patient!!.patientName} Eat Biggest Meal Time: ${foodIntake!!.timeBiggestMeal}
                        """.trimIndent()
                    } else ""
                    val fullPrompt = """
                        $patientInfo
                        $foodIntakeInfo
                        Based on the information above, please give a personalized nutritional tip or a fun food tip. 
                        Just give ${patient!!.patientName} the message, no need to anything else! Thank you
                        """.trimIndent()
                    genAIViewModel.sendPrompt(fullPrompt, true)
                },
                enabled = prompt.isNotEmpty(),
                modifier = Modifier
                    .align(Alignment.CenterVertically)
            ) {
                Text(text = stringResource(R.string.action_go))
            }
            Spacer(modifier = Modifier.width(8.dp))

            Button(onClick = {
                nutriCoachViewModel.loadTipsForCurrentUser()
                showDialog = true
            }) {
                Text("View All Tips")
            }
        }

        /**
         * Conditional UI rendering based on the current UI state
         */
        if (uiState is UIState.Loading) {
            // Display loading indicator when content is being generated
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        } else {
            // Initialize text color with default value
            var textColor = MaterialTheme.colorScheme.onSurface

            // Handle error state
            if (uiState is UIState.Error) {
                // Use error color for error messages
                textColor = MaterialTheme.colorScheme.error
                // Update result with the error message
                result = (uiState as UIState.Error).errorMessage
            }

            // Handle success state
            else if (uiState is UIState.Success) {
                textColor = MaterialTheme.colorScheme.onSurface
                val outputText = (uiState as UIState.Success).outputText
                result = outputText

                NutriCoachTips(formID = userId, tip = outputText)

            }

            val scrollState = rememberScrollState()

            /**
             * Text component to display either the AI-generated content or error messages
             * Supports scrolling for long content
             */
            Text(
                text = result,
                textAlign = TextAlign.Start,
                color = textColor,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(16.dp)
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            )
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Your NutriCoach Tips") },
            text = {
                if (allUserTips.isEmpty()) {
                    Text("No tips available.")
                } else {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(8.dp)
                    ) {
                        allUserTips.forEachIndexed { index, tip ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                shape = MaterialTheme.shapes.medium,
                                elevation = CardDefaults.cardElevation(4.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = "Tip #${index + 1}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = tip.tip,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun loadPicScreen(modifier: Modifier = Modifier) {
    val imageUrl = "https://picsum.photos/200"
    var isLoading by remember { mutableStateOf(true) }
    Box(
        modifier = modifier
            .size(200.dp),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = "Random Pic",
            modifier = Modifier.fillMaxSize(),
            onState = {
                isLoading = when (it) {
                    is AsyncImagePainter.State.Loading -> true
                    is AsyncImagePainter.State.Success -> false
                    is AsyncImagePainter.State.Error -> false
                    else -> false
                }
            }
        )
        if (isLoading) {
            CircularProgressIndicator()
        }
    }
}