package com.example.pokedex.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.pokedex.camera.PokemonFormDetector
import com.example.pokedex.data.PokemonEntity
import com.example.pokedex.data.PokemonMapHabitatRepository
import com.example.pokedex.data.PokemonTypeEffectiveness
import com.example.pokedex.data.getCanonicalId
import com.example.pokedex.viewmodel.PokedexState
import com.example.pokedex.viewmodel.PokedexViewModel

/**
 * Read-only version of the main Pokédex entry card for the foldable cover / front pane.
 * Same layout and colours as the Result card in PokedexDisplay (type-coloured card, NO./name/type
 * header, HT/WT/SIZE chips, sprite stage, evolution line, STRONG TO / WEAK TO and the entry text),
 * minus the interactive controls, and scaled up by [scale] for the cover.
 */
@Composable
fun CoverEntryCard(
    state: PokedexState.Result,
    viewModel: PokedexViewModel,
    pokemonList: List<PokemonEntity>,
    scale: Float = 1f
) {
    val pokemon = state.pokemon
    val preferredEdition by viewModel.preferredGameEdition.collectAsState()
    var evolutionChain by remember { mutableStateOf<List<PokemonEntity>>(emptyList()) }
    LaunchedEffect(pokemon.id) { evolutionChain = viewModel.getFullEvolutionChain(pokemon) }

    val canonicalId = pokemon.getCanonicalId(pokemonList)
    val displayName = PokemonFormDetector.formatFormDisplayName(pokemon.name)
    val spriteModel = getPokemonSpriteModel(pokemon, state.isShiny)
    val isSpanish = remember { java.util.Locale.getDefault().language == "es" }
    val strengths = remember(pokemon.type) { PokemonTypeEffectiveness.getOffensiveStrengths(pokemon.type) }
    val weaknesses = remember(pokemon.type) { PokemonTypeEffectiveness.getWeaknesses(pokemon.type) }
    val flavor = remember(pokemon.id, preferredEdition) {
        PokemonMapHabitatRepository.cleanFlavorText(viewModel.getEffectiveFlavorText(pokemon))
            .replace("\n", " ")
            .replace("\u000c", " ")
            .replace("\\f", " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
    val formattedHeight = remember(pokemon.height) { formatPokemonHeight(pokemon.height) }
    val formattedWeight = remember(pokemon.weight) { formatPokemonWeight(pokemon.weight) }
    val formattedSize = remember(pokemon.height) { formatPokemonSizeCategory(pokemon.height) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(getColorForType(pokemon.type))
            .padding(horizontal = (10 * scale).dp, vertical = (8 * scale).dp)
    ) {
        // Header: number, name, type badge
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "NO. ${canonicalId.toString().padStart(3, '0')}",
                color = Color.White,
                fontSize = (16 * scale).sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = displayName,
                color = Color.White,
                fontSize = (22 * scale).sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false).padding(horizontal = 6.dp)
            )
            PokemonTypeBadge(type = pokemon.type)
        }

        // HT / WT / SIZE chips
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatChip(formattedHeight, Color(0xFF00FFCC), 0.70f, FontWeight.Black, 9.5f * scale)
            Spacer(modifier = Modifier.width(6.dp))
            StatChip(formattedWeight, Color(0xFFFFCC00), 0.70f, FontWeight.Black, 9.5f * scale)
            Spacer(modifier = Modifier.width(6.dp))
            StatChip(formattedSize, Color.White, 0.35f, FontWeight.Bold, 9f * scale)
        }
        Spacer(modifier = Modifier.height(4.dp))

        // Sprite stage
        Box(
            modifier = Modifier
                .size((152 * minOf(scale, 1.15f)).dp)
                .background(Color.Black.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                .border(2.dp, Color.Black.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = spriteModel,
                contentDescription = displayName,
                modifier = Modifier.size((136 * minOf(scale, 1.15f)).dp), // source art is only 96px; keep upscaling modest
                contentScale = ContentScale.Fit
            )
        }
        Spacer(modifier = Modifier.height(6.dp))

        // Evolution line
        if (evolutionChain.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = (5 * scale).dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    evolutionChain.forEachIndexed { index, evo ->
                        val isCurrent = evo.id == pokemon.id
                        val name = evo.name.replace("-", " ").split(" ")
                            .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
                        Box(
                            modifier = Modifier
                                .background(
                                    if (isCurrent) Color(0xFF00FFCC) else Color.Black.copy(alpha = 0.5f),
                                    RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = (8 * scale).dp, vertical = (4 * scale).dp)
                        ) {
                            Text(
                                text = name.uppercase(),
                                color = if (isCurrent) Color.Black else Color.White,
                                fontWeight = if (isCurrent) FontWeight.Black else FontWeight.Bold,
                                fontSize = (11 * scale).sp
                            )
                        }
                        if (index < evolutionChain.size - 1) {
                            Text(" ➔ ", color = Color(0xFF00FFCC), fontSize = (11 * scale).sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        // Data panel: strong / weak / entry text
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.Black.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                .padding(horizontal = (10 * scale).dp, vertical = (8 * scale).dp)
        ) {
            Text("POKÉDEX DATA", color = Color(0xFF00FFCC), fontSize = (12 * scale).sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            MatchupRow(
                label = if (isSpanish) "⚡ FUERTE C/" else "⚡ STRONG TO",
                labelColor = Color(0xFF00FFCC),
                scale = scale
            ) {
                if (strengths.isEmpty()) {
                    NoneChip(if (isSpanish) "NINGUNA (1×)" else "NONE (1×)", scale)
                } else {
                    strengths.forEach { TypePillBadge(type = it, multiplierLabel = "2×", isQuad = false, isSpanish = isSpanish) }
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            MatchupRow(
                label = if (isSpanish) "⚠️ DÉBIL A" else "⚠️ WEAK TO",
                labelColor = Color(0xFFFF7777),
                scale = scale
            ) {
                if (weaknesses.isEmpty()) {
                    NoneChip(if (isSpanish) "NINGUNA" else "NONE", scale)
                } else {
                    weaknesses.forEach {
                        TypePillBadge(
                            type = it.type,
                            multiplierLabel = if (it.multiplier >= 4.0f) "4×" else "2×",
                            isQuad = it.multiplier >= 4.0f,
                            isSpanish = isSpanish
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = flavor,
                color = Color.White,
                fontSize = (if (flavor.length <= 155) 13f else if (flavor.length <= 220) 12f else 11f).times(scale).sp,
                lineHeight = (if (flavor.length <= 155) 18f else if (flavor.length <= 220) 16.5f else 15f).times(scale).sp,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun StatChip(text: String, color: Color, borderAlpha: Float, weight: FontWeight, sizeSp: Float) {
    Box(
        modifier = Modifier
            .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(5.dp))
            .border(1.dp, color.copy(alpha = borderAlpha), RoundedCornerShape(5.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(text = text, color = color, fontWeight = weight, fontSize = sizeSp.sp)
    }
}

@Composable
private fun MatchupRow(label: String, labelColor: Color, scale: Float, content: @Composable () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 1.5.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            color = labelColor,
            fontSize = (9 * scale).sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(end = 4.dp)
        )
        Row(
            modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) { content() }
    }
}

@Composable
private fun NoneChip(text: String, scale: Float) {
    Box(
        modifier = Modifier
            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
            .padding(horizontal = 5.dp, vertical = 2.dp)
    ) {
        Text(text, color = Color.White.copy(alpha = 0.6f), fontSize = (8 * scale).sp, fontWeight = FontWeight.Bold)
    }
}
