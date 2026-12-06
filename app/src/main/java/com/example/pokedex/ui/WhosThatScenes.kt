package com.example.pokedex.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.pokedex.camera.CameraXController
import com.example.pokedex.camera.PokemonFormDetector
import com.example.pokedex.data.*
import com.example.pokedex.fold.ActiveCoverBackend
import com.example.pokedex.fold.DualScreenSupportState
import com.example.pokedex.fold.FoldPosture
import com.example.pokedex.fold.FoldableDecisionHelper
import com.example.pokedex.tts.VoiceProfile
import com.example.pokedex.viewmodel.PokedexState
import com.example.pokedex.viewmodel.PokedexViewModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * The "Who's That Pokémon?" silhouette scene. Shared by the main Pokédex display and the
 * foldable cover / front pane so both always look identical.
 */
@Composable
fun WhosThatScene(state: PokedexState.WhosThat, isCompact: Boolean, scale: Float = 1f, spriteBoost: Float = 1f) {
        val pokemon = state.pokemon
        val spriteModel = getPokemonSpriteModel(pokemon, state.isShiny)
        // 1997 Anime Sunburst / Radial Background & Dynamic Animations
        val infiniteTransition = rememberInfiniteTransition(label = "whos_that_anim")
        val rayRotation by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(22000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ray_rot"
        )
        // Title text pulse and entrance
        val textScale by infiniteTransition.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.04f,
            animationSpec = infiniteRepeatable(
                animation = tween(1250, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "text_scale"
        )
        // Silhouette dynamic breathing / floating animation alongside text
        val silhouetteFloatY by infiniteTransition.animateFloat(
            initialValue = -3f,
            targetValue = 3f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "silhouette_float"
        )
        val silhouetteScale by infiniteTransition.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.04f,
            animationSpec = infiniteRepeatable(
                animation = tween(1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "silhouette_scale"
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0D1B2A),
                            Color(0xFF1B263B),
                            Color(0xFF0F172A)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            // Background rotating anime rays
            androidx.compose.foundation.Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationZ = rayRotation }
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = maxOf(size.width, size.height) * 1.3f
                val rayCount = 12
                val sweepAngle = 360f / (rayCount * 2)
                for (i in 0 until rayCount) {
                    val startAngle = i * (sweepAngle * 2)
                    drawArc(
                        color = Color(0x18415A77),
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = true,
                        size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                        topLeft = Offset(center.x - radius, center.y - radius)
                    )
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // "WHO'S THAT POKÉMON?" Anime Title Banner
                Text(
                    text = "WHO'S THAT POKÉMON?",
                    color = Color(0xFFFFDE00),
                    fontSize = (if (isCompact) 22.sp else 26.sp) * (1f + (scale - 1f) * 0.6f),
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    style = androidx.compose.ui.text.TextStyle(
                        shadow = Shadow(
                            color = Color(0xFF1D4ED8),
                            offset = Offset(4f, 4f),
                            blurRadius = 6f
                        )
                    ),
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = textScale
                            scaleY = textScale
                        }
                        .padding(horizontal = 8.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                // Centered Animated Silhouette Stage (Circle + Aura + Silhouette share exact center)
                val stageCircleSize = (if (isCompact) 200.dp else 240.dp) * scale
                val spriteSize = (if (isCompact) 155.dp else 190.dp) * scale * spriteBoost
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(stageCircleSize)
                ) {
                    // Ambient Pokeball watermark anchored to the silhouette center
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = 0.09f }
                            .border(8.dp, Color.White, CircleShape)
                    )
                    // Subtle backing spotlight aura
                    Box(
                        modifier = Modifier
                            .size((if (isCompact) 160.dp else 195.dp) * scale)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color(0x33FFDE00),
                                        Color(0x153B82F6),
                                        Color.Transparent
                                    )
                                ),
                                shape = CircleShape
                            )
                    )
                    val spriteModifier = Modifier
                        .size(spriteSize)
                        .graphicsLayer {
                            translationY = silhouetteFloatY
                            scaleX = silhouetteScale
                            scaleY = silhouetteScale
                        }
                    if (spriteModel != null) {
                        AsyncImage(
                            model = spriteModel,
                            contentDescription = "Who's That Pokémon Silhouette",
                            alignment = Alignment.Center,
                            contentScale = ContentScale.Fit,
                            modifier = spriteModifier,
                            colorFilter = ColorFilter.colorMatrix(silhouetteMatrix)
                        )
                    } else {
                        Image(
                            bitmap = state.capturedImage.asImageBitmap(),
                            contentDescription = "Who's That Pokémon Silhouette",
                            alignment = Alignment.Center,
                            contentScale = ContentScale.Fit,
                            modifier = spriteModifier,
                            colorFilter = ColorFilter.colorMatrix(silhouetteMatrix)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                // Scan status badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xCC0B132B),
                    border = BorderStroke(1.dp, Color(0x44FFDE00)),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (state.isShiny) "✨ RARE FREQUENCY DETECTED..." else "🔍 IDENTIFYING FREQUENCY...",
                        color = if (state.isShiny) Color(0xFFFFD700) else Color(0xFFE0E1DD),
                        fontSize = 13.sp * (1f + (scale - 1f) * 0.6f),
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
}

/** The full-colour "It's ...!" reveal scene that follows [WhosThatScene]. */
@Composable
fun RevealScene(state: PokedexState.Reveal, isCompact: Boolean, scale: Float = 1f, spriteBoost: Float = 1f) {
        val formTitle = PokemonFormDetector.formatFormDisplayName(state.pokemon.name)
        val revealTitle = if (state.isShiny) "IT'S A SHINY ${formTitle.uppercase()}!" else "IT'S ${formTitle.uppercase()}!"
        val revealSprite = getPokemonSpriteModel(state.pokemon, state.isShiny)
        val revealTransition = rememberInfiniteTransition(label = "reveal_anim")
        val rayRotation by revealTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ray_rot"
        )
        val revealScale by revealTransition.animateFloat(
            initialValue = 0.98f,
            targetValue = 1.04f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "reveal_scale"
        )
        // Lightning flash burst entrance on reveal
        val flashAlpha = remember { Animatable(1f) }
        LaunchedEffect(Unit) {
            flashAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0D1B2A),
                            Color(0xFF1B263B),
                            Color(0xFF0F172A)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            // Background rotating anime rays
            androidx.compose.foundation.Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationZ = rayRotation }
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = maxOf(size.width, size.height) * 1.3f
                val rayCount = 12
                val sweepAngle = 360f / (rayCount * 2)
                for (i in 0 until rayCount) {
                    val startAngle = i * (sweepAngle * 2)
                    drawArc(
                        color = if (state.isShiny) Color(0x28FFDE00) else Color(0x2500FFCC),
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = true,
                        size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                        topLeft = Offset(center.x - radius, center.y - radius)
                    )
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text(
                    text = revealTitle,
                    color = Color(0xFFFFDE00),
                    fontSize = (if (isCompact) 22.sp else 26.sp) * (1f + (scale - 1f) * 0.6f),
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    style = androidx.compose.ui.text.TextStyle(
                        shadow = Shadow(
                            color = Color(0xFF1D4ED8),
                            offset = Offset(4f, 4f),
                            blurRadius = 6f
                        )
                    ),
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = revealScale
                            scaleY = revealScale
                        }
                        .padding(horizontal = 8.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                // Centered Full-Color Pokémon Stage (In exact same centered circle as silhouette!)
                val revealCircleSize = (if (isCompact) 200.dp else 240.dp) * scale
                val revealSpriteSize = (if (isCompact) 155.dp else 190.dp) * scale * spriteBoost
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(revealCircleSize)
                ) {
                    // Ambient Pokeball watermark anchored to the reveal center
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = 0.12f }
                            .border(8.dp, Color(0xFF00FFCC), CircleShape)
                    )
                    // Triumphant radiant spotlight glow
                    Box(
                        modifier = Modifier
                            .size((if (isCompact) 165.dp else 205.dp) * scale)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        if (state.isShiny) Color(0x66FFD700) else Color(0x5500FFCC),
                                        Color(0x223B82F6),
                                        Color.Transparent
                                    )
                                ),
                                shape = CircleShape
                            )
                    )
                    AsyncImage(
                        model = revealSprite,
                        contentDescription = state.pokemon.name,
                        alignment = Alignment.Center,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(revealSpriteSize)
                            .graphicsLayer {
                                scaleX = revealScale
                                scaleY = revealScale
                            }
                    )
                    // White-out lightning flash overlay
                    if (flashAlpha.value > 0.01f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { alpha = flashAlpha.value }
                                .background(
                                    Brush.radialGradient(
                                        listOf(Color.White, Color(0xCC00FFCC), Color.Transparent)
                                    ),
                                    shape = CircleShape
                                )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                // Triumphant identification badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xCC0B132B),
                    border = BorderStroke(1.5.dp, if (state.isShiny) Color(0xFFFFDE00) else Color(0xFF00FFCC)),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "★ IDENTIFIED: #${"%03d".format(state.pokemon.id)} ${formTitle.uppercase()} ★",
                        color = if (state.isShiny) Color(0xFFFFDE00) else Color(0xFF00FFCC),
                        fontSize = 13.sp * (1f + (scale - 1f) * 0.6f),
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }
}
