package com.kauan.folgaplus.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.kauan.folgaplus.data.local.entity.Empresa
import kotlinx.coroutines.flow.Flow

@Dao
interface EmpresaDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun inserir(empresa: Empresa): Long

    @Update
    suspend fun atualizar(empresa: Empresa)

    @Delete
    suspend fun excluir(empresa: Empresa)

    @Query("SELECT * FROM empresas ORDER BY nome ASC")
    fun listarTodas(): Flow<List<Empresa>>

    @Query("SELECT * FROM empresas WHERE id = :id")
    suspend fun buscarPorId(id: Int): Empresa?
}