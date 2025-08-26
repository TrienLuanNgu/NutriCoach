package com.fit2081.fit2081_ngutrienluan34347860_a1.databases.nutri_coach_tips

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fit2081.fit2081_ngutrienluan34347860_a1.databases.AuthManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class NutriCoachTipsViewModel(private val context: Context) : ViewModel() {
    private val nutriCoachTipsRepository: NutriCoachTipsRepository = NutriCoachTipsRepository(context)
    private val _allUserTips = MutableStateFlow<List<NutriCoachTips>>(emptyList())
    val allUserTips: StateFlow<List<NutriCoachTips>> = _allUserTips

    fun insertTip(tips: NutriCoachTips) = viewModelScope.launch {
        nutriCoachTipsRepository.insertTip(tips)
    }

    fun getTips(formID: String) = viewModelScope.launch {
        nutriCoachTipsRepository.getTips(formID)
    }

    fun loadTipsForCurrentUser() = viewModelScope.launch {
        val userId = AuthManager.getUserId() ?: ""
        try {
            val tips = nutriCoachTipsRepository.getTips(userId)
            _allUserTips.value = tips
        } catch (e: Exception) {
            _allUserTips.value = emptyList() // fallback
            e.printStackTrace()
        }
    }


    class NutriCoachTipsViewModelFactory(context: Context) : ViewModelProvider.Factory {
        private val context = context.applicationContext
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            NutriCoachTipsViewModel(context) as T
    }
}