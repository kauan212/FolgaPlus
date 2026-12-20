package com.kauan.folgaplus.data

import android.content.Context
import com.kauan.folgaplus.data.local.DatabaseProvider
import com.kauan.folgaplus.data.repository.EmpresaRepository
import com.kauan.folgaplus.data.repository.FuncionarioRepository
import com.kauan.folgaplus.data.repository.LojaRepository
import com.kauan.folgaplus.data.repository.SetorRepository
import com.kauan.folgaplus.data.repository.ConfiguracaoInicialRepository
import com.kauan.folgaplus.data.repository.EscalaRepository
import com.kauan.folgaplus.data.repository.EscalaFuncionarioRepository
import com.kauan.folgaplus.data.repository.EscalaDiaRepository
import com.kauan.folgaplus.data.repository.EscalaVersaoRepository

class AppContainer(context: Context) {

    private val database = DatabaseProvider.getDatabase(context)

    val empresaRepository = EmpresaRepository(database.empresaDao())

    val lojaRepository = LojaRepository(database.lojaDao())

    val setorRepository = SetorRepository(database.setorDao())

    val funcionarioRepository = FuncionarioRepository(database.funcionarioDao())

    val configuracaoInicialRepository =
        ConfiguracaoInicialRepository(database)

    val escalaRepository =
        EscalaRepository(database.escalaDao())

    val escalaFuncionarioRepository =
        EscalaFuncionarioRepository(database.escalaFuncionarioDao())

    val escalaDiaRepository =
        EscalaDiaRepository(database.escalaDiaDao())

    val escalaVersaoRepository =
        EscalaVersaoRepository(database.escalaVersaoDao())
}