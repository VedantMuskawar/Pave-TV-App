package com.pave.tvdashboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.dp

/**
 * Utility functions for TV-optimized focus management and D-pad navigation
 */

/**
 * Creates a focus requester that can be used to programmatically request focus
 */
@Composable
fun rememberFocusRequester(): FocusRequester {
    return remember { FocusRequester() }
}

/**
 * Creates a modifier that makes an element focusable with visual focus indicators
 * @param scaleOnFocus Scale factor when focused (default 1.05f)
 * @param shadowElevation Shadow elevation when focused (default 8dp)
 * @param animationDuration Duration of focus animation in ms (default 200)
 * @param focusRequester Optional focus requester for programmatic focus
 */
@Composable
fun Modifier.focusableWithIndicators(
    scaleOnFocus: Float = 1.05f,
    shadowElevation: Float = 8f,
    animationDuration: Int = 200,
    focusRequester: FocusRequester? = null
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    
    val animatedScale by animateFloatAsState(
        targetValue = if (isFocused) scaleOnFocus else 1f,
        animationSpec = tween(durationMillis = animationDuration),
        label = "focus_scale"
    )
    
    val animatedShadow by animateFloatAsState(
        targetValue = if (isFocused) shadowElevation else 0f,
        animationSpec = tween(durationMillis = animationDuration),
        label = "focus_shadow"
    )
    
    return this
        .scale(animatedScale)
        .shadow(animatedShadow.dp)
        .focusable(
            interactionSource = interactionSource
        )
        .then(
            focusRequester?.let { requester ->
                Modifier.focusRequester(requester)
            } ?: Modifier
        )
}

/**
 * Creates a modifier for summary cards with subtle focus indicators
 */
@Composable
fun Modifier.summaryCardFocusable(
    focusRequester: FocusRequester? = null
): Modifier {
    return focusableWithIndicators(
        scaleOnFocus = 1.02f,
        shadowElevation = 4f,
        animationDuration = 150,
        focusRequester = focusRequester
    )
}

/**
 * Creates a modifier for order cards with prominent focus indicators
 */
@Composable
fun Modifier.orderCardFocusable(
    focusRequester: FocusRequester? = null
): Modifier {
    return focusableWithIndicators(
        scaleOnFocus = 1.05f,
        shadowElevation = 12f,
        animationDuration = 200,
        focusRequester = focusRequester
    )
}

/**
 * Optimized modern card focusable modifier for production use
 */
@Composable
fun Modifier.modernCardFocusable(
    focusRequester: FocusRequester? = null,
    isFirstRow: Boolean = false,
    onFocusChanged: (Boolean) -> Unit = {}
): Modifier = this.then(
    Modifier
        .let { modifier ->
            if (focusRequester != null) {
                modifier.focusRequester(focusRequester)
            } else {
                modifier
            }
        }
        .focusable()
        .onFocusChanged { focusState: FocusState ->
            onFocusChanged(focusState.isFocused)
        }
)

/**
 * Creates a modifier for organization cards with medium focus indicators
 */
@Composable
fun Modifier.orgCardFocusable(
    focusRequester: FocusRequester? = null
): Modifier {
    return focusableWithIndicators(
        scaleOnFocus = 1.03f,
        shadowElevation = 8f,
        animationDuration = 180,
        focusRequester = focusRequester
    )
}

/**
 * Creates a modifier for buttons with standard focus indicators
 */
@Composable
fun Modifier.buttonFocusable(
    focusRequester: FocusRequester? = null
): Modifier {
    return focusableWithIndicators(
        scaleOnFocus = 1.08f,
        shadowElevation = 6f,
        animationDuration = 150,
        focusRequester = focusRequester
    )
}

/**
 * Extension function to request focus on the first element in a list
 */
@Composable
fun requestInitialFocus(
    focusRequester: FocusRequester?,
    condition: Boolean = true
) {
    LaunchedEffect(condition) {
        if (condition && focusRequester != null) {
            try {
                // Add a small delay to ensure the composable is fully composed
                kotlinx.coroutines.delay(100)
                focusRequester.requestFocus()
            } catch (e: Exception) {
                // Silently handle focus request failures
                android.util.Log.d("FocusUtils", "Focus request failed: ${e.message}")
            }
        }
    }
}

/**
 * Helper to create multiple focus requesters for a list of items
 */
@Composable
fun rememberFocusRequesters(count: Int): List<FocusRequester> {
    return remember { List(count) { FocusRequester() } }
}

/**
 * Focus management for LazyVerticalGrid items
 */
@Composable
fun Modifier.gridItemFocusable(
    index: Int,
    focusRequesters: List<FocusRequester>,
    isFirstRow: Boolean = false
): Modifier {
    val focusRequester = if (index < focusRequesters.size) {
        focusRequesters[index]
    } else {
        null
    }
    
    return orderCardFocusable(focusRequester = focusRequester)
}

/**
 * Constants for focus behavior
 */
object FocusConstants {
    const val DEFAULT_SCALE_ON_FOCUS = 1.05f
    const val DEFAULT_SHADOW_ELEVATION = 8f
    const val DEFAULT_ANIMATION_DURATION = 200
    
    const val SUMMARY_CARD_SCALE = 1.02f
    const val SUMMARY_CARD_SHADOW = 4f
    const val SUMMARY_CARD_ANIMATION = 150
    
    const val ORDER_CARD_SCALE = 1.05f
    const val ORDER_CARD_SHADOW = 12f
    const val ORDER_CARD_ANIMATION = 200
    
    const val ORG_CARD_SCALE = 1.03f
    const val ORG_CARD_SHADOW = 8f
    const val ORG_CARD_ANIMATION = 180
    
    const val BUTTON_SCALE = 1.08f
    const val BUTTON_SHADOW = 6f
    const val BUTTON_ANIMATION = 150
}
