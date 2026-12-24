package com.kauan.folgaplus.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(
    tableName = "escalas",
    foreignKeys = [
        ForeignKey(
            entity = Empresa::class,
            parentColumns = ["id"],
            childColumns = ["empresaId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = Loja::class,
            parentColumns = ["id"],
            childColumns = ["lojaId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = Setor::class,
            parentColumns = ["id"],
            childColumns = ["setorId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index("empresaId"),
        Index("lojaId"),
        Index("setorId")
    ]
)
data class Escala(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val empresaId: Int,

    val lojaId: Int,

    val setorId: Int,

    val nome: String,

    val modelo: String = "VIZA_5X2",

    val tipoPeriodo: String,

    val dataInicio: Long,

    val dataFim: Long,

    val status: String = "RASCUNHO",

    @ColumnInfo(defaultValue = "0")
    val inverterDomingos: Boolean = false,

    val criadaEm: Long = System.currentTimeMillis(),

    val atualizadaEm: Long = System.currentTimeMillis()
)