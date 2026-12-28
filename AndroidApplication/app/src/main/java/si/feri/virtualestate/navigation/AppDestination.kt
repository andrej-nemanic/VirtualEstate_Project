package si.feri.virtualestate.navigation

import androidx.annotation.IdRes
import androidx.annotation.StringRes
import si.feri.virtualestate.R

enum class AppDestination(
    val tag: String,
    @get:StringRes val titleRes: Int,
    @get:IdRes val menuItemId: Int?,
    val isTopLevel: Boolean
) {
    SENSORS(
        tag = "destination_sensors",
        titleRes = R.string.nav_sensors,
        menuItemId = R.id.nav_sensors,
        isTopLevel = true
    ),
    EVENTS(
        tag = "destination_events",
        titleRes = R.string.nav_events,
        menuItemId = R.id.nav_events,
        isTopLevel = true
    ),
    SIMULATION(
        tag = "destination_simulation",
        titleRes = R.string.nav_simulation,
        menuItemId = R.id.nav_simulation,
        isTopLevel = true
    ),
    SETTINGS(
        tag = "destination_settings",
        titleRes = R.string.nav_settings,
        menuItemId = R.id.nav_settings,
        isTopLevel = true
    ),
    LOGIN(
        tag = "destination_login",
        titleRes = R.string.nav_login,
        menuItemId = null,
        isTopLevel = false
    );

    companion object {
        val START_DESTINATION: AppDestination = SENSORS

        val topLevelDestinations: List<AppDestination> = entries.filter { it.isTopLevel }

        fun fromMenuItemId(@IdRes itemId: Int): AppDestination? =
            entries.firstOrNull { it.menuItemId == itemId }

        fun fromTag(tag: String?): AppDestination? =
            entries.firstOrNull { it.tag == tag }
    }
}
