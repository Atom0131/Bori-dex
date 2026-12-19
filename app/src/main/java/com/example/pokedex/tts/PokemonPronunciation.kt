package com.example.pokedex.tts

import android.content.Context
import org.json.JSONObject
import java.io.InputStreamReader
import java.util.regex.Pattern

object PokemonPronunciation {

    private val pronunciationMap = mutableMapOf<String, String>()
    private val multiWordPhrases = mutableListOf<Pair<Pattern, String>>()
    private var isLoaded = false

    // Official IPA (Bulbapedia respelling table) for the names where IPA measurably beats the respelling.
    // Used only for SSML delivery: <phoneme alphabet="ipa" ph="...">Name</phoneme>.
    private val ipaMap = mutableMapOf<String, String>()
    private var ipaPattern: Pattern? = null

    // Precompiled regex for rapid word boundary matching
    private val wordPattern = Pattern.compile("(?i)\\b[a-z0-9'-]+\\b")

    /**
     * Initializes the comprehensive 1,025+ pronunciation dictionary from assets
     */
    fun init(context: Context) {
        if (isLoaded) return
        try {
            val inputStream = context.assets.open("pokemon_pronunciations.json")
            val reader = InputStreamReader(inputStream, "UTF-8")
            val jsonString = reader.readText()
            reader.close()

            val jsonObject = JSONObject(jsonString)
            val keys = jsonObject.keys()
            val multiWordTemp = mutableListOf<Pair<String, String>>()

            while (keys.hasNext()) {
                val key = keys.next().lowercase().trim()
                val value = jsonObject.getString(key).trim()
                pronunciationMap[key] = value

                if (key.contains(" ")) {
                    multiWordTemp.add(Pair(key, value))
                }
            }

            // Sort multi-word phrases by length descending to match longest phrases first
            multiWordPhrases.clear()
            multiWordTemp.sortByDescending { it.first.length }
            for ((phrase, phonetic) in multiWordTemp) {
                val startBoundary = if (phrase.first().isLetterOrDigit()) "\\b" else ""
                val endBoundary = if (phrase.last().isLetterOrDigit()) "\\b" else ""
                val pattern = Pattern.compile("(?i)" + startBoundary + Pattern.quote(phrase) + endBoundary)
                multiWordPhrases.add(Pair(pattern, phonetic))
            }

            loadIpa(context)
            isLoaded = true
            android.util.Log.d("PokemonPronunciation", "Loaded ${pronunciationMap.size} Pokemon pronunciations (${multiWordPhrases.size} multi-word phrases) successfully.")
        } catch (e: Exception) {
            android.util.Log.e("PokemonPronunciation", "Error loading pokemon_pronunciations.json", e)
        }
    }

