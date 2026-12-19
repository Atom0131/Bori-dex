package com.example.pokedex.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PokemonGuideBodySearchTest {
    private val data = org.json.JSONObject(
        """{"topics":{"a":{"name":"Alpha Fossil","description":"Revive this at the Pewter museum scientist","generalLocation":"Mt. Moon"},
            "b":{"name":"Beta Orb","description":"Gives Groudon power","versions":{"Ruby":{"location":"Cave of Origin","instructions":"Take the orb deep inside"}}}}}"""
    )

    @Test
    fun `finds a topic by words in its description or version instructions`() {
        assertEquals("Alpha Fossil", PokemonGameGuideRepository.findTopicByBodyText("pewter museum scientist", data))
        assertEquals("Beta Orb", PokemonGameGuideRepository.findTopicByBodyText("cave origin orb", data))
    }

    @Test
    fun `needs enough overlap and ignores stop words`() {
        assertNull(PokemonGameGuideRepository.findTopicByBodyText("where can i find the item", data))
        assertNull(PokemonGameGuideRepository.findTopicByBodyText("pewter zzzzzz", data))
    }
}
