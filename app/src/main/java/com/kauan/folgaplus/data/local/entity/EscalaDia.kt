package com.kauan.folgaplus.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "escala_dias",
    foreignKeys = [
        ForeignKey(
            entity = EscalaFuncionario::class,
            parentColumns = ["id"],
            childColumns = ["escalaFuncionarioId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("escalaFuncionarioId"),
        Index(
            value = ["escalaFuncionarioId", "data"],
            unique = true
        )
    ]
)
data class EscalaDia(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val escalaFuncionarioId: Int,

    val data: Long,

    val situacao: String,

    val tipoFolga: String? = null,

    val horarioEntrada: String? = null,

    val horarioSaida: String? = null,

    val observacao: String? = null,

    val alteradoManualmente: Boolean = false,

    val atualizadoEm: Long = System.currentTimeMillis()
)