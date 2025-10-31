package com.abdalharith.compose3d

import android.annotation.SuppressLint
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min

// ==================== DATA MODELS ====================

/**
 *  color model for 3D candy-style effects with additional highlight layers
 */
data class ThreeDColors(
    val primary: Color,
    val light: Color,
    val dark: Color,
    val shadow: Color,
    val highlight: Color
) {
    companion object {
        fun from(baseColor: Color): ThreeDColors = ThreeDColors(
            primary = baseColor,
            light = baseColor.lighten(0.2f),
            dark = baseColor.darken(0.25f),
            shadow = baseColor.darken(0.45f),
            highlight = baseColor.lighten(0.35f)
        )
    }
}

// ==================== COLOR EXTENSIONS ====================

private fun Color.lighten(factor: Float): Color = Color(
    red = min(red + factor, 1f),
    green = min(green + factor, 1f),
    blue = min(blue + factor, 1f),
    alpha = alpha
)

private fun Color.darken(factor: Float): Color = Color(
    red = max(red - factor, 0f),
    green = max(green - factor, 0f),
    blue = max(blue - factor, 0f),
    alpha = alpha
)

// ==================== ANIMATION SPECS ====================

private object AnimationSpec {
    val elevation = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium
    )

    val offset = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )

    val progress = tween<Float>(
        durationMillis = 600,
        easing = FastOutSlowInEasing
    )
}

// ==================== ThreeD TEXT BUTTON ====================

/**
 *  3D text button with improved animations and visual depth
 *
 * @param text Button text
 * @param onClick Click action
 * @param modifier Layout modifier
 * @param color Primary button color
 * @param textSize Text size as ratio of button size (0.1f - 0.3f)
 * @param elevation 3D effect elevation (shadow height)
 * @param shadowIntensity Shadow intensity (0.3f - 1.0f)
 * @param enabled Enable/disable button
 */
@Composable
fun ThreeDTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Color(0xFFffc93d),
    textSize: Float = 0.2f,
    elevation: Dp = 12.dp,
    shadowIntensity: Float = 0.7f,
    enabled: Boolean = true
) {
    val colors = remember(color) { ThreeDColors.from(color) }
    var isPressed by remember { mutableStateOf(false) }

    val animatedElevation by animateFloatAsState(
        targetValue = if (isPressed) elevation.value * 0.25f else elevation.value,
        animationSpec = AnimationSpec.elevation,
        label = "elevation"
    )

    val offsetY by animateFloatAsState(
        targetValue = if (isPressed) elevation.value * 0.75f else 0f,
        animationSpec = AnimationSpec.offset,
        label = "offsetY"
    )

    Box(
        modifier = modifier.offset(y = offsetY.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(enabled) {
                    if (enabled) {
                        detectTapGestures(
                            onPress = {
                                isPressed = true
                                val released = tryAwaitRelease()
                                isPressed = false
                                if (released) onClick()
                            }
                        )
                    }
                }
        ) {
            val buttonSize = Size(size.width * 0.82f, size.height * 0.82f)
            val cornerRadius = min(size.width, size.height) * 0.24f

            drawThreeDButton(
                centerX = size.width / 2,
                centerY = size.height / 2,
                buttonSize = buttonSize,
                cornerRadius = cornerRadius,
                colors = colors,
                isPressed = isPressed,
                elevation = animatedElevation,
                shadowIntensity = shadowIntensity,
                enabled = enabled
            )

            drawButtonText(
                text = text,
                centerX = size.width / 2,
                centerY = size.height / 2,
                textSize = textSize,
                colors = colors,
                isPressed = isPressed,
                enabled = enabled
            )
        }
    }
}

