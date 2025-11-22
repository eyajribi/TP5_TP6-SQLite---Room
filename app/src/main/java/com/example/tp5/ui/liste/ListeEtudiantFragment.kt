package com.example.tp5.ui.liste

import android.os.Bundle
import android.view.*
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tp5.EtudiantApplication
import com.example.tp5.R
import com.example.tp5.data.model.Etudiant
import com.example.tp5.databinding.FragmentListeEtudiantsBinding
import com.example.tp5.ui.adapters.EtudiantAdapter
import com.example.tp5.ui.viewmodel.EtudiantViewModel
import com.example.tp5.ui.viewmodel.EtudiantViewModelFactory

class ListeEtudiantFragment : Fragment() {

    private var _binding: FragmentListeEtudiantsBinding? = null
    private val binding get() = _binding!!

    private lateinit var etudiantAdapter: EtudiantAdapter
    private val etudiantViewModel: EtudiantViewModel by activityViewModels {
        val application = requireActivity().application as EtudiantApplication
        EtudiantViewModelFactory(application.repository)
    }

    private var _searchQuery = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListeEtudiantsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupMenu()
        setupRecyclerView()
        setupObservers()
        setupClickListeners()
    }

    private fun setupMenu() {
        val menuHost: MenuHost = requireActivity()

        menuHost.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_search, menu)

                val searchItem = menu.findItem(R.id.action_search)
                val searchView = searchItem.actionView as androidx.appcompat.widget.SearchView

                // Configurer le SearchView
                searchView.queryHint = "Rechercher par classe..."
                searchView.maxWidth = Integer.MAX_VALUE

                searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
                    override fun onQueryTextSubmit(query: String?): Boolean {
                        // Ne rien faire sur la soumission
                        return true
                    }

                    override fun onQueryTextChange(newText: String?): Boolean {
                        val query = newText?.trim() ?: ""
                        _searchQuery = query

                        if (query.isNotEmpty()) {
                            // Lancer la recherche
                            etudiantViewModel.searchEtudiants(query)
                        } else {
                            // Réinitialiser à la liste complète
                            resetToFullList()
                        }
                        return true
                    }
                })

                // Réinitialiser quand le search view est fermé
                searchView.setOnCloseListener {
                    _searchQuery = ""
                    resetToFullList()
                    false
                }
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return false
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    private fun resetToFullList() {
        etudiantViewModel.allEtudiants.observe(viewLifecycleOwner, Observer { etudiants ->
            etudiants?.let { liste ->
                etudiantAdapter.submitList(liste)
                updateEmptyState(liste.isEmpty())
            }
        })
    }

    private fun setupRecyclerView() {
        etudiantAdapter = EtudiantAdapter(
            onItemClick = { etudiant ->
                etudiantViewModel.selectEtudiant(etudiant)
                findNavController().navigate(R.id.action_nav_liste_etudiants_to_detailEtudiantFragment)
            },
            onItemLongClick = { etudiant ->
                showDeleteConfirmation(etudiant)
            },
            onItemUpdate = { etudiant ->
                showUpdateDialog(etudiant)
            }
        )

        binding.recyclerViewEtudiants.apply {
            adapter = etudiantAdapter
            layoutManager = LinearLayoutManager(requireContext())
            setHasFixedSize(true)
        }
    }

    private fun setupObservers() {
        // Observer la liste complète des étudiants
        etudiantViewModel.allEtudiants.observe(viewLifecycleOwner, Observer { etudiants ->
            etudiants?.let {
                // Ne mettre à jour que si on n'est pas en mode recherche
                if (_searchQuery.isEmpty()) {
                    etudiantAdapter.submitList(it)
                    updateEmptyState(it.isEmpty())
                }
            }
        })

        // Observer les résultats de recherche
        etudiantViewModel.searchResults.observe(viewLifecycleOwner, Observer { results ->
            results?.let {
                etudiantAdapter.submitList(it)
                updateEmptyState(it.isEmpty())

                // Afficher un message avec le nombre de résultats
                if (_searchQuery.isNotEmpty()) {
                    if (it.isNotEmpty()) {
                        showToast("${it.size} étudiant(s) trouvé(s) pour \"$_searchQuery\"")
                    } else {
                        showToast("Aucun étudiant trouvé pour \"$_searchQuery\"")
                    }
                }
            }
        })

        etudiantViewModel.message.observe(viewLifecycleOwner, Observer { message ->
            message?.let {
                showToast(it)
                etudiantViewModel.clearMessage()
            }
        })

        etudiantViewModel.errorMessage.observe(viewLifecycleOwner, Observer { error ->
            error?.let {
                showError(it)
                etudiantViewModel.clearErrorMessage()
            }
        })

        etudiantViewModel.isLoading.observe(viewLifecycleOwner, Observer { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        })
    }

    private fun setupClickListeners() {
        binding.fabAdd.setOnClickListener {
            findNavController().navigate(R.id.action_nav_liste_etudiants_to_ajoutEtudiantFragment)
        }
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        binding.textEmpty.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.recyclerViewEtudiants.visibility = if (isEmpty) View.GONE else View.VISIBLE

        // Adapter le message vide selon le contexte
        if (isEmpty) {
            if (_searchQuery.isNotEmpty()) {
                binding.textEmpty.text = "Aucun étudiant trouvé pour \"$_searchQuery\""
            } else {
                binding.textEmpty.text = "Aucun étudiant dans la liste"
            }
        }
    }

    private fun showDeleteConfirmation(etudiant: Etudiant) {
        AlertDialog.Builder(requireContext())
            .setTitle("Confirmation de suppression")
            .setMessage("Voulez-vous vraiment supprimer l'étudiant : ${etudiant.mail} ?")
            .setPositiveButton("Supprimer") { _, _ ->
                etudiantViewModel.deleteEtudiant(etudiant)
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun showUpdateDialog(etudiant: Etudiant) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_etudiant, null)
        val editMail = dialogView.findViewById<EditText>(R.id.editMail)
        val editClasse = dialogView.findViewById<EditText>(R.id.editClasse)

        editMail.setText(etudiant.mail)
        editClasse.setText(etudiant.classe)

        AlertDialog.Builder(requireContext())
            .setTitle("Modifier l'étudiant")
            .setView(dialogView)
            .setPositiveButton("Sauvegarder") { _, _ ->
                val updatedMail = editMail.text.toString().trim()
                val updatedClasse = editClasse.text.toString().trim()

                if (updatedMail.isNotEmpty() && updatedClasse.isNotEmpty()) {
                    if (isValidEmail(updatedMail)) {
                        val updatedEtudiant = etudiant.copy(
                            mail = updatedMail,
                            classe = updatedClasse
                        )
                        etudiantViewModel.updateEtudiant(updatedEtudiant)
                    } else {
                        showError("Format d'email invalide")
                    }
                } else {
                    showError("Veuillez remplir tous les champs")
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun showError(message: String) {
        android.widget.Toast.makeText(requireContext(), message, android.widget.Toast.LENGTH_LONG).show()
    }

    private fun showToast(message: String) {
        android.widget.Toast.makeText(requireContext(), message, android.widget.Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}