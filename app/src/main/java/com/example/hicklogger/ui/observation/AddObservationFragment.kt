package com.example.hicklogger.ui.observation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.hicklogger.data.entity.Observation
import com.example.hicklogger.databinding.FragmentAddObservationBinding
import com.example.hicklogger.viewmodel.HikeViewModel
import java.text.SimpleDateFormat
import java.util.*

class AddObservationFragment : Fragment() {

    private var _binding: FragmentAddObservationBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HikeViewModel by activityViewModels()

    private var hikeId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hikeId = requireArguments().getInt("hikeId", 0)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddObservationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val currentDateTime = dateFormat.format(Date())
        binding.textTime.text = currentDateTime

        binding.buttonSave.setOnClickListener {
            val observationText = binding.editObservation.text.toString().trim()
            val comments = binding.editComments.text.toString().trim()

            if (observationText.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter an observation", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val obs = Observation(
                id = 0,
                hikeId = hikeId,
                observation = observationText,
                time = currentDateTime,
                comments = if (comments.isEmpty()) null else comments
            )

            viewModel.addObservation(obs) // ✅ <— FIXED: now used

            Toast.makeText(requireContext(), "Observation added", Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
