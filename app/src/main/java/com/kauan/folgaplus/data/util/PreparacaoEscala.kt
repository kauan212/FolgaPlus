package com.kauan.folgaplus.data.util

import com.kauan.folgaplus.data.local.entity.Funcionario

data class FuncionarioPreparado(
    val funcionario: Funcionario,
    val turno: Turno,
    val grupoEscala: Int,
    val grupoAutomatico: Boolean = false
)

data class ResultadoPreparacaoEscala(
    val funcionarios: List<FuncionarioPreparado>,
    val avisos: List<String>,
    val erros: List<String>,
    val precisaAutorizarReequilibrio: Boolean = false,
    val funcionariosParaReequilibrar: List<Int> = emptyList()
)

object PreparacaoEscala {

    fun preparar(
        funcionarios: List<Funcionario>
    ): ResultadoPreparacaoEscala {

        val avisos = mutableListOf<String>()
        val erros = mutableListOf<String>()

        val ativos = funcionarios.filter { it.ativo }

        if (ativos.isEmpty()) {
            return ResultadoPreparacaoEscala(
                emptyList(),
                emptyList(),
                listOf("Não existem funcionários ativos neste setor.")
            )
        }

        val funcionariosValidos =
            mutableListOf<Pair<Funcionario, Turno>>()

        ativos.forEach { funcionario ->

            if (funcionario.grupoEscala != null &&
                funcionario.grupoEscala !in 1..2
            ) {
                erros.add(
                    "${funcionario.nome}: grupo de escala inválido."
                )
                return@forEach
            }

            val turno = IdentificadorTurno.identificar(
                funcionario.horarioEntrada
            )

            if (turno == null) {
                erros.add(
                    "${funcionario.nome}: horário de entrada inválido."
                )
            } else if (!horarioValido(funcionario.horarioSaida)) {
                erros.add(
                    "${funcionario.nome}: horário de saída inválido."
                )
            } else {
                funcionariosValidos.add(funcionario to turno)
            }
        }

        if (erros.isNotEmpty()) {
            return ResultadoPreparacaoEscala(
                emptyList(),
                emptyList(),
                erros
            )
        }

        val resultado = mutableListOf<FuncionarioPreparado>()
        val idsParaReequilibrar = mutableListOf<Int>()

        funcionariosValidos
            .groupBy { it.second }
            .forEach { (turno, integrantes) ->

                var totalGrupo1 = integrantes.count {
                    it.first.grupoEscala == 1
                }

                var totalGrupo2 = integrantes.count {
                    it.first.grupoEscala == 2
                }

                integrantes
                    .filter { it.first.grupoEscala != null }
                    .forEach { (funcionario, turnoFuncionario) ->

                        resultado.add(
                            FuncionarioPreparado(
                                funcionario = funcionario,
                                turno = turnoFuncionario,
                                grupoEscala = funcionario.grupoEscala!!
                            )
                        )
                    }

                integrantes
                    .filter { it.first.grupoEscala == null }
                    .forEach { (funcionario, turnoFuncionario) ->

                        val grupoDestino =
                            if (totalGrupo1 <= totalGrupo2) {
                                totalGrupo1++
                                1
                            } else {
                                totalGrupo2++
                                2
                            }

                        resultado.add(
                            FuncionarioPreparado(
                                funcionario = funcionario,
                                turno = turnoFuncionario,
                                grupoEscala = grupoDestino,
                                grupoAutomatico = true
                            )
                        )
                    }

                val diferenca = kotlin.math.abs(
                    totalGrupo1 - totalGrupo2
                )

                if (diferenca > 1) {

                    val grupoExcedente = if (totalGrupo1 > totalGrupo2) 1 else 2
                    val quantidadeAlteracoes = diferenca / 2

                    val candidatos = resultado
                        .filter {
                            it.turno == turno &&
                                    it.grupoEscala == grupoExcedente
                        }
                        .sortedWith(
                            compareByDescending<FuncionarioPreparado> {
                                it.grupoAutomatico
                            }.thenBy {
                                it.funcionario.nome
                            }
                        )

                    candidatos
                        .take(quantidadeAlteracoes)
                        .forEach {
                            idsParaReequilibrar.add(
                                it.funcionario.id
                            )
                        }
                }
            }

        if (resultado.any { it.grupoAutomatico }) {
            avisos.add(
                "Funcionários sem grupos definidos foram distribuídos automaticamente."
            )
        }

        val precisaAutorizar = idsParaReequilibrar.isNotEmpty()

        if (precisaAutorizar) {
            avisos.add(
                "Foi identificado desequilíbrio entre os grupos por turno. É necessária autorização do coordenador para reequilibrar."
            )
        }

        return ResultadoPreparacaoEscala(
            funcionarios = resultado.sortedBy {
                it.funcionario.nome
            },
            avisos = avisos,
            erros = emptyList(),
            precisaAutorizarReequilibrio = precisaAutorizar,
            funcionariosParaReequilibrar = idsParaReequilibrar
        )
    }

    fun aplicarReequilibrio(
        resultado: ResultadoPreparacaoEscala,
        autorizado: Boolean
    ): ResultadoPreparacaoEscala {

        if (!autorizado || !resultado.precisaAutorizarReequilibrio) {
            return resultado
        }

        val ids = resultado.funcionariosParaReequilibrar.toSet()

        val funcionariosAtualizados = resultado.funcionarios.map {
                preparado ->

            if (preparado.funcionario.id in ids) {

                preparado.copy(
                    grupoEscala = if (preparado.grupoEscala == 1) 2 else 1
                )

            } else {
                preparado
            }
        }

        return resultado.copy(
            funcionarios = funcionariosAtualizados,
            avisos = resultado.avisos.filterNot {
                it.contains("necessária autorização do coordenador")
            },
            precisaAutorizarReequilibrio = false,
            funcionariosParaReequilibrar = emptyList()
        )
    }

    private fun horarioValido(horario: String?): Boolean {

        if (horario.isNullOrBlank()) return false

        val partes = horario.split(":")

        if (partes.size != 2) return false

        val hora = partes[0].toIntOrNull() ?: return false
        val minuto = partes[1].toIntOrNull() ?: return false

        return hora in 0..23 && minuto in 0..59
    }
}