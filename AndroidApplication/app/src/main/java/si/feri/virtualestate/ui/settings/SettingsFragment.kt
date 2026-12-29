package si.feri.virtualestate.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import si.feri.virtualestate.BuildConfig
import si.feri.virtualestate.R
import si.feri.virtualestate.VirtualEstateApp
import si.feri.virtualestate.databinding.FragmentSettingsBinding
import si.feri.virtualestate.navigation.AppNavigator
import si.feri.virtualestate.network.ApiResult
import si.feri.virtualestate.network.UserSession

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val app by lazy { VirtualEstateApp.from(requireContext()) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.textAppVersion.text = getString(R.string.settings_version_format, BuildConfig.VERSION_NAME)

        binding.buttonSettingsLogin.setOnClickListener {
            (activity as? AppNavigator)?.openLogin()
        }

        binding.buttonSettingsVerifySession.setOnClickListener {
            verifySession()
        }

        binding.buttonSettingsLogout.setOnClickListener {
            app.sessionManager.clearSession()
            Snackbar.make(binding.root, R.string.settings_logout_success, Snackbar.LENGTH_SHORT).show()
        }

        binding.buttonCheckHealth.setOnClickListener {
            checkServerHealth()
        }

        observeSessionState()
    }

    private fun observeSessionState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    app.sessionManager.session.collect { session ->
                        renderSession(session)
                    }
                }
                launch {
                    app.sessionManager.serverBaseUrl.collect { url ->
                        binding.textServerUrl.text = url
                    }
                }
            }
        }
    }

    private fun renderSession(session: UserSession?) {
        if (session == null) {
            binding.textAccountStatus.text = getString(R.string.settings_account_logged_out)
            binding.textAccountRole.isVisible = false
            binding.buttonSettingsLogin.isVisible = true
            binding.layoutLoggedInActions.isVisible = false
        } else {
            val roleLabel = getString(
                if (session.user.isAdmin) R.string.role_admin else R.string.role_user
            )
            binding.textAccountStatus.text = getString(
                R.string.settings_account_logged_in_format,
                session.user.name.ifBlank { session.user.email },
                session.user.email
            )
            binding.textAccountRole.text = getString(R.string.settings_account_role_format, roleLabel)
            binding.textAccountRole.isVisible = true
            binding.buttonSettingsLogin.isVisible = false
            binding.layoutLoggedInActions.isVisible = true
        }
    }

    private fun verifySession() {
        binding.buttonSettingsVerifySession.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            val result = app.apiClient.fetchCurrentUser()
            if (_binding == null) return@launch
            binding.buttonSettingsVerifySession.isEnabled = true

            val message = when (result) {
                is ApiResult.Success -> getString(
                    R.string.settings_verify_success,
                    result.data.name.ifBlank { result.data.email }
                )
                is ApiResult.Error -> result.message
            }
            Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
        }
    }

    private fun checkServerHealth() {
        binding.buttonCheckHealth.isEnabled = false
        binding.textServerStatus.isVisible = true
        binding.textServerStatus.setText(R.string.settings_health_checking)

        viewLifecycleOwner.lifecycleScope.launch {
            val result = app.apiClient.checkHealth()
            if (_binding == null) return@launch
            binding.buttonCheckHealth.isEnabled = true

            binding.textServerStatus.text = when (result) {
                is ApiResult.Success -> getString(
                    R.string.settings_health_ok,
                    result.data.status ?: "ok",
                    result.data.database ?: "unknown"
                )
                is ApiResult.Error -> getString(R.string.settings_health_error, result.message)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
