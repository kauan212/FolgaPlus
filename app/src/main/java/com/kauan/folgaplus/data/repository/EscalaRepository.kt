package com.kauan.folgaplus.data.repository

import com.kauan.folgaplus.data.local.dao.EscalaDao
import com.kauan.folgaplus.data.local.entity.Escala
import kotlinx.coroutines.flow.Flow

class EscalaRepository(
    private val escalaDao: EscalaDao
) {

    fun listarTodas(): Flow<List<Escala>> {
        return escalaDao.listarTodas()
    }

    fun listarPorSetor(setorId: Int): Flow<List<Escala>> {
        return escalaDao.listarPorSetor(setorId)
    }

    suspend fun buscarPorId(id: Int): Escala? {
        return escalaDao.buscarPorId(id)
    }

    suspend fun inserir(escala: Escala): Long {
        return escalaDao.inserir(escala)
    }

    suspend fun atualizar(escala: Escala) {
        escalaDao.atualizar(escala)
    }

    suspend fun excluirPorId(escalaId: Int) {
        escalaDao.excluirPorId(escalaId)
    }

}