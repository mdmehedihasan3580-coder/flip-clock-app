package com.flipclock.app.ui.components

import android.graphics.Typeface
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import com.flipclock.app.model.ClockFont
import com.flipclock.app.model.ClockTheme
import com.flipclock.app.model.ClockThemeAtmosphere
import com.flipclock.app.model.FlipCardStyle
import com.flipclock.app.model.FlipMotionMode
import com.flipclock.app.model.resolveEffectiveCardStyle

private val CondensedBoldTypeface: Typeface by lazy {
    Typeface.create("sans-serif-condensed", Typeface.BOLD)
}

private val CondensedBoldItalicTypeface: Typeface by lazy {
    Typeface.create("sans-serif-condensed", Typeface.BOLD_ITALIC)
}

private val GeometricBoldTypeface: Typeface by lazy {
    Typeface.create("sans-serif-black", Typeface.BOLD)
}

private val NeoGroteskBoldTypeface: Typeface by lazy {
    Typeface.create("sans-serif-medium", Typeface.BOLD)
}

private val MonospaceBoldTypeface: Typeface by lazy {
    Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
}

private val SerifBoldTypeface: Typeface by lazy {
    Typeface.create(Typeface.SERIF, Typeface.BOLD)
}

private val CondensedBoldFamily: FontFamily by lazy { FontFamily(CondensedBoldTypeface) }
private val CondensedBoldItalicFamily: FontFamily by lazy { FontFamily(CondensedBoldItalicTypeface) }
private val GeometricBoldFamily: FontFamily by lazy { FontFamily(GeometricBoldTypeface) }
private val NeoGroteskBoldFamily: FontFamily by lazy { FontFamily(NeoGroteskBoldTypeface) }

private fun measureOpticalYFactor(tf: Typeface): Float {
    val paint = android.graphics.Paint().apply {
        typeface = tf
        textSize = 100f
    }
    val fm = paint.fontMetrics
    val bounds = android.graphics.Rect()
    paint.getTextBounds("02345689", 0, 8, bounds)
    val layoutCenterY = (fm.ascent + fm.descent) / 2f
    val inkCenterY = (bounds.top + bounds.bottom) / 2f
    return ((layoutCenterY - inkCenterY) / 100f).coerceIn(-0.18f, 0.18f)
}

data class ClockFontStyleSpec(
    val fontFamily: FontFamily,
    val fontStyle: FontStyle,
    val letterSpacingFactor: Float,
    val opticalOffsetXFactor: Float = 0f,
    val opticalOffsetYFactor: Float = 0f
)

fun resolveClockFontSpec(font: ClockFont): ClockFontStyleSpec = when (font) {
    ClockFont.CLASSIC_ITALIC -> ClockFontStyleSpec(
        fontFamily = CondensedBoldItalicFamily,
        fontStyle = FontStyle.Italic,
        letterSpacingFactor = -0.02f,
        opticalOffsetXFactor = -0.02f,
        opticalOffsetYFactor = measureOpticalYFactor(CondensedBoldItalicTypeface)
    )
    ClockFont.SWISS_TALL -> ClockFontStyleSpec(
        fontFamily = CondensedBoldFamily,
        fontStyle = FontStyle.Normal,
        letterSpacingFactor = 0f,
        opticalOffsetXFactor = 0f,
        opticalOffsetYFactor = measureOpticalYFactor(CondensedBoldTypeface)
    )
    ClockFont.MODERN_GEOMETRIC -> ClockFontStyleSpec(
        fontFamily = GeometricBoldFamily,
        fontStyle = FontStyle.Normal,
        letterSpacingFactor = -0.02f,
        opticalOffsetXFactor = 0f,
        opticalOffsetYFactor = measureOpticalYFactor(GeometricBoldTypeface)
    )
    ClockFont.NEO_GROTESK -> ClockFontStyleSpec(
        fontFamily = NeoGroteskBoldFamily,
        fontStyle = FontStyle.Normal,
        letterSpacingFactor = -0.03f,
        opticalOffsetXFactor = 0f,
        opticalOffsetYFactor = measureOpticalYFactor(NeoGroteskBoldTypeface)
    )
    ClockFont.STUDIO_MONO -> ClockFontStyleSpec(
        fontFamily = FontFamily.Monospace,
        fontStyle = FontStyle.Normal,
        letterSpacingFactor = -0.03f,
        opticalOffsetXFactor = 0f,
        opticalOffsetYFactor = measureOpticalYFactor(MonospaceBoldTypeface)
    )
    ClockFont.EDITORIAL_SERIF -> ClockFontStyleSpec(
        fontFamily = FontFamily.Serif,
        fontStyle = FontStyle.Normal,
        letterSpacingFactor = -0.01f,
        opticalOffsetXFactor = 0f,
        opticalOffsetYFactor = measureOpticalYFactor(SerifBoldTypeface)
    )
}

