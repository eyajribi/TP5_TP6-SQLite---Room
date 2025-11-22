package com.example.tp5.ui.ajout

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.example.tp5.EtudiantApplication
import com.example.tp5.data.model.Etudiant
import com.example.tp5.databinding.FragmentAjoutEtudiantsBinding
import com.example.tp5.ui.viewmodel.EtudiantViewModel
import com.example.tp5.ui.viewmodel.EtudiantViewModelFactory

class AjoutEtudiantFragment : Fragment() {
    private var _binding: FragmentAjoutEtudiantsBinding? = null
    private val binding get() = _binding!!

    private val etudiantViewModel: EtudiantViewModel by activityViewModels {
        val application = requireActivity().application as EtudiantApplication
        EtudiantViewModelFactory(application.repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAjoutEtudiantsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupLiveDataObservers()
        setupClickListeners()
    }

    private fun setupLiveDataObservers() {
        etudiantViewModel.isLoading.observe(viewLifecycleOwner, Observer { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.boutonAjouter.isEnabled = !isLoading
            binding.btnAnnuler.isEnabled = !isLoading

            if (isLoading) {
                binding.boutonAjouter.text = "Ajout en cours..."
            } else {
                binding.boutonAjouter.text = "Ajouter"
            }
        })

        etudiantViewModel.errorMessage.observe(viewLifecycleOwner, Observer { errorMessage ->
            errorMessage?.let {
                showError(it)
                etudiantViewModel.clearErrorMessage()
            }
        })

        etudiantViewModel.message.observe(viewLifecycleOwner, Observer { message ->
            message?.let {
                if (it.contains("ajouté")) {
                    showSuccess(it)
                    findNavController().navigateUp()
                }
            }
        })
    }

    private fun setupClickListeners() {
        binding.boutonAjouter.setOnClickListener {
            ajouterEtudiant()
        }

        binding.btnAnnuler.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun ajouterEtudiant() {
        val email = binding.editEmail.text.toString().trim()
        val classe = binding.editClasse.text.toString().trim()

        if (!validerFormulaire(email, classe)) {
            return
        }

        val nouvelEtudiant = Etudiant(
            mail = email,
            classe = classe
        )

        etudiantViewModel.insertEtudiant(nouvelEtudiant)
    }

    private fun validerFormulaire(email: String, classe: String): Boolean {
        if (email.isEmpty() || classe.isEmpty()) {
            showError("Veuillez remplir tous les champs")
            return false
        }

        if (!isValidEmail(email)) {
            showError("Format d'email invalide")
            return false
        }

        return true
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun showError(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }

    private fun showSuccess(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}