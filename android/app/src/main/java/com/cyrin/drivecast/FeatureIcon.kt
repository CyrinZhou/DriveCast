package com.cyrin.drivecast

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp

/** Feature colors remain stable when the app theme or system accent changes. */
@Composable
internal fun FeatureIcon(icon: ImageVector, accent: Color, enabled: Boolean = true, modifier: Modifier = Modifier,
                         originalColors: Boolean = false) {
    val alpha = if (enabled) 1f else .42f
    Box(modifier.size(36.dp).background(Brush.linearGradient(listOf(
        accent.copy(alpha = .22f * alpha), accent.copy(alpha = .08f * alpha))), RoundedCornerShape(11.dp)),
        contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null,
            tint = if (originalColors) Color.Unspecified else accent.copy(alpha = alpha),
            modifier = Modifier.size(21.dp))
    }
}

internal val ProjectionContent.icon: ImageVector
    @Composable get() = ImageVector.vectorResource(when (this) {
        ProjectionContent.CARLIFE -> R.drawable.ic_feature_car
        ProjectionContent.M_POWER -> R.drawable.ic_feature_dashboard
        ProjectionContent.IMAGE -> R.drawable.ic_feature_image
        ProjectionContent.VIDEO -> R.drawable.ic_feature_video
        ProjectionContent.APPLICATION -> R.drawable.ic_feature_apps
        ProjectionContent.CAMERA -> R.drawable.ic_feature_camera
    })

internal val ProjectionContent.accent: Color get() = when (this) {
    ProjectionContent.CARLIFE -> Color(0xFF3885F4)
    ProjectionContent.M_POWER -> Color(0xFFFF963D)
    ProjectionContent.IMAGE -> Color(0xFF22B994)
    ProjectionContent.VIDEO -> Color(0xFFF16B8B)
    ProjectionContent.APPLICATION -> Color(0xFF9D7CF5)
    ProjectionContent.CAMERA -> Color(0xFF22B8D4)
}
