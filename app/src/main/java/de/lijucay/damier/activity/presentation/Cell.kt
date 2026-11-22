package de.lijucay.damier.activity.presentation

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import compose.icons.TablerIcons
import compose.icons.tablericons.AlertTriangle
import compose.icons.tablericons.Check
import de.lijucay.damier.core.presentation.allShapes
import de.lijucay.damier.shared.ReferenceType
import java.time.LocalDate

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Cell(
    modifier: Modifier = Modifier,
    checkInCount: Int,
    currentDate: LocalDate,
    endDate: LocalDate,
    reference: Int,
    shape: RoundedPolygon = remember { allShapes().random() },
    type: ReferenceType,
) {
    val cellColor = getCellColor(
        type = type,
        checkInCount = checkInCount,
        currentDate = currentDate,
        endDate = endDate,
        reference = reference
    )

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(if (checkInCount > 0) shape.toShape() else MaterialShapes.Square.toShape())
            .background(color = cellColor)
            .then(
                if (currentDate.isEqual(endDate)) {
                    Modifier.border(
                        width = 2.dp,
                        color = cellColor.copy(alpha = 1f),
                        shape = if (checkInCount > 0) shape.toShape() else MaterialShapes.Square.toShape()
                    )
                } else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        if (type == ReferenceType.LIMIT && checkInCount > reference) {
            Icon(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp),
                imageVector = TablerIcons.AlertTriangle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.errorContainer
            )
        } else if (type == ReferenceType.GOAL && checkInCount >= reference) {
            Icon(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp),
                imageVector = TablerIcons.Check,
                contentDescription = null,
                tint = contentColorFor(cellColor)
            )
        }
    }
}

@Composable
private fun getCellColor(
    type: ReferenceType,
    checkInCount: Int,
    currentDate: LocalDate,
    endDate: LocalDate,
    reference: Int
): Color {
    val intensity = if (reference > 0)
            (checkInCount.toFloat() / reference).coerceIn(0f, 1f)
    else 0f

    val alpha = 0.1f + (0.9f * intensity)

    val targetColor = when {
        type == ReferenceType.LIMIT &&
        (
            currentDate.isBefore(endDate) ||
            currentDate.isEqual(endDate)
        ) &&
        checkInCount != 0 -> MaterialTheme.colorScheme.onError.copy(alpha = alpha)
        type == ReferenceType.LIMIT &&
        currentDate.isAfter(endDate) -> MaterialTheme.colorScheme.error
        (currentDate.isBefore(endDate) || currentDate.isEqual(endDate)) && checkInCount != 0 -> MaterialTheme.colorScheme.onPrimary.copy(alpha = alpha)
        currentDate.isAfter(endDate) -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0f)
        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.1f)
    }

    val animatedColor by animateColorAsState(targetValue = targetColor)
    return animatedColor
}