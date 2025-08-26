package com.fit2081.fit2081_ngutrienluan34347860_a1.genAI

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fit2081.fit2081_ngutrienluan34347860_a1.BuildConfig
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.AuthManager
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.nutri_coach_tips.NutriCoachTips
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.nutri_coach_tips.NutriCoachTipsRepository
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GenAIViewModel(private val context: Context) : ViewModel() {

    /**
     * Mutable state flow to hold the current UI state.
     * Initially set to `UiState.Initial`.
     */
    private val _uiState: MutableStateFlow<UIState> =
        MutableStateFlow(UIState.Initial)

    /**
     * Publicly exposed immutable state flow for observing the UI state.
     */
    val uiState: StateFlow<UIState> =
        _uiState.asStateFlow()
    val userId = AuthManager.getUserId() ?: ""
    private val nutriCoachTipsRepository = NutriCoachTipsRepository(context)
    private val _allTips = MutableStateFlow<List<NutriCoachTips>>(emptyList())
    val allTips: StateFlow<List<NutriCoachTips>> = _allTips.asStateFlow()


    /**
     * Instance of the GenerativeModel used to generate content.
     * The model is initialized with a specific model name and API key.
     */
    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.0-flash",
        apiKey = BuildConfig.GEN_AI_API_KEY
    )

    /**
     * Sends a prompt to the generative AI model and updates the UI state
     * based on the response.
     *
     * @param prompt The input text prompt to be sent to the generative model.
     */

    fun sendPrompt(
        prompt: String,
        saveToDatabase: Boolean = true
    ) {
        // Set the UI state to Loading before making the API call.
        _uiState.value = UIState.Loading

        // Launch a coroutine in the IO dispatcher to perform the API call.
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Generate content using the generative model.
                val response = generativeModel.generateContent(
                    content {
                        text(prompt) // Set the input text for the model.
                    }
                )
                // Update the UI state with the generated content if successful.
                response.text?.let { outputContent ->
                    _uiState.value = UIState.Success(outputContent)
                    if (saveToDatabase) {
                        val tip = NutriCoachTips(
                            formID = userId, // or use actual formID if you have one
                            tip = outputContent,
                        )
                        nutriCoachTipsRepository.insertTip(tip)
                    }
                }
            } catch (e: Exception) {
                // Update the UI state with an error message if an exception occurs.
                _uiState.value = UIState.Error(e.localizedMessage ?: "")
            }
        }
    }

    fun loadAllTips() = viewModelScope.launch {
        _allTips.value = nutriCoachTipsRepository.getTips(userId) // ← Add this in the repo (Step 2)
    }

    class GenAIViewModelFactory(context: Context) : ViewModelProvider.Factory {
        private val context = context.applicationContext
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            GenAIViewModel(context) as T
    }

}

