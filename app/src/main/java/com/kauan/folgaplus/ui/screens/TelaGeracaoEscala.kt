package com.kauan.folgaplus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import com.kauan.folgaplus.FolgaPlusApplication
import com.kauan.folgaplus.data.util.GeradorEscala
import com.kauan.folgaplus.data.util.DiaGerado
import com.kauan.folgaplus.data.local.entity.EscalaFuncionario
import java.time.Instant
import java.time.ZoneId
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaGeracaoEscala(
    escalaId: Int,
    inverterDomingosInicial: Boolean? = null,
    aoVoltar: () -> Unit
) {
    val context = LocalContext.current

    val container =
        (context.applicationContext as FolgaPlusApplication).container

    var nomeEscala by remember { mutableStateOf("") }

    var funcionarios by remember {
        mutableStateOf<List<EscalaFuncionario>>(emptyList())
    }

    var diasGerados by remember {
        mutableStateOf<List<DiaGerado>>(emptyList())
    }

    var inverterDomingos by remember(escalaId, inverterDomingosInicial) {
        mutableStateOf<Boolean?>(null)
    }

    var visualizacaoCalendario by remember {
        mutableStateOf(false)
    }

    var mesSelecionado by remember {
        mutableStateOf(YearMonth.now())
    }

    var funcionarioSelecionado by remember {
        mutableStateOf<Int?>(null)
    }

    var dataSelecionada by remember {
        mutableStateOf<LocalDate?>(null)
    }

    var carregando by remember {
        mutableStateOf(true)
    }

    var erro by remember {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(escalaId, inverterDomingos) {
        carregando = true
        erro = null

        try {
            val escala = container.escalaRepository
                .buscarPorId(escalaId)

            if (escala == null) {
                erro = "Escala não encontrada."
            } else {
                nomeEscala = escala.nome

                val escolha = inverterDomingos
                    ?: inverterDomingosInicial
                    ?: escala.inverterDomingos

                if (escala.inverterDomingos != escolha) {
                    container.escalaRepository.atualizar(
                        escala.copy(inverterDomingos = escolha)
                    )
                }

                inverterDomingos = escolha

                funcionarios = container.escalaFuncionarioRepository
                    .buscarTodosPorEscala(escalaId)
                    .filter { it.ativoNaEscala }

                diasGerados = GeradorEscala.gerar(
                    funcionarios = funcionarios,
                    dataInicio = escala.dataInicio,
                    dataFim = escala.dataFim,
                    inverterDomingos = escolha
                )

                if (diasGerados.isNotEmpty()) {
                    mesSelecionado = YearMonth.from(
                        Instant.ofEpochMilli(diasGerados.first().data)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDate()
                    )
                }
            }
        } catch (e: Exception) {
            erro = "Erro ao gerar escala: ${e.message}"
        }

        carregando = false
    }

    val zona = ZoneId.systemDefault()

    val formatadorData = DateTimeFormatter
        .ofPattern("EEEE, dd/MM/yyyy", Locale("pt", "BR"))

    val funcionariosPorId = funcionarios.associateBy { it.id }

    val diasAgrupados = diasGerados
        .groupBy { it.data }
        .toSortedMap()

    val registrosPorFuncionarioEDia = diasGerados.associateBy {
        Pair(
            it.escalaFuncionarioId,
            Instant.ofEpochMilli(it.data)
                .atZone(zona)
                .toLocalDate()
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Escala completa",
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "Visualização dos horários e folgas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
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
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            // SELETOR DE VISUALIZAÇÃO

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Lista", "Quadro Mensal")
                        .forEachIndexed { index, titulo ->

                            val selecionado =
                                visualizacaoCalendario == (index == 1)

                            Button(
                                onClick = {
                                    visualizacaoCalendario = index == 1
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selecionado)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (selecionado)
                                        MaterialTheme.colorScheme.onPrimary
                                    else
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) {
                                Text(titulo)
                            }
                        }
                }
            }

            // CARREGAMENTO

            if (carregando) {

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

            } else if (erro != null) {

                Text(
                    erro ?: "",
                    modifier = Modifier.padding(20.dp),
                    color = MaterialTheme.colorScheme.error
                )

            } else if (diasGerados.isEmpty()) {

                Text(
                    "Nenhum dia foi gerado.",
                    modifier = Modifier.padding(20.dp)
                )

            } else if (!visualizacaoCalendario) {

                // =====================================
                // VISUALIZAÇÃO EM LISTA
                // =====================================

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = 12.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 2.dp
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp)
                            ) {
                                Text(
                                    "ESCALA GERADA",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(Modifier.height(6.dp))

                                Text(
                                    nomeEscala,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(Modifier.height(14.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.CalendarMonth,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )

                                    Spacer(Modifier.width(8.dp))

                                    Text(
                                        "Funcionários participantes",
                                        style = MaterialTheme.typography.bodyMedium
                                    )

                                    Spacer(Modifier.weight(1f))

                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            "${funcionarios.size}",
                                            modifier = Modifier.padding(
                                                horizontal = 12.dp,
                                                vertical = 6.dp
                                            ),
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            "Inverter domingos",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleSmall
                                        )

                                        Spacer(Modifier.height(4.dp))

                                        Text(
                                            "Trocar os domingos de trabalho e folga dos grupos.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Switch(
                                        checked = inverterDomingos ?: false,
                                        onCheckedChange = {
                                            inverterDomingos = it
                                        }
                                    )
                                }
                            }
                        }
                    }

                    diasAgrupados.forEach { (data, registros) ->

                        val dataFormatada = Instant
                            .ofEpochMilli(data)
                            .atZone(zona)
                            .toLocalDate()
                            .format(formatadorData)

                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp, bottom = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Icon(
                                        Icons.Default.CalendarMonth,
                                        contentDescription = null,
                                        modifier = Modifier.padding(9.dp),
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }

                                Spacer(Modifier.width(10.dp))

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        dataFormatada.replaceFirstChar {
                                            it.uppercase()
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        "${registros.size} funcionários",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        items(registros) { registro ->

                            val funcionario =
                                funcionariosPorId[registro.escalaFuncionarioId]

                            if (funcionario != null) {

                                val estaDeFolga =
                                    registro.situacao == "FOLGA"

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ),
                                    elevation = CardDefaults.cardElevation(
                                        defaultElevation = 1.dp
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                funcionario.nome,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )

                                            Spacer(Modifier.height(5.dp))

                                            Text(
                                                "Grupo ${funcionario.grupoEscala ?: "-"}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )

                                            Spacer(Modifier.height(5.dp))

                                            Text(
                                                if (estaDeFolga) {
                                                    registro.tipoFolga ?: "Folga"
                                                } else {
                                                    "${registro.horarioEntrada} às ${registro.horarioSaida}"
                                                },
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        Spacer(Modifier.width(8.dp))

                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (estaDeFolga) {
                                                MaterialTheme.colorScheme.errorContainer
                                            } else {
                                                Color(0xFF16A34A)
                                            }
                                        ) {
                                            Text(
                                                if (estaDeFolga) "FOLGA" else "TRABALHO",
                                                modifier = Modifier.padding(
                                                    horizontal = 12.dp,
                                                    vertical = 8.dp
                                                ),
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (estaDeFolga) {
                                                    MaterialTheme.colorScheme.onErrorContainer
                                                } else {
                                                    Color.White
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(12.dp))
                    }
                }

            } else {

                // =====================================
                // QUADRO MENSAL
                // =====================================

                Column(
                    modifier = Modifier.fillMaxSize()
                ) {

                    // UMA ÚNICA ROLAGEM COMPARTILHADA
                    // ENTRE CABEÇALHO E TODAS AS LINHAS

                    val rolagemHorizontal = rememberScrollState()

                    // CABEÇALHO DO QUADRO

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                nomeEscala,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        mesSelecionado = mesSelecionado.minusMonths(1)
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.ChevronLeft,
                                        contentDescription = "Mês anterior"
                                    )
                                }

                                Text(
                                    mesSelecionado.format(
                                        DateTimeFormatter.ofPattern(
                                            "MMMM 'de' yyyy",
                                            Locale("pt", "BR")
                                        )
                                    ).replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                IconButton(
                                    onClick = {
                                        mesSelecionado = mesSelecionado.plusMonths(1)
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.ChevronRight,
                                        contentDescription = "Próximo mês"
                                    )
                                }
                            }
                        }
                    }

                    // LEGENDA

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .background(
                                        Color(0xFF16A34A),
                                        RoundedCornerShape(3.dp)
                                    )
                            )

                            Spacer(Modifier.width(5.dp))

                            Text(
                                "Trabalho",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .background(
                                        Color(0xFFDC2626),
                                        RoundedCornerShape(3.dp)
                                    )
                            )

                            Spacer(Modifier.width(5.dp))

                            Text(
                                "Folga",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    // CABEÇALHO DOS DIAS
                    // FUNCIONÁRIO FICA FIXO

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(120.dp)
                                .height(58.dp)
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    RoundedCornerShape(topStart = 10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "FUNCIONÁRIO",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rolagemHorizontal)
                        ) {
                            repeat(mesSelecionado.lengthOfMonth()) { indice ->

                                val dia = mesSelecionado.atDay(indice + 1)

                                Column(
                                    modifier = Modifier
                                        .width(76.dp)
                                        .height(58.dp)
                                        .padding(start = 2.dp)
                                        .background(
                                            MaterialTheme.colorScheme.surfaceVariant,
                                            RoundedCornerShape(8.dp)
                                        ),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        dia.dayOfWeek.getDisplayName(
                                            java.time.format.TextStyle.SHORT,
                                            Locale("pt", "BR")
                                        ).replaceFirstChar { it.uppercase() },
                                        style = MaterialTheme.typography.labelSmall
                                    )

                                    Text(
                                        "${dia.dayOfMonth}",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    // LINHAS DOS FUNCIONÁRIOS

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 0.dp,
                            end = 8.dp,
                            top = 4.dp,
                            bottom = 20.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(
                            items = funcionarios,
                            key = { it.id }
                        ) { funcionario ->

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(66.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                // NOME FIXO

                                Column(
                                    modifier = Modifier
                                        .width(120.dp)
                                        .fillMaxHeight()
                                        .background(
                                            MaterialTheme.colorScheme.surface,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(horizontal = 8.dp),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        funcionario.nome,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2
                                    )

                                    Text(
                                        "Grupo ${funcionario.grupoEscala ?: "-"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                // DIAS COM ROLAGEM COMPARTILHADA

                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .horizontalScroll(rolagemHorizontal)
                                ) {
                                    repeat(mesSelecionado.lengthOfMonth()) { indice ->

                                        val data = mesSelecionado.atDay(indice + 1)

                                        val registro =
                                            registrosPorFuncionarioEDia[
                                                Pair(funcionario.id, data)
                                            ]

                                        val estaDeFolga =
                                            registro?.situacao == "FOLGA"

                                        val corFundo = when {
                                            registro == null ->
                                                MaterialTheme.colorScheme.surfaceVariant

                                            estaDeFolga ->
                                                Color(0xFFDC2626)

                                            else ->
                                                Color(0xFF16A34A)
                                        }

                                        val corTexto = when {
                                            registro == null ->
                                                MaterialTheme.colorScheme.onSurfaceVariant

                                            else -> Color.White
                                        }

                                        Column(
                                            modifier = Modifier
                                                .width(76.dp)
                                                .fillMaxHeight()
                                                .padding(
                                                    start = 2.dp,
                                                    top = 3.dp,
                                                    bottom = 3.dp
                                                )
                                                .background(
                                                    corFundo,
                                                    RoundedCornerShape(7.dp)
                                                )
                                                .clickable(
                                                    enabled = registro != null
                                                ) {
                                                    funcionarioSelecionado = funcionario.id
                                                    dataSelecionada = data
                                                }
                                                .padding(3.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            if (registro != null) {

                                                Text(
                                                    if (estaDeFolga) {
                                                        "FOLGA"
                                                    } else {
                                                        "TRABALHO"
                                                    },
                                                    color = corTexto,
                                                    fontWeight = FontWeight.Bold,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    textAlign = TextAlign.Center
                                                )

                                                if (!estaDeFolga) {
                                                    Text(
                                                        registro.horarioEntrada ?: "",
                                                        color = corTexto,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        textAlign = TextAlign.Center
                                                    )

                                                    Text(
                                                        registro.horarioSaida ?: "",
                                                        color = corTexto,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            } else {
                                                Text(
                                                    "-",
                                                    color = corTexto,
                                                    style = MaterialTheme.typography.labelSmall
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
        }
    }

    // =====================================
    // DETALHES DA CÉLULA SELECIONADA
    // =====================================

    val registroSelecionado = if (
        funcionarioSelecionado != null && dataSelecionada != null
    ) {
        registrosPorFuncionarioEDia[
            Pair(funcionarioSelecionado!!, dataSelecionada!!)
        ]
    } else {
        null
    }

    if (registroSelecionado != null) {

        val funcionario =
            funcionariosPorId[registroSelecionado.escalaFuncionarioId]

        val estaDeFolga =
            registroSelecionado.situacao == "FOLGA"

        AlertDialog(
            onDismissRequest = {
                funcionarioSelecionado = null
                dataSelecionada = null
            },
            title = {
                Text(
                    funcionario?.nome ?: "Funcionário",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        dataSelecionada?.format(
                            DateTimeFormatter.ofPattern(
                                "dd/MM/yyyy",
                                Locale("pt", "BR")
                            )
                        ) ?: ""
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Grupo ${funcionario?.grupoEscala ?: "-"}"
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        if (estaDeFolga) {
                            registroSelecionado.tipoFolga ?: "Folga"
                        } else {
                            "Horário: ${registroSelecionado.horarioEntrada} às ${registroSelecionado.horarioSaida}"
                        },
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(Modifier.height(12.dp))

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (estaDeFolga) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            Color(0xFF16A34A)
                        }
                    ) {
                        Text(
                            if (estaDeFolga) "FOLGA" else "TRABALHO",
                            modifier = Modifier.padding(
                                horizontal = 14.dp,
                                vertical = 8.dp
                            ),
                            color = if (estaDeFolga) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                Color.White
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        funcionarioSelecionado = null
                        dataSelecionada = null
                    }
                ) {
                    Text("Fechar")
                }
            }
        )
    }
}