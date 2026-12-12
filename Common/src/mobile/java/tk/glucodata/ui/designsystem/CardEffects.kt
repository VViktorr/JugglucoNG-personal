package tk.glucodata.ui.designsystem

import androidx.compose.animation.core.Spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

@Composable
internal fun effectControls() = LocalPreviewControls.current ?: Design.controls

@Composable
internal fun contentBorder(): BorderStroke? {
    val width = effectControls().contentBorderDp
    return if (width == 0) null else BorderStroke(width.dp, MaterialTheme.colorScheme.outlineVariant)
}

@Composable
internal fun contentShadow() = effectControls().contentShadowDp.dp

// A spring's natural frequency is proportional to the square root of its stiffness.
@Composable
internal fun controlStiffness(base: Float = Spring.StiffnessMedium): Float {
    val speed = effectControls().controlSpeed / 100f
    return base * speed * speed
}