@Composable
fun ThreeDIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonColor: Color = Color(0xFFffc93d),
    iconSize: Dp = 48.dp,
    elevation: Dp = 12.dp,
    shadowIntensity: Float = 0.7f,
    enabled: Boolean = true,
    icon: @Composable () -> Unit
) {
    val buttonColors = remember(buttonColor) { ThreeDColors.from(buttonColor) }
    var isPressed by remember { mutableStateOf(false) }

    val animatedElevation by animateFloatAsState(
        targetValue = if (isPressed) elevation.value * 0.25f else elevation.value,
        animationSpec = AnimationSpec.elevation,
        label = "elevation"
    )

    val offsetY by animateFloatAsState(
        targetValue = if (isPressed) elevation.value * 0.75f else 0f,
        animationSpec = AnimationSpec.offset,
        label = "offsetY"
    )

    Box(
        modifier = modifier
            .offset(y = offsetY.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(enabled) {
                    if (enabled) {
                        detectTapGestures(
                            onPress = {
                                isPressed = true
                                val released = tryAwaitRelease()
                                isPressed = false
                                if (released) onClick()
                            }
                        )
                    }
                }
        ) {
            val buttonSize = Size(size.width * 0.82f, size.height * 0.82f)
            val cornerRadius = min(size.width, size.height) * 0.24f

            drawThreeDButton(
                centerX = size.width / 2,
                centerY = size.height / 2,
                buttonSize = buttonSize,
                cornerRadius = cornerRadius,
                colors = buttonColors,
                isPressed = isPressed,
                elevation = animatedElevation,
                shadowIntensity = shadowIntensity,
                enabled = enabled
            )
        }

        Box(
            modifier = Modifier
                .size(iconSize)
                .offset(y = if (isPressed) 5.dp else 0.dp),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
    }
}

// ==================== ThreeD CARD ====================

/**
 *  3D card with multi-layer depth effect
 */
@Composable
fun ThreeDCard(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFFffc93d),
    cornerRadius: Dp = 24.dp,
    elevation: Dp = 10.dp,
    shadowIntensity: Float = 0.7f,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = remember(color) { ThreeDColors.from(color) }
    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .offset(y = elevation)
        ) {
            val radius = cornerRadius.toPx()
            drawCardShadow(radius, shadowIntensity, elevation.toPx())
            drawCardBackground(radius, colors, elevation.toPx())
        }

        Canvas(modifier = Modifier.matchParentSize()) {
            val radius = cornerRadius.toPx()
            drawCardSurface(radius, colors)
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(16.dp),
            content = content
        )
    }
}

// ==================== ThreeD PROGRESS BAR ====================

/**
 *  3D progress bar with smooth animations, glossy effect, and optional icon at end
 */
@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun ThreeDProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = Color(0xFFffc93d),
    backgroundColor: Color = Color(0xFFE8E8E8),
    height: Dp = 32.dp,
    cornerRadius: Dp = 16.dp,
    elevation: Dp = 8.dp,
    shadowIntensity: Float = 0.7f,
    showIcon: Boolean = false,
    icon: @Composable (() -> Unit)? = null
) {
    val colors = remember(color) { ThreeDColors.from(color) }
    val bgColors = remember(backgroundColor) { ThreeDColors.from(backgroundColor) }

    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = AnimationSpec.progress,
        label = "progress"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height + elevation)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val barSize = Size(size.width, height.toPx())
            val radius = cornerRadius.toPx()
            val elevPx = elevation.toPx()

            //  outer shadow with blur effect
            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.25f * shadowIntensity),
                        Color.Black.copy(alpha = 0.1f * shadowIntensity),
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2, height.toPx() / 2 + elevPx + 8f),
                    radius = size.width / 1.2f
                ),
                topLeft = Offset(0f, elevPx),
                size = barSize,
                cornerRadius = CornerRadius(radius)
            )

            // Background track with depth
            drawProgressTrack(
                barSize, radius, elevPx, bgColors, shadowIntensity
            )

            // Progress fill with  glossy effect
            if (animatedProgress > 0.01f) {
                drawProgressFill(
                    barSize, radius, elevPx, colors, animatedProgress, shadowIntensity
                )
            }
        }

        // Icon at the end of progress
        if (showIcon && animatedProgress > 0.01f) {
            val iconSize = height * 1.5f
            BoxWithConstraints {
                val progressWidth =
                    (maxWidth.value * animatedProgress).coerceAtLeast(iconSize.value)

                Box(
                    modifier = Modifier
                        .offset(
                            x = (progressWidth - iconSize.value / 2).dp,
                            y = elevation / 2
                        )
                        .size(iconSize),
                    contentAlignment = Alignment.Center
                ) {
                    if (icon != null) {
                        icon()
                    } else {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color.Red,
                            modifier = Modifier.fillMaxSize(0.7f)
                        )
                    }
                }
            }
        }
    }
}
// ====================  DRAWING HELPERS ====================

/**
 * Draw  3D button with multi-layer depth
 */
