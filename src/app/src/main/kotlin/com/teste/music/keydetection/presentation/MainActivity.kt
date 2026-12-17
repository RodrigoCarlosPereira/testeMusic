package com.teste.music.keydetection.presentation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.teste.music.keydetection.application.AudioCapture
import com.teste.music.keydetection.application.RollingAudioKeyAnalyzer
import com.teste.music.keydetection.infrastructure.audio.AndroidAudioCapture

class MainActivity : ComponentActivity() {
    private val capture = AndroidAudioCapture()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val listening = mutableStateOf(false)
    private val message = mutableStateOf("Toque para começar a escutar")
    private val keyText = mutableStateOf("—")
    private val keyDetails = mutableStateOf("A tonalidade aparecerá durante a escuta")
    private val waveform = mutableStateOf(List(48) { index ->
        0.025f + 0.015f * kotlin.math.sin(index * 0.45).toFloat()
    })
    private var analyzer: RollingAudioKeyAnalyzer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var hasPermission by remember {
                mutableStateOf(
                    ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
                        PackageManager.PERMISSION_GRANTED,
                )
            }
            val permissionRequest = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission(),
            ) { granted ->
                hasPermission = granted
                if (granted) startCapture() else message.value = "Permita o microfone para analisar a música."
            }
            MaterialTheme {
                LiveKeyScreen(
                    listening = listening.value,
                    message = message.value,
                    keyText = keyText.value,
                    keyDetails = keyDetails.value,
                    waveform = waveform.value,
                    onToggle = {
                        if (listening.value) {
                            capture.stop()
                            analyzer?.close()
                            analyzer = null
                            listening.value = false
                            message.value = "Escuta pausada"
                        } else if (hasPermission) {
                            startCapture()
                        } else {
                            message.value = "O microfone será usado somente durante a análise."
                            permissionRequest.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                )
            }
        }
    }

    private fun startCapture() {
        message.value = "Aguardando sinal de áudio…"
        analyzer?.close()
        keyText.value = "—"
        keyDetails.value = "A tonalidade aparecerá durante a escuta"
        analyzer = RollingAudioKeyAnalyzer(
            sampleRateHz = AndroidAudioCapture.SAMPLE_RATE_HZ,
            onUpdate = { estimate ->
                mainHandler.post {
                    keyText.value = "${estimate.tonic} ${if (estimate.mode == "major") "maior" else "menor"}"
                    val profileStrength = (estimate.profileStrength * 100).toInt()
                    val consensus = estimate.consensus?.let { "Consenso ${(it * 100).toInt()}%" }
                        ?: "Acumulando análises"
                    keyDetails.value = "$consensus · ${if (estimate.stable) "estável" else "preliminar"} · força tonal $profileStrength%"
                }
            },
            onInsufficientSignal = {
                mainHandler.post {
                    keyText.value = "—"
                    keyDetails.value = "Sinal insuficiente para estimar o tom"
                }
            },
        )
        capture.start(object : AudioCapture.Listener {
            override fun onSamples(samples: FloatArray, sampleRateHz: Int) {
                analyzer?.append(samples)
                val levels = List(48) { bin ->
                    val start = bin * samples.size / 48
                    val end = ((bin + 1) * samples.size / 48).coerceAtLeast(start + 1)
                    var sum = 0f
                    var count = 0
                    for (index in start until end) {
                        sum += kotlin.math.abs(samples[index])
                        count++
                    }
                    if (count == 0) 0f else sum / count
                }
                mainHandler.post {
                    waveform.value = levels
                }
            }

            override fun onInterrupted(message: String) {
                mainHandler.post {
                    listening.value = false
                    this@MainActivity.message.value = message
                }
            }
        })
        listening.value = true
        message.value = "Analisando áudio ao redor"
    }

    override fun onStop() {
        capture.stop()
        analyzer?.close()
        analyzer = null
        listening.value = false
        if (isFinishing.not()) message.value = "Escuta encerrada ao sair do app."
        super.onStop()
    }
}

@Composable
private fun LiveKeyScreen(
    listening: Boolean,
    message: String,
    keyText: String,
    keyDetails: String,
    waveform: List<Float>,
    onToggle: () -> Unit,
) {
    val ink = Color(0xFF161616)
    val muted = Color(0xFF646464)
    val orange = Color(0xFFE76B1D)
    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFE8E8E8)) {
        Box(modifier = Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 24.dp), contentAlignment = Alignment.Center) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(34.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.78f)),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.9f)),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 26.dp, vertical = 30.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.size(10.dp).background(if (listening) orange else Color(0xFFB9B9B9), CircleShape))
                        Text("TOM AO VIVO", color = ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp)
                        Spacer(Modifier.weight(1f))
                        Text(if (listening) "ESCUTANDO" else "PRONTO", color = if (listening) orange else muted, fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.7.sp)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Encontre a tonalidade", color = ink, fontSize = 25.sp, fontWeight = FontWeight.Medium, lineHeight = 30.sp)
                        Text("Acompanhe a música enquanto ela acontece", color = muted, fontSize = 14.sp, lineHeight = 20.sp)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        Text(if (keyText == "—") "—" else keyText.substringBefore(' '), color = ink, fontSize = 92.sp, fontWeight = FontWeight.Light, lineHeight = 98.sp)
                        Text(if (keyText == "—") "Aguardando música" else keyText.substringAfter(' ', ""), color = ink, fontSize = 22.sp, fontWeight = FontWeight.Medium)
                        Text(keyDetails, color = muted, fontSize = 13.sp, modifier = Modifier.padding(top = 7.dp))
                    }
                    Canvas(modifier = Modifier.fillMaxWidth().height(66.dp)) {
                        val gap = size.width / (waveform.size * 1.65f)
                        val barWidth = gap * 0.62f
                        waveform.forEachIndexed { index, level ->
                            val normalized = (level * 12f).coerceIn(0.10f, 1f)
                            val barHeight = size.height * normalized
                            val x = gap * index + (gap - barWidth) / 2f
                            drawLine(
                                color = orange.copy(alpha = if (listening) 0.92f else 0.36f),
                                start = Offset(x, (size.height - barHeight) / 2f),
                                end = Offset(x, (size.height + barHeight) / 2f),
                                strokeWidth = barWidth,
                                cap = StrokeCap.Round,
                            )
                        }
                    }
                    Button(
                        onClick = onToggle,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (listening) ink else orange),
                    ) {
                        Text(if (listening) "Parar de escutar" else "Começar a escutar", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Text(message, color = muted, fontSize = 12.sp, lineHeight = 17.sp)
                }
            }
        }
    }
}