private val TopHalfShape = GenericShape { size, _ ->
    moveTo(0f, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width, size.height * 0.5f)
    lineTo(0f, size.height * 0.5f)
    close()
}

private val BottomHalfShape = GenericShape { size, _ ->
    moveTo(0f, size.height * 0.5f)
    lineTo(size.width, size.height * 0.5f)
    lineTo(size.width, size.height)
    lineTo(0f, size.height)
    close()
}

private data class ThemeCardVisuals(
    val isPairedCard: Boolean,
    val isLightSurface: Boolean,
    val fallbackReadableInk: Color,
    val topCardColor: Color,
    val bottomCardColor: Color,
    val borderColor: Color?,
    val cornerRadius: Dp,
    val showSideHinges: Boolean,
    val hingeColors: List<Color>,
    val fontFamily: FontFamily,
    val fontStyle: FontStyle,
    val letterSpacingFactor: Float,
    val opticalOffsetXFactor: Float,
    val opticalOffsetYFactor: Float
)

private fun ensureReadableCardDigitColor(
    digitColor: Color,
    showCardBacking: Boolean,
    isLightSurface: Boolean,
    fallbackInk: Color
): Color {
    if (!showCardBacking) return digitColor
    val max = maxOf(digitColor.red, digitColor.green, digitColor.blue)
    val min = minOf(digitColor.red, digitColor.green, digitColor.blue)
    val saturation = if (max == 0f) 0f else (max - min) / max
    val luminance = 0.2126f * digitColor.red + 0.7152f * digitColor.green + 0.0722f * digitColor.blue
    if (isLightSurface && luminance > 0.52f && saturation < 0.30f) {
        return fallbackInk
    }
    if (!isLightSurface && luminance < 0.18f) {
        return fallbackInk
    }
    return digitColor
}

