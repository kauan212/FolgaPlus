package com.kauan.folgaplus.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "funcionarios",
    foreignKeys = [
        ForeignKey(
            entity = Setor::class,
            parentColumns = ["id"],
            childColumns = ["setorId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("setorId")]
)
data class Funcionario(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val setorId: Int,

    val nome: String,

    val cargo: String? = null,

    val horarioEntrada: String? = null,

    val horarioSaida: String? = null,

    val grupoEscala: Int? = null,
    val folgaFixa: String? = null,
    val preferenciaFolgaExtra: String? = null,

    val ativo: Boolean = true,

    val criadoEm: Long = System.currentTimeMillis()
)