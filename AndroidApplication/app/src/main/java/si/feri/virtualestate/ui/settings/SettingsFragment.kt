package si.feri.virtualestate.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import si.feri.virtualestate.BuildConfig
import si.feri.virtualestate.R
import si.feri.virtualestate.databinding.FragmentSettingsBinding
import si.feri.virtualestate.navigation.AppNavigator

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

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
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
