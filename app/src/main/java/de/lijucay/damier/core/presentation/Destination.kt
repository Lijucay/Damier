package de.lijucay.damier.core.presentation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface Destination {
    @Serializable data object ActivityList : NavKey
    @Serializable data object AddActivity : NavKey

    @Serializable data class ActivityDetails(val activityId: String) : NavKey

    @Serializable data class EditActivity(val activityId: String) : NavKey

    @Serializable data object Settings : NavKey

    @Serializable data object ReadLogsScreen : NavKey
}