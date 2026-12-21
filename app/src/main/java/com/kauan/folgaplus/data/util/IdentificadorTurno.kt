package com.kauan.folgaplus.data.util

enum class Turno(val descricao: String) {
    MANHA("Manhã"),
    INTERMEDIARIO("Intermediário"),
    TARDE("Tarde"),
    NOITE("Noite")
}

object IdentificadorTurno {

    fun identificar(horarioEntrada: String?): Turno? {

        if (horarioEntrada.isNullOrBlank()) {
            return null
        }

        val partes = horarioEntrada.split(":")

        if (partes.size != 2) {
            return null
        }

        val hora = partes[0].toIntOrNull() ?: return null
        val minuto = partes[1].toIntOrNull() ?: return null

        if (hora !in 0..23 || minuto !in 0..59) {
            return null
        }

        val minutosDoDia = hora * 60 + minuto

        return when (minutosDoDia) {

            in 1..539 -> Turno.MANHA

            in 540..720 -> Turno.INTERMEDIARIO

            in 721..1079 -> Turno.TARDE

            else -> Turno.NOITE
        }
    }
}