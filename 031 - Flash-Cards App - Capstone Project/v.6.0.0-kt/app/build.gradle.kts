plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

/**
 * Builds the app's card packs from the source chunks src/dictionaries/chunks/<name>/NNN.tsv.
 * Source lines: no header, tab separated, 5 columns per year (Weight, Word_1, Part_1, Word_2, Part_2);
 * 000 holds the rarest words, the highest number the most popular ones.
 * Output: assets dict/<name>/000.tsv (most popular) ... with PART_SIZE lines "word<TAB>n<TAB>translation<TAB>n",
 * and dict/<name>.pos: every part of speech once; n is its line number there.
 * Identical cards of different years appear once; a word with several different cards gets a '*'.
 * The weight only defines the source order, so equal weights never merge different words.
 */
abstract class SplitDictionariesTask : DefaultTask() {
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val sourceDir: DirectoryProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun split() {
        val out = outputDir.get().asFile.apply { deleteRecursively(); mkdirs() }
        val dirs = sourceDir.get().asFile.listFiles { f -> f.isDirectory }.orEmpty().sorted()
        require(dirs.isNotEmpty()) { "No dictionary chunks in ${sourceDir.get().asFile}" }
        dirs.forEach { source ->
            val cards = LinkedHashSet<List<String>>() // word, part, translation, part
            source.listFiles { f -> f.extension == "tsv" }!!.sortedDescending().forEach { chunk ->
                chunk.readLines(Charsets.UTF_8).asReversed().filter { it.isNotBlank() }.forEach { line ->
                    val columns = line.split('\t').map { it.trim() }
                    require(columns.size % 5 == 0) { "${source.name}/${chunk.name}: ${columns.size} columns, expected 5 per year" }
                    columns.chunked(5).filter { it[1].isNotEmpty() && it[3].isNotEmpty() && !isSlur(it[1], it[3]) }
                        .forEach { cards.add(it.subList(1, 5)) }
                }
            }
            require(cards.isNotEmpty()) { "${source.name}: no cards" }
            val perWord = cards.groupingBy { it[0] }.eachCount()
            val speechParts = LinkedHashMap<String, Int>()
            fun number(text: String) = speechParts.getOrPut(text) { speechParts.size }
            val lines = cards.map { (word, part, translation, translationPart) ->
                val mark = if (perWord.getValue(word) > 1) "*" else ""
                "$word$mark\t${number(part)}\t$translation\t${number(translationPart)}"
            }
            val dir = File(out, "dict/${source.name}").apply { mkdirs() }
            lines.chunked(PART_SIZE).forEachIndexed { part, pack ->
                File(dir, "%03d.tsv".format(part)).writeText(pack.joinToString("\n"), Charsets.UTF_8)
            }
            File(out, "dict/${source.name}.pos").writeText(speechParts.keys.joinToString("\n"), Charsets.UTF_8)
            logger.lifecycle("Dictionary ${source.name}: ${lines.size} cards -> ${(lines.size + PART_SIZE - 1) / PART_SIZE} packs, ${lines.count { "*\t" in it }} marked *")
        }
    }

    /** Slurs are left out of the app (user decision, 3 Dec 2026); the source chunks stay unchanged. */
    private fun isSlur(word: String, translation: String) =
        word.lowercase() in SLUR_WORDS || translation.lowercase() in SLUR_TRANSLATIONS

    companion object {
        val SLUR_WORDS = setOf("chink", "fag", "faggot", "kike", "nigga", "niggaz", "nigger", "niggers", "retard")
        val SLUR_TRANSLATIONS = setOf("ниггер", "ниггеры", "пидор", "педик")
        const val PART_SIZE = 500 // keep in sync with Constants.PART_SIZE in the app
    }
}

val splitDictionaries = tasks.register<SplitDictionariesTask>("splitDictionaries") {
    sourceDir.set(layout.projectDirectory.dir("src/dictionaries/chunks"))
}

androidComponents {
    onVariants { variant ->
        variant.sources.assets?.addGeneratedSourceDirectory(splitDictionaries, SplitDictionariesTask::outputDir)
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

    // Async Logic: Coroutines
    implementation(libs.kotlinx.coroutines.android)

    // Splash Screen
    implementation(libs.androidx.core.splashscreen)

    // Material Components for XML themes
    implementation(libs.google.android.material)

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
