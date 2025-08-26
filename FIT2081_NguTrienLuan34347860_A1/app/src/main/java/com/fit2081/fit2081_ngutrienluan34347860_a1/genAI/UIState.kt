package com.fit2081.fit2081_ngutrienluan34347860_a1.genAI

sealed interface UIState {
    object Initial : UIState
    object Loading: UIState

    data class Success(val outputText: String) : UIState
    data class Error(val errorMessage: String): UIState
}