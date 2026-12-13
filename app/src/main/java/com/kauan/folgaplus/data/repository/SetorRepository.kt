package com.kauan.folgaplus.data.repository

import com.kauan.folgaplus.data.local.dao.SetorDao
import com.kauan.folgaplus.data.local.entity.Setor
import kotlinx.coroutines.flow.Flow

class SetorRepository(
    private val setorDao: SetorDao
) {

    fun listarTodos(): Flow<List<Setor>> {
        return setorDao.listarTodos()
    }

    fun listarPorLoja(lojaId: Int): Flow<List<Setor>> {
        return setorDao.listarPorLoja(lojaId)
    }

    suspend fun buscarPorId(id: Int): Setor? {
        return setorDao.buscarPorId(id)
    }

    suspend fun inserir(setor: Setor): Long {
        return setorDao.inserir(setor)
    }

    suspend fun atualizar(setor: Setor) {
        setorDao.atualizar(setor)
    }

    suspend fun excluir(setor: Setor) {
        setorDao.excluir(setor)
    }
}