private fun resolveThemeVisuals(
    theme: ClockTheme,
    cardStyle: FlipCardStyle?,
    digitFont: ClockFont,
    showCardBacking: Boolean
): ThemeCardVisuals {
    val fontSpec = resolveClockFontSpec(digitFont)
    val effectiveStyle = resolveEffectiveCardStyle(theme, cardStyle)

    return when (effectiveStyle) {
        FlipCardStyle.CLASSIC_SPLIT -> ThemeCardVisuals(
            isPairedCard = false,
            isLightSurface = false,
            fallbackReadableInk = Color(0xFFF2F2F5),
            topCardColor = if (showCardBacking) Color(0xFF232428) else Color.Transparent,
            bottomCardColor = if (showCardBacking) Color(0xFF191A1D) else Color.Transparent,
            borderColor = if (showCardBacking) Color(0xFF32343B) else null,
            cornerRadius = 18.dp,
            showSideHinges = showCardBacking,
            hingeColors = listOf(Color(0xFF545864), Color(0xFF282B33)),
            fontFamily = fontSpec.fontFamily,
            fontStyle = fontSpec.fontStyle,
            letterSpacingFactor = fontSpec.letterSpacingFactor,
            opticalOffsetXFactor = fontSpec.opticalOffsetXFactor,
            opticalOffsetYFactor = fontSpec.opticalOffsetYFactor
        )
        FlipCardStyle.NORDIC_PAIRED, FlipCardStyle.NORDIC_SPLIT -> {
            val isPaired = effectiveStyle == FlipCardStyle.NORDIC_PAIRED
            ThemeCardVisuals(
                isPairedCard = isPaired,
                isLightSurface = true,
                fallbackReadableInk = Color(0xFF252524),
                topCardColor = if (showCardBacking) Color(0xFFF2EFE8) else Color.Transparent,
                bottomCardColor = if (showCardBacking) Color(0xFFE6E2D7) else Color.Transparent,
                borderColor = if (showCardBacking) Color(0xFFD7D1C4) else null,
                cornerRadius = if (isPaired) 20.dp else 18.dp,
                showSideHinges = showCardBacking,
                hingeColors = listOf(Color(0xFFC8C1B4), Color(0xFF8D877B)),
                fontFamily = fontSpec.fontFamily,
                fontStyle = fontSpec.fontStyle,
                letterSpacingFactor = fontSpec.letterSpacingFactor,
                opticalOffsetXFactor = fontSpec.opticalOffsetXFactor,
                opticalOffsetYFactor = fontSpec.opticalOffsetYFactor
            )
        }
        FlipCardStyle.RETRO_PAIRED, FlipCardStyle.RETRO_SPLIT -> {
            val isPaired = effectiveStyle == FlipCardStyle.RETRO_PAIRED
            ThemeCardVisuals(
                isPairedCard = isPaired,
                isLightSurface = true,
                fallbackReadableInk = Color(0xFF3A2416),
                topCardColor = if (showCardBacking) Color(0xFFF6EEDC) else Color.Transparent,
                bottomCardColor = if (showCardBacking) Color(0xFFEAE0C6) else Color.Transparent,
                borderColor = if (showCardBacking) Color(0xFFCBB994) else null,
                cornerRadius = if (isPaired) 18.dp else 16.dp,
                showSideHinges = showCardBacking,
                hingeColors = listOf(Color(0xFFE4B76A), Color(0xFF8A5D20)),
                fontFamily = fontSpec.fontFamily,
                fontStyle = fontSpec.fontStyle,
                letterSpacingFactor = fontSpec.letterSpacingFactor,
                opticalOffsetXFactor = fontSpec.opticalOffsetXFactor,
                opticalOffsetYFactor = fontSpec.opticalOffsetYFactor
            )
        }
        FlipCardStyle.NEON_PAIRED, FlipCardStyle.NEON_SPLIT -> {
            val isPaired = effectiveStyle == FlipCardStyle.NEON_PAIRED
            ThemeCardVisuals(
                isPairedCard = isPaired,
                isLightSurface = false,
                fallbackReadableInk = Color(0xFF68EEFF),
                topCardColor = if (showCardBacking) Color(0xFF111C3D) else Color.Transparent,
                bottomCardColor = if (showCardBacking) Color(0xFF18143B) else Color.Transparent,
                borderColor = if (showCardBacking) Color(0xFF2E6FFF) else null,
                cornerRadius = if (isPaired) 20.dp else 18.dp,
                showSideHinges = showCardBacking,
                hingeColors = listOf(Color(0xFF66EEFF), Color(0xFF7A4BFF)),
                fontFamily = fontSpec.fontFamily,
                fontStyle = fontSpec.fontStyle,
                letterSpacingFactor = fontSpec.letterSpacingFactor,
                opticalOffsetXFactor = fontSpec.opticalOffsetXFactor,
                opticalOffsetYFactor = fontSpec.opticalOffsetYFactor
            )
        }
        FlipCardStyle.PINE_PAIRED, FlipCardStyle.PINE_SPLIT -> {
            val isPaired = effectiveStyle == FlipCardStyle.PINE_PAIRED
            ThemeCardVisuals(
                isPairedCard = isPaired,
                isLightSurface = false,
                fallbackReadableInk = Color(0xFFEDE7D5),
                topCardColor = if (showCardBacking) Color(0xFF2E3D30) else Color.Transparent,
                bottomCardColor = if (showCardBacking) Color(0xFF233025) else Color.Transparent,
                borderColor = if (showCardBacking) Color(0xFF405342) else null,
                cornerRadius = if (isPaired) 20.dp else 18.dp,
                showSideHinges = showCardBacking,
                hingeColors = listOf(Color(0xFFC8A973), Color(0xFF7D633A)),
                fontFamily = fontSpec.fontFamily,
                fontStyle = fontSpec.fontStyle,
                letterSpacingFactor = fontSpec.letterSpacingFactor,
                opticalOffsetXFactor = fontSpec.opticalOffsetXFactor,
                opticalOffsetYFactor = fontSpec.opticalOffsetYFactor
            )
        }
        FlipCardStyle.CLASSIC_PAIRED -> ThemeCardVisuals(
            isPairedCard = true,
            isLightSurface = false,
            fallbackReadableInk = Color(0xFFDCDCDC),
            topCardColor = if (showCardBacking) Color(0xFF1F1F1F) else Color.Transparent,
            bottomCardColor = if (showCardBacking) Color(0xFF161616) else Color.Transparent,
            borderColor = if (showCardBacking) Color(0xFF282828) else null,
            cornerRadius = 20.dp,
            showSideHinges = false,
            hingeColors = listOf(Color(0xFF424854), Color(0xFF22262E)),
            fontFamily = fontSpec.fontFamily,
            fontStyle = fontSpec.fontStyle,
            letterSpacingFactor = fontSpec.letterSpacingFactor,
            opticalOffsetXFactor = fontSpec.opticalOffsetXFactor,
            opticalOffsetYFactor = fontSpec.opticalOffsetYFactor
        )
    }
}

