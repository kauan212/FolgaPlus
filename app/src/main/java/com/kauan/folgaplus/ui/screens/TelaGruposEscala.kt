package com.kauan.folgaplus.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kauan.folgaplus.FolgaPlusApplication
import com.kauan.folgaplus.data.local.entity.Funcionario
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaGruposEscala(
    setorId: Int,
    aoVoltar: () -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as FolgaPlusApplication
    val repository = application.container.funcionarioRepository

    val funcionarios by repository
        .listarAtivosPorSetor(setorId)
        .collectAsState(initial = emptyList())

    val coroutineScope = rememberCoroutineScope()

    val grupo1 = funcionarios.filter { it.grupoEscala == 1 }
    val grupo2 = funcionarios.filter { it.grupoEscala == 2 }
    val semGrupo = funcionarios.filter { it.grupoEscala == null }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Organização dos grupos")
                },
                navigationIcon = {
                    IconButton(onClick = aoVoltar) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                }
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            "Distribuição dos funcionários",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text("Total: ${funcionarios.size} funcionários")
                        Text("Grupo 1: ${grupo1.size}")
                        Text("Grupo 2: ${grupo2.size}")
                        Text("Sem grupo: ${semGrupo.size}")
                    }
                }
            }

            item {
                TituloGrupo(
                    titulo = "GRUPO 1",
                    quantidade = grupo1.size
                )
            }

            if (grupo1.isEmpty()) {
                item {
                    TextoGrupoVazio("Nenhum funcionário neste grupo.")
                }
            }

            items(grupo1, key = { it.id }) { funcionario ->
                CardFuncionarioGrupo(
                    funcionario = funcionario,
                    aoAlterarGrupo = { novoGrupo ->
                        coroutineScope.launch {
                            repository.atualizar(
                                funcionario.copy(grupoEscala = novoGrupo)
                            )
                        }
                    }
                )
            }

            item {
                TituloGrupo(
                    titulo = "GRUPO 2",
                    quantidade = grupo2.size
                )
            }

            if (grupo2.isEmpty()) {
                item {
                    TextoGrupoVazio("Nenhum funcionário neste grupo.")
                }
            }

            items(grupo2, key = { it.id }) { funcionario ->
                CardFuncionarioGrupo(
                    funcionario = funcionario,
                    aoAlterarGrupo = { novoGrupo ->
                        coroutineScope.launch {
                            repository.atualizar(
                                funcionario.copy(grupoEscala = novoGrupo)
                            )
                        }
                    }
                )
            }

            item {
                TituloGrupo(
                    titulo = "SEM GRUPO",
                    quantidade = semGrupo.size
                )
            }

            if (semGrupo.isEmpty()) {
                item {
                    TextoGrupoVazio("Todos os funcionários estão organizados.")
                }
            }

            items(semGrupo, key = { it.id }) { funcionario ->
                CardFuncionarioGrupo(
                    funcionario = funcionario,
                    aoAlterarGrupo = { novoGrupo ->
                        coroutineScope.launch {
                            repository.atualizar(
                                funcionario.copy(grupoEscala = novoGrupo)
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun TituloGrupo(
    titulo: String,
    quantidade: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.secondaryContainer
        ) {
            Text(
                text = quantidade.toString(),
                modifier = Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 5.dp
                ),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun TextoGrupoVazio(texto: String) {
    Text(
        text = texto,
        modifier = Modifier.padding(
            start = 8.dp,
            top = 4.dp,
            bottom = 8.dp
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium
    )
}

@Composable
private fun CardFuncionarioGrupo(
    funcionario: Funcionario,
    aoAlterarGrupo: (Int?) -> Unit
) {
    var menuAberto by remember { mutableStateOf(false) }

    val turno = identificarTurno(funcionario.horarioEntrada)

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Groups,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = funcionario.nome,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    funcionario.cargo?.takeIf { it.isNotBlank() }?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Turno: $turno",
                style = MaterialTheme.typography.bodyMedium
            )

            funcionario.horarioEntrada?.let { entrada ->
                funcionario.horarioSaida?.let { saida ->
                    Text(
                        text = "Horário: $entrada às $saida",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            val folgas = buildList {
                funcionario.folgaFixa
                    ?.takeIf { it.isNotBlank() }
                    ?.let { add("Fixa: $it") }

                funcionario.preferenciaFolgaExtra
                    ?.takeIf { it.isNotBlank() }
                    ?.let { add("Preferência extra: $it") }
            }

            if (folgas.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))

                folgas.forEach {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box {
                OutlinedButton(
                    onClick = { menuAberto = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Alterar grupo")
                }

                DropdownMenu(
                    expanded = menuAberto,
                    onDismissRequest = { menuAberto = false }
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

private fun identificarTurno(horarioEntrada: String?): String {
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