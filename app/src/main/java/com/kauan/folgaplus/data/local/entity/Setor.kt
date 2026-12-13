package com.kauan.folgaplus.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "setores",
    foreignKeys = [
        ForeignKey(
            entity = Loja::class,
            parentColumns = ["id"],
            childColumns = ["lojaId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("lojaId")]
)
data class Setor(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val lojaId: Int,

    val nome: String,

    val ativo: Boolean = true,

    val criadoEm: Long = System.currentTimeMillis()
)