private fun DrawScope.drawThreeDButton(
    centerX: Float,
    centerY: Float,
    buttonSize: Size,
    cornerRadius: Float,
    colors: ThreeDColors,
    isPressed: Boolean,
    elevation: Float,
    shadowIntensity: Float,
    enabled: Boolean
) {
    val opacity = if (enabled) 1f else 0.5f
    val topOffset = if (isPressed) 5f else 0f

    //  outer shadow with gradient blur
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.Black.copy(alpha = 0.3f * shadowIntensity),
                Color.Black.copy(alpha = 0.15f * shadowIntensity),
                Color.Transparent
            ),
            center = Offset(centerX, centerY + elevation + 10f),
            radius = buttonSize.width / 1.2f
        ),
        topLeft = Offset(centerX - buttonSize.width / 2, centerY - buttonSize.height / 2),
        size = buttonSize,
        cornerRadius = CornerRadius(cornerRadius),
        alpha = opacity
    )

    // Dark base layer (3D depth)
    if (!isPressed) {
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(colors.shadow, colors.dark),
                startY = centerY - buttonSize.height / 2,
                endY = centerY + buttonSize.height / 2
            ),
            topLeft = Offset(
                centerX - buttonSize.width / 2,
                centerY - buttonSize.height / 2 + elevation * 0.6f
            ),
            size = buttonSize,
            cornerRadius = CornerRadius(cornerRadius),
            alpha = opacity * 0.85f
        )
    }

    // Main surface with  gradient
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(colors.light, colors.primary, colors.dark),
            start = Offset(0f, 0f),
            end = Offset(buttonSize.width, buttonSize.height)
        ),
        topLeft = Offset(
            centerX - buttonSize.width / 2,
            centerY - buttonSize.height / 2 + topOffset
        ),
        size = buttonSize,
        cornerRadius = CornerRadius(cornerRadius),
        alpha = opacity
    )

    //  glossy highlight
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.5f),
                Color.White.copy(alpha = 0.2f),
                Color.Transparent
            ),
            startY = centerY - buttonSize.height / 2 + topOffset,
            endY = centerY - buttonSize.height / 2 + buttonSize.height * 0.5f + topOffset
        ),
        topLeft = Offset(
            centerX - buttonSize.width / 2 + 12f,
            centerY - buttonSize.height / 2 + 6f + topOffset
        ),
        size = Size(buttonSize.width - 24f, buttonSize.height * 0.4f),
        cornerRadius = CornerRadius(cornerRadius * 0.8f),
        blendMode = BlendMode.Overlay,
        alpha = opacity
    )

    // Subtle rim light
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(colors.highlight, Color.Transparent),
            start = Offset(centerX - buttonSize.width / 2, 0f),
            end = Offset(centerX - buttonSize.width / 2 + 20f, 0f)
        ),
        topLeft = Offset(
            centerX - buttonSize.width / 2,
            centerY - buttonSize.height / 2 + topOffset
        ),
        size = buttonSize,
        cornerRadius = CornerRadius(cornerRadius),
        alpha = opacity * 0.3f,
        blendMode = BlendMode.Screen
    )
}

/**
 * Draw  button text with better shadow
 */
private fun DrawScope.drawButtonText(
    text: String,
    centerX: Float,
    centerY: Float,
    textSize: Float,
    colors: ThreeDColors,
    isPressed: Boolean,
    enabled: Boolean
) {
    val topOffset = if (isPressed) 5f else 0f

    drawContext.canvas.nativeCanvas.apply {
        val paint = Paint().apply {
            this.color = if (enabled) colors.shadow.toArgb() else Color.Gray.toArgb()
            this.textSize = min(size.width, size.height) * textSize
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(
                Typeface.DEFAULT,
                Typeface.BOLD
            )
            isAntiAlias = true
        }

        val textY = centerY - ((paint.descent() + paint.ascent()) / 2)

        // Text shadow with blur
        paint.setShadowLayer(6f, 0f, 2f, android.graphics.Color.parseColor("#60000000"))
        drawText(text, centerX, textY + 2f + topOffset, paint)

        // Main text with highlight
        paint.color =
            if (enabled) android.graphics.Color.WHITE else android.graphics.Color.LTGRAY
        paint.setShadowLayer(10f, 0f, 6f, android.graphics.Color.parseColor("#40000000"))
        drawText(text, centerX, textY + topOffset, paint)
    }
}

/**
 * Draw  card shadow with multi-layer depth
 */
