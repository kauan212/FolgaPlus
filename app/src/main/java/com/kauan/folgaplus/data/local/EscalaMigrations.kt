package com.kauan.folgaplus.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_2_3 = object : Migration(2, 3) {

    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS escalas (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                empresaId INTEGER NOT NULL,
                lojaId INTEGER NOT NULL,
                setorId INTEGER NOT NULL,
                nome TEXT NOT NULL,
                modelo TEXT NOT NULL,
                tipoPeriodo TEXT NOT NULL,
                dataInicio INTEGER NOT NULL,
                dataFim INTEGER NOT NULL,
                status TEXT NOT NULL,
                criadaEm INTEGER NOT NULL,
                atualizadaEm INTEGER NOT NULL,
                FOREIGN KEY(empresaId) REFERENCES empresas(id)
                    ON UPDATE NO ACTION ON DELETE RESTRICT,
                FOREIGN KEY(lojaId) REFERENCES lojas(id)
                    ON UPDATE NO ACTION ON DELETE RESTRICT,
                FOREIGN KEY(setorId) REFERENCES setores(id)
                    ON UPDATE NO ACTION ON DELETE RESTRICT
            )
        """.trimIndent())

        db.execSQL("""
            CREATE INDEX IF NOT EXISTS index_escalas_empresaId
            ON escalas(empresaId)
        """.trimIndent())

        db.execSQL("""
            CREATE INDEX IF NOT EXISTS index_escalas_lojaId
            ON escalas(lojaId)
        """.trimIndent())

        db.execSQL("""
            CREATE INDEX IF NOT EXISTS index_escalas_setorId
            ON escalas(setorId)
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS escala_funcionarios (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                escalaId INTEGER NOT NULL,
                funcionarioId INTEGER NOT NULL,
                nome TEXT NOT NULL,
                cargo TEXT,
                horarioEntrada TEXT NOT NULL,
                horarioSaida TEXT NOT NULL,
                turno TEXT NOT NULL,
                grupoEscala INTEGER,
                folgaFixa TEXT,
                preferenciaFolgaExtra TEXT,
                ativoNaEscala INTEGER NOT NULL,
                criadoEm INTEGER NOT NULL,
                FOREIGN KEY(escalaId) REFERENCES escalas(id)
                    ON UPDATE NO ACTION ON DELETE CASCADE,
                FOREIGN KEY(funcionarioId) REFERENCES funcionarios(id)
                    ON UPDATE NO ACTION ON DELETE RESTRICT
            )
        """.trimIndent())

        db.execSQL("""
            CREATE INDEX IF NOT EXISTS index_escala_funcionarios_escalaId
            ON escala_funcionarios(escalaId)
        """.trimIndent())

        db.execSQL("""
            CREATE INDEX IF NOT EXISTS index_escala_funcionarios_funcionarioId
            ON escala_funcionarios(funcionarioId)
        """.trimIndent())

        db.execSQL("""
            CREATE UNIQUE INDEX IF NOT EXISTS index_escala_funcionarios_escalaId_funcionarioId
            ON escala_funcionarios(escalaId, funcionarioId)
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS escala_dias (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                escalaFuncionarioId INTEGER NOT NULL,
                data INTEGER NOT NULL,
                situacao TEXT NOT NULL,
                tipoFolga TEXT,
                horarioEntrada TEXT,
                horarioSaida TEXT,
                observacao TEXT,
                alteradoManualmente INTEGER NOT NULL,
                atualizadoEm INTEGER NOT NULL,
                FOREIGN KEY(escalaFuncionarioId)
                    REFERENCES escala_funcionarios(id)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
        """.trimIndent())

        db.execSQL("""
            CREATE INDEX IF NOT EXISTS index_escala_dias_escalaFuncionarioId
            ON escala_dias(escalaFuncionarioId)
        """.trimIndent())

        db.execSQL("""
            CREATE UNIQUE INDEX IF NOT EXISTS index_escala_dias_escalaFuncionarioId_data
            ON escala_dias(escalaFuncionarioId, data)
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS escala_versoes (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                escalaId INTEGER NOT NULL,
                numeroVersao INTEGER NOT NULL,
                descricao TEXT NOT NULL,
                dadosSnapshot TEXT NOT NULL,
                statusAnterior TEXT,
                criadaEm INTEGER NOT NULL,
                FOREIGN KEY(escalaId) REFERENCES escalas(id)
                    ON UPDATE NO ACTION ON DELETE CASCADE
            )
        """.trimIndent())

        db.execSQL("""
            CREATE INDEX IF NOT EXISTS index_escala_versoes_escalaId
            ON escala_versoes(escalaId)
        """.trimIndent())

        db.execSQL("""
            CREATE UNIQUE INDEX IF NOT EXISTS index_escala_versoes_escalaId_numeroVersao
            ON escala_versoes(escalaId, numeroVersao)
        """.trimIndent())
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                        "ALTER TABLE escalas ADD COLUMN inverterDomingos INTEGER NOT NULL DEFAULT 0"
                )
        }
}