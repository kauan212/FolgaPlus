package com.kauan.folgaplus.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.kauan.folgaplus.data.local.entity.EscalaDia
import kotlinx.coroutines.flow.Flow

@Dao
interface EscalaDiaDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun inserir(dia: EscalaDia): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun inserirTodos(dias: List<EscalaDia>): List<Long>

    @Update
    suspend fun atualizar(dia: EscalaDia)

    @Query("""
        SELECT * FROM escala_dias
        WHERE escalaFuncionarioId = :escalaFuncionarioId
        ORDER BY data ASC
    """)
    fun listarPorFuncionario(escalaFuncionarioId: Int): Flow<List<EscalaDia>>

    @Query("""
        SELECT * FROM escala_dias
        WHERE escalaFuncionarioId = :escalaFuncionarioId
        AND data BETWEEN :dataInicio AND :dataFim
        ORDER BY data ASC
    """)
    fun listarPorPeriodo(
        escalaFuncionarioId: Int,
        dataInicio: Long,
        dataFim: Long
    ): Flow<List<EscalaDia>>

    @Query("SELECT * FROM escala_dias WHERE id = :id")
    suspend fun buscarPorId(id: Int): EscalaDia?

    @Query("""
        SELECT * FROM escala_dias
        WHERE escalaFuncionarioId IN (
            SELECT id FROM escala_funcionarios
            WHERE escalaId = :escalaId
        )
        ORDER BY data ASC
    """)
    fun listarTodosPorEscala(escalaId: Int): Flow<List<EscalaDia>>
}