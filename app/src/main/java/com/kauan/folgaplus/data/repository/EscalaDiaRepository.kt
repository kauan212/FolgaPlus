package com.kauan.folgaplus.data.repository

import com.kauan.folgaplus.data.local.dao.EscalaDiaDao
import com.kauan.folgaplus.data.local.entity.EscalaDia
import kotlinx.coroutines.flow.Flow

class EscalaDiaRepository(
    private val escalaDiaDao: EscalaDiaDao
) {

    suspend fun inserir(dia: EscalaDia): Long {
        return escalaDiaDao.inserir(dia)
    }

    suspend fun inserirTodos(dias: List<EscalaDia>): List<Long> {
        return escalaDiaDao.inserirTodos(dias)
    }

    suspend fun atualizar(dia: EscalaDia) {
        escalaDiaDao.atualizar(dia)
    }

    fun listarPorFuncionario(
        escalaFuncionarioId: Int
    ): Flow<List<EscalaDia>> {
        return escalaDiaDao.listarPorFuncionario(escalaFuncionarioId)
    }

    fun listarPorPeriodo(
        escalaFuncionarioId: Int,
        dataInicio: Long,
        dataFim: Long
    ): Flow<List<EscalaDia>> {
        return escalaDiaDao.listarPorPeriodo(
            escalaFuncionarioId,
            dataInicio,
            dataFim
        )
    }

    suspend fun buscarPorId(id: Int): EscalaDia? {
        return escalaDiaDao.buscarPorId(id)
    }

    fun listarTodosPorEscala(
        escalaId: Int
    ): Flow<List<EscalaDia>> {
        return escalaDiaDao.listarTodosPorEscala(escalaId)
    }
}