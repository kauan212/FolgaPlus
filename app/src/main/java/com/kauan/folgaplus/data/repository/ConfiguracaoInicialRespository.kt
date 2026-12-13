package com.kauan.folgaplus.data.repository

import androidx.room.withTransaction
import com.kauan.folgaplus.data.local.FolgaDatabase
import com.kauan.folgaplus.data.local.entity.Empresa
import com.kauan.folgaplus.data.local.entity.Loja
import com.kauan.folgaplus.data.local.entity.Setor

class ConfiguracaoInicialRepository(
    private val database: FolgaDatabase
) {

    suspend fun salvarConfiguracao(
        nomeEmpresa: String,
        cnpj: String?,
        nomeLoja: String,
        nomeSetor: String
    ) {
        database.withTransaction {

            val empresaId = database.empresaDao().inserir(
                Empresa(
                    nome = nomeEmpresa,
                    cnpj = cnpj?.takeIf { it.isNotBlank() }
                )
            ).toInt()

            val lojaId = database.lojaDao().inserir(
                Loja(
                    empresaId = empresaId,
                    nome = nomeLoja
                )
            ).toInt()

            database.setorDao().inserir(
                Setor(
                    lojaId = lojaId,
                    nome = nomeSetor
                )
            )
        }
    }
}