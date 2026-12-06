package com.example.pokedex.data

import android.content.Context
import org.json.JSONObject
import java.util.Locale

object PokemonMapHabitatRepository {

    private var appContext: Context? = null
    private var encountersJsonRoot: JSONObject? = null

    // All 54 canonical Stage 1 & 2 starter evolutions across Generations 1–9.
    // In all mainline core Pokémon games, starter evolution lines cannot be caught roaming wild.
    val STARTER_EVOLUTION_IDS: Set<Int> = setOf(
        // Gen 1: Ivysaur, Venusaur, Charmeleon, Charizard, Wartortle, Blastoise
        2, 3, 5, 6, 8, 9,
        // Gen 2: Bayleef, Meganium, Quilava, Typhlosion, Croconaw, Feraligatr
        153, 154, 156, 157, 159, 160,
        // Gen 3: Grovyle, Sceptile, Combusken, Blaziken, Marshtomp, Swampert
        253, 254, 256, 257, 259, 260,
        // Gen 4: Grotle, Torterra, Monferno, Infernape, Prinplup, Empoleon
        388, 389, 391, 392, 394, 395,
        // Gen 5: Servine, Serperior, Pignite, Emboar, Dewott, Samurott
        496, 497, 499, 500, 502, 503,
        // Gen 6: Quilladin, Chesnaught, Braixen, Delphox, Frogadier, Greninja
        651, 652, 654, 655, 657, 658,
        // Gen 7: Dartrix, Decidueye, Torracat, Incineroar, Brionne, Primarina
        723, 724, 726, 727, 729, 730,
        // Gen 8: Thwackey, Rillaboom, Raboot, Cinderace, Drizzile, Inteleon
        811, 812, 814, 815, 817, 818,
        // Gen 9: Floragato, Meowscarada, Crocalor, Skeledirge, Quaxwell, Quaquaval
        907, 908, 910, 911, 913, 914
    )

    data class CanonicalLegendarySpec(
        val canonicalRegions: List<String>,
        val nativeNotes: String
    )

    val CANONICAL_LEGENDARY_MAP: Map<Int, CanonicalLegendarySpec> = mapOf(
        // Gen 1
        144 to CanonicalLegendarySpec(listOf("Kanto", "Galar"), "Articuno is native to Kanto (Seafoam Islands) and Galar (Crown Tundra - Galarian form)."),
        145 to CanonicalLegendarySpec(listOf("Kanto", "Galar"), "Zapdos is native to Kanto (Power Plant) and Galar (Wild Area - Galarian form)."),
        146 to CanonicalLegendarySpec(listOf("Kanto", "Galar"), "Moltres is native to Kanto (Victory Road / Mt. Ember) and Galar (Isle of Armor - Galarian form)."),
        150 to CanonicalLegendarySpec(listOf("Kanto", "Kalos"), "Mewtwo is native to Kanto (Cerulean Cave) and Kalos (Unknown Dungeon)."),
        151 to CanonicalLegendarySpec(listOf("Kanto"), "Mew is a Mythical Pokémon native to Kanto."),

        // Gen 2
        243 to CanonicalLegendarySpec(listOf("Johto"), "Raikou is a Legendary Beast native to Johto."),
        244 to CanonicalLegendarySpec(listOf("Johto"), "Entei is a Legendary Beast native to Johto."),
        245 to CanonicalLegendarySpec(listOf("Johto"), "Suicune is a Legendary Beast native to Johto."),
        249 to CanonicalLegendarySpec(listOf("Johto"), "Lugia is the guardian of the seas native to Johto (Whirl Islands)."),
        250 to CanonicalLegendarySpec(listOf("Johto"), "Ho-Oh is the guardian of the skies native to Johto (Bell Tower)."),
        251 to CanonicalLegendarySpec(listOf("Johto"), "Celebi is a Mythical Pokémon native to Johto (Ilex Forest)."),

        // Gen 3
        377 to CanonicalLegendarySpec(listOf("Hoenn"), "Regirock is a Legendary Titan native to Hoenn (Desert Ruins)."),
        378 to CanonicalLegendarySpec(listOf("Hoenn"), "Regice is a Legendary Titan native to Hoenn (Island Cave)."),
        379 to CanonicalLegendarySpec(listOf("Hoenn"), "Registeel is a Legendary Titan native to Hoenn (Ancient Tomb)."),
        380 to CanonicalLegendarySpec(listOf("Hoenn"), "Latias is an Eon Pokémon native to Hoenn."),
        381 to CanonicalLegendarySpec(listOf("Hoenn"), "Latios is an Eon Pokémon native to Hoenn."),
        382 to CanonicalLegendarySpec(listOf("Hoenn"), "Kyogre is the super-ancient Legendary Pokémon native to Hoenn (Cave of Origin / Marine Cave)."),
        383 to CanonicalLegendarySpec(listOf("Hoenn"), "Groudon is the super-ancient Legendary Pokémon native to Hoenn (Cave of Origin / Terra Cave)."),
        384 to CanonicalLegendarySpec(listOf("Hoenn"), "Rayquaza is the sky-high Legendary Pokémon native to Hoenn (Sky Pillar)."),
        385 to CanonicalLegendarySpec(listOf("Hoenn"), "Jirachi is a Mythical Pokémon native to Hoenn."),
        386 to CanonicalLegendarySpec(listOf("Hoenn"), "Deoxys is a Mythical DNA Pokémon native to Hoenn (Birth Island)."),

        // Gen 4
        480 to CanonicalLegendarySpec(listOf("Sinnoh", "Hisui"), "Uxie is a Lake Guardian native to Sinnoh and Hisui (Lake Acuity)."),
        481 to CanonicalLegendarySpec(listOf("Sinnoh", "Hisui"), "Mesprit is a Lake Guardian native to Sinnoh and Hisui (Lake Verity)."),
        482 to CanonicalLegendarySpec(listOf("Sinnoh", "Hisui"), "Azelf is a Lake Guardian native to Sinnoh and Hisui (Lake Valor)."),
        483 to CanonicalLegendarySpec(listOf("Sinnoh", "Hisui"), "Dialga is the temporal Legendary Pokémon native to Sinnoh and Hisui (Spear Pillar / Temple of Sinnoh)."),
        484 to CanonicalLegendarySpec(listOf("Sinnoh", "Hisui"), "Palkia is the spatial Legendary Pokémon native to Sinnoh and Hisui (Spear Pillar / Temple of Sinnoh)."),
        485 to CanonicalLegendarySpec(listOf("Sinnoh", "Hisui"), "Heatran is a Legendary Pokémon native to Sinnoh and Hisui (Stark Mountain)."),
        486 to CanonicalLegendarySpec(listOf("Sinnoh", "Hisui"), "Regigigas is the Colossal Pokémon native to Sinnoh and Hisui (Snowpoint Temple)."),
        487 to CanonicalLegendarySpec(listOf("Sinnoh", "Hisui"), "Giratina is the Renegade Pokémon native to Sinnoh and Hisui (Distortion World / Turnback Cave)."),
        488 to CanonicalLegendarySpec(listOf("Sinnoh", "Hisui"), "Cresselia is the Lunar Pokémon native to Sinnoh and Hisui (Fullmoon Island)."),
        489 to CanonicalLegendarySpec(listOf("Sinnoh", "Hisui"), "Phione is a Mythical Pokémon native to Sinnoh and Hisui."),
        490 to CanonicalLegendarySpec(listOf("Sinnoh", "Hisui"), "Manaphy is a Mythical Pokémon native to Sinnoh and Hisui."),
        491 to CanonicalLegendarySpec(listOf("Sinnoh", "Hisui"), "Darkrai is the Pitch-Black Mythical Pokémon native to Sinnoh and Hisui (Newmoon Island)."),
        492 to CanonicalLegendarySpec(listOf("Sinnoh", "Hisui"), "Shaymin is the Gratitude Mythical Pokémon native to Sinnoh and Hisui (Flower Paradise)."),
        493 to CanonicalLegendarySpec(listOf("Sinnoh", "Hisui"), "Arceus is the Alpha Mythical Pokémon native to Sinnoh and Hisui (Hall of Origin)."),

        // Gen 5
        494 to CanonicalLegendarySpec(listOf("Unova"), "Victini is the Victory Mythical Pokémon native to Unova (Liberty Garden)."),
        638 to CanonicalLegendarySpec(listOf("Unova"), "Cobalion is a Sword of Justice native to Unova (Guidance Chamber)."),
        639 to CanonicalLegendarySpec(listOf("Unova"), "Terrakion is a Sword of Justice native to Unova (Trial Chamber)."),
        640 to CanonicalLegendarySpec(listOf("Unova"), "Virizion is a Sword of Justice native to Unova (Rumination Field)."),
        641 to CanonicalLegendarySpec(listOf("Unova", "Hisui"), "Tornadus is a Force of Nature native to Unova and Hisui."),
        642 to CanonicalLegendarySpec(listOf("Unova", "Hisui"), "Thundurus is a Force of Nature native to Unova and Hisui."),
        643 to CanonicalLegendarySpec(listOf("Unova"), "Reshiram is the Vast White Legendary Pokémon native to Unova (N's Castle / Dragonspiral Tower)."),
        644 to CanonicalLegendarySpec(listOf("Unova"), "Zekrom is the Deep Black Legendary Pokémon native to Unova (N's Castle / Dragonspiral Tower)."),
        645 to CanonicalLegendarySpec(listOf("Unova", "Hisui"), "Landorus is a Force of Nature native to Unova and Hisui (Abundant Shrine)."),
        646 to CanonicalLegendarySpec(listOf("Unova"), "Kyurem is the Boundary Legendary Pokémon native to Unova (Giant Chasm)."),
        647 to CanonicalLegendarySpec(listOf("Unova"), "Keldeo is a Sword of Justice Mythical Pokémon native to Unova."),
        648 to CanonicalLegendarySpec(listOf("Unova"), "Meloetta is the Melody Mythical Pokémon native to Unova."),
        649 to CanonicalLegendarySpec(listOf("Unova"), "Genesect is the Paleozoic Mythical Pokémon native to Unova."),

        // Gen 6
        716 to CanonicalLegendarySpec(listOf("Kalos"), "Xerneas is the Life Legendary Pokémon native to Kalos (Geosenge Town / Team Flare Secret HQ)."),
        717 to CanonicalLegendarySpec(listOf("Kalos"), "Yveltal is the Destruction Legendary Pokémon native to Kalos (Geosenge Town / Team Flare Secret HQ)."),
        718 to CanonicalLegendarySpec(listOf("Kalos", "Alola"), "Zygarde is the Order Legendary Pokémon native to Kalos (Terminus Cave) and Alola (Resolution Cave)."),
        719 to CanonicalLegendarySpec(listOf("Kalos"), "Diancie is the Jewel Mythical Pokémon native to Kalos."),
        720 to CanonicalLegendarySpec(listOf("Kalos"), "Hoopa is the Mischief Mythical Pokémon native to Kalos."),
        721 to CanonicalLegendarySpec(listOf("Kalos"), "Volcanion is the Steam Mythical Pokémon native to Kalos."),

        // Gen 7
        772 to CanonicalLegendarySpec(listOf("Alola"), "Type: Null is a Synthetic Pokémon native to Alola."),
        773 to CanonicalLegendarySpec(listOf("Alola"), "Silvally is a Synthetic Pokémon native to Alola."),
        785 to CanonicalLegendarySpec(listOf("Alola"), "Tapu Koko is a Guardian Deity native to Alola (Ruins of Conflict)."),
        786 to CanonicalLegendarySpec(listOf("Alola"), "Tapu Lele is a Guardian Deity native to Alola (Ruins of Life)."),
        787 to CanonicalLegendarySpec(listOf("Alola"), "Tapu Bulu is a Guardian Deity native to Alola (Ruins of Abundance)."),
        788 to CanonicalLegendarySpec(listOf("Alola"), "Tapu Fini is a Guardian Deity native to Alola (Ruins of Hope)."),
        789 to CanonicalLegendarySpec(listOf("Alola"), "Cosmog is the Nebula Legendary Pokémon native to Alola (Lake of the Sunne / Lake of the Moone)."),
        790 to CanonicalLegendarySpec(listOf("Alola"), "Cosmoem is the Protostar Legendary Pokémon native to Alola."),
        791 to CanonicalLegendarySpec(listOf("Alola"), "Solgaleo is the Sunne Legendary Pokémon native to Alola (Altar of the Sunne)."),
        792 to CanonicalLegendarySpec(listOf("Alola"), "Lunala is the Moone Legendary Pokémon native to Alola (Altar of the Moone)."),
        793 to CanonicalLegendarySpec(listOf("Alola"), "Nihilego is an Ultra Beast native to Alola."),
        794 to CanonicalLegendarySpec(listOf("Alola"), "Buzzwole is an Ultra Beast native to Alola."),
        795 to CanonicalLegendarySpec(listOf("Alola"), "Pheromosa is an Ultra Beast native to Alola."),
        796 to CanonicalLegendarySpec(listOf("Alola"), "Xurkitree is an Ultra Beast native to Alola."),
        797 to CanonicalLegendarySpec(listOf("Alola"), "Celesteela is an Ultra Beast native to Alola."),
        798 to CanonicalLegendarySpec(listOf("Alola"), "Kartana is an Ultra Beast native to Alola."),
        799 to CanonicalLegendarySpec(listOf("Alola"), "Guzzlord is an Ultra Beast native to Alola."),
        800 to CanonicalLegendarySpec(listOf("Alola"), "Necrozma is the Prism Legendary Pokémon native to Alola (Mount Lanakila / Megalo Tower)."),
        801 to CanonicalLegendarySpec(listOf("Alola"), "Magearna is the Artificial Mythical Pokémon native to Alola."),
        802 to CanonicalLegendarySpec(listOf("Alola"), "Marshadow is the Gloomdweller Mythical Pokémon native to Alola."),
        803 to CanonicalLegendarySpec(listOf("Alola"), "Poipole is an Ultra Beast native to Alola."),
        804 to CanonicalLegendarySpec(listOf("Alola"), "Naganadel is an Ultra Beast native to Alola."),
        805 to CanonicalLegendarySpec(listOf("Alola"), "Stakataka is an Ultra Beast native to Alola."),
        806 to CanonicalLegendarySpec(listOf("Alola"), "Blacephalon is an Ultra Beast native to Alola."),
        807 to CanonicalLegendarySpec(listOf("Alola"), "Zeraora is the Thunderclap Mythical Pokémon native to Alola."),
        808 to CanonicalLegendarySpec(listOf("Kanto", "Pokémon GO"), "Meltan is the Hex Nut Mythical Pokémon native to Pokémon GO and Kanto (Let's Go)."),
        809 to CanonicalLegendarySpec(listOf("Kanto", "Pokémon GO"), "Melmetal is the Hex Nut Mythical Pokémon native to Pokémon GO and Kanto (Let's Go)."),

        // Gen 8
        888 to CanonicalLegendarySpec(listOf("Galar"), "Zacian is the Warrior Legendary Pokémon native to Galar (Slumbering Weald / Energy Plant)."),
        889 to CanonicalLegendarySpec(listOf("Galar"), "Zamazenta is the Warrior Legendary Pokémon native to Galar (Slumbering Weald / Energy Plant)."),
        890 to CanonicalLegendarySpec(listOf("Galar"), "Eternatus is the Gigantic Legendary Pokémon native to Galar (Energy Plant)."),
        891 to CanonicalLegendarySpec(listOf("Galar"), "Kubfu is the Wushu Legendary Pokémon native to Galar (Master Dojo)."),
        892 to CanonicalLegendarySpec(listOf("Galar"), "Urshifu is the Wushu Legendary Pokémon native to Galar (Towers of Two Fists)."),
        893 to CanonicalLegendarySpec(listOf("Galar"), "Zarude is the Rogue Monkey Mythical Pokémon native to Galar."),
        894 to CanonicalLegendarySpec(listOf("Galar"), "Regieleki is the Electron Legendary Titan native to Galar (Split-Decision Ruins)."),
        895 to CanonicalLegendarySpec(listOf("Galar"), "Regidrago is the Dragon Orb Legendary Titan native to Galar (Split-Decision Ruins)."),
        896 to CanonicalLegendarySpec(listOf("Galar"), "Glastrier is the Wild Horse Legendary Pokémon native to Galar (Crown Shrine)."),
        897 to CanonicalLegendarySpec(listOf("Galar"), "Spectrier is the Swift Horse Legendary Pokémon native to Galar (Crown Shrine)."),
        898 to CanonicalLegendarySpec(listOf("Galar"), "Calyrex is the King Legendary Pokémon native to Galar (Crown Shrine)."),
        905 to CanonicalLegendarySpec(listOf("Hisui"), "Enamorus is the Love-Hate Force of Nature native to Hisui (Scarlet Bog)."),

        // Gen 9
        1001 to CanonicalLegendarySpec(listOf("Paldea"), "Wo-Chien is a Treasure of Ruin native to Paldea (Grasswither Shrine)."),
        1002 to CanonicalLegendarySpec(listOf("Paldea"), "Chien-Pao is a Treasure of Ruin native to Paldea (Icerend Shrine)."),
        1003 to CanonicalLegendarySpec(listOf("Paldea"), "Ting-Lu is a Treasure of Ruin native to Paldea (Groundblight Shrine)."),
        1004 to CanonicalLegendarySpec(listOf("Paldea"), "Chi-Yu is a Treasure of Ruin native to Paldea (Firescourge Shrine)."),
        1007 to CanonicalLegendarySpec(listOf("Paldea"), "Koraidon is the Paradox Legendary Pokémon native to Paldea (Area Zero)."),
        1008 to CanonicalLegendarySpec(listOf("Paldea"), "Miraidon is the Paradox Legendary Pokémon native to Paldea (Area Zero)."),
        1014 to CanonicalLegendarySpec(listOf("Paldea"), "Okidogi is one of the Loyal Three native to Paldea / Kitakami (Paradise Barrens)."),
        1015 to CanonicalLegendarySpec(listOf("Paldea"), "Munkidori is one of the Loyal Three native to Paldea / Kitakami (Wistful Fields)."),
        1016 to CanonicalLegendarySpec(listOf("Paldea"), "Fezandipiti is one of the Loyal Three native to Paldea / Kitakami (Oni Mountain)."),
        1017 to CanonicalLegendarySpec(listOf("Paldea"), "Ogerpon is the Mask Pokémon native to Paldea / Kitakami (Dreaded Den)."),
        1024 to CanonicalLegendarySpec(listOf("Paldea"), "Terapagos is the Tera Pokémon native to Paldea / Blueberry Academy (Underdepths)."),
        1025 to CanonicalLegendarySpec(listOf("Paldea"), "Pecharunt is the Subjugation Mythical Pokémon native to Paldea / Kitakami (Peachy's).")
    )

    fun init(context: Context) {
        if (appContext == null) {
            appContext = context.applicationContext
        }
    }

    fun setCachedDataForTesting(jsonString: String) {
        encountersJsonRoot = JSONObject(jsonString)
    }

