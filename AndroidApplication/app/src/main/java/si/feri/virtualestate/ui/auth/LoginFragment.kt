package si.feri.virtualestate.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import si.feri.virtualestate.R
import si.feri.virtualestate.databinding.FragmentLoginBinding
import si.feri.virtualestate.navigation.AppNavigator

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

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

        binding.buttonLoginSubmit.setOnClickListener {
            val email = binding.inputEmail.text?.toString().orEmpty()
            val password = binding.inputPassword.text?.toString().orEmpty()

            when (val result = LoginValidator.validate(email, password)) {
                is LoginValidationResult.Invalid -> {
                    binding.layoutEmail.error =
                        if (result.emailError) getString(R.string.login_error_email) else null
                    binding.layoutPassword.error =
                        if (result.passwordError) getString(R.string.login_error_password) else null
                }
                LoginValidationResult.Valid -> {
                    binding.layoutEmail.error = null
                    binding.layoutPassword.error = null
                    Snackbar.make(
                        binding.root,
                        getString(R.string.login_placeholder_message),
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
        }

        binding.buttonContinueWithoutLogin.setOnClickListener {
            (activity as? AppNavigator)?.navigateBack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
