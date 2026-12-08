package io.github.plaza.designsys.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.plaza.designsys.theme.LocalEinkMode
import io.github.plaza.designsys.theme.LocalPlazaLayers
import io.github.plaza.designsys.theme.TABULAR_FIGURES
import io.github.plaza.designsys.theme.cardBorderStroke
import io.github.plaza.designsys.theme.floatShadow

/**
 * A capsule action pill following Apple HIG proportions: collapses cleanly into a circular button
 * of height [PlazaFabHeight] when [expanded] is false, with semantics naming [text] throughout.
 */
@Composable
fun PlazaExtendedFab(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = true,
) {
    val layers = LocalPlazaLayers.current
    val eink = LocalEinkMode.current
    val motionScheme = MaterialTheme.motionScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        border = if (eink) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else layers.cardBorderStroke,
        modifier = modifier
            .heightIn(min = PlazaFabHeight)
            .floatShadow(CircleShape, layers.shadows)
            .semantics { contentDescription = text },
    ) {
        Row(
            modifier = Modifier
                .height(PlazaFabHeight)
                .widthIn(min = PlazaFabHeight)
                .padding(horizontal = if (expanded) 16.dp else 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            AnimatedVisibility(
                visible = expanded,
                enter = expandHorizontally(motionScheme.fastSpatialSpec()) + fadeIn(motionScheme.defaultEffectsSpec()),
                exit = shrinkHorizontally(motionScheme.fastSpatialSpec()) + fadeOut(motionScheme.fastEffectsSpec()),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = TABULAR_FIGURES,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** Container height of [PlazaExtendedFab], collapsed or expanded — for keeping list feet clear. */
val PlazaFabHeight = 48.dp
