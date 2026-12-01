package com.danzyyy.moneytracker.ui.theme

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow

object MoneyMotion {
    const val FAST_MS = 140
    const val MEDIUM_MS = 200
    const val CHART_MS = 320

    val Easing = FastOutSlowInEasing

    fun <T> crispSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 520f
    )

    fun <T> fastTween() = tween<T>(durationMillis = FAST_MS, easing = Easing)
    fun <T> mediumTween() = tween<T>(durationMillis = MEDIUM_MS, easing = Easing)
    fun <T> chartTween() = tween<T>(durationMillis = CHART_MS, easing = Easing)
}

/**
 * Tactile micro-press feedback (scale down to 0.975 on press) with optional subtle haptic tick.
 * Uses GPU-only graphicsLayer scaling to stay within 60/120fps frame budget.
 */
fun Modifier.tactileClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.975f,
    haptic: Boolean = false,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val haptics = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) pressedScale else 1f,
        animationSpec = MoneyMotion.crispSpring(),
        label = "tactileScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = ripple(),
            onClick = {
                if (haptic) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onClick()
            }
        )
}

/**
 * Smooth vertical fade transition for financial figures when switching accounts, periods, or privacy mode.
 */
@Composable
fun AnimatedCurrencyText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    maxLines: Int = 1
) {
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            (fadeIn(tween(160, easing = MoneyMotion.Easing)) +
                slideInVertically(tween(160, easing = MoneyMotion.Easing)) { it / 6 }) togetherWith
                (fadeOut(tween(110, easing = MoneyMotion.Easing)) +
                    slideOutVertically(tween(110, easing = MoneyMotion.Easing)) { -it / 6 })
        },
        modifier = modifier,
        label = "animatedCurrency"
    ) { target ->
        Text(
            text = target,
            style = style,
            color = color,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
    }
}
