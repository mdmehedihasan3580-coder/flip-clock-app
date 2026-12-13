package com.flipclock.app.ui.components

import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CondensedFontFamily: FontFamily by lazy {
    FontFamily(Typeface.create("sans-serif-condensed", Typeface.BOLD))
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
    splitThickness: Dp = 4.dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(cardWidth * 0.06f),
        verticalAlignment = Alignment.CenterVertically
    ) {
        value.forEach { ch ->
            FlipSingleDigit(
                digit = ch.toString(),
                digitColor = digitColor,
                backgroundColor = backgroundColor,
                showCardBacking = showCardBacking,
                animateFlip = animateFlip,
                width = cardWidth / 2f,
                height = cardHeight,
                fontSize = fontSize,
                splitThickness = splitThickness
            )
        }
    }
}

@Composable
fun FlipSingleDigit(
    digit: String,
    digitColor: Color,
    backgroundColor: Color,
    showCardBacking: Boolean,
    animateFlip: Boolean,
    width: Dp,
    height: Dp,
    fontSize: TextUnit,
    splitThickness: Dp = 4.dp,
    modifier: Modifier = Modifier
) {
    var previousDigit by remember { mutableStateOf(digit) }
    var currentDigit by remember { mutableStateOf(digit) }
    val flipProgress = remember { Animatable(1f) }

    LaunchedEffect(digit, animateFlip) {
        if (digit != currentDigit) {
            previousDigit = currentDigit
            currentDigit = digit
            if (animateFlip) {
                flipProgress.snapTo(0f)
                flipProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
                )
            } else {
                flipProgress.snapTo(1f)
            }
        }
    }

    val progress = flipProgress.value
    val density = LocalDensity.current.density
    val cardColor = if (showCardBacking) Color(0xFF141414) else Color.Transparent
    val cardShape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .size(width = width, height = height)
            .clip(cardShape)
            .background(cardColor),
        contentAlignment = Alignment.Center
    ) {
        // Static base: top half shows new digit, bottom half shows old digit while flipping
        DigitHalf(
            digit = currentDigit,
            isTop = true,
            digitColor = digitColor,
            fontSize = fontSize
        )
        DigitHalf(
            digit = if (progress < 0.5f) previousDigit else currentDigit,
            isTop = false,
            digitColor = digitColor,
            fontSize = fontSize
        )

        // Active flip flap
        if (animateFlip && progress < 1f) {
            if (progress < 0.5f) {
                val angle = -progress * 2f * 90f
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationX = angle
                            cameraDistance = 12f * density
                            transformOrigin = TransformOrigin(0.5f, 0.5f)
                        }
                ) {
                    DigitHalf(
                        digit = previousDigit,
                        isTop = true,
                        digitColor = digitColor,
                        fontSize = fontSize
                    )
                }
            } else {
                val angle = (1f - progress) * 2f * 90f
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationX = angle
                            cameraDistance = 12f * density
                            transformOrigin = TransformOrigin(0.5f, 0.5f)
                        }
                ) {
                    DigitHalf(
                        digit = currentDigit,
                        isTop = false,
                        digitColor = digitColor,
                        fontSize = fontSize
                    )
                }
            }
        }

        // Signature center flip split gap
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(splitThickness)
                .background(backgroundColor)
                .align(Alignment.Center)
        )
    }
}

@Composable
private fun DigitHalf(
    digit: String,
    isTop: Boolean,
    digitColor: Color,
    fontSize: TextUnit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(if (isTop) TopHalfShape else BottomHalfShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = digit,
            color = digitColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(
                fontFamily = CondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize,
                lineHeight = fontSize,
                fontFeatureSettings = "tnum",
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            ),
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }
}
