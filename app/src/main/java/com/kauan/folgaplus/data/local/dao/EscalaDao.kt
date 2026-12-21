package com.kauan.folgaplus.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.kauan.folgaplus.data.local.entity.Escala
import kotlinx.coroutines.flow.Flow

@Dao
interface EscalaDao {

    @Query("DELETE FROM escalas WHERE id = :escalaId")
    suspend fun excluirPorId(escalaId: Int)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun inserir(escala: Escala): Long

    @Update
    suspend fun atualizar(escala: Escala)

    @Query("SELECT * FROM escalas ORDER BY criadaEm DESC")
    fun listarTodas(): Flow<List<Escala>>

    @Query("SELECT * FROM escalas WHERE setorId = :setorId ORDER BY criadaEm DESC")
    fun listarPorSetor(setorId: Int): Flow<List<Escala>>

    @Query("SELECT * FROM escalas WHERE id = :id")
    suspend fun buscarPorId(id: Int): Escala?
}