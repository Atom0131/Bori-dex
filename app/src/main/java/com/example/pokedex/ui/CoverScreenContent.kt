package com.example.pokedex.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.pokedex.camera.PokemonFormDetector
import com.example.pokedex.data.getCanonicalId
import com.example.pokedex.viewmodel.PokedexState
import com.example.pokedex.viewmodel.PokedexViewModel
import kotlinx.coroutines.delay

/** Pure helper for cover footer progress bar fraction (1..totalCount). */
fun computeDexProgressFraction(canonicalId: Int, totalCount: Int = 1025): Float {
    if (totalCount <= 0 || canonicalId <= 0) return 0f
    return (canonicalId.coerceIn(0, totalCount) / totalCount.toFloat()).coerceIn(0f, 1f)
}

/**
 * Read-only Pokédex Front Book-Cover projection of [PokedexViewModel] state.
 * Modeled after the full-bleed Book-Cover + bottom progress footer pattern for foldables
 * in Book Spread / dual-screen mode while keeping an OLED-dimmed canvas and periodic pixel shift.
 */
@Composable
fun CoverScreenContent(
    viewModel: PokedexViewModel,
    isExternalCoverSurface: Boolean = true,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val isSpeaking by viewModel.isSpeaking.collectAsState()
    val pokemonList by viewModel.pokemonList.collectAsState()
    val preferredEdition by viewModel.preferredGameEdition.collectAsState()

    // Subtle OLED anti-burn-in pixel shift (cycles every 30s when lit on cover display)
    var shiftPhase by remember { mutableIntStateOf(0) }
    LaunchedEffect(isExternalCoverSurface) {
        if (isExternalCoverSurface) {
            while (true) {
                delay(30_000L)
                shiftPhase = (shiftPhase + 1) % 4
            }
        }
    }
    val burnInOffset = when (shiftPhase) {
        1 -> IntOffset(2, 0)
        2 -> IntOffset(2, 2)
        3 -> IntOffset(0, 2)
        else -> IntOffset(0, 0)
    }

    val pulseTransition = rememberInfiniteTransition(label = "cover_lens_pulse")
    val lensAlpha by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cover_lens_alpha"
    )

    val silhouetteMatrix = remember {
        ColorMatrix(
            floatArrayOf(
                0f, 0f, 0f, 0f, 0f,
                0f, 0f, 0f, 0f, 0f,
                0f, 0f, 0f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
        )
    }

    val coverMetadata = when (val state = uiState) {
        is PokedexState.Result -> {
            val cid = state.pokemon.getCanonicalId(pokemonList)
            val name = PokemonFormDetector.formatFormDisplayName(state.pokemon.name)
            CoverMeta(
                topTitle = name.uppercase(),
                topSubtitle = "NO. ${cid.toString().padStart(3, '0')} • ${state.pokemon.type.uppercase()}",
                bandColor = getColorForType(state.pokemon.type),
                footerTitle = "#${cid.toString().padStart(3, '0')} $name",
                footerSub = "Bori-Dex Offline Field Guide • ${state.pokemon.type}",
                progress = computeDexProgressFraction(cid),
                progressLabel = "$cid / 1025"
            )
        }
        is PokedexState.Reveal -> {
            val cid = state.pokemon.getCanonicalId(pokemonList)
            val name = PokemonFormDetector.formatFormDisplayName(state.pokemon.name)
            CoverMeta(
                topTitle = if (state.isShiny) "SHINY $name!".uppercase() else "IT'S ${name.uppercase()}!",
                topSubtitle = "MATCH CONFIRMED • #${cid.toString().padStart(3, '0')}",
                bandColor = Color(0xFF00C8A0),
                footerTitle = "Unlocked: #$cid $name",
                footerSub = "Mystery Encounter • ${state.pokemon.type}",
                progress = computeDexProgressFraction(cid),
                progressLabel = "$cid / 1025"
            )
        }
        is PokedexState.WhosThat -> {
            CoverMeta(
                topTitle = "WHO'S THAT POKÉMON?",
                topSubtitle = "MYSTERY SILHOUETTE EDITION",
                bandColor = Color(0xFFFFC107),
                footerTitle = "Mystery Encounter Active",
                footerSub = "Scanning visual signature...",
                progress = 0.5f,
                progressLabel = "???"
            )
        }
        is PokedexState.Scanning -> {
            CoverMeta(
                topTitle = "BORI-DEX SCANNER",
                topSubtitle = "NEURAL VISION ACQUISITION",
                bandColor = Color(0xFF00BFFF),
                footerTitle = "Optical Lens Engaged",
                footerSub = "Targeting Pokémon sprite or card...",
                progress = 0.35f,
                progressLabel = "LIVE"
            )
        }
        is PokedexState.Error -> {
            CoverMeta(
                topTitle = "SCAN ALERT",
                topSubtitle = "SIGNAL INTERRUPTED",
                bandColor = Color(0xFFFF5252),
                footerTitle = "Target Not Acquired",
                footerSub = state.message,
                progress = 0f,
                progressLabel = "ERR"
            )
        }
        is PokedexState.Idle, is PokedexState.LoadingModel -> {
            CoverMeta(
                topTitle = "BORI-DEX",
                topSubtitle = "THE COMPLETE OFFLINE POKÉDEX • #001–#1025",
                bandColor = Color(0xFFCC1822),
                footerTitle = "Bori-Dex Field Encyclopedia",
                footerSub = "Select or scan a Pokémon inside",
                progress = 0f,
                progressLabel = "READY"
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(if (isExternalCoverSurface) 6.dp else 4.dp)
            .offset { burnInOffset }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(14.dp))
                .border(1.5.dp, Color(0xFF880E14), RoundedCornerShape(14.dp))
                .background(Color(0xFF070A10))
        ) {
            // 1. Top Cover Title Plate (inspired by Book Cover header block in reference photo)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0B1018))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .background(Color.White.copy(alpha = 0.85f), CircleShape)
                                .padding(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.radialGradient(
                                            listOf(
                                                Color(0xFF80F0FF).copy(alpha = lensAlpha),
                                                Color(0xFF0099DD).copy(alpha = lensAlpha)
                                            )
                                        ),
                                        CircleShape
                                    )
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(modifier = Modifier.size(7.dp).background(Color(0xFFFF3B30).copy(alpha = if (isSpeaking) lensAlpha else 0.75f), CircleShape))
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(modifier = Modifier.size(7.dp).background(Color(0xFFFFCC00).copy(alpha = 0.8f), CircleShape))
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(modifier = Modifier.size(7.dp).background(Color(0xFF34C759).copy(alpha = 0.8f), CircleShape))
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF170B0E),
                        border = BorderStroke(1.dp, Color(0xFFCC1822).copy(alpha = 0.75f))
                    ) {
                        Text(
                            text = "BORI-DEX FRONT",
                            color = Color(0xFF00FFCC),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = coverMetadata.topTitle,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.2.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth(0.32f),
                    thickness = 1.dp,
                    color = coverMetadata.bandColor.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = coverMetadata.topSubtitle,
                    color = Color(0xFFCBD5E1),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }

            // 2. Center Tri-Tone Book Cover Bands + Framed Artwork Plate
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                // Full-width horizontal tri-tone accent bands matching cover illustration style
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(coverMetadata.bandColor.copy(alpha = 0.14f))
                    )
                    Box(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxWidth()
                            .background(coverMetadata.bandColor.copy(alpha = 0.24f))
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(coverMetadata.bandColor.copy(alpha = 0.10f))
                    )
                }

                // Centered Book Cover Hero Plate
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    when (val state = uiState) {
                        is PokedexState.Result -> {
                            val displayName = PokemonFormDetector.formatFormDisplayName(state.pokemon.name)
                            val spriteModel = getPokemonSpriteModel(state.pokemon, state.isShiny)
                            val flavorText = remember(state.pokemon.id, preferredEdition) {
                                viewModel.getEffectiveFlavorText(state.pokemon)
                                    .replace("\n", " ")
                                    .replace("\u000c", " ")
                                    .replace("\\f", " ")
                                    .replace(Regex("\\s+"), " ")
                                    .trim()
                            }

                            Box(
                                modifier = Modifier
                                    .size(134.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF05080F))
                                    .border(2.dp, coverMetadata.bandColor.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
                                    .padding(10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = spriteModel,
                                    contentDescription = displayName,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(110.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            PokemonTypeBadge(type = state.pokemon.type)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = flavorText,
                                color = Color(0xFFE2E8F0),
                                fontSize = 11.sp,
                                lineHeight = 14.5.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                        }

                        is PokedexState.WhosThat -> {
                            val spriteModel = getPokemonSpriteModel(state.pokemon, state.isShiny)
                            Box(
                                modifier = Modifier
                                    .size(144.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF05080F))
                                    .border(2.dp, Color(0xFFFFDE00), RoundedCornerShape(10.dp))
                                    .padding(10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (spriteModel != null) {
                                    AsyncImage(
                                        model = spriteModel,
                                        contentDescription = "Who's That Pokémon Silhouette",
                                        contentScale = ContentScale.Fit,
                                        colorFilter = ColorFilter.colorMatrix(silhouetteMatrix),
                                        modifier = Modifier.size(118.dp)
                                    )
                                } else {
                                    Image(
                                        bitmap = state.capturedImage.asImageBitmap(),
                                        contentDescription = "Who's That Pokémon Silhouette",
                                        contentScale = ContentScale.Fit,
                                        colorFilter = ColorFilter.colorMatrix(silhouetteMatrix),
                                        modifier = Modifier.size(118.dp)
                                    )
                                }
                            }
                        }

                        is PokedexState.Reveal -> {
                            val formTitle = PokemonFormDetector.formatFormDisplayName(state.pokemon.name)
                            val spriteModel = getPokemonSpriteModel(state.pokemon, state.isShiny)
                            Box(
                                modifier = Modifier
                                    .size(144.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF05080F))
                                    .border(2.dp, Color(0xFF00FFCC), RoundedCornerShape(10.dp))
                                    .padding(10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = spriteModel,
                                    contentDescription = formTitle,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(118.dp)
                                )
                            }
                        }

                        is PokedexState.Scanning -> {
                            Box(
                                modifier = Modifier
                                    .size(120.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF05080F))
                                    .border(2.dp, Color(0xFF00BFFF).copy(alpha = lensAlpha), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .border(3.dp, Color(0xFF00BFFF).copy(alpha = lensAlpha), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .background(Color(0xFF00FFCC).copy(alpha = lensAlpha), CircleShape)
                                    )
                                }
                            }
                        }

                        is PokedexState.Error -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF14090B))
                                    .border(1.5.dp, Color(0xFFFF5252), RoundedCornerShape(10.dp))
                                    .padding(14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = state.message,
                                    color = Color(0xFFFF8A80),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        is PokedexState.Idle, is PokedexState.LoadingModel -> {
                            Box(
                                modifier = Modifier
                                    .size(134.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF05080F))
                                    .border(2.dp, Color(0xFFCC1822), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(82.dp)
                                        .border(4.dp, Color(0xFFCC1822), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .background(Color(0xFFCC1822))
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .background(Color.Black, CircleShape)
                                            .border(3.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Bottom Book-Cover Footer Progress Strip (matching Frankenstein cover bottom bar)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xF005070C))
                    .padding(horizontal = 12.dp, vertical = 9.dp)
            ) {
                Text(
                    text = coverMetadata.footerTitle,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = coverMetadata.footerSub,
                    color = Color(0xFF94A3B8),
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(5.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(0xFF1E293B))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(coverMetadata.progress.coerceAtLeast(0.03f))
                                .background(coverMetadata.bandColor)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = coverMetadata.progressLabel,
                        color = Color(0xFF00FFCC),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

private data class CoverMeta(
    val topTitle: String,
    val topSubtitle: String,
    val bandColor: Color,
    val footerTitle: String,
    val footerSub: String,
    val progress: Float,
    val progressLabel: String
)
