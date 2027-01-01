package com.ssg9099.sadhanamanager.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.ssg9099.sadhanamanager.data.JapaStatus

data class JapaColors(val ink: Color, val fill: Color, val background: Color)

@Composable
fun JapaStatus.colors(): JapaColors {
    val theme = MaterialTheme.colorScheme
    val dark = theme.surface.luminance() < 0.5f
    return when (this) {
        JapaStatus.EMPTY -> JapaColors(theme.onSurfaceVariant, theme.outline, theme.surfaceVariant)
        JapaStatus.PARTIAL -> if (dark)
            JapaColors(Color(0xFFFFDE86), Color(0xFFFFC44D), Color(0xFF483509))
        else JapaColors(Color(0xFF704800), Color(0xFFD29000), Color(0xFFFFF3CC))
        JapaStatus.COMPLETE -> if (dark)
            JapaColors(Color(0xFFACF5C8), Color(0xFF68D996), Color(0xFF113F2B))
        else JapaColors(Color(0xFF115B36), Color(0xFF16834E), Color(0xFFDDF6E7))
    }
}
