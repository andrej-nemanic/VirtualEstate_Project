package si.feri.virtualestate.ui.events

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import si.feri.virtualestate.R
import si.feri.virtualestate.databinding.FragmentEventsBinding

class EventsFragment : Fragment() {

    private var _binding: FragmentEventsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEventsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonPublishEvent.setOnClickListener {
            val topic = binding.inputEventTopic.text?.toString()?.trim().orEmpty()
            val message = binding.inputEventMessage.text?.toString()?.trim().orEmpty()

            if (topic.isEmpty() || message.isEmpty()) {
                binding.layoutEventTopic.error = if (topic.isEmpty()) getString(R.string.error_required_field) else null
                binding.layoutEventMessage.error = if (message.isEmpty()) getString(R.string.error_required_field) else null
                return@setOnClickListener
            }

            binding.layoutEventTopic.error = null
            binding.layoutEventMessage.error = null

            Snackbar.make(
                binding.root,
                getString(R.string.events_publish_placeholder, topic),
                Snackbar.LENGTH_LONG
            ).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
