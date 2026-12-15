package com.kauan.folgaplus.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kauan.folgaplus.FolgaPlusApplication
import com.kauan.folgaplus.data.local.entity.Funcionario
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.FlowRow

private val AzulGrupo = Color(0xFF3478F6)
private val VerdeGrupo = Color(0xFF20B486)
private val CinzaGrupo = Color(0xFF8491A3)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaGruposEscala(
    setorId: Int,
    aoVoltar: () -> Unit
) {
    val context = LocalContext.current
    val application =
        context.applicationContext as FolgaPlusApplication

    val repository = application.container.funcionarioRepository

    val funcionarios by repository
        .listarAtivosPorSetor(setorId)
        .collectAsState(initial = emptyList())

    val coroutineScope = rememberCoroutineScope()

    val grupo1 = funcionarios.filter { it.grupoEscala == 1 }
    val grupo2 = funcionarios.filter { it.grupoEscala == 2 }
    val semGrupo = funcionarios.filter { it.grupoEscala == null }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Organização dos grupos",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = aoVoltar) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            Toast.makeText(
                                context,
                                "Organize os funcionários entre os grupos 1 e 2.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Informações"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            item {
                ResumoDistribuicao(
                    total = funcionarios.size,
                    quantidadeGrupo1 = grupo1.size,
                    quantidadeGrupo2 = grupo2.size,
                    quantidadeSemGrupo = semGrupo.size
                )
            }

            // GRUPO 1
            item {
                CabecalhoGrupo(
                    titulo = "Grupo 1",
                    quantidade = grupo1.size,
                    cor = AzulGrupo
                )
            }

            if (grupo1.isEmpty()) {
                item {
                    GrupoVazio(
                        texto = "Nenhum funcionário neste grupo.",
                        cor = AzulGrupo
                    )
                }
            }

            items(grupo1, key = { it.id }) { funcionario ->
                CardFuncionarioGrupo(
                    funcionario = funcionario,
                    cor = AzulGrupo,
                    aoAlterarGrupo = { novoGrupo ->
                        coroutineScope.launch {
                            repository.atualizar(
                                funcionario.copy(
                                    grupoEscala = novoGrupo
                                )
                            )
                        }
                    }
                )
            }

            // GRUPO 2
            item {
                CabecalhoGrupo(
                    titulo = "Grupo 2",
                    quantidade = grupo2.size,
                    cor = VerdeGrupo
                )
            }

            if (grupo2.isEmpty()) {
                item {
                    GrupoVazio(
                        texto = "Nenhum funcionário neste grupo.",
                        cor = VerdeGrupo
                    )
                }
            }

            items(grupo2, key = { it.id }) { funcionario ->
                CardFuncionarioGrupo(
                    funcionario = funcionario,
                    cor = VerdeGrupo,
                    aoAlterarGrupo = { novoGrupo ->
                        coroutineScope.launch {
                            repository.atualizar(
                                funcionario.copy(
                                    grupoEscala = novoGrupo
                                )
                            )
                        }
                    }
                )
            }

            // SEM GRUPO
            item {
                CabecalhoGrupo(
                    titulo = "Sem grupo",
                    quantidade = semGrupo.size,
                    cor = CinzaGrupo
                )
            }

            if (semGrupo.isEmpty()) {
                item {
                    GrupoVazio(
                        texto = "Não há funcionários sem grupo.",
                        cor = CinzaGrupo
                    )
                }
            }

            items(semGrupo, key = { it.id }) { funcionario ->
                CardFuncionarioGrupo(
                    funcionario = funcionario,
                    cor = CinzaGrupo,
                    aoAlterarGrupo = { novoGrupo ->
                        coroutineScope.launch {
                            repository.atualizar(
                                funcionario.copy(
                                    grupoEscala = novoGrupo
                                )
                            )
                        }
                    }
                )
            }

            item {
                CartaoDica()
            }
        }
    }
}

