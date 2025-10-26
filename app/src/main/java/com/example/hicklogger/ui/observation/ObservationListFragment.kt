package com.example.hicklogger.ui.observation

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.hicklogger.data.entity.Observation
import com.example.hicklogger.databinding.FragmentObservationListBinding
import com.example.hicklogger.viewmodel.HikeViewModel
import com.example.hikingobservation.ui.observation.ObservationAdapter

class ObservationListFragment : Fragment() {

    private var _binding: FragmentObservationListBinding? = null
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
        _binding = FragmentObservationListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = ObservationAdapter(
            onEdit = { observation -> showEditDialog(observation) },
            onDelete = { observation -> confirmDelete(observation) }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        // Observe LiveData
        viewModel.getObservationsForHike(hikeId).observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            binding.tvEmpty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }

        // Add new observation
        binding.fabAddObservation.setOnClickListener {
            val fragment = AddObservationFragment().apply {
                arguments = Bundle().apply { putInt("hikeId", hikeId) }
            }
            parentFragmentManager.beginTransaction()
                .replace(com.example.hicklogger.R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }
    }


    private fun showEditDialog(observation: Observation) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(
            com.example.hicklogger.R.layout.dialog_edit_observation, null
        )
        val editObservation = dialogView.findViewById<EditText>(com.example.hicklogger.R.id.editObservation)
        val editComments = dialogView.findViewById<EditText>(com.example.hicklogger.R.id.editComments)

        editObservation.setText(observation.observation)
        editComments.setText(observation.comments ?: "")

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Observation")
            .setView(dialogView)
            .setPositiveButton("Update") { _, _ ->
                val updated = observation.copy(
                    observation = editObservation.text.toString().trim(),
                    comments = editComments.text.toString().trim().ifEmpty { null }
                )
                viewModel.updateObservation(updated)
                Toast.makeText(requireContext(), "Observation updated", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun confirmDelete(observation: Observation) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Observation")
            .setMessage("Are you sure you want to delete this observation?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteObservation(observation)
                Toast.makeText(requireContext(), "Deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
