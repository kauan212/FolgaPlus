package com.kauan.folgaplus.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

import com.kauan.folgaplus.TelaLogin
import com.kauan.folgaplus.ui.screens.TelaConfiguracaoInicial
import com.kauan.folgaplus.ui.screens.TelaInicio
import com.kauan.folgaplus.ui.screens.TelaSelecaoEmpresa
import com.kauan.folgaplus.ui.screens.TelaSelecaoLoja
import com.kauan.folgaplus.ui.screens.TelaSelecaoSetor
import com.kauan.folgaplus.ui.screens.TelaFuncionarios
import com.kauan.folgaplus.ui.screens.TelaCadastroFuncionario
import com.kauan.folgaplus.ui.screens.TelaEdicaoFuncionario
import com.kauan.folgaplus.ui.screens.TelaGruposEscala
import com.kauan.folgaplus.ui.screens.TelaEscalas
import com.kauan.folgaplus.ui.screens.TelaEmpresaEscala
import com.kauan.folgaplus.ui.screens.TelaLojaEscala
import com.kauan.folgaplus.ui.screens.TelaSetorEscala
import com.kauan.folgaplus.ui.screens.TelaConfiguracaoEscala
import com.kauan.folgaplus.ui.screens.TelaPreviaEscala
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import com.kauan.folgaplus.data.util.ResultadoPreparacaoEscala
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.kauan.folgaplus.ui.screens.TelaGeracaoEscala

