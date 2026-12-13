package com.kauan.folgaplus.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(
    name = "preferencias_folga"
)

class PreferenciasTema(private val context: Context) {

    companion object {
        private val CHAVE_TEMA_ESCURO = booleanPreferencesKey("dark_theme")
    }

    val temaEscuro: Flow<Boolean> = context.dataStore.data.map { preferencias ->
        preferencias[CHAVE_TEMA_ESCURO] ?: false
    }

    suspend fun salvarTema(escuro: Boolean) {
        context.dataStore.edit { preferencias ->
            preferencias[CHAVE_TEMA_ESCURO] = escuro
        }
    }
}