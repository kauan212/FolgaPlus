package com.kauan.folgaplus.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.kauan.folgaplus.data.local.entity.EscalaFuncionario
import kotlinx.coroutines.flow.Flow

@Dao
interface EscalaFuncionarioDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun inserir(funcionario: EscalaFuncionario): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun inserirTodos(funcionarios: List<EscalaFuncionario>): List<Long>

    @Update
    suspend fun atualizar(funcionario: EscalaFuncionario)

    @Query("""
        SELECT * FROM escala_funcionarios
        WHERE escalaId = :escalaId
        ORDER BY nome COLLATE NOCASE ASC
    """)
    fun listarPorEscala(escalaId: Int): Flow<List<EscalaFuncionario>>

    @Query("""
        SELECT * FROM escala_funcionarios
        WHERE escalaId = :escalaId AND ativoNaEscala = 1
        ORDER BY nome COLLATE NOCASE ASC
    """)
    fun listarAtivosPorEscala(escalaId: Int): Flow<List<EscalaFuncionario>>

    @Query("SELECT * FROM escala_funcionarios WHERE id = :id")
    suspend fun buscarPorId(id: Int): EscalaFuncionario?

    @Query("SELECT * FROM escala_funcionarios WHERE escalaId = :escalaId")
    suspend fun buscarTodosPorEscala(escalaId: Int): List<EscalaFuncionario>
}