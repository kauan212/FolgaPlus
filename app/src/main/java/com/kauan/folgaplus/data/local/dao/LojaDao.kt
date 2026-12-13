package com.kauan.folgaplus.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.kauan.folgaplus.data.local.entity.Loja
import kotlinx.coroutines.flow.Flow

@Dao
interface LojaDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun inserir(loja: Loja): Long

    @Update
    suspend fun atualizar(loja: Loja)

    @Delete
    suspend fun excluir(loja: Loja)

    @Query("SELECT * FROM lojas ORDER BY nome ASC")
    fun listarTodas(): Flow<List<Loja>>

    @Query("SELECT * FROM lojas WHERE empresaId = :empresaId ORDER BY nome ASC")
    fun listarPorEmpresa(empresaId: Int): Flow<List<Loja>>

    @Query("SELECT * FROM lojas WHERE id = :id")
    suspend fun buscarPorId(id: Int): Loja?
}