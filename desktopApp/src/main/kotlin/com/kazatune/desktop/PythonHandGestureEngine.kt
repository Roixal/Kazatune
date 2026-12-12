package com.kazatune.desktop

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.jetbrains.skia.Image
import java.io.File
import java.util.Base64
import java.util.concurrent.TimeUnit

class PythonHandGestureEngine : HandGestureEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val json = Json
    private val mutableEvents = MutableSharedFlow<HandGestureEvent>(extraBufferCapacity = 8)
    private val mutablePreviewFrame = MutableStateFlow<ImageBitmap?>(null)
    private val mutablePointer = MutableStateFlow<HandPointer?>(null)
    private val mutableIsRunning = MutableStateFlow(false)
    private val mutableError = MutableStateFlow<String?>(null)

    override val events = mutableEvents.asSharedFlow()
    override val previewFrame = mutablePreviewFrame.asStateFlow()
    override val pointer = mutablePointer.asStateFlow()
    override val isRunning = mutableIsRunning.asStateFlow()
    override val error = mutableError.asStateFlow()

    private var process: Process? = null
    private var outputJob: Job? = null

    override suspend fun start() {
        if (process?.isAlive == true) return
        mutableError.value = null
        mutableIsRunning.value = false

        val worker = extractWorker()
        val python = findPython()
        val cameraIndex = System.getProperty("skim.gesture.cameraIndex", "0")
        val startedProcess =
            ProcessBuilder(python, worker.absolutePath, "--camera-index", cameraIndex)
                .redirectError(ProcessBuilder.Redirect.INHERIT)
                .start()
        process = startedProcess
        outputJob = scope.launch { readWorkerOutput(startedProcess) }
    }

    override suspend fun stop() {
        val runningProcess = process
        process = null
        if (runningProcess != null && runningProcess.isAlive) {
            runningProcess.destroy()
            withContext(Dispatchers.IO) {
                if (!runningProcess.waitFor(2, TimeUnit.SECONDS)) {
                    runningProcess.destroyForcibly()
                    runningProcess.waitFor()
                }
            }
        }
        outputJob?.cancelAndJoin()
        outputJob = null
        mutableIsRunning.value = false
        mutablePreviewFrame.value = null
        mutablePointer.value = null
    }

    private suspend fun readWorkerOutput(workerProcess: Process) {
        try {
            workerProcess.inputStream.bufferedReader().useLines { lines ->
                lines.forEach { line -> consumeMessage(line) }
            }
            if (workerProcess.exitValue() != 0 && process === workerProcess) {
                mutableIsRunning.value = false
                if (mutableError.value == null) {
                    mutableError.value = "Gesture worker exited with code ${workerProcess.exitValue()}."
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (process === workerProcess) {
                mutableIsRunning.value = false
                mutableError.value = e.message ?: "Could not read the gesture worker output."
            }
        }
    }

    private fun consumeMessage(line: String) {
        val message =
            try {
                json.parseToJsonElement(line).jsonObject
            } catch (e: Exception) {
                mutableError.value = "Invalid gesture worker message: ${e.message ?: "malformed JSON"}"
                return
            }
        when (message["type"]?.jsonPrimitive?.contentOrNull) {
            "status" -> {
                if (message["status"]?.jsonPrimitive?.contentOrNull == "ready") {
                    mutableIsRunning.value = true
                    mutableError.value = null
                }
            }
            "error" -> {
                mutableIsRunning.value = false
                mutableError.value = message["message"]?.jsonPrimitive?.contentOrNull ?: "Gesture worker failed."
            }
            "pointer" -> {
                val visible = message["visible"]?.jsonPrimitive?.contentOrNull?.toBooleanStrictOrNull() ?: false
                mutablePointer.value =
                    if (visible) {
                        HandPointer(
                            x = message["x"]?.jsonPrimitive?.floatOrNull ?: 0.5f,
                            y = message["y"]?.jsonPrimitive?.floatOrNull ?: 0.5f,
                        )
                    } else {
                        null
                    }
            }
            "gesture" -> {
                val sign =
                    message["sign"]?.jsonPrimitive?.contentOrNull?.let { value ->
                        runCatching { HandSign.valueOf(value) }.getOrNull()
                    } ?: return
                mutableEvents.tryEmit(
                    HandGestureEvent(
                        sign = sign,
                        confidence = message["confidence"]?.jsonPrimitive?.floatOrNull ?: 0f,
                        normalizedX = message["x"]?.jsonPrimitive?.floatOrNull,
                        normalizedY = message["y"]?.jsonPrimitive?.floatOrNull,
                    ),
                )
            }
            "frame" -> {
                val encoded = message["jpeg"]?.jsonPrimitive?.contentOrNull ?: return
                val bytes =
                    try {
                        Base64.getDecoder().decode(encoded)
                    } catch (e: IllegalArgumentException) {
                        mutableError.value = "Gesture worker sent an invalid camera frame."
                        return
                    }
                val image = Image.makeFromEncoded(bytes)
                mutablePreviewFrame.value = image.toComposeImageBitmap()
                image.close()
            }
            else -> Unit
        }
    }

    private fun extractWorker(): File {
        val directory = File(System.getProperty("user.home"), ".skim/gesture")
        if (!directory.isDirectory && !directory.mkdirs() && !directory.isDirectory) {
            error("Could not create gesture worker directory: ${directory.absolutePath}")
        }
        val worker = File(directory, "gesture_worker.py")
        val resource = javaClass.getResourceAsStream("/gesture/gesture_worker.py")
            ?: error("Gesture worker resource is missing from this desktop build.")
        resource.use { input -> worker.outputStream().use(input::copyTo) }
        return worker
    }

    private fun findPython(): String {
        System.getenv("SKIM_GESTURE_PYTHON")?.takeIf(String::isNotBlank)?.let { return it }
        val isWindows = System.getProperty("os.name").lowercase().contains("win")
        val home = System.getProperty("user.home")
        val candidates =
            if (isWindows) {
                listOf("$home/.skim/venv/Scripts/python.exe")
            } else {
                listOf(
                    "$home/.skim/venv/bin/python",
                    "/opt/homebrew/bin/python3.12",
                    "/usr/local/bin/python3.12",
                    "/opt/homebrew/bin/python3",
                    "/usr/local/bin/python3",
                )
            }
        candidates.firstOrNull { File(it).canExecute() }?.let { return it }
        return if (isWindows) "python" else "python3"
    }
}
