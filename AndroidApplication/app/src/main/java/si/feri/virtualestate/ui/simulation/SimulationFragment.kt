package si.feri.virtualestate.ui.simulation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import si.feri.virtualestate.R
import si.feri.virtualestate.databinding.FragmentSimulationBinding

class SimulationFragment : Fragment() {

    private var _binding: FragmentSimulationBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSimulationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.switchSimulationEnabled.setOnCheckedChangeListener { _, isChecked ->
            binding.textSimulationStatus.setText(
                if (isChecked) R.string.simulation_status_active else R.string.simulation_status_idle
            )
            Snackbar.make(
                binding.root,
                getString(
                    if (isChecked) R.string.simulation_enabled_placeholder
                    else R.string.simulation_disabled_placeholder
                ),
                Snackbar.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
