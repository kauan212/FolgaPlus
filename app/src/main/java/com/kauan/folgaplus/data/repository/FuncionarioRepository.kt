package com.kauan.folgaplus.data.repository

import com.kauan.folgaplus.data.local.dao.FuncionarioDao
import com.kauan.folgaplus.data.local.entity.Funcionario
import kotlinx.coroutines.flow.Flow

class FuncionarioRepository(
    private val funcionarioDao: FuncionarioDao
) {

    fun listarTodos(): Flow<List<Funcionario>> {
        return funcionarioDao.listarTodos()
    }

    fun listarPorSetor(setorId: Int): Flow<List<Funcionario>> {
        return funcionarioDao.listarPorSetor(setorId)
    }

    fun listarAtivosPorSetor(setorId: Int): Flow<List<Funcionario>> {
        return funcionarioDao.listarAtivosPorSetor(setorId)
    }

    suspend fun buscarPorId(id: Int): Funcionario? {
        return funcionarioDao.buscarPorId(id)
    }

    suspend fun inserir(funcionario: Funcionario): Long {
        return funcionarioDao.inserir(funcionario)
    }

    suspend fun atualizar(funcionario: Funcionario) {
        funcionarioDao.atualizar(funcionario)
    }

    suspend fun excluir(funcionario: Funcionario) {
        funcionarioDao.excluir(funcionario)
    }
}