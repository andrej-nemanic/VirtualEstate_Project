package si.feri.virtualestate.navigation

interface AppNavigator {
    fun navigateToTab(destination: AppDestination)
    fun openLogin()
    fun navigateBack()
}
