package com.flashcards.util

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Build
import android.os.Environment
import android.os.Process
import android.os.SystemClock
import android.provider.MediaStore
import android.util.Log
import android.view.Choreographer
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.Executors

/**
 * Measurement log of the debug build (materials/call_for_improvements.md 8.5). Does nothing unless the app is debuggable, so
 * staging and release never write it. Lines "time<TAB>version<TAB>metric<TAB>value<TAB>detail" are appended to
 * Downloads/flashcards-metrics-yyyyMMdd-HHmmss.tsv (one file per start of the app) (Android 10+, MediaStore, no permission). Before Android 10 the file goes
 * to the app's own external files folder (Android/data/<package>/files), to keep the permission out of the manifest.
 */
object Metrics {
    private var app: Context? = null
    private var version = ""
    private var fileName = ""
    private val queue = ConcurrentLinkedQueue<String>()
    private val io = Executors.newSingleThreadExecutor()
    private var firstCardLogged = false

    // A frame that takes longer than 24 ms (about 1.5 vsync periods) counts as slow.
    private var tracking = false
    private var lastFrameNs = 0L
    private var frames = 0
    private var slow = 0
    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (lastFrameNs != 0L) {
                frames++
                if (frameTimeNanos - lastFrameNs > 24_000_000L) slow++
            }
            lastFrameNs = frameTimeNanos
            if (frames >= FRAMES_PER_LINE) logFrames()
            if (tracking) Choreographer.getInstance().postFrameCallback(this)
        }
    }

    fun init(context: Context) {
        val name = runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty()
        // Debug builds and the staging build (release speed, for the phone tests; never the published one) write the log.
        if ((context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) == 0 && !name.endsWith("-staging")) return
        app = context.applicationContext
        fileName = "flashcards-metrics-${SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())}.tsv"
        version = runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty()
        log("session_start", sinceStart(), "ms from the process start to Activity.onCreate; ${Build.MANUFACTURER} ${Build.MODEL} sdk${Build.VERSION.SDK_INT}")
    }

    /** A debug or staging build (phone tests; never the published one): the test helpers may work. */
    fun isTestBuild(context: Context): Boolean {
        val name = runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty()
        return (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0 || name.endsWith("-staging")
    }

    /** Which build runs (package, version, debuggable, ABI): the first lines of every log say what was tested. */
    fun logBuild(context: Context) {
        val info = runCatching { context.packageManager.getPackageInfo(context.packageName, 0) }.getOrNull()
        val debuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        @Suppress("DEPRECATION")
        log("build_info", info?.versionCode ?: 0, "${context.packageName} ${info?.versionName} debuggable=$debuggable abi=${Build.SUPPORTED_ABIS.firstOrNull()}")
    }

    /** Writes before returning (the process is about to die): the single io thread has written everything queued before when the empty task is done. */
    fun logNow(name: String, value: Number, detail: String = "") {
        if (app == null) return
        log(name, value, detail)
        runCatching { io.submit {}.get(2, java.util.concurrent.TimeUnit.SECONDS) }
    }

    /** Milliseconds since the process started. */
    fun sinceStart(): Long = SystemClock.elapsedRealtime() - Process.getStartElapsedRealtime()

    private var firstDrawLogged = false

    /** The first frame drawn after the app is ready (the first composition is done and on the screen). */
    fun firstDraw() {
        if (app == null || firstDrawLogged) return
        firstDrawLogged = true
        log("first_draw_ms", sinceStart(), "process start to the first frame of the screen")
    }

    fun firstCard() {
        if (app == null || firstCardLogged) return
        firstCardLogged = true
        log("first_card_ms", sinceStart(), "process start to the first card chosen")
    }

    fun log(name: String, value: Number, detail: String = "") {
        if (app == null) return
        val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(Date())
        queue.add("$time\t$version\t$name\t$value\t$detail\n")
        io.execute {
            val text = buildString { while (true) append(queue.poll() ?: break) }
            if (text.isNotEmpty()) write(text)
        }
    }

    inline fun <T> time(name: String, detail: String = "", block: () -> T): T {
        val start = System.nanoTime()
        try {
            return block()
        } finally {
            log(name, (System.nanoTime() - start) / 1000 / 1000.0, detail)
        }
    }

    fun startFrames() {
        if (app == null || tracking) return
        tracking = true
        lastFrameNs = 0
        frames = 0
        slow = 0
        Choreographer.getInstance().postFrameCallback(frameCallback)
    }

    fun stopFrames() {
        if (!tracking) return
        tracking = false
        logFrames()
    }

    private fun logFrames() {
        if (frames > 0) log("slow_frames_pct", 100.0 * slow / frames, "frames=$frames slow=$slow over 24 ms")
        frames = 0
        slow = 0
    }

    private fun write(text: String) {
        val context = app ?: return
        try {
            val name = fileName
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val downloads = MediaStore.Downloads.EXTERNAL_CONTENT_URI
                // Only files this installation created are found; after a reinstall MediaStore makes "name (1).tsv".
                val uri = resolver.query(
                    downloads, arrayOf(MediaStore.Downloads._ID),
                    "${MediaStore.Downloads.DISPLAY_NAME}=? AND ${MediaStore.Downloads.RELATIVE_PATH} LIKE ?",
                    arrayOf(name, "Download/%"), null,
                )?.use { if (it.moveToFirst()) ContentUris.withAppendedId(downloads, it.getLong(0)) else null }
                    ?: resolver.insert(
                        downloads,
                        ContentValues().apply {
                            put(MediaStore.Downloads.DISPLAY_NAME, name)
                            put(MediaStore.Downloads.MIME_TYPE, "text/tab-separated-values")
                            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                        },
                    ) ?: return
                resolver.openOutputStream(uri, "wa")?.use { it.write(text.toByteArray()) }
            } else {
                File(context.getExternalFilesDir(null), name).appendText(text)
            }
        } catch (e: Exception) {
            Log.w("Metrics", "Writing the measurement log failed", e)
        }
    }

    private const val FRAMES_PER_LINE = 600 // about 10 s at 60 fps
}
