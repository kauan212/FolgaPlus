package com.kauan.folgaplus.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.kauan.folgaplus.data.local.dao.EmpresaDao
import com.kauan.folgaplus.data.local.dao.FuncionarioDao
import com.kauan.folgaplus.data.local.dao.LojaDao
import com.kauan.folgaplus.data.local.dao.SetorDao
import com.kauan.folgaplus.data.local.entity.Empresa
import com.kauan.folgaplus.data.local.entity.Funcionario
import com.kauan.folgaplus.data.local.entity.Loja
import com.kauan.folgaplus.data.local.entity.Setor

@Database(
    entities = [
        Empresa::class,
        Loja::class,
        Setor::class,
        Funcionario::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FolgaDatabase : RoomDatabase() {

    abstract fun empresaDao(): EmpresaDao

    abstract fun lojaDao(): LojaDao

    abstract fun setorDao(): SetorDao

    abstract fun funcionarioDao(): FuncionarioDao
}