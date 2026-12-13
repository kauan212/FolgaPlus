package com.kauan.folgaplus.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "lojas",
    foreignKeys = [
        ForeignKey(
            entity = Empresa::class,
            parentColumns = ["id"],
            childColumns = ["empresaId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("empresaId")]
)
data class Loja(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val empresaId: Int,

    val nome: String,

    val endereco: String? = null,

    val ativa: Boolean = true,

    val criadaEm: Long = System.currentTimeMillis()
)