@Composable
fun FlipDigitPair(
    value: String,
    digitColor: Color,
    backgroundColor: Color,
    showCardBacking: Boolean,
    animateFlip: Boolean,
    cardWidth: Dp,
    cardHeight: Dp,
    fontSize: TextUnit,
    clockTheme: ClockTheme = ClockTheme.CLASSIC_PAIRED,
    cardStyle: FlipCardStyle? = null,
    digitFont: ClockFont = clockTheme.defaultFont,
    splitThickness: Dp = 4.dp,
    flipMotionMode: FlipMotionMode? = null,
    onFlip: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val visuals = remember(clockTheme, cardStyle, digitFont, showCardBacking) {
        resolveThemeVisuals(clockTheme, cardStyle, digitFont, showCardBacking)
    }
    val resolvedMotionMode = flipMotionMode ?: if (animateFlip) FlipMotionMode.CARD else FlipMotionMode.OFF
    val effectiveDigitColor = ensureReadableCardDigitColor(
        digitColor = digitColor,
        showCardBacking = showCardBacking,
        isLightSurface = visuals.isLightSurface,
        fallbackInk = visuals.fallbackReadableInk
    )

    if (visuals.isPairedCard) {
        FlipCardContent(
            text = value,
            digitColor = effectiveDigitColor,
            backgroundColor = backgroundColor,
            showCardBacking = showCardBacking,
            visuals = visuals,
            motionMode = resolvedMotionMode,
            width = cardWidth,
            height = cardHeight,
            fontSize = fontSize,
            splitThickness = splitThickness,
            cornerRadius = (cardHeight * 0.11f).coerceIn(8.dp, visuals.cornerRadius),
            onFlip = onFlip,
            modifier = modifier
        )
    } else {
        val gap = (cardWidth * 0.055f).coerceAtLeast(2.dp)
        val count = value.length.coerceAtLeast(1)
        val singleWidth = ((cardWidth - gap * (count - 1)) / count).coerceAtLeast(1.dp)
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalAlignment = Alignment.CenterVertically
        ) {
            value.forEachIndexed { idx, ch ->
                key(value.length, idx) {
                    FlipCardContent(
                        text = ch.toString(),
                        digitColor = effectiveDigitColor,
                        backgroundColor = backgroundColor,
                        showCardBacking = showCardBacking,
                        visuals = visuals,
                        motionMode = resolvedMotionMode,
                        width = singleWidth,
                        height = cardHeight,
                        fontSize = fontSize,
                        splitThickness = splitThickness,
                        cornerRadius = (cardHeight * 0.09f).coerceIn(6.dp, visuals.cornerRadius),
                        onFlip = onFlip
                    )
                }
            }
        }
    }
}

