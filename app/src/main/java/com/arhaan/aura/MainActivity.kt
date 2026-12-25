package com.arhaan.aura

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.util.Locale

private val Background = Color(0xFF080D19)
private val Cyan = Color(0xFF68DDF5)
private val Violet = Color(0xFF9B8CFF)
private val TextMain = Color(0xFFF2F6FF)
private val TextMuted = Color(0xFF9AA9C2)

class MainActivity : ComponentActivity() {
    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        setContent { AuraExperience() }
    }
}

@Composable
private fun AuraExperience() {
    val context = LocalContext.current
    var listening by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Tap the microphone and speak") }
    var visibleText by remember { mutableStateOf<String?>(null) }
    var permissionGranted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
    }
    var speechRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionGranted = granted
        if (granted) status = "Microphone ready. Tap to speak."
        else status = "Microphone permission is needed for voice input."
    }

    DisposableEffect(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
        } else {
            status = "Speech recognition is not available on this device."
        }
        tts = TextToSpeech(context) { result ->
            if (result == TextToSpeech.SUCCESS) tts?.language = Locale.getDefault()
        }
        onDispose {
            speechRecognizer?.destroy()
            speechRecognizer = null
            tts?.stop()
            tts?.shutdown()
            tts = null
        }
    }

    fun beginListening() {
        if (!permissionGranted) {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            return
        }
        val recognizer = speechRecognizer
        if (recognizer == null) {
            status = "Speech recognition is unavailable."
            return
        }
        visibleText = null
        status = "Listening…"
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to AURA")
        }
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { listening = true; status = "I'm listening…" }
            override fun onBeginningOfSpeech() { listening = true }
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { listening = false; status = "Processing your voice…" }
            override fun onError(error: Int) {
                listening = false
                status = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "I couldn't catch that. Try again."
                    SpeechRecognizer.ERROR_RE短 -> "Speech input ended. Try again."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required."
                    else -> "Voice input stopped. Tap the microphone to retry."
                }
            }
            override fun onResults(results: Bundle?) {
                listening = false
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (spoken.isBlank()) {
                    status = "I couldn't catch that. Try again."
                    return
                }
                val wantsText = listOf("show text", "display text", "show on screen", "write it on screen", "show the result").any {
                    spoken.lowercase(Locale.ROOT).contains(it)
                }
                visibleText = if (wantsText) spoken else null
                status = if (wantsText) "Voice recognised • Text display requested" else "Voice recognised"
                val reply = "I heard you. My AI connection is not set up yet, so I can't answer that properly."
                tts?.speak(reply, TextToSpeech.QUEUE_FLUSH, null, "aura-not-connected")
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        recognizer.startListening(intent)
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Cyan, background = Background, surface = Color(0xFF121B2D))) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.radialGradient(listOf(Color(0xFF182B4B), Background), center = Offset(0.5f, 0.38f), radius = 1100f)
            ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                Modifier.fillMaxSize().padding(horizontal = 36.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text("A U R A", color = TextMain, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 7.sp)
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    RobotCharacter(listening = listening, modifier = Modifier.size(width = 300.dp, height = 250.dp))
                    Text(if (listening) "LISTENING" else "HERE WITH YOU", color = Cyan, fontSize = 10.sp, letterSpacing = 3.sp, fontWeight = FontWeight.SemiBold)
                    Text(status, color = TextMuted, fontSize = 13.sp, textAlign = TextAlign.Center)
                    if (visibleText != null) {
                        Surface(
                            color = Color(0xCC17243A),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth(0.72f)
                        ) {
                            Text(visibleText.orEmpty(), color = TextMain, fontSize = 15.sp,
                                textAlign = TextAlign.Center, modifier = Modifier.padding(18.dp))
                        }
                    }
                }
                Button(
                    onClick = {
                        if (listening) {
                            speechRecognizer?.cancel()
                            listening = false
                            status = "Listening stopped"
                        } else beginListening()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = if (listening) Color(0xFF33415F) else Color(0xFF245B79)),
                    contentPadding = PaddingValues(horizontal = 28.dp, vertical = 17.dp)
                ) {
                    Icon(if (listening) Icons.Rounded.MicOff else Icons.Rounded.Mic, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text(if (listening) "Stop listening" else "Talk to AURA", fontSize = 14.sp)
                }
                Text("Tap to speak • Your microphone is not always on", color = TextMuted.copy(alpha = .7f), fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun RobotCharacter(listening: Boolean, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "robot")
    val floatY by transition.animateFloat(
        initialValue = -5f, targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "float"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.88f, targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(if (listening) 500 else 1500), RepeatMode.Reverse),
        label = "pulse"
    )
    Canvas(modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f + floatY
        val glowRadius = size.minDimension * .40f * if (listening) pulse else 1f
        drawCircle(Cyan.copy(alpha = if (listening) .12f else .06f), glowRadius, Offset(cx, cy))
        drawCircle(Violet.copy(alpha = .10f), glowRadius * .72f, Offset(cx, cy + 8f))
        val headW = size.width * .60f
        val headH = size.height * .58f
        val left = cx - headW / 2f
        val top = cy - headH / 2f
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF263F62), Color(0xFF101B31))),
            topLeft = Offset(left, top), size = Size(headW, headH),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(42f, 42f)
        )
        drawRoundRect(
            color = Cyan.copy(alpha = .55f), topLeft = Offset(left, top),
            size = Size(headW, headH), cornerRadius = androidx.compose.ui.geometry.CornerRadius(42f, 42f),
            style = Stroke(width = 3f)
        )
        val eyeY = top + headH * .43f
        val eyeOffset = headW * .20f
        val eyeRadius = if (listening) 11f * pulse else 10f
        drawCircle(Cyan, eyeRadius, Offset(cx - eyeOffset, eyeY))
        drawCircle(Cyan, eyeRadius, Offset(cx + eyeOffset, eyeY))
        drawCircle(Color.White.copy(alpha = .75f), 3f, Offset(cx - eyeOffset - 3f, eyeY - 3f))
        drawCircle(Color.White.copy(alpha = .75f), 3f, Offset(cx + eyeOffset - 3f, eyeY - 3f))
        if (listening) {
            drawRoundRect(
                color = Violet, topLeft = Offset(cx - 19f, top + headH * .70f),
                size = Size(38f, 5f * pulse), cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f)
            )
        } else {
            drawRoundRect(
                color = Cyan.copy(alpha = .8f), topLeft = Offset(cx - 13f, top + headH * .70f),
                size = Size(26f, 4f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f)
            )
        }
        drawRoundRect(
            color = Violet.copy(alpha = .8f),
            topLeft = Offset(cx - 7f, top - 17f), size = Size(14f, 22f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(7f, 7f)
        )
        drawCircle(Cyan, 7f, Offset(cx, top - 20f))
        drawRoundRect(
            color = Color(0xFF263F62),
            topLeft = Offset(cx - 62f, top + headH - 2f),
            size = Size(124f, 28f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f)
        )
        drawRoundRect(
            color = Cyan.copy(alpha = .5f),
            topLeft = Offset(cx - 62f, top + headH - 2f),
            size = Size(124f, 28f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f),
            style = Stroke(width = 2f)
        )
    }
}
