package com.example.tp5.ui.viewmodel

import androidx.lifecycle.*
import com.example.tp5.data.model.Etudiant
import com.example.tp5.data.repository.EtudiantRepository
import kotlinx.coroutines.launch

class EtudiantViewModel(private val repository: EtudiantRepository) : ViewModel() {

    val allEtudiants: LiveData<List<Etudiant>> = repository.allEtudiants

    private val _selectedEtudiant = MutableLiveData<Etudiant?>()
    val selectedEtudiant: LiveData<Etudiant?> = _selectedEtudiant

    // RECHERCHE - Résultats de recherche
    private val _searchResults = MutableLiveData<List<Etudiant>>()
    val searchResults: LiveData<List<Etudiant>> = _searchResults

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    // FONCTION DE RECHERCHE
    fun searchEtudiants(query: String) {
        viewModelScope.launch {
            try {
                _isLoading.postValue(true)
                val results = repository.searchEtudiants(query)
                _searchResults.postValue(results)
            } catch (e: Exception) {
                _errorMessage.postValue("Erreur recherche: ${e.message}")
            } finally {
                _isLoading.postValue(false)
            }
        }
    }

    fun insertEtudiant(etudiant: Etudiant) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                repository.insert(etudiant)
                _message.value = "Étudiant ajouté avec succès"
            } catch (e: Exception) {
                _errorMessage.value = "Erreur: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteEtudiant(etudiant: Etudiant) {
        viewModelScope.launch {
            try {
                repository.delete(etudiant)
                _message.value = "Étudiant supprimé"
            } catch (e: Exception) {
                _errorMessage.value = "Erreur: ${e.message}"
            }
        }
    }

    // MODIFICATION AMÉLIORÉE
    fun updateEtudiant(etudiant: Etudiant) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                repository.update(etudiant)
                _message.value = "Étudiant modifié avec succès"
            } catch (e: Exception) {
                _errorMessage.value = "Erreur modification: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun selectEtudiant(etudiant: Etudiant) {
        _selectedEtudiant.value = etudiant
    }

    fun clearSelection() {
        _selectedEtudiant.value = null
    }

    fun clearErrorMessage() {
        _errorMessage.value = null
    }

    fun clearMessage() {
        _message.value = null
    }
}