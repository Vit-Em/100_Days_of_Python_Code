package com.flashcards.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.flashcards.data.repository.SettingsRepository
import com.flashcards.util.DictionaryLoader
import com.flashcards.util.LevelSystem
import com.flashcards.util.LocalizationManager
import com.flashcards.util.ProgressStore

/**
 * Factory for creating FlashcardViewModel with its dependencies.
 */
class FlashcardViewModelFactory(
    private val dictionaryLoader: DictionaryLoader,
    private val settingsRepository: SettingsRepository,
    private val progressStore: ProgressStore,
    private val localizationManager: LocalizationManager,
    private val levelSystem: LevelSystem,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FlashcardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FlashcardViewModel(dictionaryLoader, settingsRepository, progressStore, localizationManager, levelSystem) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
