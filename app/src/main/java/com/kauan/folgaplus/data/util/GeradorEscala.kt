package com.kauan.folgaplus.data.util

import com.kauan.folgaplus.data.local.entity.EscalaFuncionario
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class DiaGerado(
    val escalaFuncionarioId: Int,
    val data: Long,
    val situacao: String,
    val tipoFolga: String? = null,
    val horarioEntrada: String? = null,
    val horarioSaida: String? = null
)

object GeradorEscala {

    private val diasSemana = mapOf(
        DayOfWeek.MONDAY to "Segunda-feira",
        DayOfWeek.TUESDAY to "Terça-feira",
        DayOfWeek.WEDNESDAY to "Quarta-feira",
        DayOfWeek.THURSDAY to "Quinta-feira",
        DayOfWeek.FRIDAY to "Sexta-feira",
        DayOfWeek.SATURDAY to "Sábado",
        DayOfWeek.SUNDAY to "Domingo"
    )

    fun gerar(
        funcionarios: List<EscalaFuncionario>,
        dataInicio: Long,
        dataFim: Long,
        inverterDomingos: Boolean = false
    ): List<DiaGerado> {

        val zona = ZoneId.systemDefault()

        val inicio = Instant.ofEpochMilli(dataInicio)
            .atZone(zona)
            .toLocalDate()

        val fim = Instant.ofEpochMilli(dataFim)
            .atZone(zona)
            .toLocalDate()

        if (fim.isBefore(inicio)) return emptyList()

        val resultado = mutableListOf<DiaGerado>()

        val domingos = mutableListOf<LocalDate>()
        var data = inicio

        while (!data.isAfter(fim)) {
            if (data.dayOfWeek == DayOfWeek.SUNDAY) {
                domingos.add(data)
            }
            data = data.plusDays(1)
        }

        val domingosPorGrupo = funcionarios
            .filter { it.ativoNaEscala }
            .groupBy { "${it.turno}_${it.grupoEscala}" }

        val folgasDomingo = mutableMapOf<Int, Set<LocalDate>>()

        domingosPorGrupo.values.forEach { integrantes ->

            val ordenados = integrantes.sortedBy { it.nome }

            ordenados.forEachIndexed { indice, funcionario ->

                val datasFolga = domingos.filterIndexed { semana, _ ->
                    (indice + semana) % 2 == 0
                }.toSet()

                folgasDomingo[funcionario.id] = datasFolga
            }
        }

        funcionarios
            .filter { it.ativoNaEscala }
            .forEach { funcionario ->

                var dia = inicio

                while (!dia.isAfter(fim)) {

                    val nomeDia = diasSemana[dia.dayOfWeek]!!

                    val domingoFolgaOriginal =
                        folgasDomingo[funcionario.id]
                            ?.contains(dia) == true

                    val domingoFolga = if (inverterDomingos) {
                        !domingoFolgaOriginal
                    } else {
                        domingoFolgaOriginal
                    }

                    val grupo = funcionario.grupoEscala

                    val folgasBase = when (grupo) {
                        1 -> setOf(
                            "Segunda-feira",
                            "Quarta-feira"
                        )

                        2 -> setOf(
                            "Terça-feira",
                            "Quinta-feira"
                        )

                        else -> emptySet()
                    }

                    val folgasDoGrupo = if (domingoFolga) {
                        val diasAlternados = when (grupo) {
                            1 -> listOf(
                                "Segunda-feira",
                                "Quarta-feira"
                            )

                            2 -> listOf(
                                "Terça-feira",
                                "Quinta-feira"
                            )

                            else -> emptyList()
                        }

                        val indice = funcionarios
                            .filter {
                                it.ativoNaEscala &&
                                        it.turno == funcionario.turno &&
                                        it.grupoEscala == grupo
                            }
                            .sortedBy { it.nome }
                            .indexOfFirst { it.id == funcionario.id }

                        if (indice % 2 == 0) {
                            setOf(diasAlternados.first())
                        } else {
                            setOf(diasAlternados.last())
                        }

                    } else {
                        folgasBase
                    }

                    val folgaFixa =
                        funcionario.folgaFixa == nomeDia

                    val preferencia =
                        funcionario.preferenciaFolgaExtra == nomeDia

                    val folgaPreferencial =
                        preferencia &&
                                nomeDia !in folgasBase

                    val folga =
                        folgaFixa ||
                                folgaPreferencial ||
                                nomeDia in folgasDoGrupo ||
                                (dia.dayOfWeek == DayOfWeek.SUNDAY && domingoFolga)

                    resultado.add(
                        DiaGerado(
                            escalaFuncionarioId = funcionario.id,
                            data = dia.atStartOfDay(zona)
                                .toInstant()
                                .toEpochMilli(),
                            situacao = if (folga) "FOLGA" else "TRABALHO",
                            tipoFolga = if (folga) {
                                when {
                                    folgaFixa -> "FIXA"
                                    folgaPreferencial -> "EXTRA"
                                    dia.dayOfWeek == DayOfWeek.SUNDAY -> "DOMINGO"
                                    else -> "BASE"
                                }
                            } else null,
                            horarioEntrada = if (folga) null
                            else funcionario.horarioEntrada,
                            horarioSaida = if (folga) null
                            else funcionario.horarioSaida
                        )
                    )

                    dia = dia.plusDays(1)
                }
            }

        return resultado.sortedBy { it.data }
    }
}