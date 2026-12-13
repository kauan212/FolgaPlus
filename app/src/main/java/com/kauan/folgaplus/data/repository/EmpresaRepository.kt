package com.kauan.folgaplus.data.repository

import com.kauan.folgaplus.data.local.dao.EmpresaDao
import com.kauan.folgaplus.data.local.entity.Empresa
import kotlinx.coroutines.flow.Flow

class EmpresaRepository(
    private val empresaDao: EmpresaDao
) {

    fun listarTodas(): Flow<List<Empresa>> {
        return empresaDao.listarTodas()
    }

    suspend fun buscarPorId(id: Int): Empresa? {
        return empresaDao.buscarPorId(id)
    }

    suspend fun inserir(empresa: Empresa): Long {
        return empresaDao.inserir(empresa)
    }

    suspend fun atualizar(empresa: Empresa) {
        empresaDao.atualizar(empresa)
    }

    suspend fun excluir(empresa: Empresa) {
        empresaDao.excluir(empresa)
    }
}