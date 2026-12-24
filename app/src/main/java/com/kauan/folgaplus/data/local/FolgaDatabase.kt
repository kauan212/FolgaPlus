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
import com.kauan.folgaplus.data.local.entity.Escala
import com.kauan.folgaplus.data.local.entity.EscalaFuncionario
import com.kauan.folgaplus.data.local.entity.EscalaDia
import com.kauan.folgaplus.data.local.entity.EscalaVersao
import com.kauan.folgaplus.data.local.dao.EscalaDao
import com.kauan.folgaplus.data.local.dao.EscalaFuncionarioDao
import com.kauan.folgaplus.data.local.dao.EscalaDiaDao
import com.kauan.folgaplus.data.local.dao.EscalaVersaoDao

@Database(
    entities = [
        Empresa::class,
        Loja::class,
        Setor::class,
        Funcionario::class,
        Escala::class,
        EscalaFuncionario::class,
        EscalaDia::class,
        EscalaVersao::class
    ],
    version = 4,
    exportSchema = false
)
abstract class FolgaDatabase : RoomDatabase() {

    abstract fun empresaDao(): EmpresaDao

    abstract fun lojaDao(): LojaDao

    abstract fun setorDao(): SetorDao

    abstract fun funcionarioDao(): FuncionarioDao

    abstract fun escalaDao(): EscalaDao

    abstract fun escalaFuncionarioDao(): EscalaFuncionarioDao

    abstract fun escalaDiaDao(): EscalaDiaDao

    abstract fun escalaVersaoDao(): EscalaVersaoDao
}