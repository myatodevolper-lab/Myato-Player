package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalAnimeTheme

/**
 * Scale and tactile press animation for buttons
 */
@Composable
fun AnimatedPressBox(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    scaleDownFactor: Float = 0.94f,
    content: @Composable () -> Unit
) {
    val scale = remember { Animatable(1f) }
    var isPressed by remember { mutableStateOf(false) }

    LaunchedEffect(isPressed) {
        if (isPressed) {
            scale.animateTo(scaleDownFactor, spring(stiffness = 600f, dampingRatio = 0.6f))
        } else {
            scale.animateTo(1f, spring(stiffness = 500f, dampingRatio = 0.5f))
        }
    }

    Box(
        modifier = modifier
            .scale(scale.value)
            .pointerInput(enabled) {
                if (enabled) {
                    detectTapGestures(
                        onPress = {
                            isPressed = true
                            tryAwaitRelease()
                            isPressed = false
                        },
                        onTap = {
                            onClick()
                        }
                    )
                }
            }
    ) {
        content()
    }
}

/**
 * Pulsing scale animation for favorite hearts
 */
@Composable
fun PulsingBox(
    isPulsing: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scale = remember { Animatable(1f) }

    LaunchedEffect(isPulsing) {
        if (isPulsing) {
            scale.animateTo(1.3f, tween(150, easing = FastOutSlowInEasing))
            scale.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = 400f))
        }
    }

    Box(modifier = modifier.scale(scale.value)) {
        content()
    }
}

/**
 * Stylized Manga Card with custom theme borders and dark graphite backgrounds
 */
@Composable
fun MangaCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    backgroundColor: Color? = null,
    border: BorderStroke? = null,
    tonalElevation: Dp = 2.dp,
    content: @Composable () -> Unit
) {
    val theme = LocalAnimeTheme.current
    val cardBg = backgroundColor ?: theme.cardColor
    val defaultBorder = border ?: BorderStroke(1.dp, theme.primaryColor.copy(alpha = 0.2f))

    Surface(
        modifier = modifier,
        shape = shape,
        color = cardBg,
        border = defaultBorder,
        tonalElevation = tonalElevation
    ) {
        content()
    }
}
