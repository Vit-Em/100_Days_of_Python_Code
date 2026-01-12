package com.flashcards.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.flashcards.data.repository.SettingsRepository
import com.flashcards.util.DictionaryLoader
import com.flashcards.util.LocalizationManager

/**
 * Factory for creating FlashcardViewModel with its dependencies.
 * This follows the official Android recommendation for ViewModel instantiation.
 */
class FlashcardViewModelFactory(
    private val dictionaryLoader: DictionaryLoader,
    private val settingsRepository: SettingsRepository,
    private val localizationManager: LocalizationManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FlashcardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FlashcardViewModel(dictionaryLoader, settingsRepository, localizationManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