@Composable
private fun FlipCardContent(
    text: String,
    digitColor: Color,
    backgroundColor: Color,
    showCardBacking: Boolean,
    visuals: ThemeCardVisuals,
    motionMode: FlipMotionMode,
    width: Dp,
    height: Dp,
    fontSize: TextUnit,
    splitThickness: Dp,
    cornerRadius: Dp,
    onFlip: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var previousText by remember { mutableStateOf(text) }
    var currentText by remember { mutableStateOf(text) }
    var flipProgress by remember { mutableFloatStateOf(1f) }
    val isAnimated = motionMode != FlipMotionMode.OFF
    val isCardMode = motionMode == FlipMotionMode.CARD
    val currentIsAnimated by rememberUpdatedState(isAnimated)
    val currentIsCardMode by rememberUpdatedState(isCardMode)
    val currentOnFlip by rememberUpdatedState(onFlip)

    LaunchedEffect(currentIsAnimated) {
        if (!currentIsAnimated && flipProgress < 1f) {
            flipProgress = 1f
            previousText = currentText
        }
    }

    LaunchedEffect(text) {
        if (text != currentText) {
            previousText = currentText
            currentText = text
            if (currentIsAnimated) {
                flipProgress = 0f
                val durationNanos = if (currentIsCardMode) 620_000_000f else 410_000_000f
                val soundTriggerProgress = if (currentIsCardMode) 0.83f else 0.90f
                var soundFired = false
                var startNanos = -1L
                try {
                    while (true) {
                        val done = withFrameNanos { frameNanos ->
                            if (startNanos < 0L) {
                                startNanos = frameNanos
                            }
                            val p = ((frameNanos - startNanos).toFloat() / durationNanos).coerceIn(0f, 1f)
                            flipProgress = p
                            if (!soundFired && p >= soundTriggerProgress) {
                                soundFired = true
                                currentOnFlip?.invoke()
                            }
                            p >= 1f
                        }
                        if (done || !currentIsAnimated) break
                    }
                } finally {
                    flipProgress = 1f
                    previousText = currentText
                }
                if (!soundFired) {
                    currentOnFlip?.invoke()
                }
            } else {
                flipProgress = 1f
                previousText = currentText
                currentOnFlip?.invoke()
            }
        }
    }

    val progress = flipProgress.coerceIn(0f, 1f)

    // Mode 3: Full realistic mechanical split-flap card plate
    if (isCardMode) {
        val halfHeight = ((height - splitThickness) / 2f).coerceAtLeast(1.dp)
        val innerCorner = (height * 0.012f).coerceIn(1.dp, 3.dp)
        val hasPlate = showCardBacking && visuals.topCardColor != Color.Transparent
        val topPlateColor = if (hasPlate) visuals.topCardColor else Color.Transparent
        val bottomPlateColor = if (hasPlate) visuals.bottomCardColor else Color.Transparent
        val flapTopColor = if (hasPlate) visuals.topCardColor else backgroundColor
        val flapBottomColor = if (hasPlate) visuals.bottomCardColor else backgroundColor
        val topShape = RoundedCornerShape(
            topStart = cornerRadius,
            topEnd = cornerRadius,
            bottomStart = innerCorner,
            bottomEnd = innerCorner
        )
        val bottomShape = RoundedCornerShape(
            topStart = innerCorner,
            topEnd = innerCorner,
            bottomStart = cornerRadius,
            bottomEnd = cornerRadius
        )
        val topLipColor = if (visuals.isLightSurface) Color(0x1F000000) else Color(0x6B000000)
        val bottomLipColor = if (visuals.isLightSurface) Color(0x80FFFFFF) else Color(0x14FFFFFF)

        Box(modifier = modifier.size(width = width, height = height)) {
            // Recessed dark hinge channel behind the center gap
            if (hasPlate) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp)
                        .height((splitThickness + 4.dp).coerceAtLeast(6.dp))
                        .background(backgroundColor.copy(alpha = 0.92f))
                )
            }

            // Static Top Half Plate (new digit waiting underneath)
            val underTopDim = if (progress < 0.76f) {
                (1f - (progress / 0.76f).coerceIn(0f, 1f)) * 0.36f
            } else 0f
            SplitHalfPlate(
                text = currentText,
                isTop = true,
                fullHeight = height,
                halfHeight = halfHeight,
                shape = topShape,
                digitColor = digitColor,
                surfaceColor = topPlateColor,
                hasPlate = hasPlate,
                borderColor = visuals.borderColor,
                lipColor = topLipColor,
                visuals = visuals,
                fontSize = fontSize,
                shadeAlpha = underTopDim,
                sheenAlpha = 0f,
                modifier = Modifier.align(Alignment.TopCenter)
            )

            // Continuous gravity curve u^1.55 spanning 0%..83% (midpoint 90 deg at 53.07%)
            val midpoint = 0.5307f
            val uSwing = (progress / 0.83f).coerceIn(0f, 1f)
            val totalAngle = (180f * uSwing.pow(1.55f)).coerceIn(0f, 180f)

            // Static Bottom Half Plate (old digit until flap passes midpoint, then new)
            val underBottomCastAlpha = if (progress < 0.83f) {
                val sinTheta = sin(totalAngle * (PI.toFloat() / 180f)).coerceIn(0f, 1f)
                sinTheta * 0.54f
            } else 0f
            SplitHalfPlate(
                text = if (progress < midpoint) previousText else currentText,
                isTop = false,
                fullHeight = height,
                halfHeight = halfHeight,
                shape = bottomShape,
                digitColor = digitColor,
                surfaceColor = bottomPlateColor,
                hasPlate = hasPlate,
                borderColor = visuals.borderColor,
                lipColor = bottomLipColor,
                visuals = visuals,
                fontSize = fontSize,
                shadeAlpha = underBottomCastAlpha,
                sheenAlpha = 0f,
                isCastShadowTop = true,
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            // Active 3D Falling / Unfolding Card Plate (continuous angular velocity + forward-only rebound)
            if (progress < 1f) {
                if (progress < midpoint) {
                    val angle = -totalAngle
                    val rad = totalAngle * (PI.toFloat() / 180f)
                    val shadeAlpha = (1f - cos(rad)).coerceIn(0f, 1f) * 0.58f
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                rotationX = angle
                                cameraDistance = 12f
                                transformOrigin = TransformOrigin(0.5f, 0.5f)
                            }
                    ) {
                        SplitHalfPlate(
                            text = previousText,
                            isTop = true,
                            fullHeight = height,
                            halfHeight = halfHeight,
                            shape = topShape,
                            digitColor = digitColor,
                            surfaceColor = flapTopColor,
                            hasPlate = hasPlate,
                            borderColor = visuals.borderColor,
                            lipColor = if (visuals.isLightSurface) {
                                Color(0xFFA0988A).copy(alpha = 0.25f + sin(rad) * 0.55f)
                            } else {
                                Color.White.copy(alpha = 0.14f + sin(rad) * 0.24f)
                            },
                            visuals = visuals,
                            fontSize = fontSize,
                            shadeAlpha = shadeAlpha,
                            sheenAlpha = 0f,
                            edgeThicknessHighlight = hasPlate,
                            modifier = Modifier.align(Alignment.TopCenter)
                        )
                    }
                } else {
                    val angle: Float
                    val shadeAlpha: Float
                    val sheenAlpha: Float
                    val rimAlpha: Float
                    when {
                        progress < 0.83f -> {
                            val bottomDeg = (180f - totalAngle).coerceIn(0f, 90f)
                            val rad = bottomDeg * (PI.toFloat() / 180f)
                            angle = bottomDeg
                            shadeAlpha = (1f - cos(rad)).coerceIn(0f, 1f) * 0.48f
                            val s = sin(rad)
                            sheenAlpha = s * s * 0.22f
                            rimAlpha = 0.14f + s * 0.28f
                        }
                        progress < 0.88f -> {
                            // Crisp physical forward rebound off the solid bottom plate
                            val raw = ((progress - 0.83f) / 0.05f).coerceIn(0f, 1f)
                            angle = 3.2f * sin(raw * (PI.toFloat() / 2f))
                            shadeAlpha = 0f
                            sheenAlpha = 0f
                            rimAlpha = 0.14f
                        }
                        else -> {
                            // Damped settle smoothly back to 0 deg
                            val raw = ((progress - 0.88f) / 0.12f).coerceIn(0f, 1f)
                            val inv = 1f - raw
                            angle = 3.2f * inv * inv
                            shadeAlpha = 0f
                            sheenAlpha = 0f
                            rimAlpha = 0.14f
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                rotationX = angle
                                cameraDistance = 12f
                                transformOrigin = TransformOrigin(0.5f, 0.5f)
                            }
                    ) {
                        SplitHalfPlate(
                            text = currentText,
                            isTop = false,
                            fullHeight = height,
                            halfHeight = halfHeight,
                            shape = bottomShape,
                            digitColor = digitColor,
                            surfaceColor = flapBottomColor,
                            hasPlate = hasPlate,
                            borderColor = visuals.borderColor,
                            lipColor = if (visuals.isLightSurface) {
                                Color.White.copy(alpha = (0.35f + rimAlpha).coerceAtMost(0.85f))
                            } else {
                                Color.White.copy(alpha = rimAlpha)
                            },
                            visuals = visuals,
                            fontSize = fontSize,
                            shadeAlpha = shadeAlpha,
                            sheenAlpha = sheenAlpha,
                            edgeThicknessHighlight = hasPlate,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }

            // Side Mechanical Pivot Hinges
            if (visuals.showSideHinges) {
                val hingeW = (height * 0.025f).coerceIn(2.dp, 4.dp)
                val hingeH = (height * 0.08f).coerceIn(6.dp, 12.dp)
                val hingeCorner = (hingeW * 0.5f).coerceAtLeast(1.dp)
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(hingeW)
                        .height(hingeH)
                        .background(
                            Brush.verticalGradient(visuals.hingeColors),
                            RoundedCornerShape(topEnd = hingeCorner, bottomEnd = hingeCorner)
                        )
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(hingeW)
                        .height(hingeH)
                        .background(
                            Brush.verticalGradient(visuals.hingeColors),
                            RoundedCornerShape(topStart = hingeCorner, bottomStart = hingeCorner)
                        )
                )
            }
        }
        return
    }

    // Mode 1 (OFF) & Mode 2 (DIGIT): Static card plates; only the digit flips in DIGIT mode
    val cardShape = RoundedCornerShape(cornerRadius)
    val baseModifier = modifier
        .size(width = width, height = height)
        .clip(cardShape)
        .let { m ->
            if (visuals.borderColor != null) {
                m.border(1.dp, visuals.borderColor, cardShape)
            } else {
                m
            }
        }

    Box(
        modifier = baseModifier,
        contentAlignment = Alignment.Center
    ) {
        // Static Top Half: shows new value
        CardHalf(
            text = currentText,
            isTop = true,
            digitColor = digitColor,
            surfaceColor = visuals.topCardColor,
            visuals = visuals,
            fontSize = fontSize
        )

        // Static Bottom Half: shows previous value while first half of flip falls
        CardHalf(
            text = if (progress < 0.5f) previousText else currentText,
            isTop = false,
            digitColor = digitColor,
            surfaceColor = visuals.bottomCardColor,
            visuals = visuals,
            fontSize = fontSize
        )

        // Active Digit-Only Flip Leaf
        if (isAnimated && progress < 1f) {
            if (progress < 0.5f) {
                val rawPhase = (progress * 2f).coerceIn(0f, 1f)
                val eased = rawPhase * rawPhase
                val angle = -eased * 90f
                val shadowAlpha = eased * 0.36f
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationX = angle
                            cameraDistance = 9f
                            transformOrigin = TransformOrigin(0.5f, 0.5f)
                        }
                ) {
                    CardHalf(
                        text = previousText,
                        isTop = true,
                        digitColor = digitColor,
                        surfaceColor = if (visuals.topCardColor == Color.Transparent) backgroundColor else visuals.topCardColor,
                        visuals = visuals,
                        fontSize = fontSize
                    )
                    if (shadowAlpha > 0.01f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(TopHalfShape)
                                .background(Color.Black.copy(alpha = shadowAlpha))
                        )
                    }
                }
            } else {
                val rawPhase = ((progress - 0.5f) * 2f).coerceIn(0f, 1f)
                val inv = 1f - rawPhase
                val eased = 1f - inv * inv
                val angle = (1f - eased) * 90f
                val shadowAlpha = (1f - eased) * 0.30f
                val edgeHighlightAlpha = kotlin.math.sin(rawPhase * Math.PI).toFloat() * 0.07f
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationX = angle
                            cameraDistance = 9f
                            transformOrigin = TransformOrigin(0.5f, 0.5f)
                        }
                ) {
                    CardHalf(
                        text = currentText,
                        isTop = false,
                        digitColor = digitColor,
                        surfaceColor = if (visuals.bottomCardColor == Color.Transparent) backgroundColor else visuals.bottomCardColor,
                        visuals = visuals,
                        fontSize = fontSize
                    )
                    if (edgeHighlightAlpha > 0.005f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(BottomHalfShape)
                                .background(Color.White.copy(alpha = edgeHighlightAlpha))
                        )
                    }
                    if (shadowAlpha > 0.01f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(BottomHalfShape)
                                .background(Color.Black.copy(alpha = shadowAlpha))
                        )
                    }
                }
            }
        }

        // Signature center horizontal split gap
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(splitThickness)
                .background(backgroundColor)
                .align(Alignment.Center)
        )

        // Subtle mechanical side hinges (scaled to card height so small seconds cards stay spacious)
        if (visuals.showSideHinges) {
            val hingeW = (height * 0.025f).coerceIn(2.dp, 4.dp)
            val hingeH = (height * 0.08f).coerceIn(6.dp, 12.dp)
            val hingeCorner = (hingeW * 0.5f).coerceAtLeast(1.dp)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(hingeW)
                    .height(hingeH)
                    .background(
                        Brush.verticalGradient(visuals.hingeColors),
                        RoundedCornerShape(topEnd = hingeCorner, bottomEnd = hingeCorner)
                    )
            )
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(hingeW)
                    .height(hingeH)
                    .background(
                        Brush.verticalGradient(visuals.hingeColors),
                        RoundedCornerShape(topStart = hingeCorner, bottomStart = hingeCorner)
                    )
            )
        }
    }
}

