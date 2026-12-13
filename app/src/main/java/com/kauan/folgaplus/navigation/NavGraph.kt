package com.kauan.folgaplus.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.kauan.folgaplus.TelaLogin

@Composable
fun NavGraph(
    navController: NavHostController,
    temaEscuro: Boolean,
    aoAlterarTema: (Boolean) -> Unit,
    aoEntrar: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = Rotas.LOGIN
    ) {

        composable(Rotas.LOGIN) {
            TelaLogin(
                temaEscuro = temaEscuro,
                aoAlterarTema = aoAlterarTema,
                aoEntrar = aoEntrar
            )
        }

        composable(Rotas.CONFIGURACAO_INICIAL) {
            TelaEmConstrucao("Configuração inicial")
        }

        composable(Rotas.INICIO) {
            TelaEmConstrucao("Início")
        }

        composable(Rotas.EMPRESAS) {
            TelaEmConstrucao("Empresas")
        }

        composable(Rotas.LOJAS) {
            TelaEmConstrucao("Lojas")
        }

        composable(Rotas.SETORES) {
            TelaEmConstrucao("Setores")
        }

        composable(Rotas.FUNCIONARIOS) {
            TelaEmConstrucao("Funcionários")
        }

        composable(Rotas.ESCALAS) {
            TelaEmConstrucao("Escalas")
        }
    }
}

@Composable
private fun TelaEmConstrucao(titulo: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = titulo)
    }
}