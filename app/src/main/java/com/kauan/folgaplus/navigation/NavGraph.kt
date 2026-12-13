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
import com.kauan.folgaplus.ui.screens.TelaConfiguracaoInicial
import com.kauan.folgaplus.ui.screens.TelaInicio

@Composable
fun NavGraph(
    navController: NavHostController,
    temaEscuro: Boolean,
    aoAlterarTema: (Boolean) -> Unit,
    aoEntrar: () -> Unit,
    aoSalvarConfiguracao: (String, String, String, String) -> Unit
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
            TelaConfiguracaoInicial(
                onContinuar = aoSalvarConfiguracao
            )
        }

        composable(Rotas.INICIO) {
            TelaInicio()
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