    /** Parses the 8.5 MB encounters JSON ahead of time. Call from a background thread. */
    fun preload(context: Context) {
        init(context)
        loadEncountersJsonIfNeeded()
    }

    fun getHabitatForPokemon(
        pokemonId: Int,
        pokemonName: String,
        cartridgeId: String?,
        context: Context? = null
    ): PokemonHabitatMap {
        if (context != null && appContext == null) {
            appContext = context.applicationContext
        }
        val cid = cartridgeId?.trim() ?: "Default"
        val normName = pokemonName.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }

        val upperCid = cid.uppercase(Locale.ROOT)

        // Determine Region and Map Asset based on cartridge
        val (regionName, mapAsset, editionDisplayName) = resolveRegionAndMap(cid, pokemonId)

        // 1. POKÉMON GO (Universal GPS Biomes, Eggs, Raids, Tasks)
        if (upperCid in listOf("GO", "POKEMON GO", "POKÉMON GO")) {
            return resolvePokemonGoEncounter(pokemonId, normName)
        }

        // 1.5. Canonical Stage 1 & 2 Starter Evolutions are strictly non-wild in all core mainline Pokémon games.
        // Immediately resolve to Area Unknown with verified evolution lineage, preventing false wild pins.
        if (STARTER_EVOLUTION_IDS.contains(pokemonId)) {
            return resolveEvolutionOrAreaUnknown(pokemonId, normName, cid, regionName, mapAsset, editionDisplayName)
        }

        // 1.6. Canonical Legendary & Mythical Quarantine
        // Legendaries are strictly isolated to their canonical regions and never roam wild across unauthorized maps.
        CANONICAL_LEGENDARY_MAP[pokemonId]?.let { spec ->
            val isCanonical = spec.canonicalRegions.any { it.equals(regionName, ignoreCase = true) }
            if (!isCanonical) {
                val allowedStr = spec.canonicalRegions.joinToString(", ")
                return PokemonHabitatMap(
                    pokemonId = pokemonId,
                    pokemonName = normName,
                    editionId = cid,
                    editionDisplayName = editionDisplayName,
                    regionName = regionName,
                    mapAsset = mapAsset,
                    isAreaUnknown = true,
                    unknownReason = "Legendary Pokémon $normName does not appear naturally in the $regionName region in Pokémon $editionDisplayName. It natively inhabits only: $allowedStr. Obtain via trading or transferring from a compatible version.",
                    pins = emptyList(),
                    narrationText = "Area Unknown in $regionName. Legendary Pokémon $normName is not found natively in the $regionName region."
                )
            }
        }

        // 2. POKÉMON LEGENDS: Z-A (Lumiose City & Prism Tower Wild Encounters)
        if (upperCid in listOf("LEGENDS: Z-A", "LEGENDS ZA", "ZA", "LUMIOSE", "LEGENDS Z-A")) {
            return resolveLegendsZAEncounter(pokemonId, normName)
        }

        // 3. POKÉMON SCARLET & VIOLET (Paldea Starters, Blueberry Academy Terarium & 7-Star Raids)
        if (upperCid in listOf("SCARLET", "VIOLET")) {
            val svResult = resolveScarletVioletSpecial(pokemonId, normName, cid, editionDisplayName)
            if (svResult != null) return svResult
        }

        // 4. Specific Starter Partner Gifts & Cross-Generation Regional Gifts (Red, Blue, Yellow, XY, HGSS, SwSh, etc.)
        val starterResult = resolveStarterGift(pokemonId, normName, cid, regionName, mapAsset, editionDisplayName)
        if (starterResult != null) return starterResult

        // 2. Check Special Static / Legendary Encounters & In-Game NPC Gifts
        val legendaryResult = resolveLegendaryOrStatic(pokemonId, normName, cid, regionName, mapAsset, editionDisplayName)
        if (legendaryResult != null) return legendaryResult

        // 3. Check Known Wild Encounters
        val wildResult = resolveWildEncounters(pokemonId, normName, cid, regionName, mapAsset, editionDisplayName)
        if (wildResult != null) return wildResult

        // 3.5. Query Comprehensive Offline Encounters Database (pokemon_encounters.json)
        val jsonResult = resolveFromEncountersDatabase(pokemonId, normName, cid, regionName, mapAsset, editionDisplayName)
        if (jsonResult != null) return jsonResult

