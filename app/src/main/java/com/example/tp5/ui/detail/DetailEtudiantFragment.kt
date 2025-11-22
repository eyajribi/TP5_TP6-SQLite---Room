package com.example.tp5.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.tp5.databinding.FragmentDetailEtudiantBinding
import com.example.tp5.ui.viewmodel.EtudiantViewModel

class DetailEtudiantFragment : Fragment() {

    private var _binding: FragmentDetailEtudiantBinding? = null
    private val binding get() = _binding!!

    private val etudiantViewModel: EtudiantViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDetailEtudiantBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observerEtudiantSelectionne()
        configurerBoutonRetour()
    }

    private fun observerEtudiantSelectionne() {
        etudiantViewModel.selectedEtudiant.observe(viewLifecycleOwner) { etudiant ->
            etudiant?.let {
                afficherDetailsEtudiant(it)
            } ?: run {
                // Si aucun étudiant n'est sélectionné, retour à la liste
                findNavController().navigateUp()
            }
        }
    }

    private fun afficherDetailsEtudiant(etudiant: com.example.tp5.data.model.Etudiant) {
        binding.textDetailIdentifiant.text = "ID: ${etudiant.id}"
        binding.textDetailEmail.text = "Email: ${etudiant.mail}"
        binding.textDetailClasse.text = "Classe: ${etudiant.classe}"
    }

    private fun configurerBoutonRetour() {
        binding.boutonRetour.setOnClickListener {
            etudiantViewModel.clearSelection()
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}