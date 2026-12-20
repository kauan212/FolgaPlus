package com.kauan.folgaplus.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.kauan.folgaplus.data.local.entity.EscalaVersao
import kotlinx.coroutines.flow.Flow

@Dao
interface EscalaVersaoDao {

    @Insert
    suspend fun inserir(versao: EscalaVersao): Long

    @Query("""
        SELECT * FROM escala_versoes
        WHERE escalaId = :escalaId
        ORDER BY numeroVersao DESC
    """)
    fun listarPorEscala(escalaId: Int): Flow<List<EscalaVersao>>

    @Query("""
        SELECT * FROM escala_versoes
        WHERE escalaId = :escalaId
        ORDER BY numeroVersao DESC
        LIMIT 1
    """)
    suspend fun buscarUltimaVersao(escalaId: Int): EscalaVersao?

    @Query("""
        SELECT * FROM escala_versoes
        WHERE escalaId = :escalaId
        AND numeroVersao = :numeroVersao
    """)
    suspend fun buscarPorNumero(
        escalaId: Int,
        numeroVersao: Int
    ): EscalaVersao?
}