private fun DrawScope.drawCardShadow(
    radius: Float,
    shadowIntensity: Float,
    elevation: Float
) {
    // Outer soft shadow
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.Black.copy(alpha = 0.25f * shadowIntensity),
                Color.Black.copy(alpha = 0.12f * shadowIntensity),
                Color.Transparent
            ),
            center = Offset(size.width / 2, size.height / 2 + elevation * 0.5f),
            radius = size.width / 1.3f
        ),
        cornerRadius = CornerRadius(radius)
    )

    // Inner shadow for depth
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.12f * shadowIntensity),
        topLeft = Offset(3f, 3f),
        size = Size(size.width - 6f, size.height - 6f),
        cornerRadius = CornerRadius(radius),
        blendMode = BlendMode.Multiply
    )
}

/**
 * Draw  card background with depth layers
 */
private fun DrawScope.drawCardBackground(
    radius: Float,
    colors: ThreeDColors,
    elevation: Float
) {
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(colors.shadow, colors.dark, colors.shadow)
        ),
        topLeft = Offset(0f, elevation * 0.5f),
        size = size,
        cornerRadius = CornerRadius(radius),
        alpha = 0.85f
    )
}

/**
 * Draw  card surface with glossy effect
 */
private fun DrawScope.drawCardSurface(radius: Float, colors: ThreeDColors) {
    // Main surface
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(colors.light, colors.primary, colors.dark),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height)
        ),
        cornerRadius = CornerRadius(radius)
    )

    //  glossy highlight
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.5f),
                Color.White.copy(alpha = 0.2f),
                Color.Transparent
            ),
            startY = 0f,
            endY = size.height * 0.4f
        ),
        topLeft = Offset(size.width * 0.08f, size.height * 0.04f),
        size = Size(size.width * 0.84f, size.height * 0.3f),
        cornerRadius = CornerRadius(radius * 0.7f),
        blendMode = BlendMode.Overlay
    )

    // Subtle rim light
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(colors.highlight, Color.Transparent),
            start = Offset(0f, 0f),
            end = Offset(30f, 0f)
        ),
        cornerRadius = CornerRadius(radius),
        alpha = 0.3f,
        blendMode = BlendMode.Screen
    )
}

/**
 * Draw  progress track
 */
private fun DrawScope.drawProgressTrack(
    barSize: Size,
    radius: Float,
    elevation: Float,
    bgColors: ThreeDColors,
    shadowIntensity: Float
) {
    // Dark inset layer
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(bgColors.dark, bgColors.shadow)
        ),
        topLeft = Offset(0f, elevation + elevation * 0.4f),
        size = barSize,
        cornerRadius = CornerRadius(radius),
        alpha = 0.8f
    )

    // Main track surface
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(bgColors.light, bgColors.primary),
            start = Offset(0f, 0f),
            end = Offset(barSize.width, barSize.height)
        ),
        topLeft = Offset(0f, elevation),
        size = barSize,
        cornerRadius = CornerRadius(radius)
    )
}

/**
 * Draw  progress fill
 */
private fun DrawScope.drawProgressFill(
    barSize: Size,
    radius: Float,
    elevation: Float,
    colors: ThreeDColors,
    progress: Float,
    shadowIntensity: Float
) {
    val progressWidth = barSize.width * progress

    // Dark base layer
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(colors.shadow, colors.dark)
        ),
        topLeft = Offset(0f, elevation + elevation * 0.4f),
        size = Size(progressWidth, barSize.height),
        cornerRadius = CornerRadius(radius),
        alpha = 0.85f
    )

    // Main progress surface
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(colors.light, colors.primary, colors.dark),
            start = Offset(0f, 0f),
            end = Offset(progressWidth, barSize.height)
        ),
        topLeft = Offset(0f, elevation),
        size = Size(progressWidth, barSize.height),
        cornerRadius = CornerRadius(radius)
    )

    //  glossy highlight
    val glossWidth = max(progressWidth - 40f, 0f)
    if (glossWidth > 20f) {
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.6f),
                    Color.White.copy(alpha = 0.3f),
                    Color.Transparent
                ),
                startY = elevation,
                endY = elevation + barSize.height * 0.6f
            ),
            topLeft = Offset(20f, elevation + 6f),
            size = Size(glossWidth, barSize.height * 0.5f),
            cornerRadius = CornerRadius(radius * 0.7f),
            blendMode = BlendMode.Overlay
        )
    }
}