@Composable
private fun ResumoDistribuicao(
    total: Int,
    quantidadeGrupo1: Int,
    quantidadeGrupo2: Int,
    quantidadeSemGrupo: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                RoundedCornerShape(22.dp)
            ),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {

            // CABEÇALHO
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AzulGrupo.copy(alpha = 0.15f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Groups,
                        contentDescription = null,
                        tint = AzulGrupo,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(25.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Distribuição dos funcionários",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Visão geral da equipe",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // TOTAL
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "TOTAL DE FUNCIONÁRIOS",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = total.toString(),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = if (total == 1) {
                            "1 funcionário"
                        } else {
                            "$total funcionários"
                        },
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 9.dp
                        ),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // BARRA PROPORCIONAL
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant
                    )
            ) {
                if (total > 0) {

                    if (quantidadeGrupo1 > 0) {
                        Box(
                            modifier = Modifier
                                .weight(quantidadeGrupo1.toFloat())
                                .fillMaxHeight()
                                .background(AzulGrupo)
                        )
                    }

                    if (quantidadeGrupo2 > 0) {
                        Box(
                            modifier = Modifier
                                .weight(quantidadeGrupo2.toFloat())
                                .fillMaxHeight()
                                .background(VerdeGrupo)
                        )
                    }

                    if (quantidadeSemGrupo > 0) {
                        Box(
                            modifier = Modifier
                                .weight(quantidadeSemGrupo.toFloat())
                                .fillMaxHeight()
                                .background(CinzaGrupo)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // INDICADORES
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IndicadorGrupo(
                    modifier = Modifier.weight(1f),
                    titulo = "Grupo 1",
                    quantidade = quantidadeGrupo1,
                    cor = AzulGrupo
                )

                IndicadorGrupo(
                    modifier = Modifier.weight(1f),
                    titulo = "Grupo 2",
                    quantidade = quantidadeGrupo2,
                    cor = VerdeGrupo
                )

                IndicadorGrupo(
                    modifier = Modifier.weight(1f),
                    titulo = "Sem grupo",
                    quantidade = quantidadeSemGrupo,
                    cor = CinzaGrupo
                )
            }
        }
    }
}