@Composable
private fun CardHalf(
    text: String,
    isTop: Boolean,
    digitColor: Color,
    surfaceColor: Color,
    visuals: ThemeCardVisuals,
    fontSize: TextUnit
) {
    val density = LocalDensity.current
    val fontSizePx = with(density) { fontSize.toPx() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(if (isTop) TopHalfShape else BottomHalfShape)
            .background(surfaceColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = digitColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                fontFamily = visuals.fontFamily,
                fontWeight = FontWeight.Bold,
                fontStyle = visuals.fontStyle,
                fontSize = fontSize,
                lineHeight = fontSize,
                letterSpacing = fontSize * visuals.letterSpacingFactor,
                fontFeatureSettings = "tnum",
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            ),
            modifier = Modifier
                .padding(horizontal = 2.dp)
                .graphicsLayer {
                    translationX = fontSizePx * visuals.opticalOffsetXFactor
                    translationY = fontSizePx * visuals.opticalOffsetYFactor
                }
        )
    }
}

@Composable
private fun SplitHalfPlate(
    text: String,
    isTop: Boolean,
    fullHeight: Dp,
    halfHeight: Dp,
    shape: RoundedCornerShape,
    digitColor: Color,
    surfaceColor: Color,
    hasPlate: Boolean,
    borderColor: Color?,
    lipColor: Color,
    visuals: ThemeCardVisuals,
    fontSize: TextUnit,
    shadeAlpha: Float,
    sheenAlpha: Float,
    isCastShadowTop: Boolean = false,
    edgeThicknessHighlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val fontSizePx = with(density) { fontSize.toPx() }
    val surfaceBrush = if (hasPlate) {
        if (isTop) {
            if (visuals.isLightSurface) {
                Brush.verticalGradient(
                    listOf(Color(0x47FFFFFF), Color(0x0FFFFFFF), Color(0x0D000000))
                )
            } else {
                Brush.verticalGradient(
                    listOf(Color(0x14FFFFFF), Color(0x04FFFFFF), Color(0x29000000))
                )
            }
        } else {
            if (visuals.isLightSurface) {
                Brush.verticalGradient(
                    listOf(Color(0x12000000), Color(0x03000000), Color(0x24FFFFFF))
                )
            } else {
                Brush.verticalGradient(
                    listOf(Color(0x38000000), Color(0x0A000000), Color(0x08FFFFFF))
                )
            }
        }
    } else null

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(halfHeight)
            .clip(shape)
            .background(surfaceColor)
            .let { m ->
                if (hasPlate && borderColor != null) {
                    m.border(1.dp, borderColor, shape)
                } else m
            }
    ) {
        if (surfaceBrush != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(surfaceBrush)
            )
        }

        // Full-height digit container pinned to outer edge so top & bottom halves align precisely
        Box(
            modifier = Modifier
                .fillMaxSize()
                .wrapContentHeight(
                    align = if (isTop) Alignment.Top else Alignment.Bottom,
                    unbounded = true
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(fullHeight),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = text,
                    color = digitColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    style = TextStyle(
                        fontFamily = visuals.fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontStyle = visuals.fontStyle,
                        fontSize = fontSize,
                        lineHeight = fontSize,
                        letterSpacing = fontSize * visuals.letterSpacingFactor,
                        fontFeatureSettings = "tnum",
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .graphicsLayer {
                            translationX = fontSizePx * visuals.opticalOffsetXFactor
                            translationY = fontSizePx * visuals.opticalOffsetYFactor
                        }
                )
            }
        }

        // Inner hinge lip line for subtle physical plate edge
        if (hasPlate) {
            Box(
                modifier = Modifier
                    .align(if (isTop) Alignment.BottomCenter else Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(if (edgeThicknessHighlight) 2.dp else 1.dp)
                    .background(lipColor)
            )
        }

        // Glossy light sheen sweeping over unfolding bottom flap
        if (sheenAlpha > 0.005f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = (sheenAlpha * 1.4f).coerceAtMost(0.32f)),
                                Color.White.copy(alpha = sheenAlpha * 0.45f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // Dynamic directional shading / cast shadow
        if (shadeAlpha > 0.005f) {
            val shadeBrush = if (isCastShadowTop) {
                Brush.verticalGradient(
                    listOf(
                        Color.Black.copy(alpha = (shadeAlpha * 1.15f).coerceAtMost(0.75f)),
                        Color.Black.copy(alpha = shadeAlpha * 0.45f),
                        Color.Transparent
                    )
                )
            } else if (isTop) {
                Brush.verticalGradient(
                    listOf(
                        Color.Black.copy(alpha = shadeAlpha * 0.45f),
                        Color.Black.copy(alpha = (shadeAlpha * 1.15f).coerceAtMost(0.78f))
                    )
                )
            } else {
                Brush.verticalGradient(
                    listOf(
                        Color.Black.copy(alpha = (shadeAlpha * 1.15f).coerceAtMost(0.72f)),
                        Color.Black.copy(alpha = shadeAlpha * 0.35f)
                    )
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(shadeBrush)
            )
        }
    }
}

@Composable
fun FlipColonDots(
    atmosphere: ClockThemeAtmosphere,
    cardHeight: Dp,
    isHorizontal: Boolean = false,
    modifier: Modifier = Modifier
) {
    val dotSize = (cardHeight * 0.050f).coerceIn(6.dp, 13.dp)
    val dotGap = (cardHeight * 0.145f).coerceIn(12.dp, 36.dp)
    val hasGlow = (atmosphere.colonDotGlowArgb ushr 24) > 0L

    val renderDot: @Composable () -> Unit = {
        Box(contentAlignment = Alignment.Center) {
            if (hasGlow) {
                Box(
                    modifier = Modifier
                        .size(dotSize * 1.9f)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    Color(atmosphere.colonDotGlowArgb),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(atmosphere.colonDotTopArgb),
                                Color(atmosphere.colonDotBottomArgb)
                            )
                        )
                    )
                    .border(0.75.dp, Color(atmosphere.colonDotBorderArgb), CircleShape)
            )
        }
    }

    if (isHorizontal) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(dotGap),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(2) { renderDot() }
        }
    } else {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(dotGap),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            repeat(2) { renderDot() }
        }
    }
}
