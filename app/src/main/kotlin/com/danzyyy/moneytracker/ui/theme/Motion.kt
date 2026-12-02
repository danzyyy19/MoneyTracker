package com.danzyyy.moneytracker.ui.theme

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow

/**
 * Memeriksa pengaturan aksesibilitas sistem "Remove animations" (ANIMATOR_DURATION_SCALE == 0).
 */
fun areSystemAnimationsEnabled(context: Context): Boolean {
    return runCatching {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) > 0f
    }.getOrDefault(true)
}

@Composable
fun rememberAnimationsEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) { areSystemAnimationsEnabled(context) }
}

/**
 * Spesifikasi transisi halus 200-320ms yang menghormati "Remove animations" (Fase 5).
 */
object MoneyMotion {
    const val FAST_MS = 200
    const val MEDIUM_MS = 260
    const val CHART_MS = 320

    val Easing = FastOutSlowInEasing

    fun <T> crispSpring(enabled: Boolean = true) = if (enabled) {
        spring<T>(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = 520f
        )
    } else {
        snap()
    }

    fun <T> fastTween(enabled: Boolean = true) = tween<T>(
        durationMillis = if (enabled) FAST_MS else 0,
        easing = Easing
    )

    fun <T> mediumTween(enabled: Boolean = true) = tween<T>(
        durationMillis = if (enabled) MEDIUM_MS else 0,
        easing = Easing
    )

    fun <T> chartTween(enabled: Boolean = true) = tween<T>(
        durationMillis = if (enabled) CHART_MS else 0,
        easing = Easing
    )
}

/**
 * Tactile micro-press feedback (scale 0.975) dengan haptic opsional,
 * otomatis menonaktifkan animasi skala saat "Remove animations" aktif.
 */
fun Modifier.tactileClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.975f,
    haptic: Boolean = false,
    onClick: () -> Unit
): Modifier = composed {
    val animationsEnabled = rememberAnimationsEnabled()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val haptics = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && animationsEnabled) pressedScale else 1f,
        animationSpec = MoneyMotion.crispSpring(animationsEnabled),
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
 * Transisi nominal rupiah yang menghormati pengaturan "Remove animations".
 */
@Composable
fun AnimatedCurrencyText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    maxLines: Int = 1
) {
    val animationsEnabled = rememberAnimationsEnabled()
    if (!animationsEnabled) {
        Text(
            text = text,
            style = style,
            color = color,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = modifier
        )
        return
    }
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            (fadeIn(tween(MoneyMotion.FAST_MS, easing = MoneyMotion.Easing)) +
                slideInVertically(tween(MoneyMotion.FAST_MS, easing = MoneyMotion.Easing)) { it / 6 }) togetherWith
                (fadeOut(tween(140, easing = MoneyMotion.Easing)) +
                    slideOutVertically(tween(140, easing = MoneyMotion.Easing)) { -it / 6 })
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
