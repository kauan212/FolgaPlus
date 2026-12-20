package com.kauan.folgaplus.data.repository

import com.kauan.folgaplus.data.local.dao.EscalaVersaoDao
import com.kauan.folgaplus.data.local.entity.EscalaVersao
import kotlinx.coroutines.flow.Flow

class EscalaVersaoRepository(
    private val escalaVersaoDao: EscalaVersaoDao
) {

    suspend fun inserir(versao: EscalaVersao): Long {
        return escalaVersaoDao.inserir(versao)
    }

    fun listarPorEscala(
        escalaId: Int
    ): Flow<List<EscalaVersao>> {
        return escalaVersaoDao.listarPorEscala(escalaId)
    }

    suspend fun buscarUltimaVersao(
        escalaId: Int
    ): EscalaVersao? {
        return escalaVersaoDao.buscarUltimaVersao(escalaId)
    }

    suspend fun buscarPorNumero(
        escalaId: Int,
        numeroVersao: Int
    ): EscalaVersao? {
        return escalaVersaoDao.buscarPorNumero(
            escalaId,
            numeroVersao
        )
    }
}