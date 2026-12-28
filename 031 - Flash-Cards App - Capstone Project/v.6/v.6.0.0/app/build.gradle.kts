import java.nio.ByteBuffer
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

/**
 * The dictionaries come as one ready database: <data>/v.6/db/databases/dictionaries.db (built by
 * dictionaries_and_tools/tools/v.6/build_db.py), shipped as the asset databases/dictionaries.db and opened by Room
 * with createFromAsset. <data> is, in this order: environment variable FLASHCARDS_DATA, flashcards.data in
 * local.properties. Without either, the open demo database demo_dictionaries/v.6/db of the repository (two folders up,
 * next to v.6/) is used: the one a clean clone, GitHub and F-Droid build. There is one copy of it, no copy inside app/.
 */
val dataDir: String? = System.getenv("FLASHCARDS_DATA")
    ?: rootProject.file("local.properties").takeIf { it.exists() }
        ?.let { file -> Properties().apply { file.inputStream().use(::load) }.getProperty("flashcards.data") }
val dictionariesDir: File = dataDir?.let { File(it, "v.6/db") } ?: rootProject.file("../../demo_dictionaries/v.6/db")
val usesSampleDictionaries = dataDir == null
require(File(dictionariesDir, "databases/dictionaries.db").exists()) {
    "dictionaries.db not found in $dictionariesDir (check FLASHCARDS_DATA / flashcards.data in local.properties)"
}

// The version of the database file, of Room and of DictionaryLoader must be the same. A change of the content without a new
// version would leave an app that is updated over an old install with the old copy of the file (see README, developer section).
run {
    fun number(path: String, regex: String): Int = Regex(regex).find(file(path).readText())?.groupValues?.get(1)?.toInt()
        ?: throw GradleException("$path: no version number found")
    val room = number("src/main/java/com/flashcards/data/db/DictionaryDb.kt", "version = (\\d+),")
    val loader = number("src/main/java/com/flashcards/util/DictionaryLoader.kt", "DB_VERSION = (\\d+)")
    val header = ByteArray(64).also { bytes -> File(dictionariesDir, "databases/dictionaries.db").inputStream().use { it.read(bytes) } }
    val inFile = ByteBuffer.wrap(header, 60, 4).int // user_version: bytes 60..63 of an SQLite file
    check(room == loader && room == inFile) {
        "Database version mismatch: Room $room, DictionaryLoader $loader, $dictionariesDir/databases/dictionaries.db $inFile. " +
            "Raise them together (README, developer section) and rebuild the database with build_db.py."
    }
}

// Without FLASHCARDS_DATA the build ships the open dictionaries.db that lives in the repository (demo_dictionaries/v.6/db):
// this is what a clean clone and F-Droid build. A private full database is linked with FLASHCARDS_DATA / flashcards.data.
if (usesSampleDictionaries) logger.warn("Dictionaries: the open database from demo_dictionaries/v.6/db is used (FLASHCARDS_DATA is not set).")

android {
    namespace = "com.flashcards.mobile"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.flashcards.mobile"
        minSdk = 24
        targetSdk = 36
        versionCode = 603 // raise with every Play upload
        versionName = "6.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    sourceSets {
        getByName("main").assets.srcDir(dictionariesDir)
    }

    // Own distribution (GitHub, Obtainium): keystore.properties in the project root (storeFile, storePassword, keyAlias,
    // keyPassword; never committed). Without the file (F-Droid, a clean clone) release stays unsigned.
    val keystoreFile = rootProject.file("keystore.properties")
    val keystore = Properties().apply { if (keystoreFile.exists()) keystoreFile.inputStream().use(::load) }
    signingConfigs {
        if (keystoreFile.exists()) create("release") {
            storeFile = file(keystore.getProperty("storeFile"))
            storePassword = keystore.getProperty("storePassword")
            keyAlias = keystore.getProperty("keyAlias")
            keyPassword = keystore.getProperty("keyPassword")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
        // Release-speed build for testing on a phone without the Play signing key.
        create("staging") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            versionNameSuffix = "-staging"
            matchingFallbacks += "release"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
    packagingOptions {
        resources {
            excludes += "META-INF/AL2.0"
            excludes += "META-INF/LGPL2.1"
        }
        jniLibs {
            useLegacyPackaging = true
        }
    }
}

dependencies {
    // Core Android & Compose
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.material.icons.extended)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.tooling.preview)

    // Settings Persistence: DataStore
    implementation(libs.datastore.preferences)

    // Dictionaries: Room over the prepackaged dictionaries.db
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Async Logic: Coroutines
    implementation(libs.kotlinx.coroutines.android)

    // Splash Screen
    implementation(libs.androidx.core.splashscreen)

    // Material Components for XML themes
    implementation(libs.google.android.material)

    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
