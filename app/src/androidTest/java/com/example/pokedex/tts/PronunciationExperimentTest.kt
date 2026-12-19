package com.example.pokedex.tts

import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Test
import java.io.File
import java.util.Locale
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Experiment harness: synthesizes arbitrary texts (plain, respelled, or SSML with IPA <phoneme> tags)
 * from <externalFilesDir>/experiment_in.tsv ("id<TAB>text" per line) into experiment_out/<id>.wav so
 * tools/audit_tts_audio.py-style recognition can compare delivery methods for the same name.
 * Optional instrumentation args: voice=<exact voice name>.
 */
class PronunciationExperimentTest {
    @Test
    fun synthesizeExperimentTexts() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val base = ctx.getExternalFilesDir(null)!!
        val input = File(base, "experiment_in.tsv")
        check(input.exists()) { "push experiment_in.tsv to ${base.absolutePath}" }

        val ready = CountDownLatch(1)
        var ok = false
        val engine = TextToSpeech(ctx, { ok = it == TextToSpeech.SUCCESS; ready.countDown() }, "com.google.android.tts")
        check(ready.await(30, TimeUnit.SECONDS) && ok) { "Google TTS did not initialise" }

        val voices = engine.voices ?: emptySet()
        val forced = InstrumentationRegistry.getArguments().getString("voice")
        val us = voices.filter { it.locale.language == "en" && it.locale.country == "US" }.sortedWith(compareBy({ it.isNetworkConnectionRequired }, { it.name }))
        val voice = (if (forced != null) voices.firstOrNull { it.name == forced } else null) ?: us.firstOrNull()
        if (voice != null) engine.voice = voice else engine.language = Locale.US

        val out = File(base, "experiment_out").apply { deleteRecursively(); mkdirs() }
        File(out, "voices.txt").writeText("chosen=${voice?.name}\n" + voices.joinToString("\n") { "${it.name}\t${it.locale}\tnet=${it.isNetworkConnectionRequired}" })
        var n = 0
        for (line in input.readLines(Charsets.UTF_8)) {
            if (line.isBlank()) continue
            val (id, text) = line.split('\t', limit = 2)
            val latch = CountDownLatch(1)
            val uid = "exp-$id"
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) { if (utteranceId == uid) latch.countDown() }
                @Deprecated("legacy") override fun onError(utteranceId: String?) { if (utteranceId == uid) latch.countDown() }
            })
            engine.synthesizeToFile(text, null, File(out, "$id.wav"), uid)
            latch.await(20, TimeUnit.SECONDS)
            n++
        }
        engine.shutdown()
        println("PronunciationExperiment: wrote $n files, voice=${voice?.name}")
    }
}
