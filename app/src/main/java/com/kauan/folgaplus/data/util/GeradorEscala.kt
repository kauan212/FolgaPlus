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

    private val paresFolga = mapOf(
        DayOfWeek.MONDAY to DayOfWeek.WEDNESDAY,
        DayOfWeek.WEDNESDAY to DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY to DayOfWeek.THURSDAY,
        DayOfWeek.THURSDAY to DayOfWeek.TUESDAY
    )

    private data class PlanoFuncionario(
        val funcionario: EscalaFuncionario,
        val domingosFolga: Set<LocalDate>,
        val folgas: MutableMap<LocalDate, String> = mutableMapOf()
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

        val ativos = funcionarios.filter { it.ativoNaEscala }

        if (ativos.isEmpty()) return emptyList()

        // Identifica os domingos do período.
        val domingos = mutableListOf<LocalDate>()

        var data = inicio

        while (!data.isAfter(fim)) {
            if (data.dayOfWeek == DayOfWeek.SUNDAY) {
                domingos.add(data)
            }

            data = data.plusDays(1)
        }

        // Distribuição dos domingos entre os grupos.
        val planos = ativos.map { funcionario ->

            val domingosFolga = domingos.filterIndexed { indice, _ ->

                val folgaOriginal = when (funcionario.grupoEscala) {
                    1 -> indice % 2 != 0
                    2 -> indice % 2 == 0
                    else -> false
                }

                if (inverterDomingos) {
                    !folgaOriginal
                } else {
                    folgaOriginal
                }

            }.toSet()

            PlanoFuncionario(
                funcionario = funcionario,
                domingosFolga = domingosFolga
            )
        }

        fun converterDia(nome: String?): DayOfWeek? {
            return diasSemana.entries
                .firstOrNull { it.value.equals(nome, ignoreCase = true) }
                ?.key
        }

        // Dias-base de cada grupo.
        fun diasBase(funcionario: EscalaFuncionario): List<DayOfWeek> {
            return when (funcionario.grupoEscala) {
                1 -> listOf(
                    DayOfWeek.MONDAY,
                    DayOfWeek.WEDNESDAY
                )

                2 -> listOf(
                    DayOfWeek.TUESDAY,
                    DayOfWeek.THURSDAY
                )

                else -> emptyList()
            }
        }

        fun quantidadeFolgasNaSemana(
            plano: PlanoFuncionario,
            inicioSemana: LocalDate,
            fimSemana: LocalDate
        ): Int {
            return plano.folgas.keys.count {
                !it.isBefore(inicioSemana) &&
                        !it.isAfter(fimSemana)
            }
        }

        fun adicionarFolga(
            plano: PlanoFuncionario,
            dataFolga: LocalDate,
            tipo: String
        ) {
            if (dataFolga.dayOfWeek == DayOfWeek.SUNDAY) return

            if (!plano.folgas.containsKey(dataFolga)) {
                plano.folgas[dataFolga] = tipo
            }
        }

        // Conta quantos funcionários já folgam em cada dia.
        val quantidadePorDia = mutableMapOf<DayOfWeek, Int>()

        DayOfWeek.values().forEach {
            quantidadePorDia[it] = 0
        }

        // Planejamento semanal.
        var inicioSemana = inicio.with(DayOfWeek.MONDAY)

        while (!inicioSemana.isAfter(fim)) {

            val fimSemana = inicioSemana.plusDays(6)

            // Identifica a folga de domingo daquela semana.
            planos.forEach { plano ->

                val domingoDaSemana = inicioSemana.plusDays(6)

                val domingoFolga =
                    plano.domingosFolga.contains(domingoDaSemana)

                val quantidadeNecessaria =
                    if (domingoFolga) 1 else 2

                val funcionario = plano.funcionario

                val diaFixo = converterDia(funcionario.folgaFixa)

                val preferencia =
                    converterDia(funcionario.preferenciaFolgaExtra)

                // PRIORIDADE 1: folga fixa cadastrada.
                if (
                    diaFixo != null &&
                    diaFixo != DayOfWeek.SUNDAY
                ) {

                    val dataFixa = inicioSemana.plusDays(
                        (diaFixo.value - 1).toLong()
                    )

                    adicionarFolga(
                        plano,
                        dataFixa,
                        "FIXA"
                    )

                    // Se o domingo é trabalhado,
                    // precisa de uma segunda folga útil.
                    if (quantidadeNecessaria == 2) {

                        val diaExtra = paresFolga[diaFixo]

                        if (diaExtra != null) {

                            adicionarFolga(
                                plano,
                                inicioSemana.plusDays(
                                    (diaExtra.value - 1).toLong()
                                ),
                                "EXTRA"
                            )

                        } else {

                            // Para fixas fora dos pares tradicionais,
                            // respeita a preferência cadastrada.
                            if (
                                preferencia != null &&
                                preferencia != DayOfWeek.SUNDAY &&
                                preferencia != diaFixo
                            ) {

                                adicionarFolga(
                                    plano,
                                    inicioSemana.plusDays(
                                        (preferencia.value - 1).toLong()
                                    ),
                                    "EXTRA"
                                )

                            } else {

                                val candidatos = diasBase(funcionario)
                                    .filter { it != diaFixo }

                                val melhorDia = candidatos.minByOrNull {
                                    quantidadePorDia[it] ?: 0
                                }

                                if (melhorDia != null) {
                                    adicionarFolga(
                                        plano,
                                        inicioSemana.plusDays(
                                            (melhorDia.value - 1).toLong()
                                        ),
                                        "BASE"
                                    )
                                }
                            }
                        }
                    }
                }

                // PRIORIDADE 2: funcionários sem folga fixa.
                else {

                    if (quantidadeNecessaria > 0) {

                        val diasEscolhidos = mutableSetOf<DayOfWeek>()

                        // A preferência cadastrada tem prioridade.
                        if (
                            preferencia != null &&
                            preferencia != DayOfWeek.SUNDAY
                        ) {
                            diasEscolhidos.add(preferencia)
                        }

                        // Completa com os dias-base do grupo.
                        val candidatos = diasBase(funcionario)
                            .filter { it !in diasEscolhidos }
                            .sortedWith(
                                compareBy<DayOfWeek> {
                                    quantidadePorDia[it] ?: 0
                                }.thenBy {
                                    it.value
                                }
                            )

                        for (diaBase in candidatos) {

                            if (
                                diasEscolhidos.size >= quantidadeNecessaria
                            ) {
                                break
                            }

                            diasEscolhidos.add(diaBase)
                        }

                        // Adiciona somente a quantidade necessária.
                        diasEscolhidos
                            .take(quantidadeNecessaria)
                            .forEach { diaEscolhido ->

                                val dataFolga = inicioSemana.plusDays(
                                    (diaEscolhido.value - 1).toLong()
                                )

                                adicionarFolga(
                                    plano,
                                    dataFolga,
                                    if (diaEscolhido == preferencia) {
                                        "EXTRA"
                                    } else {
                                        "BASE"
                                    }
                                )
                            }
                    }
                }

                // Atualiza a distribuição geral.
                plano.folgas.keys
                    .filter {
                        !it.isBefore(inicioSemana) &&
                                !it.isAfter(fimSemana)
                    }
                    .forEach { dataFolga ->

                        quantidadePorDia[dataFolga.dayOfWeek] =
                            (quantidadePorDia[dataFolga.dayOfWeek] ?: 0) + 1
                    }
            }

            inicioSemana = inicioSemana.plusWeeks(1)
        }

        // Geração dos registros finais.
        val resultado = mutableListOf<DiaGerado>()

        planos.forEach { plano ->

            var dia = inicio

            while (!dia.isAfter(fim)) {

                val domingoFolga =
                    dia.dayOfWeek == DayOfWeek.SUNDAY &&
                            plano.domingosFolga.contains(dia)

                val tipoFolga = plano.folgas[dia]

                val folga = domingoFolga || tipoFolga != null

                resultado.add(
                    DiaGerado(
                        escalaFuncionarioId = plano.funcionario.id,

                        data = dia.atStartOfDay(zona)
                            .toInstant()
                            .toEpochMilli(),

                        situacao = if (folga) {
                            "FOLGA"
                        } else {
                            "TRABALHO"
                        },

                        tipoFolga = when {
                            domingoFolga -> "DOMINGO"
                            else -> tipoFolga
                        },

                        horarioEntrada = if (folga) {
                            null
                        } else {
                            plano.funcionario.horarioEntrada
                        },

                        horarioSaida = if (folga) {
                            null
                        } else {
                            plano.funcionario.horarioSaida
                        }
                    )
                )

                dia = dia.plusDays(1)
            }
        }

        return resultado.sortedBy { item -> item.data }
    }
}