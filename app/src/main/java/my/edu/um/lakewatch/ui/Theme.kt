package my.edu.um.lakewatch.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val TealPrimary = Color(0xFF0E6E6B)
val AquaSecondary = Color(0xFF2FA8A0)
val GoodGreen = Color(0xFF3E9B4F)
val ModerateAmber = Color(0xFFE8A33D)
val PoorRed = Color(0xFFD64541)
val InkText = Color(0xFF14312F)
val OffWhite = Color(0xFFF7FAF9)

fun bandColor(score: Int?): Color = when {
    score == null -> Color.Gray
    score >= 70 -> GoodGreen
    score >= 40 -> ModerateAmber
    else -> PoorRed
}

@Composable
fun LakeWatchTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = TealPrimary, secondary = AquaSecondary,
            background = OffWhite, surface = Color.White, onSurface = InkText
        ),
        content = content
    )
}
