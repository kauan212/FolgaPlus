package com.kauan.folgaplus.data.repository

import com.kauan.folgaplus.data.local.dao.LojaDao
import com.kauan.folgaplus.data.local.entity.Loja
import kotlinx.coroutines.flow.Flow

class LojaRepository(
    private val lojaDao: LojaDao
) {

    fun listarTodas(): Flow<List<Loja>> {
        return lojaDao.listarTodas()
    }

    fun listarPorEmpresa(empresaId: Int): Flow<List<Loja>> {
        return lojaDao.listarPorEmpresa(empresaId)
    }

    suspend fun buscarPorId(id: Int): Loja? {
        return lojaDao.buscarPorId(id)
    }

    suspend fun inserir(loja: Loja): Long {
        return lojaDao.inserir(loja)
    }

    suspend fun atualizar(loja: Loja) {
        lojaDao.atualizar(loja)
    }

    suspend fun excluir(loja: Loja) {
        lojaDao.excluir(loja)
    }
}