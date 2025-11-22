package com.example.tp5.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.tp5.data.model.Etudiant

@Dao
interface EtudiantDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(etudiant: Etudiant)

    @Delete
    suspend fun delete(etudiant: Etudiant)

    @Update
    suspend fun update(etudiant: Etudiant)

    @Query("SELECT * FROM etudiant_table ORDER BY id ASC")
    fun getAllEtudiants(): LiveData<List<Etudiant>>

    @Query("SELECT * FROM etudiant_table WHERE id = :etudiantId")
    fun getEtudiantById(etudiantId: Int): LiveData<Etudiant?>

    @Query("SELECT * FROM etudiant_table WHERE classe LIKE :query ORDER BY id ASC")
    suspend fun searchEtudiants(query: String): List<Etudiant>

    @Query("DELETE FROM etudiant_table")
    suspend fun deleteAll()
}