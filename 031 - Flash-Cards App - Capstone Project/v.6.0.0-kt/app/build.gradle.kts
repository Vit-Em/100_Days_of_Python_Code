plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

/**
 * Splits every dictionary CSV in src/dictionaries into numbered chunks of PART_SIZE words:
 * assets dict/<csv name>/000.tsv, 001.tsv, ... Each chunk is a slice of the table without the header row:
 * every column of every table, tab separated. The app reads Word_1 and Word_2 (columns 2 and 4).
 *
 * Note for developers: the CSVs are sorted by weight, lowest first, and chunks are numbered from the top of the file.
 * So 000 holds the rarest words, the highest number the most popular ones (it may hold fewer than PART_SIZE).
 * The app starts with the highest number and moves down, keeping 3 chunks (max 1500 words) per dictionary in memory.
 * This is meant to ease updates with additional popular words: rows appended at the bottom fill the last chunk and
 * open new numbers, existing chunks and saved progress (word index = chunk * PART_SIZE + line) stay valid.
 * Rows inserted anywhere else shift all following words and invalidate saved progress.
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
        sourceDir.get().asFile.listFiles { f -> f.extension == "csv" }!!.sorted().forEach { csv ->
            val lines = csv.readLines(Charsets.UTF_8)
            val header = fields(lines.first())
            val w1 = header.indexOf("Word_1")
            val w2 = header.indexOf("Word_2")
            require(w1 == 1 && w2 == 3) { "${csv.name}: must start with Weight,Word_1,Part_1,Word_2" } // see parsePart
            val rows = lines.drop(1).map(::fields)
                .filter { it.size == header.size && it[w1].isNotBlank() && it[w2].isNotBlank() }
                .map { row -> row.joinToString("\t", transform = ::clean) }
            val dir = File(out, "dict/${csv.nameWithoutExtension}").apply { mkdirs() }
            rows.chunked(PART_SIZE).forEachIndexed { part, chunk ->
                File(dir, "%03d.tsv".format(part)).writeText(chunk.joinToString("\n"), Charsets.UTF_8)
            }
            logger.lifecycle("Dictionary ${csv.name}: ${rows.size} words -> ${(rows.size + PART_SIZE - 1) / PART_SIZE} parts")
        }
    }

    /** One CSV line; supports "quoted, fields" and "" escapes. */
    private fun fields(line: String): List<String> {
        val result = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> { sb.append('"'); i++ }
                c == '"' -> inQuotes = !inQuotes
                c == ',' && !inQuotes -> { result.add(sb.toString().trim()); sb.clear() }
                else -> sb.append(c)
            }
            i++
        }
        result.add(sb.toString().trim())
        return result
    }

    private fun clean(s: String) = s.replace('\t', ' ').replace('\n', ' ').trim()

    companion object {
        const val PART_SIZE = 500 // keep in sync with Constants.PART_SIZE in the app
    }
}

val splitDictionaries = tasks.register<SplitDictionariesTask>("splitDictionaries") {
    sourceDir.set(layout.projectDirectory.dir("src/dictionaries"))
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
        versionCode = 600 // raise with every Play upload
        versionName = "6.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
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
