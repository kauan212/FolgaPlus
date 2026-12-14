package com.kauan.folgaplus.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {

    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL(
            "ALTER TABLE funcionarios ADD COLUMN grupoEscala INTEGER"
        )

        db.execSQL(
            "ALTER TABLE funcionarios ADD COLUMN folgaFixa TEXT"
        )

        db.execSQL(
            "ALTER TABLE funcionarios ADD COLUMN preferenciaFolgaExtra TEXT"
        )
    }
}