@Composable
private fun IndicadorGrupo(
    modifier: Modifier = Modifier,
    titulo: String,
    quantidade: Int,
    cor: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = cor.copy(alpha = 0.10f)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 9.dp,
                vertical = 12.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(cor)
                )

                Spacer(modifier = Modifier.width(5.dp))

                Text(
                    text = quantidade.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = titulo,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// CABEÇALHOS COMPACTOS
@Composable
private fun CabecalhoGrupo(
    titulo: String,
    quantidade: Int,
    cor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        cor.copy(alpha = 0.95f),
                        cor.copy(alpha = 0.45f)
                    )
                )
            )
            .padding(
                horizontal = 14.dp,
                vertical = 10.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Groups,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(27.dp)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = titulo,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f)
        )

        Surface(
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.18f)
        ) {
            Text(
                text = "$quantidade ${if (quantidade == 1) "funcionário" else "funcionários"}",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(
                    horizontal = 10.dp,
                    vertical = 6.dp
                ),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun GrupoVazio(
    texto: String,
    cor: Color
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                cor.copy(alpha = 0.2f),
                RoundedCornerShape(18.dp)
            ),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = cor
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = texto,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun CardFuncionarioGrupo(
    funcionario: Funcionario,
    cor: Color,
    aoAlterarGrupo: (Int?) -> Unit
) {
    var menuAberto by remember {
        mutableStateOf(false)
    }

    val turno = identificarTurno(funcionario.horarioEntrada)

    val corTexto = MaterialTheme.colorScheme.onSurface
    val corSecundaria = MaterialTheme.colorScheme.onSurfaceVariant
    val corBorda = MaterialTheme.colorScheme.outlineVariant

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                cor.copy(alpha = 0.22f),
                RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            // IDENTIFICAÇÃO DO FUNCIONÁRIO
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = cor.copy(alpha = 0.13f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = cor,
                        modifier = Modifier
                            .size(50.dp)
                            .padding(11.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = funcionario.nome,
                        color = corTexto,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = funcionario.cargo?.takeIf {
                            it.isNotBlank()
                        } ?: "Cargo não informado",
                        color = corSecundaria,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(color = corBorda.copy(alpha = 0.6f))

            Spacer(modifier = Modifier.height(14.dp))

            // INFORMAÇÕES DO HORÁRIO
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AccessTime,
                    contentDescription = null,
                    tint = cor,
                    modifier = Modifier.size(19.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = turno,
                    color = corTexto,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.width(8.dp))

                val horario = if (
                    !funcionario.horarioEntrada.isNullOrBlank() &&
                    !funcionario.horarioSaida.isNullOrBlank()
                ) {
                    "${funcionario.horarioEntrada} às ${funcionario.horarioSaida}"
                } else {
                    "Horário não informado"
                }

                Text(
                    text = horario,
                    color = corSecundaria,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // FOLGA FIXA E PREFERÊNCIA EXTRA
            val folgaFixa = funcionario.folgaFixa
                ?.takeIf { it.isNotBlank() }

            val folgaExtra = funcionario.preferenciaFolgaExtra
                ?.takeIf { it.isNotBlank() }

            if (folgaFixa != null || folgaExtra != null) {

                Spacer(modifier = Modifier.height(12.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (folgaFixa != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = cor.copy(alpha = 0.11f)
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = 10.dp,
                                    vertical = 7.dp
                                ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = cor,
                                    modifier = Modifier.size(15.dp)
                                )

                                Spacer(modifier = Modifier.width(6.dp))

                                Text(
                                    text = "Fixa: $folgaFixa",
                                    color = corTexto,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    if (folgaExtra != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "Extra: $folgaExtra",
                                modifier = Modifier.padding(
                                    horizontal = 10.dp,
                                    vertical = 7.dp
                                ),
                                color = corTexto,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // BOTÃO ALTERAR GRUPO
            Box {
                OutlinedButton(
                    onClick = {
                        menuAberto = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.5.dp,
                        cor.copy(alpha = 0.8f)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = cor
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "Alterar grupo",
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                DropdownMenu(
                    expanded = menuAberto,
                    onDismissRequest = {
                        menuAberto = false
                    }
                ) {
                    DropdownMenuItem(
                        text = { Text("Grupo 1") },
                        onClick = {
                            menuAberto = false
                            aoAlterarGrupo(1)
                        }
                    )

                    DropdownMenuItem(
                        text = { Text("Grupo 2") },
                        onClick = {
                            menuAberto = false
                            aoAlterarGrupo(2)
                        }
                    )

                    DropdownMenuItem(
                        text = { Text("Sem grupo") },
                        onClick = {
                            menuAberto = false
                            aoAlterarGrupo(null)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CartaoDica() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                AzulGrupo.copy(alpha = 0.35f),
                RoundedCornerShape(22.dp)
            ),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(
            alpha = 0.45f
        )
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Lightbulb,
                contentDescription = null,
                tint = AzulGrupo,
                modifier = Modifier.size(38.dp)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Text(
                text = "Dica: use o botão \"Alterar grupo\" para movimentar um funcionário entre os grupos.",
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

private fun identificarTurno(
    horarioEntrada: String?
): String {
    if (horarioEntrada.isNullOrBlank()) {
        return "Não informado"
    }

    val hora = horarioEntrada
        .substringBefore(":")
        .toIntOrNull()
        ?: return "Não identificado"

    return when (hora) {
        in 5..11 -> "Manhã"
        in 12..17 -> "Tarde"
        in 18..23 -> "Noite"
        in 0..4 -> "Madrugada"
        else -> "Não identificado"
    }
}