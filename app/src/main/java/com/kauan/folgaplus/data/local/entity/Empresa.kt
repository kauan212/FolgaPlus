package com.kauan.folgaplus.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "empresas")
data class Empresa(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val nome: String,

    val cnpj: String? = null,

    val ativa: Boolean = true,

    val criadaEm: Long = System.currentTimeMillis()
)