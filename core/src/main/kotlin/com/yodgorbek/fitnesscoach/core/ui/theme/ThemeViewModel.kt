package com.yodgorbek.fitnesscoach.core.ui.theme

import androidx.lifecycle.ViewModel
import com.yodgorbek.fitnesscoach.core.ui.theme.AuraType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ThemeViewModel : ViewModel() {
    private val _currentAura = MutableStateFlow(AuraType.PURE_BLACK)
    val currentAura: StateFlow<AuraType> = _currentAura.asStateFlow()

    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    fun updateAura(aura: AuraType) {
        _currentAura.value = aura
        // Automatically switch to dark mode for Onyx/Black auras
        if (aura == AuraType.PURE_BLACK) {
            _isDarkMode.value = true
        }
    }

    fun toggleDarkMode(isDark: Boolean) {
        _isDarkMode.value = isDark
    }
}
