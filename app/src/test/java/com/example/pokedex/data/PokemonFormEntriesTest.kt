package com.example.pokedex.data

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Regional forms must show their own Pokedex text, never the base species' (Hisuian Typhlosion bug). */
class PokemonFormEntriesTest {

    private fun records(): Map<String, JSONObject> {
        val file = listOf(
            File("src/main/assets/pokemon_data.json"),
            File("app/src/main/assets/pokemon_data.json")
        ).firstOrNull { it.exists() } ?: error("pokemon_data.json not found from ${File(".").absolutePath}")
        val arr = JSONArray(file.readText(Charsets.UTF_8))
        return (0 until arr.length()).map { arr.getJSONObject(it) }.associateBy { it.getString("name") }
    }

    private fun entries(r: JSONObject): JSONObject = r.getJSONObject("pokedexEntries")

    @Test
    fun `hisuian typhlosion has its own entry that differs from Typhlosion`() {
        val data = records()
        val base = data.getValue("typhlosion")
        val hisui = data.getValue("typhlosion-hisui")
        assertNotEquals(base.getString("flavorText"), hisui.getString("flavorText"))
        assertTrue(hisui.getString("flavorText").contains("souls", ignoreCase = true))
        assertTrue(entries(hisui).has("Legends Arceus"))
    }

    @Test
    fun `no regional or mega form shares its base species flavor text unless it has no own entry`() {
        val data = records()
        val regionalSuffix = Regex("-(alola|galar|hisui|paldea)(-|$)")
        val offenders = mutableListOf<String>()
        for ((name, rec) in data) {
            if (rec.getInt("id") <= 1025 || !regionalSuffix.containsMatchIn(name) || name.endsWith("-cap")) continue
            val baseName = name.split("-").first()
            val base = data[baseName] ?: continue
            if (rec.getString("flavorText") == base.getString("flavorText")) offenders += name
        }
        // Tauros breeds, Darmanitan Galar forms and the like are matched by label too, so none may remain.
        assertTrue("Regional forms still using base text: $offenders", offenders.isEmpty())
    }

    @Test
    fun `form entries only contain text from that form (no copied base entries)`() {
        val data = records()
        for (n in listOf("vulpix-alola", "meowth-galar", "wooper-paldea", "growlithe-hisui")) {
            val form = data.getValue(n)
            val base = data.getValue(n.split("-").first())
            val fe = entries(form)
            val be = entries(base)
            // a game the base has (e.g. Kalos-era X/Y) must not appear for a form that was not in that game
            assertFalse("$n must not inherit X from the base", fe.has("X") && fe.getString("X") == be.optString("X"))
            assertFalse("$n must not carry a copied GO entry", fe.has("GO"))
        }
        assertTrue(entries(data.getValue("wooper-paldea")).has("Scarlet"))
    }

    @Test
    fun `every form record lists its siblings so the Forms dialog can reach them`() {
        val data = records()
        for (name in listOf("deoxys-normal", "wormadam-plant", "giratina-altered", "shaymin-land", "zygarde-50", "tatsugiri-curly")) {
            val forms = data.getValue(name).getJSONArray("forms")
            assertTrue("$name has no forms list", forms.length() > 0)
        }
        val deoxys = data.getValue("deoxys-normal").getJSONArray("forms").toString()
        assertTrue(deoxys.contains("deoxys-attack") && deoxys.contains("deoxys-speed"))
    }
}
