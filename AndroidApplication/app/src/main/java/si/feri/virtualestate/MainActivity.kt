package si.feri.virtualestate

import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import si.feri.virtualestate.databinding.ActivityMainBinding
import si.feri.virtualestate.navigation.AppDestination
import si.feri.virtualestate.navigation.AppNavigator
import si.feri.virtualestate.ui.auth.LoginFragment
import si.feri.virtualestate.ui.events.EventsFragment
import si.feri.virtualestate.ui.sensors.SensorsFragment
import si.feri.virtualestate.ui.settings.SettingsFragment
import si.feri.virtualestate.ui.simulation.SimulationFragment

class MainActivity : AppCompatActivity(), AppNavigator {

    private lateinit var binding: ActivityMainBinding

    private var currentDestination: AppDestination = AppDestination.START_DESTINATION
    private var lastTopLevelDestination: AppDestination = AppDestination.START_DESTINATION

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applySystemBarInsets()
        setupTopAppBar()
        setupBottomNavigation()
        setupBackNavigation()
        observeSessionState()

        if (savedInstanceState != null) {
            currentDestination = AppDestination.fromTag(
                savedInstanceState.getString(STATE_CURRENT_DESTINATION)
            ) ?: AppDestination.START_DESTINATION
            lastTopLevelDestination = AppDestination.fromTag(
                savedInstanceState.getString(STATE_LAST_TOP_LEVEL)
            ) ?: AppDestination.START_DESTINATION
            updateChromeForDestination(currentDestination)
        } else {
            showDestination(AppDestination.START_DESTINATION)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(STATE_CURRENT_DESTINATION, currentDestination.tag)
        outState.putString(STATE_LAST_TOP_LEVEL, lastTopLevelDestination.tag)
    }

    override fun navigateToTab(destination: AppDestination) {
        require(destination.isTopLevel) { "Only top-level destinations can be opened as tabs." }
        if (currentDestination == destination) return
        showDestination(destination)
    }

    override fun openLogin() {
        if (currentDestination == AppDestination.LOGIN) return
        showDestination(AppDestination.LOGIN)
    }

    override fun navigateBack() {
        when {
            currentDestination == AppDestination.LOGIN -> {
                showDestination(lastTopLevelDestination)
            }
            currentDestination != AppDestination.START_DESTINATION -> {
                showDestination(AppDestination.START_DESTINATION)
            }
            else -> finish()
        }
    }

    private fun applySystemBarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.appBarLayout) { view, insets ->
            val topInset = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            view.updatePadding(top = topInset)
            insets
        }
        ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNavigation) { view, insets ->
            val bottomInset = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
            view.updatePadding(bottom = bottomInset)
            insets
        }
    }

    private fun setupTopAppBar() {
        binding.topAppBar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_login -> {
                    openLogin()
                    true
                }
                else -> false
            }
        }
        binding.topAppBar.setNavigationOnClickListener {
            navigateBack()
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            val destination = AppDestination.fromMenuItemId(item.itemId) ?: return@setOnItemSelectedListener false
            if (currentDestination != destination) {
                showDestination(destination)
            }
            true
        }
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                navigateBack()
            }
        })
    }

    private fun observeSessionState() {
        val sessionManager = VirtualEstateApp.from(this).sessionManager
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    sessionManager.session.collect { session ->
                        val loginItem = binding.topAppBar.menu.findItem(R.id.action_login)
                        loginItem?.title = session?.user?.name?.takeIf { it.isNotBlank() }
                            ?: getString(R.string.nav_login)
                    }
                }
                launch {
                    sessionManager.sessionExpiredNotice.collect { notice ->
                        if (!notice.isNullOrBlank() && currentDestination != AppDestination.LOGIN) {
                            Snackbar.make(binding.root, notice, Snackbar.LENGTH_LONG)
                                .setAction(R.string.nav_login) { openLogin() }
                                .show()
                            sessionManager.consumeSessionExpiredNotice()
                        }
                    }
                }
            }
        }
    }

    private fun showDestination(destination: AppDestination) {
        val fm = supportFragmentManager
        val transaction = fm.beginTransaction()

        fm.fragments.forEach { fragment ->
            if (fragment.isVisible) {
                transaction.hide(fragment)
            }
        }

        val existing = fm.findFragmentByTag(destination.tag)
        if (existing != null) {
            transaction.show(existing)
        } else {
            transaction.add(R.id.nav_host_container, createFragment(destination), destination.tag)
        }

        transaction.commit()

        currentDestination = destination
        if (destination.isTopLevel) {
            lastTopLevelDestination = destination
        }

        updateChromeForDestination(destination)
    }

    private fun createFragment(destination: AppDestination): Fragment = when (destination) {
        AppDestination.SENSORS -> SensorsFragment()
        AppDestination.EVENTS -> EventsFragment()
        AppDestination.SIMULATION -> SimulationFragment()
        AppDestination.SETTINGS -> SettingsFragment()
        AppDestination.LOGIN -> LoginFragment()
    }

    private fun updateChromeForDestination(destination: AppDestination) {
        binding.topAppBar.title = getString(destination.titleRes)

        val isLogin = destination == AppDestination.LOGIN
        binding.bottomNavigation.visibility = if (isLogin) View.GONE else View.VISIBLE
        binding.topAppBar.menu.findItem(R.id.action_login)?.isVisible = !isLogin

        if (isLogin) {
            binding.topAppBar.setNavigationIcon(R.drawable.ic_arrow_back)
            binding.topAppBar.navigationContentDescription = getString(R.string.cd_navigate_back)
        } else {
            binding.topAppBar.navigationIcon = null
            destination.menuItemId?.let { itemId ->
                if (binding.bottomNavigation.selectedItemId != itemId) {
                    binding.bottomNavigation.selectedItemId = itemId
                }
            }
        }
    }

    companion object {
        private const val STATE_CURRENT_DESTINATION = "state_current_destination"
        private const val STATE_LAST_TOP_LEVEL = "state_last_top_level"
    }
}
