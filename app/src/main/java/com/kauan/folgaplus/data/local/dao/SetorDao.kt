package com.kauan.folgaplus.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.kauan.folgaplus.data.local.entity.Setor
import kotlinx.coroutines.flow.Flow

@Dao
interface SetorDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun inserir(setor: Setor): Long

    @Update
    suspend fun atualizar(setor: Setor)

    @Delete
    suspend fun excluir(setor: Setor)

    @Query("SELECT * FROM setores ORDER BY nome ASC")
    fun listarTodos(): Flow<List<Setor>>

    @Query("SELECT * FROM setores WHERE lojaId = :lojaId ORDER BY nome ASC")
    fun listarPorLoja(lojaId: Int): Flow<List<Setor>>

    @Query("SELECT * FROM setores WHERE id = :id")
    suspend fun buscarPorId(id: Int): Setor?
}