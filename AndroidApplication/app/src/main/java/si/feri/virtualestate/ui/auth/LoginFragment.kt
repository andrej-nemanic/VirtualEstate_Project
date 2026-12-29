package si.feri.virtualestate.ui.auth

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
import si.feri.virtualestate.R
import si.feri.virtualestate.VirtualEstateApp
import si.feri.virtualestate.databinding.FragmentLoginBinding
import si.feri.virtualestate.navigation.AppNavigator
import si.feri.virtualestate.network.ApiResult
import si.feri.virtualestate.network.SessionManager

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val app by lazy { VirtualEstateApp.from(requireContext()) }
    private var isSubmitting = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (savedInstanceState == null) {
            binding.inputServerUrl.setText(app.sessionManager.serverBaseUrl.value)
        }

        binding.chipServerAzure.setOnClickListener {
            binding.inputServerUrl.setText(SessionManager.DEFAULT_SERVER_URL)
            binding.layoutServerUrl.error = null
        }

        binding.chipServerEmulator.setOnClickListener {
            binding.inputServerUrl.setText(SessionManager.EMULATOR_SERVER_URL)
            binding.layoutServerUrl.error = null
        }

        binding.buttonLoginSubmit.setOnClickListener {
            submitLogin()
        }

        binding.buttonContinueWithoutLogin.setOnClickListener {
            (activity as? AppNavigator)?.navigateBack()
        }

        observeSessionNotice()
    }

    private fun observeSessionNotice() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                app.sessionManager.sessionExpiredNotice.collect { notice ->
                    if (!notice.isNullOrBlank()) {
                        showErrorBanner(notice)
                        app.sessionManager.consumeSessionExpiredNotice()
                    }
                }
            }
        }
    }

    private fun submitLogin() {
        if (isSubmitting) return

        val serverUrl = binding.inputServerUrl.text?.toString().orEmpty().trim()
        val email = binding.inputEmail.text?.toString().orEmpty().trim()
        val password = binding.inputPassword.text?.toString().orEmpty()

        when (val validation = LoginValidator.validate(email, password, serverUrl)) {
            is LoginValidationResult.Invalid -> {
                binding.layoutServerUrl.error =
                    if (validation.serverUrlError) getString(R.string.login_error_server_url) else null
                binding.layoutEmail.error =
                    if (validation.emailError) getString(R.string.login_error_email) else null
                binding.layoutPassword.error =
                    if (validation.passwordError) getString(R.string.login_error_password) else null
                return
            }
            LoginValidationResult.Valid -> {
                binding.layoutServerUrl.error = null
                binding.layoutEmail.error = null
                binding.layoutPassword.error = null
                hideErrorBanner()
            }
        }

        setLoading(true)
        viewLifecycleOwner.lifecycleScope.launch {
            val result = app.apiClient.login(
                email = email,
                password = password,
                baseUrlOverride = serverUrl
            )
            if (_binding == null) return@launch
            setLoading(false)

            when (result) {
                is ApiResult.Success -> {
                    val userName = result.data.user.name.ifBlank { result.data.user.email }
                    binding.inputPassword.text?.clear()
                    Snackbar.make(
                        requireActivity().findViewById(android.R.id.content),
                        getString(R.string.login_success_message, userName),
                        Snackbar.LENGTH_SHORT
                    ).show()
                    (activity as? AppNavigator)?.navigateBack()
                }
                is ApiResult.Error -> {
                    showErrorBanner(result.message)
                }
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        isSubmitting = loading
        binding.progressLogin.isVisible = loading
        binding.buttonLoginSubmit.isEnabled = !loading
        binding.buttonLoginSubmit.setText(
            if (loading) R.string.login_submitting else R.string.login_submit
        )
        binding.inputServerUrl.isEnabled = !loading
        binding.inputEmail.isEnabled = !loading
        binding.inputPassword.isEnabled = !loading
        binding.chipServerAzure.isEnabled = !loading
        binding.chipServerEmulator.isEnabled = !loading
    }

    private fun showErrorBanner(message: String) {
        binding.textLoginError.text = message
        binding.textLoginError.isVisible = true
    }

    private fun hideErrorBanner() {
        binding.textLoginError.text = null
        binding.textLoginError.isVisible = false
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
