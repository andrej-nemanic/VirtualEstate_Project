package si.feri.virtualestate.ui.sensors

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import si.feri.virtualestate.R
import si.feri.virtualestate.databinding.FragmentSensorsBinding
import si.feri.virtualestate.navigation.AppDestination
import si.feri.virtualestate.navigation.AppNavigator

class SensorsFragment : Fragment() {

    private var _binding: FragmentSensorsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSensorsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonOpenSimulation.setOnClickListener {
            (activity as? AppNavigator)?.navigateToTab(AppDestination.SIMULATION)
        }

        binding.buttonOpenLogin.setOnClickListener {
            (activity as? AppNavigator)?.openLogin()
        }

        binding.switchNoiseSensor.setOnCheckedChangeListener { _, isChecked ->
            val msgRes = if (isChecked) R.string.sensor_enabled_stub else R.string.sensor_disabled_stub
            Snackbar.make(binding.root, getString(msgRes, getString(R.string.sensor_noise_title)), Snackbar.LENGTH_SHORT).show()
        }

        binding.switchLightSensor.setOnCheckedChangeListener { _, isChecked ->
            val msgRes = if (isChecked) R.string.sensor_enabled_stub else R.string.sensor_disabled_stub
            Snackbar.make(binding.root, getString(msgRes, getString(R.string.sensor_light_title)), Snackbar.LENGTH_SHORT).show()
        }

        binding.switchMotionSensor.setOnCheckedChangeListener { _, isChecked ->
            val msgRes = if (isChecked) R.string.sensor_enabled_stub else R.string.sensor_disabled_stub
            Snackbar.make(binding.root, getString(msgRes, getString(R.string.sensor_motion_title)), Snackbar.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
