package com.fit2081.fit2081_ngutrienluan34347860_a1

import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.icu.util.Calendar
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.AuthManager
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.food_intakes.FoodIntakes
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.food_intakes.FoodIntakesViewModel
import com.fit2081.fit2081_ngutrienluan34347860_a1.ui.theme.FIT2081_NguTrienLuan34347860_A1Theme

class Questionaire : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FIT2081_NguTrienLuan34347860_A1Theme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = { TopAppBarExample() }
                ) { innerPadding ->
                    val viewModel = ViewModelProvider(
                        this@Questionaire,
                        FoodIntakesViewModel.FoodIntakesViewModelFactory(this@Questionaire)
                    )[FoodIntakesViewModel::class.java]
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        FoodQuiz(modifier = Modifier.fillMaxSize(), viewModel)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBarExample() {
    val onBackPressedDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

    CenterAlignedTopAppBar(
        title = {
            Text(
                "Food Intake Questions",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        navigationIcon = {
            IconButton(onClick = { onBackPressedDispatcher?.onBackPressed() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        },
        actions = {},
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        scrollBehavior = scrollBehavior
    )
}

@Composable
fun FoodQuiz(modifier: Modifier, viewModel: FoodIntakesViewModel) {
    var fruits by remember { mutableStateOf(false) }
    var vegetables by remember { mutableStateOf(false) }
    var grains by remember { mutableStateOf(false) }
    var redmeats by remember { mutableStateOf(false) }
    var seafood by remember { mutableStateOf(false) }
    var poultry by remember { mutableStateOf(false) }
    var fish by remember{ mutableStateOf(false) }
    var eggs by remember { mutableStateOf(false) }
    var nuts by remember{ mutableStateOf(false) }
    val selectedPersona = remember { mutableStateOf("") }

    val mTimeBiggestMeal = remember { mutableStateOf("Select Time") }
    val mTimeSleep = remember { mutableStateOf("Select Time") }
    val mTimeWakeUp = remember { mutableStateOf("Select Time") }

    val mTimePickerDialogBiggestMeal = TimePickerFun(mTimeBiggestMeal)
    val mTimePickerDialogSleep = TimePickerFun(mTimeSleep)
    val mTimePickerDialogWakeUp = TimePickerFun(mTimeWakeUp)

    val scrollState = rememberScrollState()
    val mContext = LocalContext.current
    val userId = AuthManager.getUserId() ?: ""

    LaunchedEffect(userId) {
        if (userId.isNotBlank()) {
            viewModel.loadAnswers(userId)
        }
    }

    val savedAnswers by viewModel.answers
    LaunchedEffect(savedAnswers) {
        savedAnswers?.let { answer ->
            fruits = "Fruits" in answer.foodCategories
            vegetables = "Vegetables" in answer.foodCategories
            grains = "Grains" in answer.foodCategories
            redmeats = "Red Meats" in answer.foodCategories
            seafood = "Seafood" in answer.foodCategories
            poultry = "Poultry" in answer.foodCategories
            fish = "Fish" in answer.foodCategories
            eggs = "Eggs" in answer.foodCategories
            nuts = "Nuts/Seeds" in answer.foodCategories

            mTimeBiggestMeal.value = answer.timeBiggestMeal
            mTimeSleep.value = answer.timeSleep
            mTimeWakeUp.value = answer.timeWakeUp
            selectedPersona.value = answer.persona
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
            .padding(5.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(scrollState)
                .fillMaxWidth()
                .padding(6.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Tick all the food categories you can eat",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(2.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                CheckboxWithLabel("Fruits", fruits) {fruits = it }
                CheckboxWithLabel("Vegetables", vegetables) {vegetables = it }
                CheckboxWithLabel("Grains", grains) {grains = it }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                CheckboxWithLabel("Red Meats", redmeats) {redmeats = it }
                CheckboxWithLabel("Seafood", seafood) {seafood = it }
                CheckboxWithLabel("Poultry", poultry) {poultry = it }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                CheckboxWithLabel("Fish", fish) {fish = it }
                CheckboxWithLabel("Eggs", eggs) {eggs = it }
                CheckboxWithLabel("Nuts/Seeds", nuts) {nuts = it }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Your Persona",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text("People can be broadly classified into 6 different types based on their eating preference." +
                    " Click on each button below to find out the different types, and select the type that best fits you!")
            Spacer(modifier = Modifier.height(12.dp))
            var textFieldValue by remember { mutableStateOf("")}

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 1.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ShowButtonAndModal(
                    onConfirm = { textFieldValue = it },
                    "Health Devotee",
                    "I’m passionate about healthy eating & health plays a big part in my life. " +
                            "I use social media to follow active lifestyle personalities or get new recipes/exercise ideas." +
                            " I may even buy superfoods or follow a particular type of diet. I like to think I am super healthy.",
                    "persona1"
                )
                ShowButtonAndModal(
                    onConfirm = { textFieldValue = it },
                    "Mindful Eater",
                    "I’m health-conscious and being healthy and eating healthy is important to me. " +
                            "Although health means different things to different people, I make conscious lifestyle decisions about eating based on what I believe healthy means. " +
                            "I look for new recipes and healthy eating information on social media.",
                    "persona2"
                )
                ShowButtonAndModal(
                    onConfirm = { textFieldValue = it },
                    "Wellness Striver",
                    "I aspire to be healthy (but struggle sometimes). Healthy eating is hard work! " +
                            "I’ve tried to improve my diet, but always find things that make it difficult to stick with the changes. " +
                            "Sometimes I notice recipe ideas or healthy eating hacks, and if it seems easy enough, I’ll give it a go.",
                    "persona3"
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 1.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ShowButtonAndModal(
                    onConfirm = { textFieldValue = it },
                    "Balance Seeker",
                    "I try and live a balanced lifestyle, and I think that all foods are okay in moderation. " +
                            "I shouldn’t have to feel guilty about eating a piece of cake now and again. " +
                            "I get all sorts of inspiration from social media like finding out about new restaurants, " +
                            "fun recipes and sometimes healthy eating tips.",
                    "persona4"
                )
                ShowButtonAndModal(
                    onConfirm = { textFieldValue = it },
                    "Health Procrastinator",
                    "I’m contemplating healthy eating but it’s not a priority for me right now. " +
                            "I know the basics about what it means to be healthy, but it doesn’t seem relevant to me right now. " +
                            "I have taken a few steps to be healthier but I am not motivated to make it a high priority because I have too many other things going on in my life.",
                    "persona5"
                )
                ShowButtonAndModal(
                    onConfirm = { textFieldValue = it },
                    "Food Carefree",
                    "I’m not bothered about healthy eating. I don’t really see the point and I don’t think about it. " +
                            "I don’t really notice healthy eating tips or recipes and I don’t care what I eat.",
                    "persona6"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Which persona fits you the best:",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            PersonaDropdownMenu(selectedPersona = selectedPersona) { persona ->
                selectedPersona.value = persona
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Answer these questions by choosing the time:",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row (modifier = Modifier.fillMaxWidth()
                                    .padding(vertical = 1.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column (
                    modifier = Modifier
                        .weight(1f)
                        .padding(2.dp)
                ){
                    Text("What time do you eat your biggest meal?")
                }
                Column (
                    modifier = Modifier
                        .weight(1f)
                        .padding(2.dp)
                ){
                    TimePickerButton(mTimeBiggestMeal, mTimePickerDialogBiggestMeal)
                }
            }
            Row (modifier = Modifier.fillMaxWidth()
                .padding(vertical = 1.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column (
                    modifier = Modifier
                        .weight(1f)
                        .padding(2.dp)
                ){
                    Text("What time do you go to sleep?")
                }
                Column (
                    modifier = Modifier
                        .weight(1f)
                        .padding(2.dp)
                ){
                    TimePickerButton(mTimeSleep, mTimePickerDialogSleep)
                }
            }

            Row (modifier = Modifier.fillMaxWidth()
                .padding(vertical = 1.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column (
                    modifier = Modifier
                        .weight(1f)
                        .padding(2.dp)
                ){
                    Text("What time do you wake up?")
                }
                Column (
                    modifier = Modifier
                        .weight(1f)
                        .padding(2.dp)
                ){
                    TimePickerButton(mTimeWakeUp, mTimePickerDialogWakeUp)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {

                Button(onClick = {
                        val foodCategories = mutableListOf<String>()
                        if (fruits) foodCategories.add("Fruits")
                        if (vegetables) foodCategories.add("Vegetables")
                        if (grains) foodCategories.add("Grains")
                        if (redmeats) foodCategories.add("Red Meats")
                        if (seafood) foodCategories.add("Seafood")
                        if (poultry) foodCategories.add("Poultry")
                        if (fish) foodCategories.add("Fish")
                        if (eggs) foodCategories.add("Eggs")
                        if (nuts) foodCategories.add("Nuts/Seeds")
                        if (userId.isNotBlank()) {
                            val intake = FoodIntakes(
                                formID = userId,
                                persona = selectedPersona.value,
                                timeBiggestMeal = mTimeBiggestMeal.value,
                                timeSleep = mTimeSleep.value,
                                timeWakeUp = mTimeWakeUp.value,
                                foodCategories = foodCategories
                            )

                            viewModel.updateAnswers(intake) { success ->
                                if (success) {
                                    Toast.makeText(mContext, "Saved!", Toast.LENGTH_SHORT).show()
                                    mContext.startActivity(Intent(mContext, Dashboard::class.java))
                                } else {
                                    Toast.makeText(mContext, "Error saving", Toast.LENGTH_SHORT).show()
                                }
                            }
                            mContext.startActivity(Intent(mContext, Dashboard::class.java))
                        } else {
                            Toast.makeText(mContext, "Error: No user ID found", Toast.LENGTH_SHORT).show()
                        }
                },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = androidx.compose.ui.graphics.Color(0xFF4CAF50)
                    )
                ) {
                    Text("Save")
                }
            }
        }
    }
}

@Composable
fun CheckboxWithLabel(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(1.dp)
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
        Text(text = label)
    }
}

@Composable
fun ShowButtonAndModal(onConfirm: (String) -> Unit, persona: (String), description: (String), persona_pic: (String)) {
    var showDialog by remember { mutableStateOf(false)}
    var textFieldValue by remember { mutableStateOf("")}

    Button(onClick = {showDialog = true},
        modifier = Modifier
            .padding(2.dp)
            .width(130.dp)
            .height(40.dp),
        shape = RoundedCornerShape(4.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = androidx.compose.ui.graphics.Color(0xFF4CAF50)
        )
    )
    {
        Text(
            persona,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
    if (showDialog) {
        AlertDialog(
            onDismissRequest = {showDialog = false},
            title = {Text(persona)},
            text = {
                Column (horizontalAlignment = Alignment.CenterHorizontally) {
                    val imageId = getImageId(persona_pic)
                    if (imageId != null) {
                        Image(
                            painter = painterResource(id = imageId),
                            contentDescription = persona,
                            modifier = Modifier.size(200.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(description)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    showDialog = false
                    onConfirm(textFieldValue)
                }) {
                    Text("Close")
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonaDropdownMenu(selectedPersona: MutableState<String>,
                        onPersonaSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    val personas = listOf(
        "Health Devotee",
        "Mindful Eater",
        "Wellness Striver",
        "Balance Seeker",
        "Health Procrastinator",
        "Food Carefree"
    )

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedPersona.value,
            onValueChange = {},
            readOnly = true,
            label = { Text("Persona") },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Dropdown Icon"
                )
            },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            personas.forEach { persona ->
                DropdownMenuItem(
                    text = { Text(persona) },
                    onClick = {
                        selectedPersona.value = persona
                        expanded = false
                        onPersonaSelected(persona)
                    }
                )
            }
        }
    }
}

@Composable
fun TimePickerFun(mTime: MutableState<String>): TimePickerDialog {
    val mContext = LocalContext.current
    val mCalendar = Calendar.getInstance()
    val mHour = mCalendar.get(Calendar.HOUR_OF_DAY)
    val mMinute = mCalendar.get(Calendar.MINUTE)

    mCalendar.time = Calendar.getInstance().time
    return TimePickerDialog(
        mContext,
        {
            _, mHour: Int, mMinute: Int ->
            mTime.value = String.format("$mHour:$mMinute")
        }, mHour, mMinute, false
    )
}

@Composable
fun TimePickerButton(mTime: MutableState<String>, mTimePickerDialog: TimePickerDialog) {

    Button(
        onClick = { mTimePickerDialog.show() },
        modifier = Modifier.padding(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = androidx.compose.ui.graphics.Color(0xFF4CAF50)
        )
    )
    {
        Text(mTime.value)
    }
}

@Composable
fun getImageId(imageName: String): Int? {
    val context = LocalContext.current
    val resourceId = context.resources.getIdentifier(imageName, "drawable", context.packageName)
    return if (resourceId != 0) resourceId else null
}