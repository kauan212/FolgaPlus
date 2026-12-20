package com.kauan.folgaplus.navigation

object Rotas {

    const val LOJAS_ESCALA = "lojas_escala/{empresaId}"

    fun lojasParaEscala(empresaId: Int) = "lojas_escala/$empresaId"

    const val EMPRESAS_ESCALA = "empresas_escala"

    const val SETORES_ESCALA = "setores_escala/{lojaId}"

    fun setoresParaEscala(lojaId: Int) =
        "setores_escala/$lojaId"

    const val GRUPOS_ESCALA = "grupos_escala/{setorId}"

    fun gruposEscala(setorId: Int) = "grupos_escala/$setorId"

    const val EDICAO_FUNCIONARIO = "funcionario/editar/{funcionarioId}"

    fun edicaoFuncionario(funcionarioId: Int) =
        "funcionario/editar/$funcionarioId"

    const val LOGIN = "login"
    const val CONFIGURACAO_INICIAL = "configuracao_inicial"
    const val INICIO = "inicio"

    const val EMPRESAS = "empresas"
    const val LOJAS = "lojas"
    const val SETORES = "setores"
    const val FUNCIONARIOS = "funcionarios"

    const val LOJAS_POR_EMPRESA = "lojas/{empresaId}"
    const val SETORES_POR_LOJA = "setores/{lojaId}"
    const val FUNCIONARIOS_POR_SETOR = "funcionarios/{setorId}"

    const val ESCALAS = "escalas"

    const val CONFIGURACAO_ESCALA = "configuracao_escala/{setorId}"

    fun configuracaoEscala(setorId: Int) =
        "configuracao_escala/$setorId"

    const val CADASTRO_FUNCIONARIO = "funcionario/novo/{setorId}"

    fun cadastroFuncionario(setorId: Int) = "funcionario/novo/$setorId"

    fun lojasPorEmpresa(empresaId: Int) = "lojas/$empresaId"

    fun setoresPorLoja(lojaId: Int) = "setores/$lojaId"

    fun funcionariosPorSetor(setorId: Int) = "funcionarios/$setorId"
}