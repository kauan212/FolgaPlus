package com.kauan.folgaplus.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "escala_versoes",
    foreignKeys = [
        ForeignKey(
            entity = Escala::class,
            parentColumns = ["id"],
            childColumns = ["escalaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("escalaId"),
        Index(
            value = ["escalaId", "numeroVersao"],
            unique = true
        )
    ]
)
data class EscalaVersao(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val escalaId: Int,

    val numeroVersao: Int,

    val descricao: String,

    val dadosSnapshot: String,

    val statusAnterior: String? = null,

    val criadaEm: Long = System.currentTimeMillis()
)