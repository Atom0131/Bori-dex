package com.example.pokedex.tts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PokemonIpaSsmlTest {

    @Before
    fun setUp() {
        PokemonPronunciation.initForTesting(mapOf("jynx" to "Jinks", "mew" to "Myoo"))
        PokemonPronunciation.initIpaForTesting(mapOf("mew" to "mjuː", "tapu bulu" to "ˈtɑːpuː ˈbuːluː"))
    }

    @Test
    fun `ipa name becomes a phoneme tag and other names keep their respelling`() {
        val ssml = PokemonPronunciation.formatForSpeechSsml("Mew & Jynx <3 Tapu Bulu.")
        assertNotNull(ssml)
        assertTrue(ssml!!.startsWith("<speak>") && ssml.endsWith("</speak>"))
        assertTrue(ssml, ssml.contains("<phoneme alphabet=\"ipa\" ph=\"mjuː\">Mew</phoneme>"))
        assertTrue(ssml, ssml.contains("ph=\"ˈtɑːpuː ˈbuːluː\">Tapu Bulu</phoneme>"))
        assertTrue("respelling still used for names without IPA: $ssml", ssml.contains("Jinks"))
        assertTrue("text must be XML-escaped: $ssml", ssml.contains("&amp;") && ssml.contains("&lt;3"))
        assertFalse(ssml.contains("Myoo")) // Mew uses IPA, not its respelling
    }

    @Test
    fun `no ipa name means no ssml and the plain path is unchanged`() {
        assertNull(PokemonPronunciation.formatForSpeechSsml("Jynx is a Pokemon."))
        assertEquals("Jinks is a Pokemon.", PokemonPronunciation.formatForSpeech("Jynx is a Pokemon."))
        // plain path still respells Mew
        assertEquals("Myoo", PokemonPronunciation.formatForSpeech("Mew"))
    }

    @Test
    fun `ipa matching respects word boundaries`() {
        assertNull(PokemonPronunciation.formatForSpeechSsml("It will mewl softly."))
        assertNotNull(PokemonPronunciation.formatForSpeechSsml("Mew's tail is long."))
    }
}
