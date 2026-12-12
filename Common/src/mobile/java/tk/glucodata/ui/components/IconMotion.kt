package tk.glucodata.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawWithContent
import tk.glucodata.ui.designsystem.effectControls
import kotlin.math.PI
import kotlin.math.sin

// A change of state plays once. Do not animate initial composition or recycled rows.
@Composable
internal fun Modifier.iconMotion(name: String, trigger: Any?, tint: Color): Modifier {
    val controls = effectControls()
    if (trigger == null || controls.iconMotion == 0) return this
    val detailed = controls.iconMotion == 2
    val progress = remember(name, detailed) { Animatable(1f) }
    val last = remember(name, detailed) { mutableStateOf(trigger) }
    LaunchedEffect(trigger, progress) {
        if (last.value == trigger) return@LaunchedEffect
        last.value = trigger
        progress.snapTo(0f)
        progress.animateTo(1f, tween(48000 / controls.iconSpeed, easing = LinearEasing))
    }
    return graphicsLayer {
        val t = progress.value
        val wave = if (t >= 1f) 0f else sin(PI * t).toFloat()
        scaleX = 1f + .10f * wave
        scaleY = scaleX
        translationX = 0f
        translationY = 0f
        rotationZ = 0f
        if (detailed) when (name.removeSuffix("Filled")) {
            "AddAlert", "NotificationsActive", "Notifications", "Alarm" ->
                rotationZ = 24f * wave * sin(PI * 4 * t).toFloat()
            "Settings", "SettingsAccessibility", "Refresh" -> rotationZ = 42f * wave
            "Palette", "DarkMode", "LightMode" -> rotationZ = -25f * wave
            "Medication", "Pill" -> {
                translationY = -size.height * .18f * wave
                rotationZ = 18f * wave
            }
            "Vaccines" -> {
                translationX = -size.width * .08f * wave
                translationY = size.height * .08f * wave
            }
            "Bluetooth", "Sensors" -> alpha = 1f - .35f * wave
        }
    }.drawWithContent {
        drawContent()
        val t = progress.value
        if (detailed && t < 1f) {
            val pulse = sin(PI * t).toFloat()
            if (name.startsWith("Vaccines")) {
                drawCircle(tint, size.width * .07f * pulse, Offset(size.width * .9f, size.height * (.10f + t * .18f)))
            } else if (name.startsWith("Bluetooth")) {
                drawCircle(tint.copy(alpha = .55f * pulse), size.width * (.3f + .22f * t),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(size.width * .045f))
            }
        }
    }
}
