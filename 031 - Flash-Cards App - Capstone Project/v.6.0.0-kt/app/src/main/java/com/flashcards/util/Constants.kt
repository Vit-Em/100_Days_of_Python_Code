package com.flashcards.util

object Constants {
    const val APP_TITLE = "Flash Cards v6.0.0-kt"

    // Data Source URLs (Restored from v.0.6.0)
    const val URL_OXFORD = "https://raw.githubusercontent.com/Vit-Em/100_Days_of_Python_Code/main/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.0.5.0/data/5k_Oxford_eng_words.csv"
    const val URL_ANC = "https://raw.githubusercontent.com/Vit-Em/100_Days_of_Python_Code/main/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.0.5.0/data/150k_ANC_eng_words_couted.csv"
    const val URL_DEU = "https://raw.githubusercontent.com/Vit-Em/100_Days_of_Python_Code/main/031%20-%20Flash-Cards%20App%20-%20Capstone%20Project/v.0.5.0/data/Words_deu-rus_v1.csv"

    const val CHUNK_SIZE = 20000 // 20KB Packets
    const val TIMEOUT_SECONDS = 15L

    // Logic Constants
    const val REACTION_TIME_THRESHOLD_SEC = 30.0
    const val WEIGHT_MIN = 0.1
    const val WEIGHT_MAX = 5.0
    const val WEIGHT_DECREASE_FACTOR = 0.8
    const val WEIGHT_INCREASE_FACTOR = 1.5

    // Default Settings
    const val DEFAULT_WEIGHTED_RANDOM = true
    const val DEFAULT_AUTO_FLIP = false
    const val DEFAULT_FLIP_RATE = 5 // seconds
    const val DEFAULT_CACHE_ENABLED = true
}