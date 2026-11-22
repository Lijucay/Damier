package de.lijucay.damier.core.presentation

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import androidx.navigation3.runtime.NavKey
import de.lijucay.damier.check_in.presentation.CheckInGroupUi
import de.lijucay.damier.activity.domain.WaffleDiagramData
import de.lijucay.damier.activity.presentation.ActivityUi
import de.lijucay.damier.activity.presentation.SortMode
import de.lijucay.damier.check_in.presentation.CheckInUi
import de.lijucay.damier.core.presentation.models.toDisplayableDateTime
import de.lijucay.damier.shared.ReferenceType
import kotlinx.serialization.Serializable
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.util.UUID
import kotlin.random.Random

sealed interface Destination {
    @Serializable data object ActivityList : NavKey
    @Serializable data object AddActivity : NavKey

    @Serializable data class ActivityDetails(val activityId: String) : NavKey

    @Serializable data class EditActivity(val activityId: String) : NavKey

    @Serializable data object Settings : NavKey

    @Serializable data object ReadLogsScreen : NavKey
}

@Composable
fun Modifier.adaptiveHorizontalCutoutPadding(
    start: Dp = 0.dp,
    top: Dp = 0.dp,
    end: Dp = 0.dp,
    bottom: Dp = 0.dp
): Modifier {
    val layoutDirection = LocalLayoutDirection.current
    val cutoutPadding = WindowInsets.displayCutout.asPaddingValues()
    val startPadding = cutoutPadding.calculateLeftPadding(layoutDirection)
    val endPadding = cutoutPadding.calculateRightPadding(layoutDirection)

    return this.padding(
        start = startPadding + start,
        top = top,
        end = endPadding + end,
        bottom = bottom
    )
}

@Composable
fun Modifier.animateClipWithScreenSize(
    isWidthAtLeastExpanded: Boolean,
    showBottomBar: Boolean
): Modifier {
    val cornerRadius by animateDpAsState(
        targetValue = if (showBottomBar || isWidthAtLeastExpanded) 40.dp else 0.dp,
        animationSpec = tween(500, easing = LinearEasing),
        label = "MainBoxBottomCornerRadius"
    )

    return this.clip(
        shape = RoundedCornerShape(
            topStart = 40.dp,
            topEnd = 40.dp,
            bottomEnd = cornerRadius,
            bottomStart = cornerRadius
        )
    )
}

@Composable
fun Modifier.clipInnerContainer(): Modifier {
    return this.clip(shape = RoundedCornerShape(24.dp))
}

@Composable
fun Modifier.paddingWithSafeNavigationBar(all: Dp = 0.dp): Modifier {
    return this.padding(
        start = all,
        top = all,
        end = all,
        bottom = bottomPadding() + all
    )
}

@Composable
fun bottomPadding() = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

fun getRandomCheckInInfo(
    from: Int = 0,
    until: Int = 50
): WaffleDiagramData {
    val checkIns = mutableListOf<CheckInUi>()

    repeat(365) { daysAgo ->
        checkIns.add(
            CheckInUi(
                id = UUID.randomUUID(),
                activityId = UUID.randomUUID(),
                dateTime = LocalDateTime.now()
                    .minusDays(daysAgo.toLong())
                    .toDisplayableDateTime(),
                amount = Random.nextInt(from, until),
                note = listOf(
                    null,
                    "This backup was created with an older version of Damier and is no longer supported. I'm sorry for the inconvenience, future backups will always remain compatible."
                ).random()
            )
        )
    }

    return WaffleDiagramData(
        reference = 1,
        referenceType = ReferenceType.MAX,
        checkIns = checkIns
    )
}

fun List<ActivityUi>.toSortedList(sortMode: String): List<ActivityUi> {
    return when (SortMode.valueOf(sortMode)) {
        SortMode.NAME_ASC -> this.sortedBy { it.title }
        SortMode.NAME_DESC -> this.sortedByDescending { it.title }
        SortMode.RECENTLY_CHECKED_IN -> this.sortedByDescending { activityUi ->
            activityUi.groupedCheckIns.maxOfOrNull { it.date.value }
        }
    }
}

fun List<CheckInGroupUi>.toDayOfWeekDistribution(): Map<DayOfWeek, Int> {
    val counts = this
        .groupingBy { it.date.value.dayOfWeek }
        .fold(0) { acc, group -> acc + group.checkIns.size }

    return DayOfWeek.entries.associateWith { counts[it] ?: 0 }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun allShapes() = listOf(
    MaterialShapes.Arch,
    MaterialShapes.Arrow,
    MaterialShapes.Boom,
    MaterialShapes.Bun,
    MaterialShapes.Burst,
    MaterialShapes.Circle,
    MaterialShapes.ClamShell,
    MaterialShapes.Clover4Leaf,
    MaterialShapes.Clover8Leaf,
    MaterialShapes.Cookie4Sided,
    MaterialShapes.Cookie6Sided,
    MaterialShapes.Cookie7Sided,
    MaterialShapes.Cookie9Sided,
    MaterialShapes.Cookie12Sided,
    MaterialShapes.Diamond,
    MaterialShapes.Fan,
    MaterialShapes.Flower,
    MaterialShapes.Gem,
    MaterialShapes.Ghostish,
    MaterialShapes.Heart,
    MaterialShapes.Oval,
    MaterialShapes.Pentagon,
    MaterialShapes.Pill,
    MaterialShapes.PixelCircle,
    MaterialShapes.PixelTriangle,
    MaterialShapes.Puffy,
    MaterialShapes.PuffyDiamond,
    MaterialShapes.Slanted,
    MaterialShapes.SoftBoom,
    MaterialShapes.SoftBurst,
    MaterialShapes.Sunny,
    MaterialShapes.VerySunny
)