package si.feri.virtualestate.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.feri.virtualestate.R

class AppDestinationTest {

    @Test
    fun startDestinationIsSensors() {
        assertEquals(AppDestination.SENSORS, AppDestination.START_DESTINATION)
    }

    @Test
    fun topLevelDestinationsMatchFourBottomNavTabs() {
        val tabs = AppDestination.topLevelDestinations
        assertEquals(4, tabs.size)
        assertEquals(
            listOf(
                AppDestination.SENSORS,
                AppDestination.EVENTS,
                AppDestination.SIMULATION,
                AppDestination.SETTINGS
            ),
            tabs
        )
        assertTrue(tabs.all { it.isTopLevel && it.menuItemId != null })
    }

    @Test
    fun loginIsNotTopLevelAndHasNoMenuItem() {
        assertFalse(AppDestination.LOGIN.isTopLevel)
        assertNull(AppDestination.LOGIN.menuItemId)
    }

    @Test
    fun fromMenuItemIdResolvesAllBottomNavItems() {
        assertEquals(AppDestination.SENSORS, AppDestination.fromMenuItemId(R.id.nav_sensors))
        assertEquals(AppDestination.EVENTS, AppDestination.fromMenuItemId(R.id.nav_events))
        assertEquals(AppDestination.SIMULATION, AppDestination.fromMenuItemId(R.id.nav_simulation))
        assertEquals(AppDestination.SETTINGS, AppDestination.fromMenuItemId(R.id.nav_settings))
        assertNull(AppDestination.fromMenuItemId(-1))
    }

    @Test
    fun fromTagResolvesKnownAndUnknownTags() {
        AppDestination.entries.forEach { destination ->
            assertEquals(destination, AppDestination.fromTag(destination.tag))
        }
        assertNull(AppDestination.fromTag("unknown_tag"))
        assertNull(AppDestination.fromTag(null))
    }
}
