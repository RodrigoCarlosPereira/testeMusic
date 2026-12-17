package com.teste.music.keydetection.application

import com.teste.music.keydetection.domain.KeyEstimate
import com.teste.music.keydetection.infrastructure.audio.EssentiaEngine
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.ArrayDeque
import kotlin.math.sqrt

/** Bounded in-memory PCM window, analyzed locally once each second. */
class RollingAudioKeyAnalyzer(
    private val sampleRateHz: Int,
    private val onUpdate: (KeyEstimate) -> Unit,
    private val onInsufficientSignal: () -> Unit,
) : AutoCloseable {
    private val engine = EssentiaEngine()
    private val capacity = sampleRateHz * WINDOW_SECONDS
    private val ring = FloatArray(capacity)
    private var writeIndex = 0
    @Volatile private var samplesSeen = 0L
    private data class KeyVote(val tonic: String, val mode: String, val strength: Float) {
        val id: String get() = "$tonic:$mode"
        val familyId: String get() = relativeMajorPitchClass(tonic, mode)?.toString() ?: id
    }
    private val votes = ArrayDeque<KeyVote>()
    private var selectedId: String? = null
    private val analyzing = AtomicBoolean(false)
    private val executor: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor { runnable ->
        Thread(runnable, "live-key-analysis").apply { isDaemon = true }
    }

    init {
        executor.scheduleAtFixedRate(::analyzeWindow, 1, 1, TimeUnit.SECONDS)
    }

    @Synchronized
    fun append(samples: FloatArray) {
        for (sample in samples) {
            ring[writeIndex] = sample
            writeIndex = (writeIndex + 1) % capacity
        }
        samplesSeen += samples.size
    }

    private fun analyzeWindow() {
        if (samplesSeen < sampleRateHz * 2L || !analyzing.compareAndSet(false, true)) return
        try {
            val snapshot = synchronized(this) {
                val count = minOf(samplesSeen, capacity.toLong()).toInt()
                FloatArray(count) { offset -> ring[(writeIndex - count + offset + capacity) % capacity] }
            }
            val rms = sqrt(snapshot.sumOf { (it * it).toDouble() } / snapshot.size).toFloat()
            if (rms < MIN_RMS) {
                resetConsensus()
                onInsufficientSignal()
                return
            }

            val response = engine.nativeEstimateKey(snapshot, sampleRateHz.toFloat())
            if (response == "insufficient" || response.startsWith("error|")) {
                resetConsensus()
                onInsufficientSignal()
                return
            }
            val fields = response.split('|')
            if (fields.size != 3) {
                resetConsensus()
                onInsufficientSignal()
                return
            }
            val confidence = fields[2].toFloatOrNull()?.coerceIn(0f, 1f) ?: 0f
            val vote = KeyVote(fields[0], fields[1], confidence)
            votes.addLast(vote)
            while (votes.size > CONSENSUS_WINDOW) votes.removeFirst()

            val totals = votes.groupBy { it.familyId }.mapValues { (_, group) -> group.sumOf { it.strength.toDouble() }.toFloat() }
            val bestId = totals.maxByOrNull { it.value }?.key ?: vote.familyId
            val totalStrength = totals.values.sum()
            val bestShare = if (totalStrength > 0f) (totals[bestId] ?: 0f) / totalStrength else 0f
            val hasEnoughHistory = votes.size >= MIN_CONSENSUS_VOTES
            if (selectedId == null && hasEnoughHistory) selectedId = bestId
            val switchHistoryReady = votes.size >= MIN_SWITCH_VOTES
            if (selectedId != null && bestId != selectedId && switchHistoryReady && bestShare >= SWITCH_CONSENSUS) {
                selectedId = bestId
            }
            val chosenFamilyId = selectedId ?: bestId
            val chosenVotes = votes.filter { it.familyId == chosenFamilyId }
            val exactTotals = chosenVotes.groupBy { it.id }.mapValues { (_, group) -> group.sumOf { it.strength.toDouble() }.toFloat() }
            val chosenExactId = exactTotals.maxByOrNull { it.value }?.key
            val chosen = chosenVotes.lastOrNull { it.id == chosenExactId } ?: vote
            val consensus = if (hasEnoughHistory) (totals[chosenFamilyId] ?: 0f) / totalStrength else null
            val stable = hasEnoughHistory && bestId == chosenFamilyId && bestShare >= STABLE_CONSENSUS
            onUpdate(KeyEstimate(chosen.tonic, chosen.mode, chosen.strength, consensus, stable))
        } finally {
            analyzing.set(false)
        }
    }

    override fun close() {
        executor.shutdownNow()
        synchronized(this) {
            ring.fill(0f)
            samplesSeen = 0
            writeIndex = 0
            resetConsensus()
        }
    }

    private fun resetConsensus() {
        votes.clear()
        selectedId = null
    }

    private companion object {
        const val WINDOW_SECONDS = 8
        const val CONSENSUS_WINDOW = 60
        const val MIN_CONSENSUS_VOTES = 12
        const val MIN_SWITCH_VOTES = 60
        const val SWITCH_CONSENSUS = 0.70f
        const val STABLE_CONSENSUS = 0.60f
        const val MIN_RMS = 0.003f
    }
}

private fun relativeMajorPitchClass(tonic: String, mode: String): Int? {
    val pitchClass = when (tonic) {
        "C", "B#" -> 0
        "C#", "Db" -> 1
        "D" -> 2
        "D#", "Eb" -> 3
        "E", "Fb" -> 4
        "F", "E#" -> 5
        "F#", "Gb" -> 6
        "G" -> 7
        "G#", "Ab" -> 8
        "A" -> 9
        "A#", "Bb" -> 10
        "B", "Cb" -> 11
        else -> return null
    }
    return if (mode == "minor") (pitchClass + 3) % 12 else pitchClass
}
