package com.biosprint.app.ui.screens.ai

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Supported voice recognition locales for SciSprint AI Tutor.
 */
enum class VoiceLocale(val tag: String, val shortLabel: String, val displayLabel: String) {
    ENGLISH("en-IN", "EN", "English"),
    HINDI("hi-IN", "HI", "हिंदी"),
    URDU("ur-PK", "UR", "اردو")
}

class VoiceInputController(
    private val context: Context,
    private val onResult: (String) -> Unit
) {
    var isListening by mutableStateOf(false)
        private set
    var partialText by mutableStateOf("")
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var recognizer: SpeechRecognizer? = null

    val isAvailable: Boolean
        get() = SpeechRecognizer.isRecognitionAvailable(context)

    fun clearError() {
        errorMessage = null
    }

    fun startListening(locale: VoiceLocale) {
        errorMessage = null
        partialText = ""
        if (!isAvailable) {
            errorMessage = "Voice input is not supported on this device."
            return
        }
        try {
            if (recognizer == null) {
                recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                    setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            isListening = true
                            errorMessage = null
                        }

                        override fun onBeginningOfSpeech() {}
                        override fun onRmsChanged(rmsdB: Float) {}
                        override fun onBufferReceived(buffer: ByteArray?) {}
                        override fun onEndOfSpeech() {
                            isListening = false
                        }

                        override fun onError(error: Int) {
                            isListening = false
                            errorMessage = when (error) {
                                SpeechRecognizer.ERROR_AUDIO -> "Audio recording error. Please try again."
                                SpeechRecognizer.ERROR_CLIENT -> null
                                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required for voice input."
                                SpeechRecognizer.ERROR_NETWORK,
                                SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network error during speech recognition."
                                SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch that. Please speak clearly and try again."
                                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Voice recognizer is busy. Wait a moment and retry."
                                SpeechRecognizer.ERROR_SERVER -> "Speech service unavailable. Try typing or retry."
                                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech heard. Tap the mic to try again."
                                else -> "Voice input failed. Please try again."
                            }
                        }

                        override fun onResults(results: Bundle?) {
                            isListening = false
                            partialText = ""
                            val text = results
                                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                                ?.firstOrNull()
                                ?.trim()
                                .orEmpty()
                            if (text.isNotEmpty()) {
                                onResult(text)
                            } else {
                                errorMessage = "No text recognized. Please try again."
                            }
                        }

                        override fun onPartialResults(partialResults: Bundle?) {
                            val text = partialResults
                                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                                ?.firstOrNull()
                                ?.trim()
                                .orEmpty()
                            if (text.isNotEmpty()) {
                                partialText = text
                            }
                        }

                        override fun onEvent(eventType: Int, params: Bundle?) {}
                    })
                }
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale.tag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, locale.tag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            isListening = true
            recognizer?.startListening(intent)
        } catch (e: Exception) {
            isListening = false
            errorMessage = "Could not start voice input on this device."
        }
    }

    fun stopListening() {
        try {
            recognizer?.stopListening()
        } catch (e: Exception) {
            Log.w("SciSprintVoice", "stopListening failed: ${e.javaClass.simpleName}")
        } finally {
            isListening = false
        }
    }

    fun cancel() {
        try {
            recognizer?.cancel()
        } catch (e: Exception) {
            Log.w("SciSprintVoice", "cancel failed: ${e.javaClass.simpleName}")
        } finally {
            isListening = false
            partialText = ""
        }
    }

    fun release() {
        try {
            recognizer?.cancel()
            recognizer?.destroy()
        } catch (e: Exception) {
            Log.w("SciSprintVoice", "release failed: ${e.javaClass.simpleName}")
        } finally {
            recognizer = null
            isListening = false
            partialText = ""
        }
    }
}

@Composable
fun rememberVoiceInputController(
    context: Context,
    onResult: (String) -> Unit
): VoiceInputController {
    val controller = remember(context) { VoiceInputController(context.applicationContext, onResult) }
    DisposableEffect(controller) {
        onDispose { controller.release() }
    }
    return controller
}
