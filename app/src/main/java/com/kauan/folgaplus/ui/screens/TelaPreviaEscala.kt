package com.kauan.folgaplus.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kauan.folgaplus.FolgaPlusApplication
import com.kauan.folgaplus.data.local.entity.EscalaFuncionario
import com.kauan.folgaplus.data.util.ResultadoPreparacaoEscala

private val AzulGrupo1 = Color(0xFF1976D2)
private val VerdeGrupo2 = Color(0xFF2E7D32)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaPreviaEscala(
    escalaId: Int,
    resultadoPreparacao: ResultadoPreparacaoEscala?,
    aoVoltar: () -> Unit,
    aoGerarEscala: () -> Unit
) {
    val context = LocalContext.current
    val container =
        (context.applicationContext as FolgaPlusApplication).container

    var funcionarios by remember {
        mutableStateOf<List<EscalaFuncionario>>(emptyList())
    }

    var nomeEscala by remember {
        mutableStateOf("")
    }

    var carregando by remember {
        mutableStateOf(true)
    }

    var erro by remember {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(escalaId, resultadoPreparacao) {
        carregando = true
        erro = null

        try {
            val escala = container.escalaRepository
                .buscarPorId(escalaId)

            if (escala == null) {
                erro = "Escala não encontrada."
            } else {
                nomeEscala = escala.nome

                if (resultadoPreparacao != null) {

                    val preparados = resultadoPreparacao.funcionarios

                    // Busca os funcionários já salvos nesta escala.
                    val existentes = container.escalaFuncionarioRepository
                        .buscarTodosPorEscala(escalaId)

                    val idsExistentes = existentes
                        .map { it.funcionarioId }
                        .toSet()

                    // Identifica somente os funcionários ainda não cadastrados.
                    val novosFuncionarios = preparados
                        .filter {
                            it.funcionario.id !in idsExistentes
                        }
                        .map { preparado ->

                            val funcionario = preparado.funcionario

                            EscalaFuncionario(
                                escalaId = escalaId,
                                funcionarioId = funcionario.id,
                                nome = funcionario.nome,
                                cargo = funcionario.cargo,
                                horarioEntrada = funcionario.horarioEntrada
                                    ?: throw IllegalStateException(
                                        "Horário de entrada não informado para ${funcionario.nome}."
                                    ),
                                horarioSaida = funcionario.horarioSaida
                                    ?: throw IllegalStateException(
                                        "Horário de saída não informado para ${funcionario.nome}."
                                    ),
                                turno = preparado.turno.descricao,
                                grupoEscala = preparado.grupoEscala,
                                folgaFixa = funcionario.folgaFixa,
                                preferenciaFolgaExtra = funcionario.preferenciaFolgaExtra,
                                ativoNaEscala = funcionario.ativo
                            )
                        }

                    // Salva somente os funcionários novos.
                    if (novosFuncionarios.isNotEmpty()) {
                        container.escalaFuncionarioRepository
                            .inserirTodos(novosFuncionarios)
                    }
                }

                // Recupera todos os funcionários diretamente do banco.
                funcionarios = container.escalaFuncionarioRepository
                    .buscarTodosPorEscala(escalaId)
                    .filter { it.ativoNaEscala }
            }
        } catch (e: Exception) {
            erro = "Erro ao carregar a prévia: ${e.message}"
        }

        carregando = false
    }

    val ordemTurnos = listOf(
        "Manhã",
        "Intermediário",
        "Tarde",
        "Noite"
    )

    val turnos = funcionarios
        .groupBy { it.turno }
        .toList()
        .sortedBy { (turno, _) ->
            val posicao = ordemTurnos.indexOf(turno)
            if (posicao == -1) Int.MAX_VALUE else posicao
        }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Prévia da escala",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = aoVoltar) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },

        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                Button(
                    onClick = aoGerarEscala,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        "Gerar Escala",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                horizontal = 16.dp,
                vertical = 12.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(3.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Groups,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(30.dp)
                            )

                            Spacer(Modifier.width(12.dp))

                            Column {
                                Text(
                                    "Distribuição dos funcionários",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    nomeEscala,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        Text(
                            "TOTAL DE FUNCIONÁRIOS",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Text(
                            funcionarios.size.toString(),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (carregando) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (erro != null) {
                item {
                    Text(
                        erro ?: "",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            } else if (funcionarios.isEmpty()) {
                item {
                    Text("Nenhum funcionário ativo encontrado.")
                }
            } else {

                turnos.forEach { (turno, integrantes) ->

                    item {
                        Text(
                            text = "TURNO: $turno",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(
                                top = 8.dp,
                                bottom = 2.dp
                            )
                        )

                        HorizontalDivider()
                    }

                    items(
                        items = integrantes.sortedBy { it.nome },
                        key = { it.id }
                    ) { funcionario ->

                        val grupo = funcionario.grupoEscala ?: 0

                        val corGrupo = when (grupo) {
                            1 -> AzulGrupo1
                            2 -> VerdeGrupo2
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(34.dp)
                                )

                                Spacer(Modifier.width(14.dp))

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        funcionario.nome,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    Text(
                                        "${funcionario.horarioEntrada} às ${funcionario.horarioSaida}",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = corGrupo.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = "Grupo $grupo",
                                        modifier = Modifier.padding(
                                            horizontal = 10.dp,
                                            vertical = 7.dp
                                        ),
                                        color = corGrupo,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}