        // 4. Evolution / Non-Wild Fallback (Area Unknown)
        return resolveEvolutionOrAreaUnknown(pokemonId, normName, cid, regionName, mapAsset, editionDisplayName)
    }

    fun getMapAssetForCartridge(cartridgeId: String?, pokemonId: Int = 1): String {
        val cid = cartridgeId?.trim() ?: "Default"
        if (cid.equals("Default", ignoreCase = true)) {
            return getDebutMapAssetForPokemon(pokemonId)
        }
        return resolveRegionAndMap(cid).second
    }

    fun isPixelArtMap(assetName: String): Boolean = com.example.pokedex.data.isPixelArtMap(assetName)

    data class ResolvedPokedexEntry(
        val text: String,
        val matchedCartridgeId: String,
        val isDocumentedInEdition: Boolean
    )

    val CARTRIDGE_CANDIDATE_KEYS: Map<String, List<String>> = mapOf(
        "Red" to listOf("Red", "Blue", "Yellow", "Kanto", "RGBY"),
        "Blue" to listOf("Blue", "Red", "Yellow", "Kanto", "RGBY"),
        "Yellow" to listOf("Yellow", "Red", "Blue", "Kanto", "RGBY"),
        "Gold" to listOf("Gold", "Silver", "Crystal", "Johto", "GSC"),
        "Silver" to listOf("Silver", "Gold", "Crystal", "Johto", "GSC"),
        "Crystal" to listOf("Crystal", "Gold", "Silver", "Johto", "GSC"),
        "Ruby" to listOf("Ruby", "Sapphire", "Emerald", "Hoenn", "RSE"),
        "Sapphire" to listOf("Sapphire", "Ruby", "Emerald", "Hoenn", "RSE"),
        "Emerald" to listOf("Emerald", "Ruby", "Sapphire", "Hoenn", "RSE"),
        "FireRed" to listOf("FireRed", "Firered", "LeafGreen", "Leafgreen", "Red", "Blue", "Yellow", "Kanto", "RGBY"),
        "LeafGreen" to listOf("LeafGreen", "Leafgreen", "FireRed", "Firered", "Red", "Blue", "Yellow", "Kanto", "RGBY"),
        "Diamond" to listOf("Diamond", "Pearl", "Platinum", "Brilliant Diamond", "Shining Pearl", "Sinnoh", "DPPt"),
        "Pearl" to listOf("Pearl", "Diamond", "Platinum", "Shining Pearl", "Brilliant Diamond", "Sinnoh", "DPPt"),
        "Platinum" to listOf("Platinum", "Diamond", "Pearl", "Brilliant Diamond", "Shining Pearl", "Sinnoh", "DPPt"),
        "Brilliant Diamond" to listOf("Brilliant Diamond", "BrilliantDiamond", "Shining Pearl", "ShiningPearl", "Diamond", "Platinum", "Pearl", "Sinnoh", "DPPt"),
        "Shining Pearl" to listOf("Shining Pearl", "ShiningPearl", "Brilliant Diamond", "BrilliantDiamond", "Pearl", "Platinum", "Diamond", "Sinnoh", "DPPt"),
        "HeartGold" to listOf("HeartGold", "Heartgold", "SoulSilver", "Soulsilver", "Crystal", "Gold", "Silver", "Johto", "GSC"),
        "SoulSilver" to listOf("SoulSilver", "Soulsilver", "HeartGold", "Heartgold", "Crystal", "Gold", "Silver", "Johto", "GSC"),
        "Black" to listOf("Black", "White", "Unova", "BW"),
        "White" to listOf("White", "Black", "Unova", "BW"),
        "Black 2" to listOf("Black 2", "Black2", "White 2", "White2", "Black", "White", "Unova", "BW"),
        "White 2" to listOf("White 2", "White2", "Black 2", "Black2", "White", "Black", "Unova", "BW"),
        "X" to listOf("X", "Y", "Kalos", "XY"),
        "Y" to listOf("Y", "X", "Kalos", "XY"),
        "Omega Ruby" to listOf("Omega Ruby", "Omegaruby", "Alpha Sapphire", "Alphasapphire", "Emerald", "Ruby", "Sapphire", "Hoenn", "RSE"),
        "Alpha Sapphire" to listOf("Alpha Sapphire", "Alphasapphire", "Omega Ruby", "Omegaruby", "Emerald", "Ruby", "Sapphire", "Hoenn", "RSE"),
        "Sun" to listOf("Sun", "Moon", "Alola", "SM"),
        "Moon" to listOf("Moon", "Sun", "Alola", "SM"),
        "Ultra Sun" to listOf("Ultra Sun", "Ultrasun", "Ultra Moon", "Ultramoon", "Sun", "Moon", "Alola", "SM"),
        "Ultra Moon" to listOf("Ultra Moon", "Ultramoon", "Ultra Sun", "Ultrasun", "Moon", "Sun", "Alola", "SM"),
        "Let's Go Pikachu" to listOf("Let's Go Pikachu", "Lets Go Pikachu", "Lets-go-pikachu", "Let's Go Eevee", "Lets Go Eevee", "FireRed", "LeafGreen", "Yellow", "Red", "Blue", "Kanto", "RGBY"),
        "Let's Go Eevee" to listOf("Let's Go Eevee", "Lets Go Eevee", "Lets-go-eevee", "Let's Go Pikachu", "Lets Go Pikachu", "FireRed", "LeafGreen", "Yellow", "Red", "Blue", "Kanto", "RGBY"),
        "Sword" to listOf("Sword", "Shield", "Galar", "SwSh"),
        "Shield" to listOf("Shield", "Sword", "Galar", "SwSh"),
        "Legends: Arceus" to listOf("Legends: Arceus", "Legends Arceus", "Hisui", "PLA", "Platinum", "Diamond", "Pearl", "Sinnoh"),
        "Scarlet" to listOf("Scarlet", "Violet", "Paldea", "SV", "Scarlet & Violet"),
        "Violet" to listOf("Violet", "Scarlet", "Paldea", "SV", "Scarlet & Violet"),
        "Paldea" to listOf("Scarlet", "Violet", "Paldea", "SV"),
        "Legends: Z-A" to listOf("Legends: Z-A", "Legends Z-A", "Legends ZA", "ZA", "Lumiose", "X", "Y", "Kalos", "XY"),
        "GO" to listOf("GO", "Pokemon GO", "PokemonGo")
    )

    fun cleanFlavorText(rawText: String): String {
        val standardAcronyms = setOf("DNA", "TM", "HM", "HP", "PC", "TV", "GO", "AM", "PM", "EXP", "STAB", "IV", "EV")
        val cleaned = rawText
            .replace(Regex("This Pok[ée]mon does not naturally inhabit the [^.]+\\([^)]+\\)\\.\\s*(?:National\\s+Pok[ée]dex\\s+entry:\\s*)?", RegexOption.IGNORE_CASE), "")
            .replace(Regex("This Pok[ée]mon is not documented in the [^.]+\\.\\s*(?:National\\s+Pok[ée]dex\\s+entry:\\s*)?", RegexOption.IGNORE_CASE), "")
            .replace(Regex("^National\\s+Pok[ée]dex\\s+entry:\\s*", RegexOption.IGNORE_CASE), "")
            .replace("&eacute;", "é")
            .replace("&quot;", "\"")
            .replace("&amp;", "&")
            .replace("&#039;", "'")
            .replace("\n", " ")
            .replace("\u000c", " ")
            .replace("\\f", " ")
            .replace(Regex("\\s+"), " ")
            .trim()

        return cleaned.replace(Regex("\\b[A-Z]{2,}(?:'s)?\\b")) { matchResult ->
            val match = matchResult.value
            val isPoss = match.endsWith("'s", ignoreCase = true)
            val baseWord = if (isPoss) match.substring(0, match.length - 2) else match
            if (standardAcronyms.contains(baseWord)) {
                match
            } else {
                val titleCased = baseWord.lowercase().replaceFirstChar { it.uppercase() }
                if (isPoss) "$titleCased's" else titleCased
            }
        }
    }

    fun getDebutMapAssetForPokemon(pokemonId: Int): String {
        return when (pokemonId) {
            in 1..151 -> "kanto_rgby.png"
            in 152..251 -> "johto_gsc.png"
            in 252..386 -> "hoenn_rse.png"
            in 387..493 -> "sinnoh_pt.png"
            in 494..649 -> "unova_bw.png"
            in 650..721 -> "kalos_xy.png"
            in 722..807 -> "alola_sm.png"
            in 808..809 -> "kanto_frlg.png"
            in 810..898 -> "galar_swsh.png"
            in 899..905 -> "hisui_pla.png"
            in 906..1025 -> "paldea_sv.png"
            else -> "kanto_rgby.png"
        }
    }

    fun getDebutRegionForPokemon(pokemonId: Int): String {
        return when (pokemonId) {
            in 1..151 -> "Kanto"
            in 152..251 -> "Johto"
            in 252..386 -> "Hoenn"
            in 387..493 -> "Sinnoh"
            in 494..649 -> "Unova"
            in 650..721 -> "Kalos"
            in 722..807 -> "Alola"
            in 808..809 -> "Kanto"
            in 810..898 -> "Galar"
            in 899..905 -> "Hisui"
            in 906..1025 -> "Paldea"
            else -> "Kanto"
        }
    }

    fun getDebutGenForPokemon(pokemonId: Int): Int {
        return when (pokemonId) {
            in 1..151 -> 1
            in 152..251 -> 2
            in 252..386 -> 3
            in 387..493 -> 4
            in 494..649 -> 5
            in 650..721 -> 6
            in 722..809 -> 7
            in 810..905 -> 8
            in 906..1025 -> 9
            else -> 1
        }
    }

    fun getDebutCartridgeIdForPokemon(pokemonId: Int): String {
        return when (pokemonId) {
            in 1..151 -> "Red"
            in 152..251 -> "Gold"
            in 252..386 -> "Ruby"
            in 387..493 -> "Diamond"
            in 494..649 -> "Black"
            in 650..721 -> "X"
            in 722..802 -> "Sun"
            in 803..807 -> "Ultra Sun"
            in 808..809 -> "Let's Go Pikachu"
            in 810..898 -> "Sword"
            in 899..905 -> "Legends: Arceus"
            in 906..1025 -> "Scarlet"
            else -> "Red"
        }
    }

    fun resolvePokedexEntryForCartridge(
        pokemon: PokemonEntity,
        cartridgeId: String?
    ): ResolvedPokedexEntry {
        val cid = cartridgeId?.trim() ?: "Default"
        val isDefault = cid.equals("Default", ignoreCase = true) || cid.equals("ALL", ignoreCase = true)
        val entriesObj = try {
            if (pokemon.pokedexEntries.isNotBlank()) JSONObject(pokemon.pokedexEntries) else null
        } catch (_: Exception) {
            null
        }

        if (isDefault) {
            val debutCartId = getDebutCartridgeIdForPokemon(pokemon.id)
            if (entriesObj != null) {
                val candidates = CARTRIDGE_CANDIDATE_KEYS[debutCartId] ?: listOf(debutCartId)
                for (cand in candidates) {
                    val keys = entriesObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        if (k.equals(cand, ignoreCase = true)) {
                            return ResolvedPokedexEntry(
                                text = cleanFlavorText(entriesObj.getString(k)),
                                matchedCartridgeId = debutCartId,
                                isDocumentedInEdition = true
                            )
                        }
                    }
                }
            }
            return ResolvedPokedexEntry(
                text = cleanFlavorText(pokemon.flavorText),
                matchedCartridgeId = debutCartId,
                isDocumentedInEdition = true
            )
        }

        // Specific cartridge requested
        if (entriesObj != null) {
            val candidates = CARTRIDGE_CANDIDATE_KEYS.entries
                .firstOrNull { it.key.equals(cid, ignoreCase = true) }?.value ?: listOf(cid)

            for (cand in candidates) {
                val keys = entriesObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    if (k.equals(cand, ignoreCase = true)) {
                        return ResolvedPokedexEntry(
                            text = cleanFlavorText(entriesObj.getString(k)),
                            matchedCartridgeId = cid,
                            isDocumentedInEdition = true
                        )
                    }
                }
            }
        }

        // If not found in this game's regional Pokédex, fallback to canonical/debut entry:
        // Pure official entry without synthetic commentary per user request
        val debutCart = getDebutCartridgeIdForPokemon(pokemon.id)
        if (entriesObj != null) {
            val candidates = CARTRIDGE_CANDIDATE_KEYS[debutCart] ?: listOf(debutCart)
            for (cand in candidates) {
                val keys = entriesObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    if (k.equals(cand, ignoreCase = true)) {
                        return ResolvedPokedexEntry(
                            text = cleanFlavorText(entriesObj.getString(k)),
                            matchedCartridgeId = cid,
                            isDocumentedInEdition = false
                        )
                    }
                }
            }
        }
        return ResolvedPokedexEntry(
            text = cleanFlavorText(pokemon.flavorText),
            matchedCartridgeId = cid,
            isDocumentedInEdition = false
        )
    }

    fun getDefaultCartridgeIdForRegion(regionName: String): String {
        return when (regionName.trim().uppercase(Locale.ROOT)) {
            "KANTO" -> "Red"
            "JOHTO" -> "Gold"
            "HOENN" -> "Ruby"
            "SINNOH" -> "Platinum"
            "UNOVA" -> "Black"
            "KALOS", "LUMIOSE CITY / KALOS" -> "X"
            "ALOLA" -> "Sun"
            "GALAR" -> "Sword"
            "HISUI" -> "Legends: Arceus"
            "PALDEA" -> "Scarlet"
            "POKÉMON GO", "POKEMON GO", "GO" -> "GO"
            else -> "Default"
        }
    }

    fun getNativeRegionsForPokemon(pokemonId: Int, context: Context? = null): List<String> {
        // Canonical Legendaries & Mythicals are isolated to their official canonical regions
        CANONICAL_LEGENDARY_MAP[pokemonId]?.let {
            return it.canonicalRegions
        }
        // Starter evolutions are strictly non-wild in all mainline regions
        if (STARTER_EVOLUTION_IDS.contains(pokemonId)) {
            return emptyList()
        }
        if (context != null && appContext == null) {
            appContext = context.applicationContext
        }
        val root = loadEncountersJsonIfNeeded()
        val pokemonObj = root?.optJSONObject("pokemon")?.optJSONObject(pokemonId.toString())
        val arr = pokemonObj?.optJSONArray("nativeRegions")
        if (arr != null && arr.length() > 0) {
            val list = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                val r = arr.optString(i)
                if (r.isNotBlank()) list.add(r)
            }
            if (list.isNotEmpty()) return list
        }
        return listOf(getDebutRegionForPokemon(pokemonId))
    }

    private fun resolveRegionAndMap(cartridgeId: String, pokemonId: Int = 1): Triple<String, String, String> {
        val upper = cartridgeId.uppercase(Locale.ROOT).trim()
        return when {
            // Default / Canonical -> resolve to the Pokémon's debut region & cartridge
            upper in listOf("DEFAULT", "ALL", "") -> {
                val debutRegion = getDebutRegionForPokemon(pokemonId)
                val debutMap = getDebutMapAssetForPokemon(pokemonId)
                val debutCart = getDebutCartridgeIdForPokemon(pokemonId).uppercase(Locale.ROOT)
                Triple(debutRegion, debutMap, debutCart)
            }

            // Legends: Z-A (Lumiose City / Kalos)
            upper in listOf("LEGENDS: Z-A", "LEGENDS ZA", "ZA", "LUMIOSE", "LEGENDS Z-A") ->
                Triple("Lumiose City / Kalos", "kalos_xy.png", "LEGENDS: Z-A")

            // Classic Kanto & Remakes
            upper in listOf("RED", "BLUE", "YELLOW") -> Triple("Kanto", "kanto_rgby.png", cartridgeId.uppercase())
            upper in listOf("FIRERED", "LEAFGREEN", "FIRE RED", "LEAF GREEN") -> Triple("Kanto", "kanto_frlg.png", cartridgeId.uppercase())
            upper in listOf("LET'S GO PIKACHU", "LET'S GO EEVEE", "LETS GO PIKACHU", "LETS GO EEVEE") -> Triple("Kanto", "kanto_frlg.png", cartridgeId.uppercase())

            // Johto
            upper in listOf("GOLD", "SILVER", "CRYSTAL") -> Triple("Johto", "johto_gsc.png", cartridgeId.uppercase())
            upper in listOf("HEARTGOLD", "SOULSILVER", "HEART GOLD", "SOUL SILVER") -> Triple("Johto", "johto_hgss.png", cartridgeId.uppercase())

            // Hoenn
            upper in listOf("RUBY", "SAPPHIRE", "EMERALD") -> Triple("Hoenn", "hoenn_rse.png", cartridgeId.uppercase())
            upper in listOf("OMEGA RUBY", "ALPHA SAPPHIRE", "OMEGARUBY", "ALPHASAPPHIRE") -> Triple("Hoenn", "hoenn_oras.png", cartridgeId.uppercase())

            // Sinnoh
            upper in listOf("DIAMOND", "PEARL", "PLATINUM", "BDSP", "BRILLIANT DIAMOND", "SHINING PEARL", "BRILLIANTDIAMOND", "SHININGPEARL") ->
                Triple("Sinnoh", "sinnoh_pt.png", cartridgeId.uppercase())

            // Unova
            upper in listOf("BLACK", "WHITE") -> Triple("Unova", "unova_bw.png", cartridgeId.uppercase())
            upper in listOf("BLACK 2", "WHITE 2", "BLACK2", "WHITE2") -> Triple("Unova", "unova_b2w2.png", cartridgeId.uppercase())

            // Kalos
            upper in listOf("X", "Y") -> Triple("Kalos", "kalos_xy.png", cartridgeId.uppercase())

            // Alola
            upper in listOf("SUN", "MOON") -> Triple("Alola", "alola_sm.png", cartridgeId.uppercase())
            upper in listOf("ULTRA SUN", "ULTRA MOON", "ULTRASUN", "ULTRAMOON") -> Triple("Alola", "alola_usum.png", cartridgeId.uppercase())

            // Galar
            upper in listOf("SWORD", "SHIELD") -> Triple("Galar", "galar_swsh.png", cartridgeId.uppercase())

            // Hisui
            upper in listOf("LEGENDS: ARCEUS", "LEGENDS ARCEUS", "HISUI") -> Triple("Hisui", "hisui_pla.png", "LEGENDS: ARCEUS")

            // Paldea
            upper in listOf("SCARLET", "VIOLET", "PALDEA", "SV") -> Triple("Paldea", "paldea_sv.png", cartridgeId.uppercase())

            // Pokémon GO
            upper in listOf("GO", "POKEMON GO", "POKÉMON GO") -> Triple("Pokémon GO", "pokemongo_map.png", "POKÉMON GO")

            // Default fallback
            else -> {
                val debutRegion = getDebutRegionForPokemon(pokemonId)
                val debutMap = getDebutMapAssetForPokemon(pokemonId)
                val debutCart = getDebutCartridgeIdForPokemon(pokemonId).uppercase(Locale.ROOT)
                Triple(debutRegion, debutMap, debutCart)
            }
        }
    }

    /**
     * Resolves Starter gifts and Cross-Generation Gifts across ALL games:
     * - Gen 1: Red/Blue/Yellow/FRLG/Let's Go, HGSS (Prof. Oak post-Red), XY (Prof. Sycamore Lumiose), SwSh (Leon/Honey)
     * - Gen 2: GSC/HGSS, Emerald (Birch), ORAS (Birch), PLA (Laventon)
     * - Gen 3: RSE/ORAS, HGSS (Steven Stone Silph Co.)
     * - Gen 4: DPPt/BDSP, ORAS (Birch), PLA (Wild Sinnoh starters)
     * - Gen 5: BW (Juniper), B2W2 (Bianca Aspertia), ORAS (Birch), PLA (Laventon)
     * - Gen 6: XY (Shauna/Tierno Aquacorde)
     * - Gen 7: SM/USUM (Hala/Kukui Iki Town), PLA (Laventon)
     * - Gen 8: SwSh (Leon Postwick)
     * - Gen 9: SV (Clavell Cabo Poco)
     */
    
    private fun resolvePokemonGoEncounter(pokemonId: Int, pokemonName: String): PokemonHabitatMap {
        val pins = listOf(
            MapLocationPin(
                id = "pogo_wild",
                areaName = "Worldwide GPS Biome Spawns",
                coordinate = MapCoordinate(0.500f, 0.500f),
                type = MapPinType.POKEMON_GO_BIOME,
                encounterMethod = "Wild World Map GPS Encounter",
                rateOrLevel = "Weather-Boosted Wild Overworld Spawn",
                notes = "Spawns in real-world habitats influenced by local weather, biomes, and active seasonal events."
            ),
            MapLocationPin(
                id = "pogo_eggs",
                areaName = "Egg Hatches",
                coordinate = MapCoordinate(0.250f, 0.350f),
                type = MapPinType.POKEMON_GO_BIOME,
                encounterMethod = "2km / 5km / 7km / 10km / 12km Eggs",
                rateOrLevel = "Egg Hatch Reward",
                notes = "Obtained by spinning Photo Discs at Pokéstops and Gyms, or via Gift exchanges."
            ),
            MapLocationPin(
                id = "pogo_raids_tasks",
                areaName = "Field Tasks & Raid Battles",
                coordinate = MapCoordinate(0.750f, 0.650f),
                type = MapPinType.POKEMON_GO_BIOME,
                encounterMethod = "Pokéstop Field Research & Gym Raids",
                rateOrLevel = "Tier 1-5 / Mega Raid Boss",
                notes = "Earned as encounter rewards from Professor Willow's Research Tasks and defeating Raid Bosses."
            )
        )
        return PokemonHabitatMap(
            pokemonId = pokemonId,
            pokemonName = pokemonName,
            editionId = "POKÉMON GO",
            editionDisplayName = "POKÉMON GO",
            regionName = "Pokémon GO",
            mapAsset = "pokemongo_map.png",
            isAreaUnknown = false,
            pins = pins,
            narrationText = "In Pokémon GO, $pokemonName appears in the wild based on local real-world weather and biomes, as well as egg hatches, raid battles, and Field Research tasks."
        )
    }

    private fun resolveLegendsZAEncounter(pokemonId: Int, pokemonName: String): PokemonHabitatMap {
        val isStarter = pokemonId in listOf(
            1, 4, 7,        // Bulbasaur, Charmander, Squirtle
            152, 155, 158,  // Chikorita, Cyndaquil, Totodile
            252, 255, 258,  // Treecko, Torchic, Mudkip
            387, 390, 393,  // Turtwig, Chimchar, Piplup
            495, 498, 501,  // Snivy, Tepig, Oshawott
            650, 653, 656,  // Chespin, Fennekin, Froakie
            722, 725, 728,  // Rowlet, Litten, Popplio
            810, 813, 816,  // Grookey, Scorbunny, Sobble
            906, 909, 912   // Sprigatito, Fuecoco, Quaxly
        )

        val pin = if (isStarter) {
            MapLocationPin(
                id = "za_prism_tower",
                areaName = "Prism Tower (Wild Sector)",
                coordinate = MapCoordinate(0.500f, 0.500f),
                type = MapPinType.WILD_ROUTE,
                encounterMethod = "Wild Urban Overworld Capture",
                rateOrLevel = "Common Overworld Roaming Encounter",
                notes = "In Pokémon Legends: Z-A, starters roam freely around Prism Tower and the urban sectors of Lumiose City, making them easy to capture directly!"
            )
        } else {
            MapLocationPin(
                id = "za_lumiose_sector",
                areaName = "Lumiose City Urban Redevelopment Zone",
                coordinate = MapCoordinate(0.500f, 0.500f),
                type = MapPinType.WILD_ROUTE,
                encounterMethod = "Wild City Sector Overworld Roam",
                rateOrLevel = "Wild Overworld Spawn",
                notes = "Encountered roaming the newly redeveloped plazas and alleys within Lumiose City."
            )
        }

        val narration = if (isStarter) {
            "In Pokémon Legends: Z-A, $pokemonName can be captured very easily in the wild around Prism Tower and throughout the urban sectors of Lumiose City."
        } else {
            "In Pokémon Legends: Z-A, $pokemonName is found roaming natively within Lumiose City during the urban redevelopment project."
        }

        return PokemonHabitatMap(
            pokemonId = pokemonId,
            pokemonName = pokemonName,
            editionId = "LEGENDS: Z-A",
            editionDisplayName = "LEGENDS: Z-A",
            regionName = "Lumiose City / Kalos",
            mapAsset = "kalos_xy.png",
            isAreaUnknown = false,
            pins = listOf(pin),
            narrationText = narration
        )
    }

    private fun resolveScarletVioletSpecial(
        pokemonId: Int,
        pokemonName: String,
        cartridgeId: String,
        editionDisplayName: String
    ): PokemonHabitatMap? {
        // Gen 9 Native Starters: Sprigatito (906), Fuecoco (909), Quaxly (912)
        if (pokemonId in listOf(906, 909, 912)) {
            val pin = MapLocationPin(
                id = "cabo_poco_clavell",
                areaName = "Cabo Poco (Director Clavell's House)",
                coordinate = MapCoordinate(0.380f, 0.900f),
                type = MapPinType.STARTER_GIFT,
                encounterMethod = "Starter gift from Director Clavell",
                rateOrLevel = "Lv. 5",
                notes = "Presented by Academy Director Clavell at his private residence in Cabo Poco."
            )
            return PokemonHabitatMap(
                pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                editionDisplayName = editionDisplayName, regionName = "Paldea", mapAsset = "paldea_sv.png",
                isAreaUnknown = false, pins = listOf(pin),
                narrationText = "In Pokémon $editionDisplayName, $pokemonName is chosen in Cabo Poco as your starter partner from Director Clavell."
            )
        }

        // Legacy Starters (Gen 1 to 8): Bulbasaur (1), Charmander (4), Squirtle (7), etc.
        val legacyStarters = listOf(
            1, 4, 7,
            152, 155, 158,
            252, 255, 258,
            387, 390, 393,
            495, 498, 501,
            650, 653, 656,
            722, 725, 728,
            810, 813, 816
        )
        if (pokemonId in legacyStarters) {
            val biome = when (pokemonId) {
                1, 7, 158, 258, 393, 501, 656, 728, 816 -> "Coastal Biome"
                4, 155, 255, 390, 498, 501, 653, 725, 813 -> "Savanna Biome"
                152, 252, 387, 495, 650, 722, 810 -> "Canyon Biome"
                else -> "Polar Biome"
            }
            val pins = listOf(
                MapLocationPin(
                    id = "terarium_dome",
                    areaName = "Blueberry Academy Terarium ($biome)",
                    coordinate = MapCoordinate(0.850f, 0.850f),
                    type = MapPinType.WILD_ROUTE,
                    encounterMethod = "Terarium Dome Wild Encounter",
                    rateOrLevel = "Lv. 55-70 (Indigo Disk DLC)",
                    notes = "Roams wild in the $biome after upgrading the biome via the League Club Computer (3,000 BP)."
                ),
                MapLocationPin(
                    id = "sv_trades_events",
                    areaName = "Link Trades & Event Distributions",
                    coordinate = MapCoordinate(0.500f, 0.680f),
                    type = MapPinType.SPECIAL_GIFT,
                    encounterMethod = "Link Trades, Mystery Gifts & 7-Star Black Crystal Tera Raids",
                    rateOrLevel = "Lv. 75-100 (Event Raids) / Link Trade",
                    notes = "Available via Link Trade with other trainers, Pokémon HOME transfer, special Mystery Gifts, and periodic 7-Star Black Crystal Tera Raid events with the Mightiest Mark!"
                )
            )
            return PokemonHabitatMap(
                pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                editionDisplayName = editionDisplayName, regionName = "Paldea", mapAsset = "paldea_sv.png",
                isAreaUnknown = false, pins = pins,
                narrationText = "In Pokémon $editionDisplayName, $pokemonName is obtainable through Link Trades, 7-Star Tera Raid events, and can be caught in the wild within the Blueberry Academy Terarium."
            )
        }

        return null
    }

    private fun resolveStarterGift(
        pokemonId: Int,
        pokemonName: String,
        cartridgeId: String,
        regionName: String,
        mapAsset: String,
        editionDisplayName: String
    ): PokemonHabitatMap? {
        val cid = cartridgeId.uppercase(Locale.ROOT)

        // ==========================================
        // 1. GEN 1 STARTERS: Bulbasaur (1), Charmander (4), Squirtle (7)
        // ==========================================
        if (pokemonId in listOf(1, 4, 7)) {
            // A. Pokemon Yellow
            if (cid.contains("YELLOW")) {
                val pin = when (pokemonId) {
                    1 -> MapLocationPin("cerulean_yellow", "Cerulean City", MapCoordinate(0.640f, 0.380f), MapPinType.SPECIAL_GIFT, "Gift from Melanie inside house", "Lv. 10 (High Pikachu friendship)", "Melanie entrusts Bulbasaur to you after caring for injured Pokémon.")
                    4 -> MapLocationPin("route24_yellow", "Route 24 (Damian's Rock)", MapCoordinate(0.640f, 0.250f), MapPinType.SPECIAL_GIFT, "Gift from Trainer Damian", "Lv. 10", "Damian abandoned Charmander in the rain and gives it to you.")
                    else -> MapLocationPin("vermilion_yellow", "Vermilion City", MapCoordinate(0.640f, 0.610f), MapPinType.SPECIAL_GIFT, "Gift from Officer Jenny", "Lv. 10 (Thunder Badge required)", "Officer Jenny rewards you with Squirtle after earning the Thunder Badge from Lt. Surge.")
                }
                return PokemonHabitatMap(
                    pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                    editionDisplayName = editionDisplayName, regionName = "Kanto", mapAsset = "kanto_rgby.png",
                    isAreaUnknown = false, pins = listOf(pin),
                    narrationText = "In Pokémon Yellow, $pokemonName is received in ${pin.areaName} as a special in-game gift: ${pin.encounterMethod}."
                )
            }

            // B. Let's Go Pikachu / Let's Go Eevee
            if (cid.contains("LET'S GO") || cid.contains("LETS GO")) {
                val pin = when (pokemonId) {
                    1 -> MapLocationPin("cerulean_letsgo", "Cerulean City (Melanie's House)", MapCoordinate(0.640f, 0.380f), MapPinType.SPECIAL_GIFT, "Gift from Melanie (30+ caught)", "Lv. 12", "Also spawns rarely in tall grass throughout Viridian Forest.")
                    4 -> MapLocationPin("route24_letsgo", "Route 24 (North of Nugget Bridge)", MapCoordinate(0.640f, 0.250f), MapPinType.SPECIAL_GIFT, "Gift from Damian (50+ caught)", "Lv. 14", "Also spawns rarely on Route 3, Route 4, and inside Rock Tunnel.")
                    else -> MapLocationPin("vermilion_letsgo", "Vermilion City", MapCoordinate(0.640f, 0.610f), MapPinType.SPECIAL_GIFT, "Gift from Officer Jenny (60+ caught)", "Lv. 16", "Also spawns rarely in waters along Route 24 and Route 25.")
                }
                return PokemonHabitatMap(
                    pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                    editionDisplayName = editionDisplayName, regionName = "Kanto", mapAsset = mapAsset,
                    isAreaUnknown = false, pins = listOf(pin),
                    narrationText = "In $editionDisplayName, $pokemonName can be obtained as a gift in ${pin.areaName} once you have captured enough Pokémon."
                )
            }

            // C. Pokemon X / Y (Kalos - Sycamore Gift with Mega Stones!)
            if (regionName == "Kalos" || cid.contains("X") || cid.contains("Y")) {
                val stoneName = when (pokemonId) {
                    1 -> "Venusaurite"
                    4 -> if (cid.contains("X")) "Charizardite X" else "Charizardite Y"
                    else -> "Blastoisinite"
                }
                val pin = MapLocationPin(
                    id = "lumiose_sycamore_lab",
                    areaName = "Lumiose City (Sycamore Pokémon Lab 2F)",
                    coordinate = MapCoordinate(0.500f, 0.500f),
                    type = MapPinType.SPECIAL_GIFT,
                    encounterMethod = "Gift from Professor Sycamore",
                    rateOrLevel = "Lv. 10 (Holding $stoneName)",
                    notes = "Professor Sycamore battles you in Lumiose City and awards your choice of a classic Kanto starter holding its Mega Stone!"
                )
                return PokemonHabitatMap(
                    pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                    editionDisplayName = editionDisplayName, regionName = "Kalos", mapAsset = "kalos_xy.png",
                    isAreaUnknown = false, pins = listOf(pin),
                    narrationText = "In Pokémon $editionDisplayName, $pokemonName is gifted by Professor Sycamore on floor 2F of the Pokémon Lab in Lumiose City, holding its Mega Stone!"
                )
            }

            // D. Pokemon Sword / Shield (Galar - Leon / Honey Gifts)
            if (regionName == "Galar" || cid.contains("SWORD") || cid.contains("SHIELD")) {
                if (pokemonId == 4) {
                    val pin = MapLocationPin(
                        id = "postwick_leon_charmander",
                        areaName = "Postwick (Hop's Bedroom)",
                        coordinate = MapCoordinate(0.500f, 0.920f),
                        type = MapPinType.SPECIAL_GIFT,
                        encounterMethod = "Post-Game Gift from Champion Leon",
                        rateOrLevel = "Lv. 5 (Gigantamax Factor)",
                        notes = "After becoming Champion, Champion Leon leaves a Poké Ball containing Charmander in Hop's bedroom. It is capable of Gigantamaxing when fully evolved into Charizard!"
                    )
                    return PokemonHabitatMap(
                        pokemonId = 4, pokemonName = pokemonName, editionId = cartridgeId,
                        editionDisplayName = editionDisplayName, regionName = "Galar", mapAsset = "galar_swsh.png",
                        isAreaUnknown = false, pins = listOf(pin),
                        narrationText = "In Pokémon $editionDisplayName, Charmander is gifted by Champion Leon in Hop's bedroom in Postwick after you enter the Hall of Fame, possessing the Gigantamax factor!"
                    )
                } else {
                    val pin = MapLocationPin(
                        id = "master_dojo_honey",
                        areaName = "Master Dojo (Isle of Armor)",
                        coordinate = MapCoordinate(0.880f, 0.650f),
                        type = MapPinType.SPECIAL_GIFT,
                        encounterMethod = "Gift from Honey (Dojo Trial 1)",
                        rateOrLevel = "Lv. 5 (Gigantamax Factor)",
                        notes = "Rewarded by Honey after completing the first trial at the Master Dojo. Evolves into a Gigantamax-capable partner!"
                    )
                    return PokemonHabitatMap(
                        pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                        editionDisplayName = editionDisplayName, regionName = "Galar", mapAsset = "galar_swsh.png",
                        isAreaUnknown = false, pins = listOf(pin),
                        narrationText = "In Pokémon $editionDisplayName, $pokemonName is gifted by Honey at the Master Dojo on the Isle of Armor with the Gigantamax factor."
                    )
                }
            }

            // E. HeartGold / SoulSilver (Kanto Post-Game Gift from Prof. Oak)
            if (cid.contains("HEART") || cid.contains("SOUL")) {
                val pin = MapLocationPin(
                    id = "pallet_oak_hgss",
                    areaName = "Pallet Town (Prof. Oak's Lab)",
                    coordinate = MapCoordinate(0.280f, 0.770f),
                    type = MapPinType.SPECIAL_GIFT,
                    encounterMethod = "Gift from Professor Oak (Post-Red)",
                    rateOrLevel = "Lv. 5",
                    notes = "After earning all 16 Badges and defeating Champion Red atop Mt. Silver, visit Professor Oak in Pallet Town to choose one Kanto starter!"
                )
                return PokemonHabitatMap(
                    pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                    editionDisplayName = editionDisplayName, regionName = "Kanto (Post-Game)", mapAsset = "kanto_frlg.png",
                    isAreaUnknown = false, pins = listOf(pin),
                    narrationText = "In Pokémon $editionDisplayName, $pokemonName is awarded by Professor Oak in Pallet Town after you defeat Champion Red atop Mt. Silver!"
                )
            }

            // F. Original Generation 2 (Gold, Silver, Crystal - Time Capsule Trade)
            if (cid.contains("GOLD") || cid.contains("SILVER") || cid.contains("CRYSTAL")) {
                return PokemonHabitatMap(
                    pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                    editionDisplayName = editionDisplayName, regionName = "Johto", mapAsset = "johto_gsc.png",
                    isAreaUnknown = true,
                    unknownReason = "In Pokémon $editionDisplayName, $pokemonName cannot be found in the wild in Johto or Kanto. It must be traded from Pokémon Red, Blue, or Yellow using the Pokémon Center Time Capsule.",
                    pins = emptyList(),
                    narrationText = "In Pokémon $editionDisplayName, $pokemonName must be traded from Pokémon Red, Blue, or Yellow via the Time Capsule in any Pokémon Center."
                )
            }

            // G. Classic Kanto (Red, Blue, FireRed, LeafGreen, Default)
            val isKanto = regionName == "Kanto" || cid.contains("RED") || cid.contains("BLUE") || cid.contains("FIRE") || cid.contains("LEAF") || cid.equals("Default", ignoreCase = true)
            if (isKanto) {
                val isFRLG = cid.contains("FIRE") || cid.contains("LEAF")
                val coord = if (isFRLG) MapCoordinate(0.280f, 0.770f) else MapCoordinate(0.220f, 0.690f)
                val pin = MapLocationPin(
                    id = "pallet_oak",
                    areaName = "Pallet Town (Pokémon Lab)",
                    coordinate = coord,
                    type = MapPinType.STARTER_GIFT,
                    encounterMethod = "Starter gift from Professor Oak",
                    rateOrLevel = "Lv. 5",
                    notes = "Chosen as your first partner Pokémon in the Pallet Town Pokémon Lab from Professor Oak."
                )
                return PokemonHabitatMap(
                    pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                    editionDisplayName = editionDisplayName, regionName = "Kanto", mapAsset = mapAsset,
                    isAreaUnknown = false, pins = listOf(pin),
                    narrationText = "In $editionDisplayName, $pokemonName is chosen as your first partner Pokémon in Pallet Town, received as a starter gift from Professor Oak in the Pokémon Lab."
                )
            }

            // H. Ultra Sun / Ultra Moon (Island Scan Wild Catch)
            if (cid.contains("ULTRA")) {
                val (scanArea, scanDay, scanCoord) = when (pokemonId) {
                    1 -> Triple("Route 2 (Melemele Island)", "Friday Island Scan", MapCoordinate(0.280f, 0.520f))
                    4 -> Triple("Route 3 (Melemele Island)", "Sunday Island Scan", MapCoordinate(0.350f, 0.420f))
                    else -> Triple("Seaward Cave (Melemele Island)", "Monday Island Scan", MapCoordinate(0.180f, 0.450f))
                }
                val pin = MapLocationPin(
                    id = "usum_scan_$pokemonId",
                    areaName = scanArea,
                    coordinate = scanCoord,
                    type = MapPinType.WILD_ROUTE,
                    encounterMethod = "QR Island Scan Encounter ($scanDay)",
                    rateOrLevel = "Lv. 12",
                    notes = "Triggered using the QR Scanner Island Scan on $scanDay. Spawns for 1 hour only in $scanArea."
                )
                return PokemonHabitatMap(
                    pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                    editionDisplayName = editionDisplayName, regionName = "Alola", mapAsset = "alola_usum.png",
                    isAreaUnknown = false, pins = listOf(pin),
                    narrationText = "In Pokémon $editionDisplayName, $pokemonName can be caught in the wild on $scanDay in $scanArea using Island Scan!"
                )
            }

            // I. Other Generations (Hoenn, Sinnoh, Unova, Alola SM)
            return PokemonHabitatMap(
                pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                editionDisplayName = editionDisplayName, regionName = regionName, mapAsset = mapAsset,
                isAreaUnknown = true,
                unknownReason = "In Pokémon $editionDisplayName, $pokemonName is not found roaming in the wild in the $regionName region. Originates from Kanto (Gen 1). Obtain via trading or transferring from a compatible game.",
                pins = emptyList(),
                narrationText = "In Pokémon $editionDisplayName, $pokemonName is not found roaming in the wild in the $regionName region and must be transferred or traded."
            )
        }

        // ==========================================
        // 2. PIKACHU (#25) & EEVEE (#133) STARTERS
        // ==========================================
        if (pokemonId == 25 && (cid.contains("YELLOW") || cid.contains("LET'S GO PIKACHU") || cid.contains("LETS GO PIKACHU"))) {
            val pin = MapLocationPin(
                id = "pallet_oak_pikachu",
                areaName = "Pallet Town (Pokémon Lab)",
                coordinate = MapCoordinate(0.220f, 0.690f),
                type = MapPinType.STARTER_GIFT,
                encounterMethod = "Starter partner from Professor Oak",
                rateOrLevel = "Lv. 5",
                notes = "Caught by Professor Oak on Route 1 and given to you as your faithful partner Pokémon."
            )
            return PokemonHabitatMap(
                pokemonId = 25, pokemonName = "Pikachu", editionId = cartridgeId,
                editionDisplayName = editionDisplayName, regionName = "Kanto", mapAsset = mapAsset,
                isAreaUnknown = false, pins = listOf(pin),
                narrationText = "In $editionDisplayName, Pikachu is your faithful starter Pokémon, given to you by Professor Oak in Pallet Town."
            )
        }

        if (pokemonId == 133 && (cid.contains("LET'S GO EEVEE") || cid.contains("LETS GO EEVEE"))) {
            val pin = MapLocationPin(
                id = "pallet_oak_eevee",
                areaName = "Pallet Town (Pokémon Lab)",
                coordinate = MapCoordinate(0.220f, 0.690f),
                type = MapPinType.STARTER_GIFT,
                encounterMethod = "Starter partner from Professor Oak",
                rateOrLevel = "Lv. 5",
                notes = "Encountered on Route 1 and given to you by Professor Oak as your special Partner Eevee."
            )
            return PokemonHabitatMap(
                pokemonId = 133, pokemonName = "Eevee", editionId = cartridgeId,
                editionDisplayName = editionDisplayName, regionName = "Kanto", mapAsset = mapAsset,
                isAreaUnknown = false, pins = listOf(pin),
                narrationText = "In Pokémon Let's Go Eevee, Eevee is your faithful starter partner Pokémon, received from Professor Oak in Pallet Town."
            )
        }

        // ==========================================
        // 3. GEN 2 STARTERS: Chikorita (152), Cyndaquil (155), Totodile (158)
        // ==========================================
        if (pokemonId in listOf(152, 155, 158)) {
            // A. Legends: Arceus (Cyndaquil)
            if (pokemonId == 155 && (regionName == "Hisui" || cid.contains("ARCEUS") || cid.contains("PLA"))) {
                val pin = MapLocationPin(
                    id = "prelude_laventon_cyndaquil",
                    areaName = "Prelude Beach / Jubilife Village Galaxy Hall",
                    coordinate = MapCoordinate(0.250f, 0.450f),
                    type = MapPinType.STARTER_GIFT,
                    encounterMethod = "Starter gift from Professor Laventon",
                    rateOrLevel = "Lv. 5",
                    notes = "Chosen as your partner Pokémon in Hisui. Also spawns in Space-Time Distortions in Crimson Mirelands post-game."
                )
                return PokemonHabitatMap(
                    pokemonId = 155, pokemonName = "Cyndaquil", editionId = cartridgeId,
                    editionDisplayName = editionDisplayName, regionName = "Hisui", mapAsset = "hisui_pla.png",
                    isAreaUnknown = false, pins = listOf(pin),
                    narrationText = "In Pokémon Legends: Arceus, Cyndaquil is chosen as your starter Pokémon from Professor Laventon in Jubilife Village."
                )
            }

            // B. Emerald / ORAS (Hoenn Route 101 Birch Gifts)
            if (regionName == "Hoenn" || cid.contains("RUBY") || cid.contains("SAPPHIRE") || cid.contains("EMERALD")) {
                val isORAS = cid.contains("OMEGA") || cid.contains("ALPHA")
                val condition = if (isORAS) "Gift from Prof. Birch after clearing Delta Episode" else "Gift from Prof. Birch after completing Hoenn Pokédex"
                val pin = MapLocationPin(
                    id = "route101_birch_johto",
                    areaName = "Route 101 / Littleroot Town",
                    coordinate = MapCoordinate(0.180f, 0.630f),
                    type = MapPinType.SPECIAL_GIFT,
                    encounterMethod = condition,
                    rateOrLevel = "Lv. 5",
                    notes = "Professor Birch rewards your dedication by letting you pick one Johto starter from his bag on Route 101."
                )
                return PokemonHabitatMap(
                    pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                    editionDisplayName = editionDisplayName, regionName = "Hoenn", mapAsset = mapAsset,
                    isAreaUnknown = false, pins = listOf(pin),
                    narrationText = "In Pokémon $editionDisplayName, $pokemonName is gifted by Professor Birch on Route 101: $condition."
                )
            }

            // C. Native Johto (Gold, Silver, Crystal, HeartGold, SoulSilver)
            val isJohto = regionName == "Johto" || cid.contains("GOLD") || cid.contains("SILVER") || cid.contains("CRYSTAL") || cid.contains("HEART") || cid.contains("SOUL") || cid.equals("Default", ignoreCase = true)
            if (isJohto) {
                val isHGSS = cid.contains("HEART") || cid.contains("SOUL")
                val targetMap = if (isHGSS) "johto_hgss.png" else "johto_gsc.png"
                val pin = MapLocationPin(
                    id = "new_bark_elm",
                    areaName = "New Bark Town (Pokémon Lab)",
                    coordinate = MapCoordinate(0.860f, 0.620f),
                    type = MapPinType.STARTER_GIFT,
                    encounterMethod = "Starter gift from Professor Elm",
                    rateOrLevel = "Lv. 5",
                    notes = "Selected as your starter partner Pokémon from Professor Elm in New Bark Town before visiting Mr. Pokémon."
                )
                return PokemonHabitatMap(
                    pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                    editionDisplayName = editionDisplayName, regionName = "Johto", mapAsset = targetMap,
                    isAreaUnknown = false, pins = listOf(pin),
                    narrationText = "In $editionDisplayName, $pokemonName is received in New Bark Town as a starter gift from Professor Elm in the Pokémon Lab."
                )
            }

            // D. Ultra Sun / Ultra Moon (Island Scan Wild Catch)
            if (cid.contains("ULTRA")) {
                val (scanArea, scanDay, scanCoord) = when (pokemonId) {
                    152 -> Triple("Route 2 (Melemele Island)", "Friday Island Scan", MapCoordinate(0.280f, 0.520f))
                    155 -> Triple("Route 3 (Melemele Island)", "Sunday Island Scan", MapCoordinate(0.350f, 0.420f))
                    else -> Triple("Seaward Cave (Melemele Island)", "Monday Island Scan", MapCoordinate(0.180f, 0.450f))
                }
                val pin = MapLocationPin(
                    id = "usum_scan_$pokemonId",
                    areaName = scanArea,
                    coordinate = scanCoord,
                    type = MapPinType.WILD_ROUTE,
                    encounterMethod = "QR Island Scan Encounter ($scanDay)",
                    rateOrLevel = "Lv. 12",
                    notes = "Triggered using the QR Scanner Island Scan on $scanDay. Spawns for 1 hour only in $scanArea."
                )
                return PokemonHabitatMap(
                    pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                    editionDisplayName = editionDisplayName, regionName = "Alola", mapAsset = "alola_usum.png",
                    isAreaUnknown = false, pins = listOf(pin),
                    narrationText = "In Pokémon $editionDisplayName, $pokemonName can be caught in the wild on $scanDay in $scanArea using Island Scan!"
                )
            }

            // E. Non-native fallback
            return PokemonHabitatMap(
                pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                editionDisplayName = editionDisplayName, regionName = regionName, mapAsset = mapAsset,
                isAreaUnknown = true,
                unknownReason = "In Pokémon $editionDisplayName, $pokemonName is not found roaming in the wild in the $regionName region. Originates from Johto (Gen 2). Obtain via trading or transferring from a compatible game.",
                pins = emptyList(),
                narrationText = "In Pokémon $editionDisplayName, $pokemonName is not found roaming in the wild in the $regionName region and must be transferred or traded."
            )
        }

        // ==========================================
        // 4. GEN 3 STARTERS: Treecko (252), Torchic (255), Mudkip (258)
        // ==========================================
        if (pokemonId in listOf(252, 255, 258)) {
            // A. HeartGold / SoulSilver (Steven Stone Silph Co. Gift)
            if (cid.contains("HEART") || cid.contains("SOUL")) {
                val pin = MapLocationPin(
                    id = "silph_co_steven_stone",
                    areaName = "Silph Co. (Saffron City)",
                    coordinate = MapCoordinate(0.640f, 0.500f),
                    type = MapPinType.SPECIAL_GIFT,
                    encounterMethod = "Gift from Hoenn Champion Steven Stone",
                    rateOrLevel = "Lv. 5",
                    notes = "After defeating Champion Red atop Mt. Silver, Steven Stone visits Silph Co. in Saffron City and gives you your choice of a Hoenn starter!"
                )
                return PokemonHabitatMap(
                    pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                    editionDisplayName = editionDisplayName, regionName = "Kanto (Post-Game)", mapAsset = "kanto_frlg.png",
                    isAreaUnknown = false, pins = listOf(pin),
                    narrationText = "In Pokémon $editionDisplayName, $pokemonName is gifted by Steven Stone inside Silph Co. headquarters in Saffron City!"
                )
            }

            // B. Native Hoenn (Ruby, Sapphire, Emerald, Omega Ruby, Alpha Sapphire)
            val isHoenn = regionName == "Hoenn" || cid.contains("RUBY") || cid.contains("SAPPHIRE") || cid.contains("EMERALD") || cid.equals("Default", ignoreCase = true)
            if (isHoenn) {
                val isORAS = cid.contains("OMEGA") || cid.contains("ALPHA")
                val targetMap = if (isORAS) "hoenn_oras.png" else "hoenn_rse.png"
                val pin = MapLocationPin(
                    id = "route101_birch",
                    areaName = "Route 101 / Littleroot Town",
                    coordinate = MapCoordinate(0.180f, 0.630f),
                    type = MapPinType.STARTER_GIFT,
                    encounterMethod = "Starter gift from Professor Birch",
                    rateOrLevel = "Lv. 5",
                    notes = "Chosen from Professor Birch's briefcase on Route 101 to rescue him from an attacking wild Poochyena / Zigzagoon."
                )
                return PokemonHabitatMap(
                    pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                    editionDisplayName = editionDisplayName, regionName = "Hoenn", mapAsset = targetMap,
                    isAreaUnknown = false, pins = listOf(pin),
                    narrationText = "In $editionDisplayName, $pokemonName is chosen on Route 101 from Professor Birch's bag to rescue him from a wild Pokémon."
                )
            }

            // C. Ultra Sun / Ultra Moon (Island Scan Wild Catch)
            if (cid.contains("ULTRA")) {
                val (scanArea, scanDay, scanCoord) = when (pokemonId) {
                    252 -> Triple("Route 5 (Akala Island)", "Friday Island Scan", MapCoordinate(0.480f, 0.350f))
                    255 -> Triple("Route 8 (Akala Island)", "Sunday Island Scan", MapCoordinate(0.520f, 0.280f))
                    else -> Triple("Brooklet Hill (Akala Island)", "Monday Island Scan", MapCoordinate(0.420f, 0.380f))
                }
                val pin = MapLocationPin(
                    id = "usum_scan_$pokemonId",
                    areaName = scanArea,
                    coordinate = scanCoord,
                    type = MapPinType.WILD_ROUTE,
                    encounterMethod = "QR Island Scan Encounter ($scanDay)",
                    rateOrLevel = "Lv. 16",
                    notes = "Triggered using the QR Scanner Island Scan on $scanDay. Spawns for 1 hour only in $scanArea."
                )
                return PokemonHabitatMap(
                    pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                    editionDisplayName = editionDisplayName, regionName = "Alola", mapAsset = "alola_usum.png",
                    isAreaUnknown = false, pins = listOf(pin),
                    narrationText = "In Pokémon $editionDisplayName, $pokemonName can be caught in the wild on $scanDay in $scanArea using Island Scan!"
                )
            }

            // D. Non-native fallback
            return PokemonHabitatMap(
                pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                editionDisplayName = editionDisplayName, regionName = regionName, mapAsset = mapAsset,
                isAreaUnknown = true,
                unknownReason = "In Pokémon $editionDisplayName, $pokemonName is not found roaming in the wild in the $regionName region. Originates from Hoenn (Gen 3). Obtain via trading or transferring from a compatible game.",
                pins = emptyList(),
                narrationText = "In Pokémon $editionDisplayName, $pokemonName is not found roaming in the wild in the $regionName region and must be transferred or traded."
            )
        }

        // ==========================================
        // 5. GEN 4 STARTERS: Turtwig (387), Chimchar (390), Piplup (393)
        // ==========================================
        if (pokemonId in listOf(387, 390, 393)) {
            // A. Legends: Arceus (Wild Encounters in Hisui!)
            if (regionName == "Hisui" || cid.contains("ARCEUS") || cid.contains("PLA")) {
                val pin = when (pokemonId) {
                    387 -> MapLocationPin("droning_meadow_turtwig", "Droning Meadow (Crimson Mirelands)", MapCoordinate(0.600f, 0.620f), MapPinType.WILD_ROUTE, "Wild Overworld Spawn", "Lv. 16-18", "Found roaming near the small pond in Droning Meadow.")
                    390 -> MapLocationPin("deertrack_chimchar", "Deertrack Heights / Ramanas Island", MapCoordinate(0.420f, 0.600f), MapPinType.WILD_ROUTE, "Wild Overworld Spawn", "Lv. 12-15", "Found near the cliffs of Deertrack Heights and around Ramanas Island in Obsidian Fieldlands.")
                    else -> MapLocationPin("spring_path_piplup", "Spring Path (Cobalt Coastlands)", MapCoordinate(0.780f, 0.420f), MapPinType.WILD_ROUTE, "Wild Overworld Spawn", "Lv. 15-17", "Found waddling around the lake on Spring Path north of Islespy Shore.")
                }
                return PokemonHabitatMap(
                    pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                    editionDisplayName = editionDisplayName, regionName = "Hisui", mapAsset = "hisui_pla.png",
                    isAreaUnknown = false, pins = listOf(pin),
                    narrationText = "In Pokémon Legends: Arceus, $pokemonName can be caught in the wild at ${pin.areaName}."
                )
            }

            // B. Omega Ruby / Alpha Sapphire (Route 101 Birch Post-E4 Round 2)
            if (cid.contains("OMEGA") || cid.contains("ALPHA")) {
                val pin = MapLocationPin(
                    id = "route101_birch_sinnoh",
                    areaName = "Route 101 / Littleroot Town",
                    coordinate = MapCoordinate(0.180f, 0.630f),
                    type = MapPinType.SPECIAL_GIFT,
                    encounterMethod = "Gift from Prof. Birch after entering Hall of Fame twice",
                    rateOrLevel = "Lv. 5",
                    notes = "Professor Birch gifts you your choice of a Sinnoh starter after defeating the Pokémon League a second time."
                )
                return PokemonHabitatMap(
                    pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                    editionDisplayName = editionDisplayName, regionName = "Hoenn", mapAsset = mapAsset,
                    isAreaUnknown = false, pins = listOf(pin),
                    narrationText = "In Pokémon $editionDisplayName, $pokemonName is received as a gift from Professor Birch on Route 101 after your second Hall of Fame induction."
                )
            }

            // C. Native Sinnoh (Diamond, Pearl, Platinum, BDSP)
            val isSinnoh = regionName == "Sinnoh" || cid.contains("DIAMOND") || cid.contains("PEARL") || cid.contains("PLATINUM") || cid.contains("BDSP") || cid.equals("Default", ignoreCase = true)
            if (isSinnoh) {
                val pin = MapLocationPin(
                    id = "lake_verity_rowan",
                    areaName = "Lake Verity / Route 201",
                    coordinate = MapCoordinate(0.220f, 0.720f),
                    type = MapPinType.STARTER_GIFT,
                    encounterMethod = "Starter gift from Professor Rowan's Briefcase",
                    rateOrLevel = "Lv. 5",
                    notes = "Chosen from Professor Rowan's briefcase left at Lake Verity to fend off attacking wild Starly."
                )
                return PokemonHabitatMap(
                    pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                    editionDisplayName = editionDisplayName, regionName = "Sinnoh", mapAsset = mapAsset,
                    isAreaUnknown = false, pins = listOf(pin),
                    narrationText = "In $editionDisplayName, $pokemonName is chosen at Lake Verity from Professor Rowan's briefcase to defend against wild Pokémon."
                )
            }

            // D. Non-native fallback
            return PokemonHabitatMap(
                pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                editionDisplayName = editionDisplayName, regionName = regionName, mapAsset = mapAsset,
                isAreaUnknown = true,
                unknownReason = "In Pokémon $editionDisplayName, $pokemonName is not found roaming in the wild in the $regionName region. Originates from Sinnoh (Gen 4). Obtain via trading or transferring from a compatible game.",
                pins = emptyList(),
                narrationText = "In Pokémon $editionDisplayName, $pokemonName is not found roaming in the wild in the $regionName region and must be transferred or traded."
            )
        }

        // ==========================================
        // 6. GEN 5 STARTERS: Snivy (495), Tepig (498), Oshawott (501)
        // ==========================================
        if (pokemonId in listOf(495, 498, 501)) {
            // A. Legends: Arceus (Oshawott)
            if (pokemonId == 501 && (regionName == "Hisui" || cid.contains("ARCEUS") || cid.contains("PLA"))) {
                val pin = MapLocationPin(
                    id = "prelude_laventon_oshawott",
                    areaName = "Prelude Beach / Jubilife Village Galaxy Hall",
                    coordinate = MapCoordinate(0.250f, 0.450f),
                    type = MapPinType.STARTER_GIFT,
                    encounterMethod = "Starter gift from Professor Laventon",
                    rateOrLevel = "Lv. 5",
                    notes = "Chosen as your partner Pokémon in Hisui. Also spawns in Space-Time Distortions in Alabaster Icelands post-game."
                )
                return PokemonHabitatMap(
                    pokemonId = 501, pokemonName = "Oshawott", editionId = cartridgeId,
                    editionDisplayName = editionDisplayName, regionName = "Hisui", mapAsset = "hisui_pla.png",
                    isAreaUnknown = false, pins = listOf(pin),
                    narrationText = "In Pokémon Legends: Arceus, Oshawott is chosen as your starter partner from Professor Laventon in Jubilife Village."
                )
            }

            // B. Black 2 / White 2 (Aspertia City Bianca Gift)
            if (cid.contains("2") || cid.contains("BLACK 2") || cid.contains("WHITE 2")) {
                val pin = MapLocationPin(
                    id = "aspertia_bianca",
                    areaName = "Aspertia City (City Lookout)",
                    coordinate = MapCoordinate(0.180f, 0.780f),
                    type = MapPinType.STARTER_GIFT,
                    encounterMethod = "Starter gift from Bianca",
                    rateOrLevel = "Lv. 5",
                    notes = "Delivered by Bianca at the scenic Aspertia City Lookout on behalf of Professor Juniper."
                )
                return PokemonHabitatMap(
                    pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                    editionDisplayName = editionDisplayName, regionName = "Unova", mapAsset = "unova_b2w2.png",
                    isAreaUnknown = false, pins = listOf(pin),
                    narrationText = "In Pokémon $editionDisplayName, $pokemonName is received at the Aspertia City Lookout as a starter gift from Bianca."
                )
            }

            // C. Native Black / White (Nuvema Town Juniper Gift Parcel)
            val isUnova = regionName == "Unova" || cid.contains("BLACK") || cid.contains("WHITE") || cid.equals("Default", ignoreCase = true)
            if (isUnova) {
                val pin = MapLocationPin(
                    id = "nuvema_juniper",
                    areaName = "Nuvema Town (Player's House)",
                    coordinate = MapCoordinate(0.750f, 0.840f),
                    type = MapPinType.STARTER_GIFT,
                    encounterMethod = "Gift parcel from Professor Juniper",
                    rateOrLevel = "Lv. 5",
                    notes = "Delivered in a gift box to the Player's bedroom in Nuvema Town by Professor Juniper."
                )
                return PokemonHabitatMap(
                    pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                    editionDisplayName = editionDisplayName, regionName = "Unova", mapAsset = "unova_bw.png",
                    isAreaUnknown = false, pins = listOf(pin),
                    narrationText = "In $editionDisplayName, $pokemonName is received in Nuvema Town inside a gift parcel from Professor Juniper."
                )
            }

            // D. Non-native fallback
            return PokemonHabitatMap(
                pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                editionDisplayName = editionDisplayName, regionName = regionName, mapAsset = mapAsset,
                isAreaUnknown = true,
                unknownReason = "In Pokémon $editionDisplayName, $pokemonName is not found roaming in the wild in the $regionName region. Originates from Unova (Gen 5). Obtain via trading or transferring from a compatible game.",
                pins = emptyList(),
                narrationText = "In Pokémon $editionDisplayName, $pokemonName is not found roaming in the wild in the $regionName region and must be transferred or traded."
            )
        }

        // ==========================================
        // 7. GEN 6 STARTERS: Chespin (650), Fennekin (653), Froakie (656)
        // ==========================================
        if (pokemonId in listOf(650, 653, 656) && (regionName == "Kalos" || cid.contains("X") || cid.contains("Y"))) {
            val pin = MapLocationPin(
                id = "aquacorde_sycamore",
                areaName = "Aquacorde Town",
                coordinate = MapCoordinate(0.500f, 0.870f),
                type = MapPinType.STARTER_GIFT,
                encounterMethod = "Gift from Tierno & Shauna",
                rateOrLevel = "Lv. 5",
                notes = "Given by your friends Tierno and Shauna on behalf of Professor Sycamore."
            )
            return PokemonHabitatMap(
                pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                editionDisplayName = editionDisplayName, regionName = "Kalos", mapAsset = mapAsset,
                isAreaUnknown = false, pins = listOf(pin),
                narrationText = "In $editionDisplayName, $pokemonName is received in Aquacorde Town as your starter partner on behalf of Professor Sycamore."
            )
        }

        // ==========================================
        // 8. GEN 7 STARTERS: Rowlet (722), Litten (725), Popplio (728)
        // ==========================================
        if (pokemonId in listOf(722, 725, 728)) {
            // A. Legends: Arceus (Rowlet)
            if (pokemonId == 722 && (regionName == "Hisui" || cid.contains("ARCEUS") || cid.contains("PLA"))) {
                val pin = MapLocationPin(
                    id = "prelude_laventon_rowlet",
                    areaName = "Prelude Beach / Jubilife Village Galaxy Hall",
                    coordinate = MapCoordinate(0.250f, 0.450f),
                    type = MapPinType.STARTER_GIFT,
                    encounterMethod = "Starter gift from Professor Laventon",
                    rateOrLevel = "Lv. 5",
                    notes = "Chosen as your partner Pokémon in Hisui. Also spawns in Space-Time Distortions in Coronet Highlands post-game."
                )
                return PokemonHabitatMap(
                    pokemonId = 722, pokemonName = "Rowlet", editionId = cartridgeId,
                    editionDisplayName = editionDisplayName, regionName = "Hisui", mapAsset = "hisui_pla.png",
                    isAreaUnknown = false, pins = listOf(pin),
                    narrationText = "In Pokémon Legends: Arceus, Rowlet is chosen as your starter partner from Professor Laventon in Jubilife Village."
                )
            }

            // B. Native Alola (Sun, Moon, Ultra Sun, Ultra Moon)
            val isAlola = regionName == "Alola" || cid.contains("SUN") || cid.contains("MOON") || cid.equals("Default", ignoreCase = true)
            if (isAlola) {
                val isUltra = cid.contains("ULTRA")
                val pin = MapLocationPin(
                    id = "iki_town_hala",
                    areaName = if (isUltra) "Route 1 (Mahalo Approach)" else "Iki Town",
                    coordinate = MapCoordinate(0.300f, 0.650f),
                    type = MapPinType.STARTER_GIFT,
                    encounterMethod = "Starter gift from Kahuna Hala & Prof. Kukui",
                    rateOrLevel = "Lv. 5",
                    notes = "Presented by Island Kahuna Hala and Professor Kukui as your partner Pokémon."
                )
                return PokemonHabitatMap(
                    pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                    editionDisplayName = editionDisplayName, regionName = "Alola", mapAsset = mapAsset,
                    isAreaUnknown = false, pins = listOf(pin),
                    narrationText = "In $editionDisplayName, $pokemonName is chosen at ${pin.areaName} as a gift from Kahuna Hala and Professor Kukui."
                )
            }
            return null
        }

        // ==========================================
        // 9. GEN 8 STARTERS: Grookey (810), Scorbunny (813), Sobble (816)
        // ==========================================
        if (pokemonId in listOf(810, 813, 816) && (regionName == "Galar" || cid.contains("SWORD") || cid.contains("SHIELD"))) {
            val pin = MapLocationPin(
                id = "postwick_leon",
                areaName = "Postwick (Hop's House)",
                coordinate = MapCoordinate(0.500f, 0.920f),
                type = MapPinType.STARTER_GIFT,
                encounterMethod = "Starter gift from Champion Leon",
                rateOrLevel = "Lv. 5",
                notes = "Given by Champion Leon in Postwick to you and Hop at the start of your journey."
            )
            return PokemonHabitatMap(
                pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                editionDisplayName = editionDisplayName, regionName = "Galar", mapAsset = mapAsset,
                isAreaUnknown = false, pins = listOf(pin),
                narrationText = "In $editionDisplayName, $pokemonName is received in Postwick as a starter partner from Champion Leon."
            )
        }

        // ==========================================
        // 10. GEN 9 STARTERS: Sprigatito (906), Fuecoco (909), Quaxly (912)
        // ==========================================
        if (pokemonId in listOf(906, 909, 912) && (regionName == "Paldea" || cid.contains("SCARLET") || cid.contains("VIOLET"))) {
            val pin = MapLocationPin(
                id = "cabo_poco_clavell",
                areaName = "Cabo Poco (Director's House)",
                coordinate = MapCoordinate(0.420f, 0.900f),
                type = MapPinType.STARTER_GIFT,
                encounterMethod = "Starter gift from Director Clavell",
                rateOrLevel = "Lv. 5",
                notes = "Presented by Academy Director Clavell at his private residence in Cabo Poco."
            )
            return PokemonHabitatMap(
                pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                editionDisplayName = editionDisplayName, regionName = "Paldea", mapAsset = mapAsset,
                isAreaUnknown = false, pins = listOf(pin),
                narrationText = "In $editionDisplayName, $pokemonName is chosen in Cabo Poco as a starter gift from Director Clavell."
            )
        }

        return null
    }

    /**
     * Resolves iconic legendaries and static encounters (Mewtwo, Articuno, Zapdos, Moltres, Snorlax, Lapras, Eevee, Lucario, Beldum, etc.)
     */
    private fun resolveLegendaryOrStatic(
        pokemonId: Int,
        pokemonName: String,
        cartridgeId: String,
        regionName: String,
        mapAsset: String,
        editionDisplayName: String
    ): PokemonHabitatMap? {
        val cid = cartridgeId.uppercase(Locale.ROOT)

        // Eevee (#133) Gifts across games
        if (pokemonId == 133) {
            when {
                regionName == "Kanto" || cid.contains("RED") || cid.contains("BLUE") || cid.contains("YELLOW") || cid.contains("FIRE") || cid.contains("LEAF") -> {
                    val pin = MapLocationPin("eevee_celadon", "Celadon Mansion (Roof Room)", MapCoordinate(0.480f, 0.500f), MapPinType.SPECIAL_GIFT, "Poké Ball on table in rooftop room", "Lv. 25", "Enter through the back entrance of Celadon Mansion to reach the roof.")
                    return PokemonHabitatMap(133, pokemonName, cartridgeId, editionDisplayName, "Kanto", mapAsset, false, null, listOf(pin), "Eevee is found inside Celadon Mansion, left in a Poké Ball on the rooftop table.")
                }
                regionName == "Johto" || cid.contains("GOLD") || cid.contains("SILVER") || cid.contains("CRYSTAL") || cid.contains("HEART") || cid.contains("SOUL") -> {
                    val pin = MapLocationPin("eevee_goldenrod", "Goldenrod City (Bill's House)", MapCoordinate(0.320f, 0.620f), MapPinType.SPECIAL_GIFT, "Gift from Pokémaniac Bill", "Lv. 20 (GSC) / Lv. 5 (HGSS)", "Visit Bill's house in Goldenrod City after meeting him in Ecruteak City.")
                    return PokemonHabitatMap(133, pokemonName, cartridgeId, editionDisplayName, "Johto", mapAsset, false, null, listOf(pin), "Eevee is gifted by Bill at his family home in Goldenrod City.")
                }
                regionName == "Sinnoh" || cid.contains("DIAMOND") || cid.contains("PEARL") || cid.contains("PLATINUM") || cid.contains("BDSP") -> {
                    val pin = MapLocationPin("eevee_hearthome", "Hearthome City (Bebe's House)", MapCoordinate(0.520f, 0.520f), MapPinType.SPECIAL_GIFT, "Gift from Bebe", "Lv. 20", "Gifted by PC storage creator Bebe in Hearthome City.")
                    return PokemonHabitatMap(133, pokemonName, cartridgeId, editionDisplayName, "Sinnoh", mapAsset, false, null, listOf(pin), "Eevee is gifted by Bebe in Hearthome City next to the Pokémon Center.")
                }
            }
        }

        // Lapras (#131) Gifts & Statics
        if (pokemonId == 131) {
            when {
                regionName == "Kanto" || cid.contains("RED") || cid.contains("BLUE") || cid.contains("FIRE") || cid.contains("LEAF") -> {
                    val pin = MapLocationPin("lapras_silph", "Silph Co. (7F)", MapCoordinate(0.640f, 0.500f), MapPinType.SPECIAL_GIFT, "Gift from Silph Co. employee", "Lv. 15 (Gen 1) / Lv. 25 (FRLG)", "Given by an employee fleeing Team Rocket on the 7th floor of Silph Co.")
                    return PokemonHabitatMap(131, pokemonName, cartridgeId, editionDisplayName, "Kanto", mapAsset, false, null, listOf(pin), "Lapras is received as a gift inside Silph Co. headquarters in Saffron City.")
                }
                regionName == "Johto" || cid.contains("GOLD") || cid.contains("SILVER") || cid.contains("HEART") || cid.contains("SOUL") -> {
                    val pin = MapLocationPin("lapras_union_cave", "Union Cave (B2F Deep Water)", MapCoordinate(0.480f, 0.720f), MapPinType.LEGENDARY_STATIC, "Friday Static Encounter (Surf)", "Lv. 20", "Appears every Friday in the subterranean waters of Union Cave B2F.")
                    return PokemonHabitatMap(131, pokemonName, cartridgeId, editionDisplayName, "Johto", mapAsset, false, null, listOf(pin), "Lapras appears as a static encounter in the deepest waters of Union Cave every Friday.")
                }
                regionName == "Kalos" || cid.contains("X") || cid.contains("Y") -> {
                    val pin = MapLocationPin("lapras_kalos_r12", "Route 12 (Fourrage Road)", MapCoordinate(0.580f, 0.380f), MapPinType.SPECIAL_GIFT, "Gift from Pokémon Breeder", "Lv. 30", "Gifted by a Pokémon Breeder near the beach entrance of Route 12.")
                    return PokemonHabitatMap(131, pokemonName, cartridgeId, editionDisplayName, "Kalos", mapAsset, false, null, listOf(pin), "Lapras is received as a gift from a Pokémon Breeder on Route 12 in Kalos.")
                }
            }
        }

        // Snorlax (#143)
        if (pokemonId == 143) {
            when {
                regionName == "Kanto" || cid.contains("RED") || cid.contains("BLUE") || cid.contains("YELLOW") || cid.contains("FIRE") || cid.contains("LEAF") -> {
                    val pins = listOf(
                        MapLocationPin("snorlax_route12", "Route 12 (Silence Bridge)", MapCoordinate(0.810f, 0.650f), MapPinType.SPECIAL_GIFT, "Sleeping obstacle (Poké Flute)", "Lv. 30", "Awakened by playing the Poké Flute."),
                        MapLocationPin("snorlax_route16", "Route 16 (Cycling Road Gate)", MapCoordinate(0.360f, 0.500f), MapPinType.SPECIAL_GIFT, "Sleeping obstacle (Poké Flute)", "Lv. 30", "Blocks western passage out of Celadon City.")
                    )
                    return PokemonHabitatMap(143, pokemonName, cartridgeId, editionDisplayName, "Kanto", mapAsset, false, null, pins, "Snorlax is found asleep on Route 12 and Route 16, requiring a Poké Flute to awaken and battle.")
                }
                regionName == "Kalos" || cid.contains("X") || cid.contains("Y") -> {
                    val pin = MapLocationPin("snorlax_kalos_r7", "Route 7 (Rivière Walk Bridge)", MapCoordinate(0.420f, 0.600f), MapPinType.SPECIAL_GIFT, "Sleeping obstacle (Poké Flute)", "Lv. 15", "Blocks the river bridge on Route 7 until awakened by the Poké Flute from Parfum Palace.")
                    return PokemonHabitatMap(143, pokemonName, cartridgeId, editionDisplayName, "Kalos", mapAsset, false, null, listOf(pin), "Snorlax is asleep on the Route 7 bridge, requiring the Poké Flute to awaken and battle.")
                }
            }
        }

        // Lucario (#448) & Riolu (#447)
        if (pokemonId in listOf(447, 448)) {
            if (regionName == "Kalos" || cid.contains("X") || cid.contains("Y")) {
                val pin = MapLocationPin("lucario_shalour", "Tower of Mastery (Shalour City)", MapCoordinate(0.280f, 0.380f), MapPinType.SPECIAL_GIFT, "Gift from Successor Korrina", "Lv. 32 (Holding Lucarionite)", "Joins your team after your Mega Evolution battle against Korrina at the summit of the Tower of Mastery.")
                return PokemonHabitatMap(pokemonId, pokemonName, cartridgeId, editionDisplayName, "Kalos", mapAsset, false, null, listOf(pin), "Lucario is gifted by Korrina atop the Tower of Mastery in Shalour City, holding Lucarionite!")
            }
            if (regionName == "Sinnoh" || cid.contains("DIAMOND") || cid.contains("PEARL") || cid.contains("PLATINUM") || cid.contains("BDSP")) {
                val pin = MapLocationPin("riolu_iron_island", "Iron Island Caverns", MapCoordinate(0.300f, 0.220f), MapPinType.SPECIAL_GIFT, "Egg Gift from Riley", "Egg (Hatches into Riolu Lv. 1)", "Rewarded by aura guardian Riley after teaming up to clear Team Galactic from Iron Island.")
                return PokemonHabitatMap(pokemonId, pokemonName, cartridgeId, editionDisplayName, "Sinnoh", mapAsset, false, null, listOf(pin), "Riolu is received as an egg from Riley deep inside the caverns of Iron Island.")
            }
        }

        // Beldum (#374) Hoenn Gift
        if (pokemonId == 374 && (regionName == "Hoenn" || cid.contains("RUBY") || cid.contains("SAPPHIRE") || cid.contains("EMERALD"))) {
            val pin = MapLocationPin("beldum_mossdeep", "Mossdeep City (Steven's House)", MapCoordinate(0.850f, 0.450f), MapPinType.SPECIAL_GIFT, "Poké Ball left on table", "Lv. 5", "Left on the table inside Steven's house with a letter after you enter the Hall of Fame.")
            return PokemonHabitatMap(374, pokemonName, cartridgeId, editionDisplayName, "Hoenn", mapAsset, false, null, listOf(pin), "Beldum is found inside Steven's house in Mossdeep City, left as a post-game gift on the table.")
        }

        // Kanto Legendaries
        if (regionName == "Kanto") {
            when (pokemonId) {
                150 -> {
                    val pin = MapLocationPin("cerulean_cave", "Cerulean Cave (B1F)", MapCoordinate(0.590f, 0.340f), MapPinType.LEGENDARY_STATIC, "Static Legendary encounter", "Lv. 70", "Guarded in the deepest recesses of Cerulean Cave. Accessible only after defeating the Pokémon League.")
                    return PokemonHabitatMap(150, pokemonName, cartridgeId, editionDisplayName, "Kanto", mapAsset, false, null, listOf(pin), "Mewtwo is located in the deepest chamber of Cerulean Cave, encounterable at Level 70 after entering the Hall of Fame.")
                }
                145 -> {
                    val pin = MapLocationPin("power_plant_zapdos", "Kanto Power Plant", MapCoordinate(0.748f, 0.400f), MapPinType.LEGENDARY_STATIC, "Static Legendary encounter", "Lv. 50", "Perched at the exit of the abandoned Kanto Power Plant on Route 10.")
                    return PokemonHabitatMap(145, pokemonName, cartridgeId, editionDisplayName, "Kanto", mapAsset, false, null, listOf(pin), "Zapdos is perched at the abandoned Power Plant on Route 10, awaiting a static encounter at Level 50.")
                }
                144 -> {
                    val pin = MapLocationPin("seafoam_articuno", "Seafoam Islands (B4F)", MapCoordinate(0.460f, 0.880f), MapPinType.LEGENDARY_STATIC, "Static Legendary encounter", "Lv. 50", "Requires solving the boulder-pushing current puzzles to reach the bottom cavern.")
                    return PokemonHabitatMap(144, pokemonName, cartridgeId, editionDisplayName, "Kanto", mapAsset, false, null, listOf(pin), "Articuno resides deep inside Seafoam Islands on floor B4F, encounterable at Level 50.")
                }
                146 -> {
                    val isFRLG = cid.contains("FIRE") || cid.contains("LEAF")
                    val pin = if (isFRLG) {
                        MapLocationPin("mt_ember_moltres", "Mt. Ember Summit (One Island)", MapCoordinate(0.880f, 0.880f), MapPinType.LEGENDARY_STATIC, "Static Legendary encounter", "Lv. 50", "Located atop the peak of Mt. Ember in the Sevii Islands.")
                    } else {
                        MapLocationPin("victory_road_moltres", "Victory Road (2F)", MapCoordinate(0.150f, 0.380f), MapPinType.LEGENDARY_STATIC, "Static Legendary encounter", "Lv. 50", "Nestled in the caverns of Victory Road before the Indigo Plateau.")
                    }
                    return PokemonHabitatMap(146, pokemonName, cartridgeId, editionDisplayName, "Kanto", mapAsset, false, null, listOf(pin), "Moltres is encountered as a static Legendary at Level 50 in ${pin.areaName}.")
                }
            }
        }

        // Kalos Legendaries
        if (regionName == "Kalos") {
            when (pokemonId) {
                716 -> {
                    val pin = MapLocationPin("kalos_geosenge_xerneas", "Team Flare Secret HQ (Geosenge Town)", MapCoordinate(0.320f, 0.480f), MapPinType.LEGENDARY_STATIC, "Story Encounter (Geomancy)", "Lv. 50 (X Exclusive)", "Awakened from the legendary tree inside the deepest level of Team Flare Secret HQ.")
                    return PokemonHabitatMap(716, pokemonName, cartridgeId, editionDisplayName, "Kalos", mapAsset, false, null, listOf(pin), "In Pokémon X, Xerneas is awakened inside the Team Flare Secret HQ in Geosenge Town.")
                }
                717 -> {
                    val pin = MapLocationPin("kalos_geosenge_yveltal", "Team Flare Secret HQ (Geosenge Town)", MapCoordinate(0.320f, 0.480f), MapPinType.LEGENDARY_STATIC, "Story Encounter (Oblivion Wing)", "Lv. 50 (Y Exclusive)", "Awakened from the legendary cocoon inside the deepest level of Team Flare Secret HQ.")
                    return PokemonHabitatMap(717, pokemonName, cartridgeId, editionDisplayName, "Kalos", mapAsset, false, null, listOf(pin), "In Pokémon Y, Yveltal is awakened inside the Team Flare Secret HQ in Geosenge Town.")
                }
                718 -> {
                    val pin = MapLocationPin("kalos_terminus_zygarde", "Terminus Cave (B3F)", MapCoordinate(0.850f, 0.580f), MapPinType.LEGENDARY_STATIC, "Static Legendary encounter", "Lv. 70 (50% Forme)", "Awaiting battle in the deepest chamber of Terminus Cave.")
                    return PokemonHabitatMap(718, pokemonName, cartridgeId, editionDisplayName, "Kalos", mapAsset, false, null, listOf(pin), "Zygarde rests in the deepest chamber of Terminus Cave at Level 70.")
                }
                150 -> {
                    val pin = MapLocationPin("kalos_unknown_dungeon_mewtwo", "Unknown Dungeon (Pokémon Village)", MapCoordinate(0.420f, 0.880f), MapPinType.LEGENDARY_STATIC, "Static Post-Game Encounter", "Lv. 70 (Holding Mewtwonite)", "Deep inside the cave in Pokémon Village after entering the Hall of Fame.")
                    return PokemonHabitatMap(150, pokemonName, cartridgeId, editionDisplayName, "Kalos", mapAsset, false, null, listOf(pin), "In Pokémon X and Y, Mewtwo is located inside the Unknown Dungeon in Pokémon Village at Level 70.")
                }
            }
        }

        // Hoenn Legendaries
        if (regionName == "Hoenn") {
            when (pokemonId) {
                382 -> {
                    val pin = MapLocationPin("hoenn_cave_of_origin_kyogre", "Cave of Origin (Sootopolis City)", MapCoordinate(0.820f, 0.580f), MapPinType.LEGENDARY_STATIC, "Story Encounter", "Lv. 45 (Sapphire) / Lv. 70 (Emerald) / Lv. 45 Primal (Alpha Sapphire)", "Encountered in the deepest chamber of Cave of Origin.")
                    return PokemonHabitatMap(382, pokemonName, cartridgeId, editionDisplayName, "Hoenn", mapAsset, false, null, listOf(pin), "Kyogre is awakened in the Cave of Origin in Sootopolis City.")
                }
                383 -> {
                    val pin = MapLocationPin("hoenn_cave_of_origin_groudon", "Cave of Origin (Sootopolis City)", MapCoordinate(0.820f, 0.580f), MapPinType.LEGENDARY_STATIC, "Story Encounter", "Lv. 45 (Ruby) / Lv. 70 (Emerald) / Lv. 45 Primal (Omega Ruby)", "Encountered in the deepest chamber of Cave of Origin.")
                    return PokemonHabitatMap(383, pokemonName, cartridgeId, editionDisplayName, "Hoenn", mapAsset, false, null, listOf(pin), "Groudon is awakened in the Cave of Origin in Sootopolis City.")
                }
                384 -> {
                    val pin = MapLocationPin("hoenn_sky_pillar_rayquaza", "Sky Pillar (Summit)", MapCoordinate(0.720f, 0.820f), MapPinType.LEGENDARY_STATIC, "Apex Legendary Encounter", "Lv. 70", "Perched atop the summit of Sky Pillar on Route 131.")
                    return PokemonHabitatMap(384, pokemonName, cartridgeId, editionDisplayName, "Hoenn", mapAsset, false, null, listOf(pin), "Rayquaza awaits atop the Sky Pillar on Route 131 at Level 70.")
                }
            }
        }

        // Sinnoh Legendaries
        if (regionName == "Sinnoh") {
            when (pokemonId) {
                483 -> {
                    val pin = MapLocationPin("sinnoh_spear_pillar_dialga", "Spear Pillar (Mt. Coronet Summit)", MapCoordinate(0.500f, 0.350f), MapPinType.LEGENDARY_STATIC, "Apex Legendary Encounter", "Lv. 47 (Diamond) / Lv. 70 (Platinum)", "Summoned atop Spear Pillar.")
                    return PokemonHabitatMap(483, pokemonName, cartridgeId, editionDisplayName, "Sinnoh", mapAsset, false, null, listOf(pin), "Dialga appears atop Spear Pillar at the summit of Mt. Coronet.")
                }
                484 -> {
                    val pin = MapLocationPin("sinnoh_spear_pillar_palkia", "Spear Pillar (Mt. Coronet Summit)", MapCoordinate(0.500f, 0.350f), MapPinType.LEGENDARY_STATIC, "Apex Legendary Encounter", "Lv. 47 (Pearl) / Lv. 70 (Platinum)", "Summoned atop Spear Pillar.")
                    return PokemonHabitatMap(484, pokemonName, cartridgeId, editionDisplayName, "Sinnoh", mapAsset, false, null, listOf(pin), "Palkia appears atop Spear Pillar at the summit of Mt. Coronet.")
                }
                487 -> {
                    val pin = MapLocationPin("sinnoh_distortion_world_giratina", "Distortion World / Turnback Cave", MapCoordinate(0.780f, 0.550f), MapPinType.LEGENDARY_STATIC, "Apex Legendary Encounter", "Lv. 47 (Platinum) / Lv. 70 (DP)", "Encountered in the Distortion World or deep inside Turnback Cave.")
                    return PokemonHabitatMap(487, pokemonName, cartridgeId, editionDisplayName, "Sinnoh", mapAsset, false, null, listOf(pin), "Giratina is encountered in the Distortion World or deep in Turnback Cave.")
                }
            }
        }

        // Unova Legendaries
        if (regionName == "Unova") {
            when (pokemonId) {
                643 -> {
                    val pin = MapLocationPin("unova_n_castle_reshiram", "N's Castle / Dragonspiral Tower", MapCoordinate(0.500f, 0.200f), MapPinType.LEGENDARY_STATIC, "Story Encounter", "Lv. 50 (Black) / Lv. 70 (White 2)", "Awakened from the Light Stone.")
                    return PokemonHabitatMap(643, pokemonName, cartridgeId, editionDisplayName, "Unova", mapAsset, false, null, listOf(pin), "Reshiram awakens from the Light Stone at N's Castle / Dragonspiral Tower.")
                }
                644 -> {
                    val pin = MapLocationPin("unova_n_castle_zekrom", "N's Castle / Dragonspiral Tower", MapCoordinate(0.500f, 0.200f), MapPinType.LEGENDARY_STATIC, "Story Encounter", "Lv. 50 (White) / Lv. 70 (Black 2)", "Awakened from the Dark Stone.")
                    return PokemonHabitatMap(644, pokemonName, cartridgeId, editionDisplayName, "Unova", mapAsset, false, null, listOf(pin), "Zekrom awakens from the Dark Stone at N's Castle / Dragonspiral Tower.")
                }
                646 -> {
                    val pin = MapLocationPin("unova_giant_chasm_kyurem", "Giant Chasm (Crater Cavern)", MapCoordinate(0.780f, 0.250f), MapPinType.LEGENDARY_STATIC, "Apex Legendary Encounter", "Lv. 75 (BW) / Lv. 70 (B2W2)", "Resides deep within the icy crater cavern of Giant Chasm.")
                    return PokemonHabitatMap(646, pokemonName, cartridgeId, editionDisplayName, "Unova", mapAsset, false, null, listOf(pin), "Kyurem resides deep in the icy crater of Giant Chasm.")
                }
            }
        }

        return null
    }

    /**
     * Resolves wild encounter routes for common & iconic species across regions.
     */
    private fun resolveWildEncounters(
        pokemonId: Int,
        pokemonName: String,
        cartridgeId: String,
        regionName: String,
        mapAsset: String,
        editionDisplayName: String
    ): PokemonHabitatMap? {
        // Pokémon GO Biomes
        if (regionName == "Pokémon GO") {
            val pins = listOf(
                MapLocationPin("go_wild", "Wild Biome Spawns", MapCoordinate(0.500f, 0.500f), MapPinType.POKEMON_GO_BIOME, "Wild World Map", "Standard", "Spawns influenced by local weather & active seasonal events."),
                MapLocationPin("go_eggs", "Egg Hatches", MapCoordinate(0.250f, 0.350f), MapPinType.POKEMON_GO_BIOME, "2km / 5km / 10km Eggs", "Egg Hatch", "Obtained from Pokéstops and Gyms."),
                MapLocationPin("go_research", "Field Research & Raids", MapCoordinate(0.750f, 0.650f), MapPinType.POKEMON_GO_BIOME, "Field Tasks & Raid Battles", "Event Encounter", "Special Research task encounter reward.")
            )
            return PokemonHabitatMap(
                pokemonId = pokemonId, pokemonName = pokemonName, editionId = cartridgeId,
                editionDisplayName = editionDisplayName, regionName = "Pokémon GO", mapAsset = mapAsset,
                isAreaUnknown = false, pins = pins,
                narrationText = "In Pokémon GO, $pokemonName is encountered in the wild across biomes, through egg hatches, and in Field Research tasks."
            )
        }

        // Kanto Wild Encounters
        if (regionName == "Kanto") {
            when (pokemonId) {
                // Pikachu (#25) in Red/Blue/FireRed
                25 -> {
                    val isFRLG = cartridgeId.uppercase().contains("FIRE") || cartridgeId.uppercase().contains("LEAF")
                    val vForestCoord = if (isFRLG) MapCoordinate(0.150f, 0.500f) else MapCoordinate(0.224f, 0.489f)
                    val powerPlantCoord = if (isFRLG) MapCoordinate(0.800f, 0.400f) else MapCoordinate(0.748f, 0.400f)

                    val pins = listOf(
                        MapLocationPin("viridian_forest_pika", "Viridian Forest", vForestCoord, MapPinType.WILD_ROUTE, "Tall Grass", "Rare (5% spawn · Lv. 3-5)"),
                        MapLocationPin("power_plant_pika", "Power Plant", powerPlantCoord, MapPinType.WILD_ROUTE, "Wild Building Area", "Uncommon (20-25% · Lv. 20-24)")
                    )
                    return PokemonHabitatMap(
                        pokemonId = 25, pokemonName = pokemonName, editionId = cartridgeId,
                        editionDisplayName = editionDisplayName, regionName = "Kanto", mapAsset = mapAsset,
                        isAreaUnknown = false, pins = pins,
                        narrationText = "In Kanto, Pikachu is commonly found in Viridian Forest at low levels, and inside the abandoned Power Plant."
                    )
                }
                // Pidgey (#16)
                16 -> {
                    val pins = listOf(
                        MapLocationPin("pidgey_r1", "Route 1", MapCoordinate(0.250f, 0.690f), MapPinType.WILD_ROUTE, "Tall Grass", "Very Common (50% · Lv. 2-5)"),
                        MapLocationPin("pidgey_r2", "Route 2", MapCoordinate(0.250f, 0.490f), MapPinType.WILD_ROUTE, "Tall Grass", "Common (40% · Lv. 3-5)"),
                        MapLocationPin("pidgey_r3", "Route 3", MapCoordinate(0.360f, 0.380f), MapPinType.WILD_ROUTE, "Tall Grass", "Common (30% · Lv. 6-8)")
                    )
                    return PokemonHabitatMap(
                        pokemonId = 16, pokemonName = pokemonName, editionId = cartridgeId,
                        editionDisplayName = editionDisplayName, regionName = "Kanto", mapAsset = mapAsset,
                        isAreaUnknown = false, pins = pins,
                        narrationText = "Pidgey is abundantly found in tall grass across Routes 1, 2, and 3 throughout Kanto."
                    )
                }
                // Rattata (#19)
                19 -> {
                    val pins = listOf(
                        MapLocationPin("rat_r1", "Route 1", MapCoordinate(0.250f, 0.690f), MapPinType.WILD_ROUTE, "Tall Grass", "Common (50% · Lv. 2-4)"),
                        MapLocationPin("rat_r2", "Route 2", MapCoordinate(0.250f, 0.490f), MapPinType.WILD_ROUTE, "Tall Grass", "Common (45% · Lv. 3-5)"),
                        MapLocationPin("rat_r22", "Route 22", MapCoordinate(0.150f, 0.600f), MapPinType.WILD_ROUTE, "Tall Grass", "Common (50% · Lv. 3-5)")
                    )
                    return PokemonHabitatMap(
                        pokemonId = 19, pokemonName = pokemonName, editionId = cartridgeId,
                        editionDisplayName = editionDisplayName, regionName = "Kanto", mapAsset = mapAsset,
                        isAreaUnknown = false, pins = pins,
                        narrationText = "Rattata is found commonly in tall grass across Route 1, Route 2, and Route 22."
                    )
                }
                // Caterpie (#10)
                10 -> {
                    val pins = listOf(
                        MapLocationPin("cat_r2", "Route 2", MapCoordinate(0.250f, 0.490f), MapPinType.WILD_ROUTE, "Tall Grass", "Common (15-45% · Lv. 3-5)"),
                        MapLocationPin("cat_vf", "Viridian Forest", MapCoordinate(0.224f, 0.489f), MapPinType.WILD_ROUTE, "Tall Grass", "Abundant (50% · Lv. 3-6)"),
                        MapLocationPin("cat_r24", "Route 24 & 25", MapCoordinate(0.640f, 0.250f), MapPinType.WILD_ROUTE, "Tall Grass", "Common (20% · Lv. 7-10)")
                    )
                    return PokemonHabitatMap(
                        pokemonId = 10, pokemonName = pokemonName, editionId = cartridgeId,
                        editionDisplayName = editionDisplayName, regionName = "Kanto", mapAsset = mapAsset,
                        isAreaUnknown = false, pins = pins,
                        narrationText = "Caterpie is found abundantly in Viridian Forest and along Route 2."
                    )
                }
                // Weedle (#13)
                13 -> {
                    val pins = listOf(
                        MapLocationPin("weed_r2", "Route 2", MapCoordinate(0.250f, 0.490f), MapPinType.WILD_ROUTE, "Tall Grass", "Common (15-45% · Lv. 3-5)"),
                        MapLocationPin("weed_vf", "Viridian Forest", MapCoordinate(0.224f, 0.489f), MapPinType.WILD_ROUTE, "Tall Grass", "Abundant (50% · Lv. 3-6)"),
                        MapLocationPin("weed_r24", "Route 24 & 25", MapCoordinate(0.640f, 0.250f), MapPinType.WILD_ROUTE, "Tall Grass", "Common (20% · Lv. 7-10)")
                    )
                    return PokemonHabitatMap(
                        pokemonId = 13, pokemonName = pokemonName, editionId = cartridgeId,
                        editionDisplayName = editionDisplayName, regionName = "Kanto", mapAsset = mapAsset,
                        isAreaUnknown = false, pins = pins,
                        narrationText = "Weedle is found in tall grass across Viridian Forest and Route 2."
                    )
                }
                // Zubat (#41)
                41 -> {
                    val pins = listOf(
                        MapLocationPin("zubat_mt_moon", "Mt. Moon", MapCoordinate(0.470f, 0.380f), MapPinType.CAVE_DUNGEON, "Cave Encounter", "Abundant (79% · Lv. 7-12)"),
                        MapLocationPin("zubat_rock_tunnel", "Rock Tunnel", MapCoordinate(0.810f, 0.380f), MapPinType.CAVE_DUNGEON, "Cave Encounter", "Common (50% · Lv. 15-18)"),
                        MapLocationPin("zubat_seafoam", "Seafoam Islands", MapCoordinate(0.460f, 0.880f), MapPinType.CAVE_DUNGEON, "Cave Encounter", "Common (40% · Lv. 26-30)")
                    )
                    return PokemonHabitatMap(
                        pokemonId = 41, pokemonName = pokemonName, editionId = cartridgeId,
                        editionDisplayName = editionDisplayName, regionName = "Kanto", mapAsset = mapAsset,
                        isAreaUnknown = false, pins = pins,
                        narrationText = "Zubat is ubiquitous in every dark cavern in Kanto, including Mt. Moon and Rock Tunnel."
                    )
                }
                // Geodude (#74)
                74 -> {
                    val pins = listOf(
                        MapLocationPin("geo_mt_moon", "Mt. Moon", MapCoordinate(0.470f, 0.380f), MapPinType.CAVE_DUNGEON, "Cave Encounter", "Common (20-30% · Lv. 8-10)"),
                        MapLocationPin("geo_rock_tunnel", "Rock Tunnel", MapCoordinate(0.810f, 0.380f), MapPinType.CAVE_DUNGEON, "Cave Encounter", "Abundant (35% · Lv. 16-18)"),
                        MapLocationPin("geo_victory", "Victory Road", MapCoordinate(0.150f, 0.380f), MapPinType.CAVE_DUNGEON, "Cave Encounter", "Common (20% · Lv. 36-40)")
                    )
                    return PokemonHabitatMap(
                        pokemonId = 74, pokemonName = pokemonName, editionId = cartridgeId,
                        editionDisplayName = editionDisplayName, regionName = "Kanto", mapAsset = mapAsset,
                        isAreaUnknown = false, pins = pins,
                        narrationText = "Geodude is commonly encountered in mountainous caverns including Mt. Moon and Rock Tunnel."
                    )
                }
                // Magikarp (#129)
                129 -> {
                    val pins = listOf(
                        MapLocationPin("karp_pallet", "Pallet Town Waters", MapCoordinate(0.250f, 0.770f), MapPinType.FISHING_SPOT, "Old Rod / Good Rod", "100% with Old Rod"),
                        MapLocationPin("karp_vermilion", "Vermilion City Port", MapCoordinate(0.640f, 0.610f), MapPinType.WATER_SURF, "Surfing / Fishing", "Common (70%)"),
                        MapLocationPin("karp_safari", "Safari Zone Waters", MapCoordinate(0.580f, 0.760f), MapPinType.FISHING_SPOT, "Super Rod", "Common (50%)")
                    )
                    return PokemonHabitatMap(
                        pokemonId = 129, pokemonName = pokemonName, editionId = cartridgeId,
                        editionDisplayName = editionDisplayName, regionName = "Kanto", mapAsset = mapAsset,
                        isAreaUnknown = false, pins = pins,
                        narrationText = "Magikarp can be reeled in from virtually any body of water across Kanto using an Old Rod."
                    )
                }
                // Abra (#63)
                63 -> {
                    val pins = listOf(
                        MapLocationPin("abra_r24", "Route 24 & 25", MapCoordinate(0.640f, 0.250f), MapPinType.WILD_ROUTE, "Tall Grass", "Uncommon (15% · Lv. 8-12)"),
                        MapLocationPin("abra_game_corner", "Rocket Game Corner (Celadon)", MapCoordinate(0.480f, 0.500f), MapPinType.SPECIAL_GIFT, "Prize exchange (180 Coins)", "Lv. 9", "Teleports immediately if encountered in wild.")
                    )
                    return PokemonHabitatMap(
                        pokemonId = 63, pokemonName = pokemonName, editionId = cartridgeId,
                        editionDisplayName = editionDisplayName, regionName = "Kanto", mapAsset = mapAsset,
                        isAreaUnknown = false, pins = pins,
                        narrationText = "Abra is found on Route 24 and 25, or purchased as a prize at the Rocket Game Corner in Celadon City."
                    )
                }
                // Gastly (#92)
                92 -> {
                    val pin = MapLocationPin(
                        id = "gastly_tower",
                        areaName = "Pokémon Tower (Lavender Town)",
                        coordinate = MapCoordinate(0.810f, 0.500f),
                        type = MapPinType.CAVE_DUNGEON,
                        encounterMethod = "Haunted Tower (3F - 7F)",
                        rateOrLevel = "Abundant (80-90% · Lv. 18-24)",
                        notes = "Requires the Silph Scope to unmask spirits and capture."
                    )
                    return PokemonHabitatMap(
                        pokemonId = 92, pokemonName = pokemonName, editionId = cartridgeId,
                        editionDisplayName = editionDisplayName, regionName = "Kanto", mapAsset = mapAsset,
                        isAreaUnknown = false, pins = listOf(pin),
                        narrationText = "Gastly haunts the Pokémon Tower in Lavender Town, requiring a Silph Scope to battle."
                    )
                }
                // Onix (#95)
                95 -> {
                    val pin = MapLocationPin(
                        id = "onix_rock_tunnel",
                        areaName = "Rock Tunnel (B1F)",
                        coordinate = MapCoordinate(0.810f, 0.380f),
                        type = MapPinType.CAVE_DUNGEON,
                        encounterMethod = "Cave Encounter",
                        rateOrLevel = "Uncommon (10-15% · Lv. 15-17)",
                        notes = "Also wielded by Brock at the Pewter City Gym."
                    )
                    return PokemonHabitatMap(
                        pokemonId = 95, pokemonName = pokemonName, editionId = cartridgeId,
                        editionDisplayName = editionDisplayName, regionName = "Kanto", mapAsset = mapAsset,
                        isAreaUnknown = false, pins = listOf(pin),
                        narrationText = "Onix is encountered in the lower level of Rock Tunnel and on Victory Road."
                    )
                }
                // Dratini (#147)
                147 -> {
                    val pins = listOf(
                        MapLocationPin("dratini_safari", "Safari Zone (Area 1-3)", MapCoordinate(0.580f, 0.760f), MapPinType.FISHING_SPOT, "Super Rod fishing", "Rare (15-25% · Lv. 15)"),
                        MapLocationPin("dratini_game_corner", "Rocket Game Corner", MapCoordinate(0.480f, 0.500f), MapPinType.SPECIAL_GIFT, "Prize exchange (2800 / 4600 Coins)", "Lv. 18-24")
                    )
                    return PokemonHabitatMap(
                        pokemonId = 147, pokemonName = pokemonName, editionId = cartridgeId,
                        editionDisplayName = editionDisplayName, regionName = "Kanto", mapAsset = mapAsset,
                        isAreaUnknown = false, pins = pins,
                        narrationText = "Dratini can be reeled in with a Super Rod in the Safari Zone, or obtained at the Rocket Game Corner."
                    )
                }
            }
        }

        return null
    }

    /**
     * Resolves Evolutions, Formes, and Non-Native species (Classic Pokédex "Area Unknown" state)
     */
    private fun resolveEvolutionOrAreaUnknown(
        pokemonId: Int,
        pokemonName: String,
        cartridgeId: String,
        regionName: String,
        mapAsset: String,
        editionDisplayName: String
    ): PokemonHabitatMap {
        val (reason, audio) = when {
            // Stage 1 & 2 Starters (Canonical evolution-only species in mainline games)
            // Gen 1
            pokemonId == 2 -> Pair("Evolves from Bulbasaur at Level 16. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Bulbasaur at Level 16 and is not found wild in $regionName.")
            pokemonId == 3 -> Pair("Evolves from Ivysaur at Level 32 (Bulbasaur starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Ivysaur at Level 32 and is not found wild in $regionName.")
            pokemonId == 5 -> Pair("Evolves from Charmander at Level 16. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Charmander at Level 16 and is not found wild in $regionName.")
            pokemonId == 6 -> Pair("Evolves from Charmeleon at Level 36 (Charmander starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Charmeleon at Level 36 and is not found wild in $regionName.")
            pokemonId == 8 -> Pair("Evolves from Squirtle at Level 16. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Squirtle at Level 16 and is not found wild in $regionName.")
            pokemonId == 9 -> Pair("Evolves from Wartortle at Level 36 (Squirtle starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Wartortle at Level 36 and is not found wild in $regionName.")

            // Gen 2
            pokemonId == 153 -> Pair("Evolves from Chikorita at Level 16. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Chikorita at Level 16 and is not found wild in $regionName.")
            pokemonId == 154 -> Pair("Evolves from Bayleef at Level 32 (Chikorita starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Bayleef at Level 32 and is not found wild in $regionName.")
            pokemonId == 156 -> Pair("Evolves from Cyndaquil at Level 14. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Cyndaquil at Level 14 and is not found wild in $regionName.")
            pokemonId == 157 -> Pair("Evolves from Quilava at Level 36 (Cyndaquil starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Quilava at Level 36 and is not found wild in $regionName.")
            pokemonId == 159 -> Pair("Evolves from Totodile at Level 18. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Totodile at Level 18 and is not found wild in $regionName.")
            pokemonId == 160 -> Pair("Evolves from Croconaw at Level 30 (Totodile starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Croconaw at Level 30 and is not found wild in $regionName.")

            // Gen 3
            pokemonId == 253 -> Pair("Evolves from Treecko at Level 16. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Treecko at Level 16 and is not found wild in $regionName.")
            pokemonId == 254 -> Pair("Evolves from Grovyle at Level 36 (Treecko starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Grovyle at Level 36 and is not found wild in $regionName.")
            pokemonId == 256 -> Pair("Evolves from Torchic at Level 16. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Torchic at Level 16 and is not found wild in $regionName.")
            pokemonId == 257 -> Pair("Evolves from Combusken at Level 36 (Torchic starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Combusken at Level 36 and is not found wild in $regionName.")
            pokemonId == 259 -> Pair("Evolves from Mudkip at Level 16. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Mudkip at Level 16 and is not found wild in $regionName.")
            pokemonId == 260 -> Pair("Evolves from Marshtomp at Level 36 (Mudkip starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Marshtomp at Level 36 and is not found wild in $regionName.")

            // Gen 4
            pokemonId == 388 -> Pair("Evolves from Turtwig at Level 18. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Turtwig at Level 18 and is not found wild in $regionName.")
            pokemonId == 389 -> Pair("Evolves from Grotle at Level 32 (Turtwig starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Grotle at Level 32 and is not found wild in $regionName.")
            pokemonId == 391 -> Pair("Evolves from Chimchar at Level 14. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Chimchar at Level 14 and is not found wild in $regionName.")
            pokemonId == 392 -> Pair("Evolves from Monferno at Level 36 (Chimchar starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Monferno at Level 36 and is not found wild in $regionName.")
            pokemonId == 394 -> Pair("Evolves from Piplup at Level 16. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Piplup at Level 16 and is not found wild in $regionName.")
            pokemonId == 395 -> Pair("Evolves from Prinplup at Level 36 (Piplup starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Prinplup at Level 36 and is not found wild in $regionName.")

            // Gen 5
            pokemonId == 496 -> Pair("Evolves from Snivy at Level 17. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Snivy at Level 17 and is not found wild in $regionName.")
            pokemonId == 497 -> Pair("Evolves from Servine at Level 36 (Snivy starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Servine at Level 36 and is not found wild in $regionName.")
            pokemonId == 499 -> Pair("Evolves from Tepig at Level 17. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Tepig at Level 17 and is not found wild in $regionName.")
            pokemonId == 500 -> Pair("Evolves from Pignite at Level 36 (Tepig starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Pignite at Level 36 and is not found wild in $regionName.")
            pokemonId == 502 -> Pair("Evolves from Oshawott at Level 17. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Oshawott at Level 17 and is not found wild in $regionName.")
            pokemonId == 503 -> Pair("Evolves from Dewott at Level 36 (Oshawott starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Dewott at Level 36 and is not found wild in $regionName.")

            // Gen 6
            pokemonId == 651 -> Pair("Evolves from Chespin at Level 16. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Chespin at Level 16 and is not found wild in $regionName.")
            pokemonId == 652 -> Pair("Evolves from Quilladin at Level 36 (Chespin starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Quilladin at Level 36 and is not found wild in $regionName.")
            pokemonId == 654 -> Pair("Evolves from Fennekin at Level 16. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Fennekin at Level 16 and is not found wild in $regionName.")
            pokemonId == 655 -> Pair("Evolves from Braixen at Level 36 (Fennekin starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Braixen at Level 36 and is not found wild in $regionName.")
            pokemonId == 657 -> Pair("Evolves from Froakie at Level 16. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Froakie at Level 16 and is not found wild in $regionName.")
            pokemonId == 658 -> Pair("Evolves from Frogadier at Level 36 (Froakie starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Frogadier at Level 36 and is not found wild in $regionName.")

            // Gen 7
            pokemonId == 723 -> Pair("Evolves from Rowlet at Level 17. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Rowlet at Level 17 and is not found wild in $regionName.")
            pokemonId == 724 -> Pair("Evolves from Dartrix at Level 34 (Rowlet starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Dartrix at Level 34 and is not found wild in $regionName.")
            pokemonId == 726 -> Pair("Evolves from Litten at Level 17. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Litten at Level 17 and is not found wild in $regionName.")
            pokemonId == 727 -> Pair("Evolves from Torracat at Level 34 (Litten starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Torracat at Level 34 and is not found wild in $regionName.")
            pokemonId == 729 -> Pair("Evolves from Popplio at Level 17. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Popplio at Level 17 and is not found wild in $regionName.")
            pokemonId == 730 -> Pair("Evolves from Brionne at Level 34 (Popplio starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Brionne at Level 34 and is not found wild in $regionName.")

            // Gen 8
            pokemonId == 811 -> Pair("Evolves from Grookey at Level 16. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Grookey at Level 16 and is not found wild in $regionName.")
            pokemonId == 812 -> Pair("Evolves from Thwackey at Level 35 (Grookey starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Thwackey at Level 35 and is not found wild in $regionName.")
            pokemonId == 814 -> Pair("Evolves from Scorbunny at Level 16. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Scorbunny at Level 16 and is not found wild in $regionName.")
            pokemonId == 815 -> Pair("Evolves from Raboot at Level 35 (Scorbunny starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Raboot at Level 35 and is not found wild in $regionName.")
            pokemonId == 817 -> Pair("Evolves from Sobble at Level 16. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Sobble at Level 16 and is not found wild in $regionName.")
            pokemonId == 818 -> Pair("Evolves from Drizzile at Level 35 (Sobble starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Drizzile at Level 35 and is not found wild in $regionName.")

            // Gen 9
            pokemonId == 907 -> Pair("Evolves from Sprigatito at Level 16. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Sprigatito at Level 16 and is not found wild in $regionName.")
            pokemonId == 908 -> Pair("Evolves from Floragato at Level 36 (Sprigatito starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Floragato at Level 36 and is not found wild in $regionName.")
            pokemonId == 910 -> Pair("Evolves from Fuecoco at Level 16. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Fuecoco at Level 16 and is not found wild in $regionName.")
            pokemonId == 911 -> Pair("Evolves from Crocalor at Level 36 (Fuecoco starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Crocalor at Level 36 and is not found wild in $regionName.")
            pokemonId == 913 -> Pair("Evolves from Quaxly at Level 16. Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Quaxly at Level 16 and is not found wild in $regionName.")
            pokemonId == 914 -> Pair("Evolves from Quaxwell at Level 36 (Quaxly starter line). Starter evolution lines are not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Obtain via starter evolution, trading, or transferring from another version.", "$pokemonName evolves from Quaxwell at Level 36 and is not found wild in $regionName.")

            // Iconic Evolutions
            pokemonId == 26 -> Pair("Evolves from Pikachu with a Thunder Stone. Raichu is not found wild in $regionName in $editionDisplayName.", "Raichu evolves from Pikachu with a Thunder Stone and is not found wild in $regionName.")
            pokemonId == 130 -> Pair("Evolves from Magikarp at Level 20. Rarely encountered wild via Super Rod.", "Gyarados evolves from Magikarp at Level 20.")
            pokemonId in listOf(64, 65) -> Pair("Evolves from Abra (Lv. 16) -> Kadabra evolves via Trade to Alakazam. Not found wild in the $regionName region in Pokémon $editionDisplayName.", "$pokemonName evolves from Abra and is not found wild in $regionName.")
            pokemonId in listOf(93, 94) -> Pair("Evolves from Gastly (Lv. 25) -> Haunter evolves via Trade to Gengar.", "$pokemonName evolves from Gastly and Haunter.")
            pokemonId in listOf(148, 149) -> Pair("Evolves from Dratini (Lv. 30 -> Lv. 55). Dragonite line not found wild in the $regionName region in Pokémon $editionDisplayName.", "$pokemonName evolves from Dratini and is not found wild in $regionName.")

            else -> Pair(
                "Area Unknown in $regionName. Not encountered natively in the wild in $editionDisplayName. Must be traded or transferred.",
                "Area Unknown in $regionName. $pokemonName is not found natively in the wild in $editionDisplayName."
            )
        }

        return PokemonHabitatMap(
            pokemonId = pokemonId,
            pokemonName = pokemonName,
            editionId = cartridgeId,
            editionDisplayName = editionDisplayName,
            regionName = regionName,
            mapAsset = mapAsset,
            isAreaUnknown = true,
            unknownReason = reason,
            pins = emptyList(),
            narrationText = audio
        )
    }
