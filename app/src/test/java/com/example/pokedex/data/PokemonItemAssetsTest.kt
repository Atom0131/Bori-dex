package com.example.pokedex.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class PokemonItemAssetsTest {
    private fun itemsDir(): File = listOf(File("src/main/assets/items"), File("app/src/main/assets/items"))
        .firstOrNull { it.isDirectory } ?: error("items dir not found from ${File(".").absolutePath}")

    @Test
    fun `KNOWN_ITEM_ASSETS matches the items folder exactly`() {
        val onDisk = itemsDir().listFiles { f -> f.name.endsWith(".png") }!!.map { it.name }.toSet()
        assertEquals("run tools/gen_item_assets.py", onDisk, PokemonGameGuideRepository.KNOWN_ITEM_ASSETS)
    }

    @Test
    fun `every topic icon mapping points at a real sprite`() {
        val missing = PokemonGameGuideRepository.TOPIC_ITEM_ICONS.values.filterNot { File(itemsDir(), it).exists() }
        assertTrue("Missing sprites: $missing", missing.isEmpty())
    }

    @Test
    fun `items named in the builds and key item guides resolve to their own sprite`() {
        val expect = mapOf(
            "Black Belt" to "black-belt.png", "Charcoal" to "charcoal.png", "Mystic Water" to "mystic-water.png",
            "Yache Berry" to "yache-berry.png", "Swampertite" to "swampertite.png", "Old Amber" to "old-amber.png",
            "Mach Bike" to "mach-bike.png", "Devon Scope" to "devon-scope.png", "Aurora Ticket" to "aurora-ticket.png",
            "Oak's Parcel" to "oaks-parcel.png", "Helix Fossil" to "helix-fossil.png"
        )
        for ((name, file) in expect) assertEquals(name, file, PokemonGameGuideRepository.resolveItemIconAsset(name))
    }
}
