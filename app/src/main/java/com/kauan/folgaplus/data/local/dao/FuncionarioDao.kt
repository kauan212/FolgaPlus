package com.kauan.folgaplus.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.kauan.folgaplus.data.local.entity.Funcionario
import kotlinx.coroutines.flow.Flow

@Dao
interface FuncionarioDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun inserir(funcionario: Funcionario): Long

    @Update
    suspend fun atualizar(funcionario: Funcionario)

    @Delete
    suspend fun excluir(funcionario: Funcionario)

    @Query("SELECT * FROM funcionarios ORDER BY nome ASC")
    fun listarTodos(): Flow<List<Funcionario>>

    @Query("SELECT * FROM funcionarios WHERE setorId = :setorId ORDER BY nome ASC")
    fun listarPorSetor(setorId: Int): Flow<List<Funcionario>>

    @Query("""
        SELECT * FROM funcionarios
        WHERE setorId = :setorId AND ativo = 1
        ORDER BY nome ASC
    """)
    fun listarAtivosPorSetor(setorId: Int): Flow<List<Funcionario>>

    @Query("SELECT * FROM funcionarios WHERE id = :id")
    suspend fun buscarPorId(id: Int): Funcionario?
}