@Composable
fun NavGraph(
    navController: NavHostController,
    temaEscuro: Boolean,
    aoAlterarTema: (Boolean) -> Unit,
    aoEntrar: () -> Unit,
    aoSalvarConfiguracao: (String, String, String, String) -> Unit
) {

    var resultadoPreparacao by remember {
        mutableStateOf<ResultadoPreparacaoEscala?>(null)
    }

    NavHost(
        navController = navController,
        startDestination = Rotas.LOGIN,
        enterTransition = {
            androidx.compose.animation.EnterTransition.None
        },
        exitTransition = {
            androidx.compose.animation.ExitTransition.None
        },
        popEnterTransition = {
            androidx.compose.animation.EnterTransition.None
        },
        popExitTransition = {
            androidx.compose.animation.ExitTransition.None
        }
    ) {

        // LOGIN
        composable(Rotas.LOGIN) {
            TelaLogin(
                temaEscuro = temaEscuro,
                aoAlterarTema = aoAlterarTema,
                aoEntrar = aoEntrar
            )
        }

        // CONFIGURAÇÃO INICIAL
        composable(Rotas.CONFIGURACAO_INICIAL) {
            TelaConfiguracaoInicial(
                onContinuar = aoSalvarConfiguracao
            )
        }

        // INÍCIO
        composable(Rotas.INICIO) {
            TelaInicio(
                aoAbrirFuncionarios = {
                    navController.navigate(Rotas.EMPRESAS)
                },
                aoAbrirEscalas = {
                    navController.navigate(Rotas.ESCALAS)
                }
            )
        }

        // EMPRESAS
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

        // LOJAS POR EMPRESA
        composable(
            route = Rotas.LOJAS_POR_EMPRESA,
            arguments = listOf(
                navArgument("empresaId") {
                    type = NavType.IntType
                }
            )
        ) { entrada ->

            val empresaId =
                entrada.arguments?.getInt("empresaId") ?: 0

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

        // SETORES POR LOJA
        composable(
            route = Rotas.SETORES_POR_LOJA,
            arguments = listOf(
                navArgument("lojaId") {
                    type = NavType.IntType
                }
            )
        ) { entrada ->

            val lojaId =
                entrada.arguments?.getInt("lojaId") ?: 0

            TelaSelecaoSetor(
                lojaId = lojaId,
                aoVoltar = {
                    navController.popBackStack()
                },
                aoSelecionarSetor = { setorId ->
                    navController.navigate(
                        Rotas.funcionariosPorSetor(setorId)
                    )
                },
                aoOrganizarGrupos = { setorId ->
                    navController.navigate(
                        Rotas.gruposEscala(setorId)
                    )
                }
            )
        }

        // FUNCIONÁRIOS POR SETOR
        composable(
            route = Rotas.FUNCIONARIOS_POR_SETOR,
            arguments = listOf(
                navArgument("setorId") {
                    type = NavType.IntType
                }
            )
        ) { entrada ->

            val setorId =
                entrada.arguments?.getInt("setorId") ?: 0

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

        // CADASTRO DE FUNCIONÁRIO
        composable(
            route = Rotas.CADASTRO_FUNCIONARIO,
            arguments = listOf(
                navArgument("setorId") {
                    type = NavType.IntType
                }
            )
        ) { entrada ->

            val setorId =
                entrada.arguments?.getInt("setorId") ?: 0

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

        // EDIÇÃO DE FUNCIONÁRIO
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

        // ORGANIZAÇÃO DOS GRUPOS 5X2
        composable(
            route = Rotas.GRUPOS_ESCALA,
            arguments = listOf(
                navArgument("setorId") {
                    type = NavType.IntType
                }
            )
        ) { entrada ->

            val setorId =
                entrada.arguments?.getInt("setorId") ?: 0

            TelaGruposEscala(
                setorId = setorId,
                aoVoltar = {
                    navController.popBackStack()
                }
            )
        }

        // ESCALAS
        composable(Rotas.ESCALAS) {
            TelaEscalas(
                aoCriarEscala = {
                    navController.navigate(Rotas.EMPRESAS_ESCALA)
                },
                aoAbrirEscala = { escalaId ->
                    resultadoPreparacao = null
                    navController.navigate("previa_escala/$escalaId")
                }
            )
        }

        // SELEÇÃO DE EMPRESA PARA NOVA ESCALA
        composable(Rotas.EMPRESAS_ESCALA) {
            TelaEmpresaEscala(
                aoVoltar = {
                    navController.popBackStack()
                },
                aoSelecionarEmpresa = { empresaId ->
                    navController.navigate(
                        Rotas.lojasParaEscala(empresaId)
                    )
                }
            )
        }

        // SELEÇÃO DE LOJA PARA NOVA ESCALA
        composable(
            route = Rotas.LOJAS_ESCALA,
            arguments = listOf(
                navArgument("empresaId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val empresaId =
                backStackEntry.arguments?.getInt("empresaId") ?: 0

            TelaLojaEscala(
                empresaId = empresaId,
                aoVoltar = {
                    navController.popBackStack()
                },
                aoSelecionarLoja = { lojaId ->
                    navController.navigate(
                        Rotas.setoresParaEscala(lojaId)
                    )
                }
            )
        }

        // SELEÇÃO DE SETOR PARA NOVA ESCALA
        composable(
            route = Rotas.SETORES_ESCALA,
            arguments = listOf(
                navArgument("lojaId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val lojaId =
                backStackEntry.arguments?.getInt("lojaId") ?: 0

            TelaSetorEscala(
                lojaId = lojaId,
                aoVoltar = {
                    navController.popBackStack()
                },
                aoSelecionarSetor = { setorId ->
                    resultadoPreparacao = null

                    navController.navigate(
                        Rotas.configuracaoEscala(setorId)
                    )
                }
            )
        }

        // CONFIGURAÇÃO DA NOVA ESCALA
        composable(
            route = Rotas.CONFIGURACAO_ESCALA,
            arguments = listOf(
                navArgument("setorId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val setorId =
                backStackEntry.arguments?.getInt("setorId") ?: 0

            TelaConfiguracaoEscala(
                setorId = setorId,

                aoVoltar = {
                    navController.popBackStack()
                },

                aoPrepararResultado = { resultado ->
                    resultadoPreparacao = resultado
                },

                aoContinuar = { escalaId ->
                    navController.navigate(
                        "previa_escala/$escalaId"
                    )
                }
            )
        }

        // PRÉVIA DA ESCALA
        composable(
            route = "previa_escala/{escalaId}",
            arguments = listOf(
                navArgument("escalaId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val escalaId =
                backStackEntry.arguments?.getInt("escalaId") ?: 0

            TelaPreviaEscala(
                escalaId = escalaId,
                resultadoPreparacao = resultadoPreparacao,
                aoVoltar = { navController.popBackStack() },
                aoGerarEscala = {
                    navController.navigate("gerar_escala/$escalaId")
                }
            )
        }

        // VISUALIZAÇÃO DA ESCALA GERADA
        composable(
            route = "gerar_escala/{escalaId}",
            arguments = listOf(
                navArgument("escalaId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val escalaId =
                backStackEntry.arguments?.getInt("escalaId") ?: 0

            TelaGeracaoEscala(
                escalaId = escalaId,
                aoVoltar = {
                    navController.popBackStack()
                }
            )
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