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
 * local.properties. Without either, the 150-cards sample in src/dictionaries/sample_db is used: debug and staging
 * work with it, release does not build (see the check below).
 */
val dataDir: String? = System.getenv("FLASHCARDS_DATA")
    ?: rootProject.file("local.properties").takeIf { it.exists() }
        ?.let { file -> Properties().apply { file.inputStream().use(::load) }.getProperty("flashcards.data") }
val dictionariesDir: File = dataDir?.let { File(it, "v.6/db") } ?: file("src/dictionaries/sample_db")
val usesSampleDictionaries = dataDir == null
require(File(dictionariesDir, "databases/dictionaries.db").exists()) {
    "dictionaries.db not found in $dictionariesDir (check FLASHCARDS_DATA / flashcards.data in local.properties)"
}

// The version of the database file, of Room and of DictionaryLoader must be the same. A change of the content without a new
// version would leave an app that is updated over an old install with the old copy of the file (rule in CLAUDE.md).
run {
    fun number(path: String, regex: String): Int = Regex(regex).find(file(path).readText())?.groupValues?.get(1)?.toInt()
        ?: throw GradleException("$path: no version number found")
    val room = number("src/main/java/com/flashcards/data/db/DictionaryDb.kt", "version = (\\d+),")
    val loader = number("src/main/java/com/flashcards/util/DictionaryLoader.kt", "DB_VERSION = (\\d+)")
    val header = ByteArray(64).also { bytes -> File(dictionariesDir, "databases/dictionaries.db").inputStream().use { it.read(bytes) } }
    val inFile = ByteBuffer.wrap(header, 60, 4).int // user_version: bytes 60..63 of an SQLite file
    check(room == loader && room == inFile) {
        "Database version mismatch: Room $room, DictionaryLoader $loader, $dictionariesDir/databases/dictionaries.db $inFile. " +
            "Raise them together (CLAUDE.md, dictionary numbers) and rebuild the database with build_db.py."
    }
}

// A release with the sample would ship 150 cards per dictionary.
gradle.taskGraph.whenReady {
    val release = allTasks.firstOrNull {
        it.project == project && it.name.endsWith("Release") &&
            (it.name.startsWith("assemble") || it.name.startsWith("bundle") || it.name.startsWith("package"))
    }
    if (usesSampleDictionaries && release != null) {
        throw GradleException("Dictionaries are not connected: set FLASHCARDS_DATA or flashcards.data in local.properties (${release.path}).")
    }
}

android {
    namespace = "com.flashcards.mobile"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.flashcards.mobile"
        minSdk = 24
        targetSdk = 36
        versionCode = 602 // raise with every Play upload
        versionName = "6.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    sourceSets {
        getByName("main").assets.srcDir(dictionariesDir)
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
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
    implementation(libs.play.age.signals) // profanity switch: age range from Google Play (plan A31)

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