@Synchronized
    private fun loadEncountersJsonIfNeeded(): JSONObject? {
        if (encountersJsonRoot != null) return encountersJsonRoot
        val ctx = appContext ?: return null
        return try {
            val jsonStr = ctx.assets.open("pokemon_encounters.json").bufferedReader().use { it.readText() }
            val root = JSONObject(jsonStr)
            encountersJsonRoot = root
            root
        } catch (e: Exception) {
            null
        }
    }

    
    private fun sanitizeEncounterText(
        text: String?,
        pokemonId: Int,
        pokemonName: String,
        regionName: String,
        editionDisplayName: String,
        debutRegion: String,
        debutGen: Int
    ): String {
        if (text.isNullOrBlank()) {
            return "Not found roaming in the wild in the $regionName region in Pokémon $editionDisplayName. Originates from the $debutRegion region (Gen $debutGen). Obtain via trading or transferring from a compatible edition."
        }
        if (!regionName.equals("Kanto", ignoreCase = true)) {
            var clean = text
                .replace("in the wild in Kanto", "in the wild in the $regionName region", ignoreCase = true)
                .replace("in Kanto", "in the $regionName region in Pokémon $editionDisplayName", ignoreCase = true)
                .replace("in the Kanto region", "in the $regionName region", ignoreCase = true)
                .replace("wild in Kanto", "wild in the $regionName region", ignoreCase = true)
            return clean
        }
        return text
    }

    private fun resolveFromEncountersDatabase(
        pokemonId: Int,
        pokemonName: String,
        cartridgeId: String,
        regionName: String,
        mapAsset: String,
        editionDisplayName: String
    ): PokemonHabitatMap? {
        val root = loadEncountersJsonIfNeeded() ?: return null
        val pokemonObj = root.optJSONObject("pokemon")?.optJSONObject(pokemonId.toString()) ?: return null

        val upperCid = cartridgeId.uppercase(Locale.ROOT)
        val isGo = upperCid in listOf("GO", "POKEMON GO", "POKÉMON GO")
        val isDefault = cartridgeId.equals("Default", ignoreCase = true) || cartridgeId.equals("ALL", ignoreCase = true)

        // 1. Pokémon GO Handling
        if (isGo) {
            val pogoArray = pokemonObj.optJSONArray("pogo")
            val pins = mutableListOf<MapLocationPin>()
            if (pogoArray != null) {
                for (i in 0 until pogoArray.length()) {
                    val p = pogoArray.getJSONObject(i)
                    pins.add(
                        MapLocationPin(
                            id = "${p.optString("id", "pogo")}_$i",
                            areaName = p.optString("area", "Worldwide AR Biome"),
                            coordinate = MapCoordinate(
                                p.optDouble("x", 0.5).toFloat(),
                                p.optDouble("y", 0.5).toFloat()
                            ),
                            type = parsePinType(p.optString("type")),
                            encounterMethod = p.optString("method", "Wild GPS Encounter"),
                            rateOrLevel = p.optString("rate", "Weather-Boosted"),
                            notes = if (p.has("notes") && !p.isNull("notes")) p.getString("notes") else null
                        )
                    )
                }
            }
            return PokemonHabitatMap(
                pokemonId = pokemonId,
                pokemonName = pokemonName,
                editionId = cartridgeId,
                editionDisplayName = "POKÉMON GO",
                regionName = "Pokémon GO",
                mapAsset = "pokemongo_map.png",
                isAreaUnknown = false,
                pins = ensureUniquePins(pins),
                narrationText = "In Pokémon GO, $pokemonName appears in the wild based on local real-world weather and biomes, as well as eggs, raids, and research."
            )
        }

        val debutRegion = pokemonObj.optString("debutRegion", getDebutRegionForPokemon(pokemonId))
        val debutGen = pokemonObj.optInt("debutGen", 1)
        val debutMap = pokemonObj.optString("mapAsset", getDebutMapAssetForPokemon(pokemonId))

        val targetRegion = when {
            isDefault -> debutRegion
            regionName.contains("Kalos", ignoreCase = true) -> "Kalos"
            else -> regionName
        }
        val targetMapAsset = if (isDefault) debutMap else mapAsset
        val regionPrefix = "${targetRegion.lowercase(Locale.ROOT)}_"

        val nativeRegions = mutableListOf<String>()
        val nativeArr = pokemonObj.optJSONArray("nativeRegions")
        if (nativeArr != null) {
            for (i in 0 until nativeArr.length()) {
                val r = nativeArr.optString(i)
                if (r.isNotBlank()) nativeRegions.add(r)
            }
        }
        if (nativeRegions.isEmpty()) nativeRegions.add(debutRegion)

        // 2. Check Multi-Region `regionalHabitats` for `targetRegion`
        val regionalHabitatsObj = pokemonObj.optJSONObject("regionalHabitats")
        val regionalObj = regionalHabitatsObj?.optJSONObject(targetRegion)

        if (regionalObj != null) {
            val regIsUnknown = regionalObj.optBoolean("isAreaUnknown", false)
            val regUnknownReason = regionalObj.optString("unknownReason").takeIf { it.isNotEmpty() && it != "null" }
            val regNarration = regionalObj.optString(
                "narration",
                "In $targetRegion, $pokemonName thrives in the wild across its natural regional habitats."
            )

            if (regIsUnknown) {
                val cleanReason = sanitizeEncounterText(regUnknownReason, pokemonId, pokemonName, targetRegion, editionDisplayName, debutRegion, debutGen)
                val cleanNarration = sanitizeEncounterText(regNarration, pokemonId, pokemonName, targetRegion, editionDisplayName, debutRegion, debutGen)
                return PokemonHabitatMap(
                    pokemonId = pokemonId,
                    pokemonName = pokemonName,
                    editionId = cartridgeId,
                    editionDisplayName = editionDisplayName,
                    regionName = targetRegion,
                    mapAsset = targetMapAsset,
                    isAreaUnknown = true,
                    unknownReason = cleanReason,
                    pins = emptyList(),
                    narrationText = cleanNarration
                )
            }

            val regPinsArray = regionalObj.optJSONArray("pins")
            val allRegionalPins = mutableListOf<MapLocationPin>()
            val cartMatchedPins = mutableListOf<MapLocationPin>()

            if (regPinsArray != null) {
                for (i in 0 until regPinsArray.length()) {
                    val p = regPinsArray.getJSONObject(i)
                    val pinId = p.optString("id", "${targetRegion.lowercase(Locale.ROOT)}_pin_$i")
                    // Guard against cross-region pin leakage
                    if (pinId.contains("_") && !pinId.startsWith(regionPrefix, ignoreCase = true) && !pinId.startsWith("${pokemonId}_")) {
                        continue
                    }
                    val pinObj = MapLocationPin(
                        id = pinId,
                        areaName = p.optString("area", p.optString("areaName", "Wild Route")),
                        coordinate = MapCoordinate(
                            p.optDouble("x", p.optDouble("xNorm", 0.5)).toFloat(),
                            p.optDouble("y", p.optDouble("yNorm", 0.5)).toFloat()
                        ),
                        type = parsePinType(p.optString("type")),
                        encounterMethod = p.optString("method", "Tall Grass"),
                        rateOrLevel = p.optString("rate", p.optString("rateOrLevel", "Common")),
                        notes = p.optString("notes").takeIf { it.isNotEmpty() && it != "null" }
                    )
                    allRegionalPins.add(pinObj)

                    val cartArray = p.optJSONArray("cartridges")
                    var matchesCart = true
                    if (cartArray != null && !isDefault) {
                        matchesCart = false
                        for (c in 0 until cartArray.length()) {
                            val allowed = cartArray.getString(c).uppercase(Locale.ROOT)
                            if (upperCid == allowed || upperCid.contains(allowed) || allowed.contains(upperCid)) {
                                matchesCart = true
                                break
                            }
                        }
                    }
                    if (matchesCart) {
                        cartMatchedPins.add(pinObj)
                    }
                }
            }

            val resolvedPins = ensureUniquePins(if (cartMatchedPins.isNotEmpty()) cartMatchedPins else allRegionalPins)
            if (resolvedPins.isNotEmpty()) {
                return PokemonHabitatMap(
                    pokemonId = pokemonId,
                    pokemonName = pokemonName,
                    editionId = cartridgeId,
                    editionDisplayName = editionDisplayName,
                    regionName = targetRegion,
                    mapAsset = targetMapAsset,
                    isAreaUnknown = false,
                    unknownReason = null,
                    pins = resolvedPins,
                    narrationText = regNarration
                )
            }
        }

        // If `regionalHabitats` exists and `targetRegion` is NOT in it, this Pokémon is not native to `targetRegion`
        if (regionalHabitatsObj != null && !nativeRegions.any { it.equals(targetRegion, ignoreCase = true) }) {
            val nativeListStr = nativeRegions.joinToString(", ")
            val notNativeReason = "$pokemonName does not naturally inhabit the $targetRegion region in Pokémon $editionDisplayName. Natively found in: $nativeListStr (Debut: $debutRegion, Gen $debutGen)."
            val notNativeNarration = "In $targetRegion, $pokemonName is not found roaming in the wild. It natively inhabits $nativeListStr."
            return PokemonHabitatMap(
                pokemonId = pokemonId,
                pokemonName = pokemonName,
                editionId = cartridgeId,
                editionDisplayName = editionDisplayName,
                regionName = targetRegion,
                mapAsset = targetMapAsset,
                isAreaUnknown = true,
                unknownReason = notNativeReason,
                pins = emptyList(),
                narrationText = notNativeNarration
            )
        }

        // Legacy fallback if `regionalHabitats` was absent
        val isAreaUnknown = pokemonObj.optBoolean("isAreaUnknown", false)
        val rawUnknownReason = pokemonObj.optString("unknownReason").takeIf { it.isNotEmpty() && it != "null" }
        val rawNarration = pokemonObj.optString("narration", "In $targetRegion, $pokemonName is found natively in its natural habitat.")

        val sanitizedReason = sanitizeEncounterText(rawUnknownReason, pokemonId, pokemonName, targetRegion, editionDisplayName, debutRegion, debutGen)
        val sanitizedNarration = sanitizeEncounterText(rawNarration, pokemonId, pokemonName, targetRegion, editionDisplayName, debutRegion, debutGen)

        if (isAreaUnknown) {
            return PokemonHabitatMap(
                pokemonId = pokemonId,
                pokemonName = pokemonName,
                editionId = cartridgeId,
                editionDisplayName = editionDisplayName,
                regionName = targetRegion,
                mapAsset = targetMapAsset,
                isAreaUnknown = true,
                unknownReason = sanitizedReason,
                pins = emptyList(),
                narrationText = sanitizedNarration
            )
        }

        val pinsArray = pokemonObj.optJSONArray("pins")
        val matchingPins = mutableListOf<MapLocationPin>()

        if (pinsArray != null) {
            for (i in 0 until pinsArray.length()) {
                val p = pinsArray.getJSONObject(i)
                val pinId = p.optString("id", "${pokemonId}_pin_$i")
                if (pinId.contains("_") && !pinId.startsWith(regionPrefix, ignoreCase = true) && !pinId.startsWith("${pokemonId}_")) {
                    continue
                }
                val cartArray = p.optJSONArray("cartridges")
                var matchesCart = true
                if (cartArray != null && !isDefault) {
                    matchesCart = false
                    for (c in 0 until cartArray.length()) {
                        val allowed = cartArray.getString(c).uppercase(Locale.ROOT)
                        if (upperCid.contains(allowed) || allowed.contains(upperCid)) {
                            matchesCart = true
                            break
                        }
                    }
                }
                if (matchesCart) {
                    matchingPins.add(
                        MapLocationPin(
                            id = pinId,
                            areaName = p.optString("area", "Wild Route"),
                            coordinate = MapCoordinate(
                                p.optDouble("x", 0.5).toFloat(),
                                p.optDouble("y", 0.5).toFloat()
                            ),
                            type = parsePinType(p.optString("type")),
                            encounterMethod = p.optString("method", "Tall Grass"),
                            rateOrLevel = p.optString("rate", "Common"),
                            notes = p.optString("notes").takeIf { it.isNotEmpty() && it != "null" }
                        )
                    )
                }
            }
        }

        if (matchingPins.isEmpty() && pinsArray != null && pinsArray.length() > 0) {
            val isNativeToThisRegion = targetRegion.equals(debutRegion, ignoreCase = true)
            val fallbackReason = if (isNativeToThisRegion) {
                "Version Exclusive to the alternate edition. In $editionDisplayName, trade with another player to obtain."
            } else {
                "Not found roaming in the wild in the $targetRegion region in Pokémon $editionDisplayName. Natively found in: ${nativeRegions.joinToString(", ")}."
            }
            return PokemonHabitatMap(
                pokemonId = pokemonId,
                pokemonName = pokemonName,
                editionId = cartridgeId,
                editionDisplayName = editionDisplayName,
                regionName = targetRegion,
                mapAsset = targetMapAsset,
                isAreaUnknown = true,
                unknownReason = fallbackReason,
                pins = emptyList(),
                narrationText = fallbackReason
            )
        }

        val uniqueMatchingPins = ensureUniquePins(matchingPins)
        return PokemonHabitatMap(
            pokemonId = pokemonId,
            pokemonName = pokemonName,
            editionId = cartridgeId,
            editionDisplayName = editionDisplayName,
            regionName = targetRegion,
            mapAsset = targetMapAsset,
            isAreaUnknown = uniqueMatchingPins.isEmpty(),
            unknownReason = if (uniqueMatchingPins.isEmpty()) "Area unknown in the $targetRegion region in Pokémon $editionDisplayName." else null,
            pins = uniqueMatchingPins,
            narrationText = sanitizedNarration
        )
    }

    private fun ensureUniquePins(pins: List<MapLocationPin>): List<MapLocationPin> {
        if (pins.size <= 1) return pins
        val usedCoords = mutableListOf<MapCoordinate>()
        val radialOffsets = listOf(
            Pair(0.06f, -0.05f),
            Pair(-0.06f, 0.05f),
            Pair(0.06f, 0.05f),
            Pair(-0.06f, -0.05f),
            Pair(0.0f, -0.07f),
            Pair(0.0f, 0.07f)
        )
        return pins.mapIndexed { idx, pin ->
            var x = pin.coordinate.xNorm
            var y = pin.coordinate.yNorm
            var offsetTry = 0
            while (usedCoords.any { kotlin.math.abs(it.xNorm - x) < 0.025f && kotlin.math.abs(it.yNorm - y) < 0.025f } && offsetTry < radialOffsets.size) {
                val (dx, dy) = radialOffsets[offsetTry]
                x = (pin.coordinate.xNorm + dx).coerceIn(0.12f, 0.88f)
                y = (pin.coordinate.yNorm + dy).coerceIn(0.12f, 0.88f)
                offsetTry++
            }
            val finalCoord = MapCoordinate(x, y)
            usedCoords.add(finalCoord)
            pin.copy(
                id = "${pin.id}_$idx",
                coordinate = finalCoord
            )
        }
    }

    private fun parsePinType(typeStr: String?): MapPinType {
        return try {
            MapPinType.valueOf(typeStr ?: "WILD_ROUTE")
        } catch (e: Exception) {
            MapPinType.WILD_ROUTE
        }
    }
}
