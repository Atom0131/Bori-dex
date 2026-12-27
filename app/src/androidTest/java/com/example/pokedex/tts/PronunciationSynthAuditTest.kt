package com.example.pokedex.tts

import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import androidx.test.platform.app.InstrumentationRegistry
import com.example.pokedex.camera.PokemonFormDetector
import org.json.JSONArray
import org.junit.Test
import java.io.File
import java.util.Locale
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Audit harness (not a pass/fail test): synthesizes every Pokemon name exactly as the app speaks it
 * (formatFormDisplayName -> PokemonPronunciation.formatForSpeech) to WAV files on the device, using the
 * same engine/voice choice as OfflineTTS. tools/audit_tts_audio.py pulls the files and runs offline
 * speech recognition over them to rank names that do not sound like the real name.
 *
 * Output: <externalFilesDir>/tts_audit/manifest.tsv + NNNN.wav, voices.txt
 * Run: gradlew connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.pokedex.tts.PronunciationSynthAuditTest
 */
class PronunciationSynthAuditTest {

    @Test
    fun synthesizeAllNames() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        PokemonPronunciation.init(ctx)

        val ready = CountDownLatch(1)
        var ok = false
        var tts: TextToSpeech? = null
        tts = TextToSpeech(ctx, { status -> ok = status == TextToSpeech.SUCCESS; ready.countDown() }, "com.google.android.tts")
        check(ready.await(20, TimeUnit.SECONDS) && ok) { "Google TTS did not initialise" }
        val engine = tts!!

        val voices = engine.voices ?: emptySet()
        val us = voices.filter { it.locale.language == "en" && it.locale.country == "US" }
            .sortedWith(compareBy<Voice>({ it.isNetworkConnectionRequired }, { it.name })) // same order as OfflineTTS: local first, stable
        // Mirror OfflineTTS ORIGINAL_90S_MALE preference (iom, cfl, tpd) so the audit hears what the user hears.
        val forced = InstrumentationRegistry.getArguments().getString("voice")
        val voice: Voice? = (if (forced != null) voices.firstOrNull { it.name == forced } else null)
            ?: us.firstOrNull { it.name.contains("iom") }
            ?: us.firstOrNull { it.name.contains("cfl") }
            ?: us.firstOrNull { it.name.contains("tpd") }
            ?: us.firstOrNull()
        if (voice != null) engine.voice = voice else engine.language = Locale.US

        val out = File(ctx.getExternalFilesDir(null), "tts_audit").apply { deleteRecursively(); mkdirs() }
        File(out, "voices.txt").writeText(
            "engine=${engine.defaultEngine}\nchosen=${voice?.name}\n" + voices.joinToString("\n") { "${it.name}\t${it.locale}\tnet=${it.isNetworkConnectionRequired}" }
        )

        val raw = ctx.assets.open("pokemon_data.json").bufferedReader(Charsets.UTF_8).readText()
        val arr = JSONArray(raw)
        val manifest = StringBuilder()
        val limit = InstrumentationRegistry.getArguments().getString("limit")?.toIntOrNull() ?: Int.MAX_VALUE
        var done = 0
        for (i in 0 until minOf(arr.length(), limit)) {
            val name = arr.getJSONObject(i).getString("name")
            val display = PokemonFormDetector.formatFormDisplayName(name)
            val spoken = PokemonPronunciation.formatForSpeech(display)
            val file = File(out, "%04d.wav".format(i))
            val latch = CountDownLatch(1)
            val id = "audit-$i"
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) { if (utteranceId == id) latch.countDown() }
                @Deprecated("legacy") override fun onError(utteranceId: String?) { if (utteranceId == id) latch.countDown() }
            })
            engine.synthesizeToFile(spoken, null, file, id)
            latch.await(15, TimeUnit.SECONDS)
            manifest.append("%04d\t%s\t%s\t%s\t%d\n".format(i, name, display, spoken, file.length()))
            done++
        }
        File(out, "manifest.tsv").writeText(manifest.toString())
        engine.shutdown()
        println("PronunciationSynthAudit: wrote $done files to ${out.absolutePath}")
    }
}