    private fun loadIpa(context: Context) {
        try {
            val text = context.assets.open("pokemon_ipa.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            val obj = JSONObject(text)
            val m = mutableMapOf<String, String>()
            for (k in obj.keys()) m[k.lowercase().trim()] = obj.getString(k).trim()
            setIpa(m)
        } catch (e: Exception) {
            android.util.Log.w("PokemonPronunciation", "No pokemon_ipa.json, IPA delivery disabled: ${e.message}")
        }
    }

    private fun setIpa(map: Map<String, String>) {
        ipaMap.clear()
        ipaMap.putAll(map)
        ipaPattern = if (ipaMap.isEmpty()) null else {
            val alt = ipaMap.keys.sortedByDescending { it.length }.joinToString("|") { Pattern.quote(it) }
            Pattern.compile("(?i)(?<![A-Za-z0-9'-])(?:$alt)(?![A-Za-z0-9-])")
        }
    }

    fun initIpaForTesting(map: Map<String, String>) = setIpa(map)

    /**
     * Test initialization method for JVM unit tests
     */
    fun initForTesting(testMap: Map<String, String>) {
        pronunciationMap.clear()
        multiWordPhrases.clear()

        val multiWordTemp = mutableListOf<Pair<String, String>>()
        for ((k, v) in testMap) {
            val key = k.lowercase().trim()
            val value = v.trim()
            pronunciationMap[key] = value
            if (key.contains(" ")) {
                multiWordTemp.add(Pair(key, value))
            }
        }

        multiWordTemp.sortByDescending { it.first.length }
        for ((phrase, phonetic) in multiWordTemp) {
            val startBoundary = if (phrase.first().isLetterOrDigit()) "\\b" else ""
            val endBoundary = if (phrase.last().isLetterOrDigit()) "\\b" else ""
            val pattern = Pattern.compile("(?i)" + startBoundary + Pattern.quote(phrase) + endBoundary)
            multiWordPhrases.add(Pair(pattern, phonetic))
        }
        isLoaded = true
    }

    /**
     * Returns the phonetic respelling of a Pokemon's name, or null if unknown
     */
    fun getPhonetic(name: String): String? {
        val key = name.lowercase().trim()
        return pronunciationMap[key] ?: pronunciationMap[key.replace(" ", "-")] ?: pronunciationMap[key.split("-")[0]]
    }

    private fun lookupWordOrPossessive(word: String): String? {
        val lower = word.lowercase()
        val isPossessive = lower.endsWith("'s")
        val isTrailingApos = lower.endsWith("s'")
        val base = when {
            isPossessive -> lower.substring(0, lower.length - 2)
            isTrailingApos -> lower.substring(0, lower.length - 1)
            else -> lower
        }

        val direct = pronunciationMap[lower]
            ?: pronunciationMap[lower.replace(" ", "-")]
            ?: pronunciationMap[lower.replace("'", "")]
            ?: pronunciationMap[base]?.let { if (isPossessive) "$it's" else if (isTrailingApos) "$it'" else it }
            ?: pronunciationMap[base.replace(" ", "-")]?.let { if (isPossessive) "$it's" else if (isTrailingApos) "$it'" else it }

        if (direct != null) {
            return direct
        }

        // If the token is hyphenated (e.g. "Hisui-region", "Grass-type") and not a single dictionary key,
        // resolve each hyphen-separated component individually and join smoothly.
        if (word.contains("-")) {
            val parts = word.split("-")
            var anyChanged = false
            val resolvedParts = parts.map { part ->
                if (part.isEmpty()) {
                    part
                } else {
                    val subPhonetic = lookupSingleToken(part)
                    if (subPhonetic != null) {
                        anyChanged = true
                        subPhonetic
                    } else {
                        part
                    }
                }
            }
            if (anyChanged) {
                // If the word was a canonical compound like Ho-Oh, use fluid space so TTS speaks it naturally
                return if (word.equals("Ho-Oh", ignoreCase = true)) "Ho Oh" else resolvedParts.joinToString(" ")
            }
        }

        return null
    }

    private fun lookupSingleToken(token: String): String? {
        val lower = token.lowercase()
        val isPossessive = lower.endsWith("'s")
        val isTrailingApos = lower.endsWith("s'")
        val base = when {
            isPossessive -> lower.substring(0, lower.length - 2)
            isTrailingApos -> lower.substring(0, lower.length - 1)
            else -> lower
        }
        val direct = pronunciationMap[lower]
            ?: pronunciationMap[lower.replace("'", "")]
            ?: pronunciationMap[base]?.let { if (isPossessive) "$it's" else if (isTrailingApos) "$it'" else it }

        if (direct != null) {
            return direct
        }
        return null
    }

    /**
     * Formats raw text so that the offline speech engine pronounces Pokemon names,
     * punctuation, and flavor text naturally and accurately.
     */
    fun formatForSpeech(rawText: String): String = formatInternal(rawText, ipaRuns = null)

    /**
     * SSML variant: names that have an official IPA are delivered with a <phoneme> tag, everything else
     * is formatted exactly like [formatForSpeech] and XML-escaped. Returns null when the text has no
     * IPA-backed name, so the caller can speak plain text.
     */
    fun formatForSpeechSsml(rawText: String): String? {
        if (ipaPattern == null) return null
        val runs = mutableListOf<Pair<String, String>>()
        val body = formatInternal(rawText, runs)
        if (runs.isEmpty()) return null
        var out = body.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        for ((i, run) in runs.withIndex()) {
            val (name, ipa) = run
            val tag = "<phoneme alphabet=\"ipa\" ph=\"${ipa.replace("&", "&amp;").replace("\"", "&quot;")}\">" +
                name.replace("&", "&amp;").replace("<", "&lt;") + "</phoneme>"
            out = out.replace("$i", tag)
        }
        return "<speak>$out</speak>"
    }

    private fun formatInternal(rawText: String, ipaRuns: MutableList<Pair<String, String>>?): String {
        var text = rawText

        // 1. Clean legacy line wraps and formatting inherited from Game Boy entries
        text = text.replace("-\n", "").replace("-\r\n", "")
        text = text.replace("\n", " ").replace("\r", " ")

        // 2. Normalize smart quotes, gender symbols, and non-ASCII character artifacts
        text = text.replace("♀", " Female")
        text = text.replace("♂", " Male")
        text = text.replace('\u2019', '\'') // right single quotation mark
        text = text.replace('\u2018', '\'') // left single quotation mark
        text = text.replace('\u201C', '"')  // left double quotation mark
        text = text.replace('\u201D', '"')  // right double quotation mark
        text = text.replace('\u00E9', 'e')  // é
        text = text.replace('\u00C9', 'E')  // É
        text = text.replace('\u00AD', ' ')  // soft hyphen

        // 3. Clean Pokédex terms
        text = text.replace("(?i)\\bPOKéMON\\b".toRegex(), "Pokemon")
        text = text.replace("(?i)\\bPOKEMON\\b".toRegex(), "Pokemon")

        // 3.1. Normalize all-caps words (2+ letters) that are NOT real acronyms so Android TTS never spells them out letter-by-letter
        val standardAcronyms = setOf("DNA", "TM", "HM", "HP", "PC", "TV", "GO", "AM", "PM", "EXP", "STAB", "IV", "EV")
        text = text.replace(Regex("\\b[A-Z]{2,}(?:'s)?\\b")) { matchResult ->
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

        // 3.4. SSML mode only: protect IPA-backed names behind sentinels (restored as <phoneme> tags by the caller)
        if (ipaRuns != null) {
            val pat = ipaPattern
            if (pat != null) {
                val m = pat.matcher(text)
                val sb = StringBuffer()
                while (m.find()) {
                    val idx = ipaRuns.size
                    ipaRuns.add(Pair(m.group(), ipaMap.getValue(m.group().lowercase())))
                    m.appendReplacement(sb, MatcherQuote("$idx"))
                }
                m.appendTail(sb)
                text = sb.toString()
            }
        }

        // 3.5. Multi-word phrase replacement protected by sentinel tokens so Step 4 never re-mutates them
        val multiWordPlaceholders = mutableListOf<String>()
        if (multiWordPhrases.isNotEmpty()) {
            for ((pattern, phonetic) in multiWordPhrases) {
                val matcher = pattern.matcher(text)
                if (matcher.find()) {
                    val sb = StringBuffer()
                    matcher.reset()
                    while (matcher.find()) {
                        val idx = multiWordPlaceholders.size
                        multiWordPlaceholders.add(phonetic)
                        matcher.appendReplacement(sb, "\u0001$idx\u0002")
                    }
                    matcher.appendTail(sb)
                    text = sb.toString()
                }
            }
        }

        // 4. Single-token & hyphenated-token phonetic replacement (with possessive resolution)
        if (pronunciationMap.isNotEmpty()) {
            val matcher = wordPattern.matcher(text)
            val sb = StringBuffer()
            while (matcher.find()) {
                val word = matcher.group()
                val phonetic = lookupWordOrPossessive(word)
                if (phonetic != null) {
                    matcher.appendReplacement(sb, MatcherQuote(phonetic))
                } else {
                    matcher.appendReplacement(sb, MatcherQuote(word))
                }
            }
            matcher.appendTail(sb)
            text = sb.toString()
        }

        // 4.5. Restore protected multi-word replacements
        for (i in multiWordPlaceholders.indices) {
            text = text.replace("\u0001$i\u0002", multiWordPlaceholders[i])
        }

        // 5. Ensure natural pauses around punctuation and eliminate excess spaces
        text = text.replace("\\s+".toRegex(), " ").trim()

        return text
    }

    private fun MatcherQuote(s: String): String {
        return java.util.regex.Matcher.quoteReplacement(s)
    }
}
