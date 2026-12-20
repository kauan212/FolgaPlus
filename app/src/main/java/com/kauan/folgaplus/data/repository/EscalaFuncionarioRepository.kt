package com.kauan.folgaplus.data.repository

import com.kauan.folgaplus.data.local.dao.EscalaFuncionarioDao
import com.kauan.folgaplus.data.local.entity.EscalaFuncionario
import kotlinx.coroutines.flow.Flow

class EscalaFuncionarioRepository(
    private val escalaFuncionarioDao: EscalaFuncionarioDao
) {

    suspend fun inserir(funcionario: EscalaFuncionario): Long {
        return escalaFuncionarioDao.inserir(funcionario)
    }

    suspend fun inserirTodos(
        funcionarios: List<EscalaFuncionario>
    ): List<Long> {
        return escalaFuncionarioDao.inserirTodos(funcionarios)
    }

    suspend fun atualizar(funcionario: EscalaFuncionario) {
        escalaFuncionarioDao.atualizar(funcionario)
    }

    fun listarPorEscala(escalaId: Int): Flow<List<EscalaFuncionario>> {
        return escalaFuncionarioDao.listarPorEscala(escalaId)
    }

    fun listarAtivosPorEscala(
        escalaId: Int
    ): Flow<List<EscalaFuncionario>> {
        return escalaFuncionarioDao.listarAtivosPorEscala(escalaId)
    }

    suspend fun buscarPorId(id: Int): EscalaFuncionario? {
        return escalaFuncionarioDao.buscarPorId(id)
    }

    suspend fun buscarTodosPorEscala(
        escalaId: Int
    ): List<EscalaFuncionario> {
        return escalaFuncionarioDao.buscarTodosPorEscala(escalaId)
    }
}