package com.kauan.folgaplus.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "escala_funcionarios",
    foreignKeys = [
        ForeignKey(
            entity = Escala::class,
            parentColumns = ["id"],
            childColumns = ["escalaId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Funcionario::class,
            parentColumns = ["id"],
            childColumns = ["funcionarioId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index("escalaId"),
        Index("funcionarioId"),
        Index(
            value = ["escalaId", "funcionarioId"],
            unique = true
        )
    ]
)
data class EscalaFuncionario(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val escalaId: Int,

    val funcionarioId: Int,

    val nome: String,

    val cargo: String? = null,

    val horarioEntrada: String,

    val horarioSaida: String,

    val turno: String,

    val grupoEscala: Int? = null,

    val folgaFixa: String? = null,

    val preferenciaFolgaExtra: String? = null,

    val ativoNaEscala: Boolean = true,

    val criadoEm: Long = System.currentTimeMillis()
)