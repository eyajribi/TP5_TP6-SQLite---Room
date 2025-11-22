package com.example.tp5.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.tp5.data.model.Etudiant
import com.example.tp5.databinding.ItemEtudiantBinding

class EtudiantAdapter(
    private val onItemClick: (Etudiant) -> Unit,
    private val onItemLongClick: (Etudiant) -> Unit,
    private val onItemUpdate: (Etudiant) -> Unit
) : ListAdapter<Etudiant, EtudiantAdapter.EtudiantViewHolder>(DiffCallback) {

    inner class EtudiantViewHolder(private val binding: ItemEtudiantBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(etudiant: Etudiant) {
            binding.apply {
                textIdentifiant.text = "ID: ${etudiant.id}"
                textEmail.text = "Email: ${etudiant.mail}"
                textClasse.text = "Classe: ${etudiant.classe}"

                // BOUTON MODIFIER
                btnUpdate.setOnClickListener {
                    onItemUpdate(etudiant)
                }

                // Clic sur l'item pour les détails
                root.setOnClickListener {
                    onItemClick(etudiant)
                }

                // Clic long pour supprimer
                root.setOnLongClickListener {
                    onItemLongClick(etudiant)
                    true
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EtudiantViewHolder {
        val binding = ItemEtudiantBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EtudiantViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EtudiantViewHolder, position: Int) {
        val currentEtudiant = getItem(position)
        holder.bind(currentEtudiant)
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<Etudiant>() {
            override fun areItemsTheSame(oldItem: Etudiant, newItem: Etudiant): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: Etudiant, newItem: Etudiant): Boolean {
                return oldItem == newItem
            }
        }
    }
}