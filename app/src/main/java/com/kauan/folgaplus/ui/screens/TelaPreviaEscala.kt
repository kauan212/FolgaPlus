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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kauan.folgaplus.FolgaPlusApplication
import com.kauan.folgaplus.data.local.entity.EscalaFuncionario
import com.kauan.folgaplus.data.util.GeradorEscala
import com.kauan.folgaplus.data.util.ResultadoPreparacaoEscala
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

private val AzulGrupo1 = Color(0xFF1976D2)
private val VerdeGrupo2 = Color(0xFF2E7D32)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaPreviaEscala(
    escalaId: Int,
    resultadoPreparacao: ResultadoPreparacaoEscala?,
    aoVoltar: () -> Unit,
    aoGerarEscala: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val container =
        (context.applicationContext as FolgaPlusApplication).container

    val escopo = rememberCoroutineScope()

    var funcionarios by remember(escalaId) {
        mutableStateOf<List<EscalaFuncionario>>(emptyList())
    }
    var nomeEscala by remember(escalaId) { mutableStateOf("") }
    var carregando by remember(escalaId) { mutableStateOf(true) }
    var erro by remember(escalaId) { mutableStateOf<String?>(null) }
    var mostrarAjustes by remember(escalaId) { mutableStateOf(false) }
    var inverterDomingos by remember(escalaId) { mutableStateOf(false) }

    LaunchedEffect(escalaId, resultadoPreparacao) {
        carregando = true
        erro = null

        try {
            val escala = container.escalaRepository.buscarPorId(escalaId)

            if (escala == null) {
                erro = "Escala não encontrada."
            } else {
                nomeEscala = escala.nome
                inverterDomingos = escala.inverterDomingos

                if (resultadoPreparacao != null) {
                    val existentes = container.escalaFuncionarioRepository
                        .buscarTodosPorEscala(escalaId)

                    val idsExistentes = existentes.map { it.funcionarioId }.toSet()

                    val novosFuncionarios = resultadoPreparacao.funcionarios
                        .filter { it.funcionario.id !in idsExistentes }
                        .map { preparado ->
                            val funcionario = preparado.funcionario

                            EscalaFuncionario(
                                escalaId = escalaId,
                                funcionarioId = funcionario.id,
                                nome = funcionario.nome,
                                cargo = funcionario.cargo,
                                horarioEntrada = funcionario.horarioEntrada
                                    ?: error("Horário de entrada não informado para ${funcionario.nome}."),
                                horarioSaida = funcionario.horarioSaida
                                    ?: error("Horário de saída não informado para ${funcionario.nome}."),
                                turno = preparado.turno.descricao,
                                grupoEscala = preparado.grupoEscala,
                                folgaFixa = funcionario.folgaFixa,
                                preferenciaFolgaExtra = funcionario.preferenciaFolgaExtra,
                                ativoNaEscala = funcionario.ativo
                            )
                        }

                    if (novosFuncionarios.isNotEmpty()) {
                        container.escalaFuncionarioRepository
                            .inserirTodos(novosFuncionarios)
                    }
                }

                funcionarios = container.escalaFuncionarioRepository
                    .buscarTodosPorEscala(escalaId)
                    .filter { it.ativoNaEscala }
            }
        } catch (e: Exception) {
            erro = "Erro ao carregar a prévia: ${e.message}"
        } finally {
            carregando = false
        }
    }

    val ordemTurnos = listOf("Manhã", "Intermediário", "Tarde", "Noite")
    val turnos = funcionarios.groupBy { it.turno }.toList()
        .sortedBy { (turno, _) ->
            val posicao = ordemTurnos.indexOf(turno)
            if (posicao == -1) Int.MAX_VALUE else posicao
        }

    if (mostrarAjustes) {
        DialogoAjustesEscala(
            escalaId = escalaId,
            funcionarios = funcionarios,
            inverterDomingos = inverterDomingos,
            aoFechar = { mostrarAjustes = false }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text("Prévia da escala", fontWeight = FontWeight.Bold)
                },
                navigationIcon = {
                    IconButton(onClick = aoVoltar) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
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
                    onClick = { aoGerarEscala(inverterDomingos) },
                    enabled = !carregando && erro == null && funcionarios.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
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
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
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
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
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

            item {
                ResumoDomingos(
                    escalaId = escalaId,
                    funcionarios = funcionarios,
                    inverterDomingos = inverterDomingos
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Inverter domingos", fontWeight = FontWeight.Bold)
                            Text(
                                if (inverterDomingos) {
                                    "Rodízio invertido entre os grupos."
                                } else {
                                    "Rodízio na ordem padrão."
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Switch(
                            checked = inverterDomingos,
                            enabled = !carregando && erro == null,
                            onCheckedChange = { novoValor ->
                                inverterDomingos = novoValor
                                escopo.launch {
                                    try {
                                        val escala = container.escalaRepository.buscarPorId(escalaId)
                                            ?: error("Escala não encontrada.")
                                        container.escalaRepository.atualizar(
                                            escala.copy(inverterDomingos = novoValor)
                                        )
                                    } catch (e: Exception) {
                                        erro = "Não foi possível salvar a inversão: ${e.message}"
                                    }
                                }
                            }
                        )
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = { mostrarAjustes = true },
                    enabled = !carregando && erro == null && funcionarios.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Entender os ajustes")
                }
            }

            when {
                carregando -> item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                erro != null -> item {
                    Text(erro.orEmpty(), color = MaterialTheme.colorScheme.error)
                }

                funcionarios.isEmpty() -> item {
                    Text("Nenhum funcionário ativo encontrado.")
                }

                else -> turnos.forEach { (turno, integrantes) ->
                    item {
                        Text(
                            text = "TURNO: $turno",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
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
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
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
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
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

@Composable
private fun DialogoAjustesEscala(
    escalaId: Int,
    funcionarios: List<EscalaFuncionario>,
    inverterDomingos: Boolean,
    aoFechar: () -> Unit
) {
    val context = LocalContext.current
    val container =
        (context.applicationContext as FolgaPlusApplication).container

    var carregando by remember(escalaId, funcionarios, inverterDomingos) {
        mutableStateOf(true)
    }
    var erro by remember(escalaId, funcionarios, inverterDomingos) {
        mutableStateOf<String?>(null)
    }
    var linhas by remember(escalaId, funcionarios, inverterDomingos) {
        mutableStateOf<List<Pair<String, List<Pair<String, String>>>>>(emptyList())
    }

    val formatoData = remember {
        DateTimeFormatter.ofPattern("dd/MM (EEEE)", Locale("pt", "BR"))
    }

    LaunchedEffect(escalaId, funcionarios, inverterDomingos) {
        carregando = true
        erro = null

        try {
            val escala = container.escalaRepository.buscarPorId(escalaId)
                ?: error("Escala não encontrada.")

            val dias = GeradorEscala.gerar(
                funcionarios,
                escala.dataInicio,
                escala.dataFim,
                inverterDomingos
            )

            linhas = funcionarios.filter { it.ativoNaEscala }
                .sortedBy { it.nome }
                .map { funcionario ->
                    val folgas = dias.filter {
                        it.escalaFuncionarioId == funcionario.id &&
                                it.situacao == "FOLGA"
                    }.sortedBy { it.data }.map { dia ->
                        val data = Instant.ofEpochMilli(dia.data)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                            .format(formatoData)

                        val motivo = when (dia.tipoFolga) {
                            "DOMINGO" -> "Rodízio de domingo do grupo"
                            "FIXA" -> "Folga fixa cadastrada"
                            "EXTRA" -> "Preferência de folga extra"
                            "BASE" -> "Dia-base escolhido pelo sistema"
                            else -> "Folga prevista pelo gerador"
                        }

                        data to motivo
                    }
                    funcionario.nome to folgas
                }
        } catch (e: Exception) {
            erro = "Erro ao calcular: ${e.message}"
        } finally {
            carregando = false
        }
    }

    AlertDialog(
        onDismissRequest = aoFechar,
        title = {
            Text("Folgas por funcionário", fontWeight = FontWeight.Bold)
        },
        text = {
            Column {
                Text(
                    if (inverterDomingos) "Domingos invertidos."
                    else "Domingos na ordem padrão.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))

                when {
                    carregando -> Box(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }

                    erro != null -> Text(
                        erro.orEmpty(),
                        color = MaterialTheme.colorScheme.error
                    )

                    linhas.isEmpty() -> Text("Nenhum funcionário ativo.")

                    else -> LazyColumn(
                        modifier = Modifier.heightIn(max = 440.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(linhas) { (nome, folgas) ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        nome,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(10.dp))

                                    if (folgas.isEmpty()) {
                                        Text("Sem folgas no período.")
                                    } else {
                                        folgas.forEachIndexed { index, (data, motivo) ->
                                            if (index > 0) {
                                                Spacer(Modifier.height(8.dp))
                                                HorizontalDivider()
                                                Spacer(Modifier.height(8.dp))
                                            }
                                            Text(
                                                data,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                motivo,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = aoFechar) { Text("Fechar") }
        }
    )
}

@Composable
private fun ResumoDomingos(
    escalaId: Int,
    funcionarios: List<EscalaFuncionario>,
    inverterDomingos: Boolean
) {
    val context = LocalContext.current
    val container =
        (context.applicationContext as FolgaPlusApplication).container

    var expandido by remember(escalaId) { mutableStateOf(false) }
    var domingos by remember(escalaId, funcionarios, inverterDomingos) {
        mutableStateOf<List<Pair<String, Set<Int>>>?>(null)
    }
    var erro by remember(escalaId, funcionarios, inverterDomingos) {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(escalaId, funcionarios, inverterDomingos) {
        if (funcionarios.isEmpty()) {
            domingos = emptyList()
            return@LaunchedEffect
        }

        try {
            val escala = container.escalaRepository.buscarPorId(escalaId)
                ?: error("Escala não encontrada.")

            val dias = GeradorEscala.gerar(
                funcionarios,
                escala.dataInicio,
                escala.dataFim,
                inverterDomingos
            )

            val porId = funcionarios.associateBy { it.id }
            val formato = DateTimeFormatter.ofPattern(
                "dd/MM", Locale("pt", "BR")
            )

            domingos = dias.groupBy {
                Instant.ofEpochMilli(it.data)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
            }.filterKeys {
                it.dayOfWeek == java.time.DayOfWeek.SUNDAY
            }.toSortedMap().map { (data, registros) ->
                val gruposEmFolga = registros
                    .filter { it.situacao == "FOLGA" }
                    .mapNotNull { porId[it.escalaFuncionarioId]?.grupoEscala }
                    .toSet()

                data.format(formato) to gruposEmFolga
            }
        } catch (e: Exception) {
            erro = "Não foi possível consultar os domingos: ${e.message}"
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp, MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column {
            androidx.compose.material3.TextButton(
                onClick = { expandido = !expandido },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Domingos do período",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        if (expandido) "Toque para recolher"
                        else "Toque para ver a divisão dos grupos",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Text(
                    if (expandido) "▴" else "▾",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleLarge
                )
            }

            if (expandido) {
                Column(
                    modifier = Modifier.padding(
                        start = 16.dp, end = 16.dp, bottom = 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider()

                    when {
                        erro != null -> Text(
                            erro.orEmpty(),
                            color = MaterialTheme.colorScheme.error
                        )
                        domingos == null -> CircularProgressIndicator()
                        domingos.orEmpty().isEmpty() ->
                            Text("Nenhum domingo no período.")
                        else -> domingos.orEmpty().forEach { (data, folgas) ->
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    "Domingo · $data",
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (folgas == setOf(1) || folgas == setOf(2)) {
                                    for (grupo in 1..2) {
                                        val emFolga = grupo in folgas
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Grupo $grupo")
                                            Surface(
                                                shape = RoundedCornerShape(20.dp),
                                                color = if (emFolga)
                                                    MaterialTheme.colorScheme.secondaryContainer
                                                else MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    if (emFolga) "Folga" else "Trabalha",
                                                    modifier = Modifier.padding(
                                                        horizontal = 12.dp, vertical = 4.dp
                                                    ),
                                                    color = if (emFolga)
                                                        MaterialTheme.colorScheme.onSecondaryContainer
                                                    else MaterialTheme.colorScheme.onPrimaryContainer,
                                                    style = MaterialTheme.typography.labelMedium
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Text(
                                        "Confira a distribuição dos grupos.",
                                        color = MaterialTheme.colorScheme.error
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