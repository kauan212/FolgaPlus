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
import com.kauan.folgaplus.ui.screens.TelaSelecaoEmpresa
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.kauan.folgaplus.ui.screens.TelaSelecaoLoja
import com.kauan.folgaplus.ui.screens.TelaSelecaoSetor
import com.kauan.folgaplus.ui.screens.TelaFuncionarios
import com.kauan.folgaplus.ui.screens.TelaCadastroFuncionario
import com.kauan.folgaplus.ui.screens.TelaEdicaoFuncionario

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
        startDestination = Rotas.LOGIN,
        enterTransition = { androidx.compose.animation.EnterTransition.None },
        exitTransition = { androidx.compose.animation.ExitTransition.None },
        popEnterTransition = { androidx.compose.animation.EnterTransition.None },
        popExitTransition = { androidx.compose.animation.ExitTransition.None }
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
            TelaInicio(
                aoAbrirFuncionarios = {
                    navController.navigate(Rotas.EMPRESAS)
                }
            )
        }

        composable(Rotas.EMPRESAS) {
            TelaSelecaoEmpresa(
                aoVoltar = {
                    navController.popBackStack()
                },
                aoSelecionarEmpresa = { empresaId ->
                    navController.navigate(
                        Rotas.lojasPorEmpresa(empresaId)
                    )
                }
            )
        }

        composable(
            route = Rotas.LOJAS_POR_EMPRESA,
            arguments = listOf(
                navArgument("empresaId") {
                    type = NavType.IntType
                }
            )
        ) { entrada ->

            val empresaId = entrada.arguments?.getInt("empresaId") ?: 0

            TelaSelecaoLoja(
                empresaId = empresaId,
                aoVoltar = {
                    navController.popBackStack()
                },
                aoSelecionarLoja = { lojaId ->
                    navController.navigate(
                        Rotas.setoresPorLoja(lojaId)
                    )
                }
            )
        }

        composable(
            route = Rotas.SETORES_POR_LOJA,
            arguments = listOf(
                navArgument("lojaId") {
                    type = NavType.IntType
                }
            )
        ) { entrada ->

            val lojaId = entrada.arguments?.getInt("lojaId") ?: 0

            TelaSelecaoSetor(
                lojaId = lojaId,
                aoVoltar = {
                    navController.popBackStack()
                },
                aoSelecionarSetor = { setorId ->
                    navController.navigate(
                        Rotas.funcionariosPorSetor(setorId)
                    )
                }
            )
        }

        composable(
            route = Rotas.FUNCIONARIOS_POR_SETOR,
            arguments = listOf(
                navArgument("setorId") {
                    type = NavType.IntType
                }
            )
        ) { entrada ->

            val setorId = entrada.arguments?.getInt("setorId") ?: 0

            TelaFuncionarios(
                setorId = setorId,
                aoVoltar = {
                    navController.popBackStack()
                },
                aoCadastrar = {
                    navController.navigate(
                        Rotas.cadastroFuncionario(setorId)
                    )
                },
                aoEditar = { funcionarioId ->
                    navController.navigate(
                        Rotas.edicaoFuncionario(funcionarioId)
                    )
                }
            )
        }

        composable(
            route = Rotas.CADASTRO_FUNCIONARIO,
            arguments = listOf(
                navArgument("setorId") {
                    type = NavType.IntType
                }
            )
        ) { entrada ->

            val setorId = entrada.arguments?.getInt("setorId") ?: 0

            TelaCadastroFuncionario(
                setorId = setorId,
                aoVoltar = {
                    navController.popBackStack()
                },
                aoSalvar = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Rotas.EDICAO_FUNCIONARIO,
            arguments = listOf(
                navArgument("funcionarioId") {
                    type = NavType.IntType
                }
            )
        ) { entrada ->

            val funcionarioId =
                entrada.arguments?.getInt("funcionarioId") ?: 0

            TelaEdicaoFuncionario(
                funcionarioId = funcionarioId,
                aoVoltar = {
                    navController.popBackStack()
                },
                aoSalvar = {
                    navController.popBackStack()
                }
            )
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