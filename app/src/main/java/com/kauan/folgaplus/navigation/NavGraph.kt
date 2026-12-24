package com.kauan.folgaplus.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.kauan.folgaplus.TelaLogin
import com.kauan.folgaplus.data.util.ResultadoPreparacaoEscala
import com.kauan.folgaplus.ui.screens.TelaCadastroFuncionario
import com.kauan.folgaplus.ui.screens.TelaConfiguracaoEscala
import com.kauan.folgaplus.ui.screens.TelaConfiguracaoInicial
import com.kauan.folgaplus.ui.screens.TelaEdicaoFuncionario
import com.kauan.folgaplus.ui.screens.TelaEmpresaEscala
import com.kauan.folgaplus.ui.screens.TelaEscalas
import com.kauan.folgaplus.ui.screens.TelaFuncionarios
import com.kauan.folgaplus.ui.screens.TelaGeracaoEscala
import com.kauan.folgaplus.ui.screens.TelaGruposEscala
import com.kauan.folgaplus.ui.screens.TelaInicio
import com.kauan.folgaplus.ui.screens.TelaLojaEscala
import com.kauan.folgaplus.ui.screens.TelaPreviaEscala
import com.kauan.folgaplus.ui.screens.TelaSelecaoEmpresa
import com.kauan.folgaplus.ui.screens.TelaSelecaoLoja
import com.kauan.folgaplus.ui.screens.TelaSelecaoSetor
import com.kauan.folgaplus.ui.screens.TelaSetorEscala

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
                },
                aoAbrirEscalas = {
                    navController.navigate(Rotas.ESCALAS)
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

        composable(
            route = Rotas.LOJAS_ESCALA,
            arguments = listOf(
                navArgument("empresaId") {
                    type = NavType.IntType
                }
            )
        ) { entrada ->
            val empresaId =
                entrada.arguments?.getInt("empresaId") ?: 0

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

        composable(
            route = Rotas.SETORES_ESCALA,
            arguments = listOf(
                navArgument("lojaId") {
                    type = NavType.IntType
                }
            )
        ) { entrada ->
            val lojaId =
                entrada.arguments?.getInt("lojaId") ?: 0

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

        composable(
            route = Rotas.CONFIGURACAO_ESCALA,
            arguments = listOf(
                navArgument("setorId") {
                    type = NavType.IntType
                }
            )
        ) { entrada ->
            val setorId =
                entrada.arguments?.getInt("setorId") ?: 0

            TelaConfiguracaoEscala(
                setorId = setorId,
                aoVoltar = {
                    navController.popBackStack()
                },
                aoPrepararResultado = { resultado ->
                    resultadoPreparacao = resultado
                },
                aoContinuar = { escalaId ->
                    navController.navigate("previa_escala/$escalaId")
                }
            )
        }

        // Requer a atualização de TelaPreviaEscala:
        // aoGerarEscala: (Boolean) -> Unit
        composable(
            route = "previa_escala/{escalaId}",
            arguments = listOf(
                navArgument("escalaId") {
                    type = NavType.IntType
                }
            )
        ) { entrada ->
            val escalaId =
                entrada.arguments?.getInt("escalaId") ?: 0

            TelaPreviaEscala(
                escalaId = escalaId,
                resultadoPreparacao = resultadoPreparacao,
                aoVoltar = {
                    navController.popBackStack()
                },
                aoGerarEscala = { inverterDomingos ->
                    navController.navigate(
                        "gerar_escala/$escalaId/$inverterDomingos"
                    )
                }
            )
        }

        // Requer o parâmetro inverterDomingosInicial
        // em TelaGeracaoEscala.
        composable(
            route = "gerar_escala/{escalaId}",
            arguments = listOf(
                navArgument("escalaId") { type = NavType.IntType }
            )
        ) { entrada ->
            val escalaId = entrada.arguments?.getInt("escalaId") ?: 0

            TelaGeracaoEscala(
                escalaId = escalaId,
                aoVoltar = { navController.popBackStack() }
            )
        }

        composable(
            route = "gerar_escala/{escalaId}/{inverterDomingos}",
            arguments = listOf(
                navArgument("escalaId") { type = NavType.IntType },
                navArgument("inverterDomingos") { type = NavType.BoolType }
            )
        ) { entrada ->
            val escalaId = entrada.arguments?.getInt("escalaId") ?: 0
            val inverterDomingos =
                entrada.arguments?.getBoolean("inverterDomingos") ?: false

            TelaGeracaoEscala(
                escalaId = escalaId,
                inverterDomingosInicial = inverterDomingos,
                aoVoltar = { navController.popBackStack() }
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