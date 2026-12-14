package com.kauan.folgaplus.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kauan.folgaplus.FolgaPlusApplication
import com.kauan.folgaplus.data.local.entity.Funcionario
import com.kauan.folgaplus.data.local.entity.Setor
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaFuncionarios(
    setorId: Int,
    aoVoltar: () -> Unit,
    aoCadastrar: () -> Unit,
    aoEditar: (Int) -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as FolgaPlusApplication

    val funcionarioFlow = remember(setorId) {
        application.container.funcionarioRepository.listarPorSetor(setorId)
    }

    val funcionarios by funcionarioFlow.collectAsState(initial = emptyList())

    var setor by remember { mutableStateOf<Setor?>(null) }
    var busca by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf("Todos") }

    val scope = rememberCoroutineScope()

    LaunchedEffect(setorId) {
        setor = application.container.setorRepository.buscarPorId(setorId)
    }

    val funcionariosFiltrados = funcionarios.filter { funcionario ->
        val correspondeBusca = funcionario.nome.contains(busca, ignoreCase = true)

        val correspondeFiltro = when (filtro) {
            "Ativos" -> funcionario.ativo
            "Inativos" -> !funcionario.ativo
            else -> true
        }

        correspondeBusca && correspondeFiltro
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Funcionários",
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
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = aoCadastrar,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    Icons.Default.PersonAdd,
                    contentDescription = "Cadastrar funcionário"
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {

            Text(
                text = setor?.nome ?: "Carregando setor...",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "${funcionarios.count { it.ativo }} funcionários ativos",
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f)
            )

            Spacer(modifier = Modifier.height(18.dp))

            OutlinedTextField(
                value = busca,
                onValueChange = { busca = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Pesquisar funcionário") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (busca.isNotEmpty()) {
                        IconButton(onClick = { busca = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Limpar")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Todos", "Ativos", "Inativos").forEach { opcao ->
                    FilterChip(
                        selected = filtro == opcao,
                        onClick = { filtro = opcao },
                        label = { Text(opcao) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (funcionariosFiltrados.isEmpty()) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.PeopleOutline,
                            contentDescription = null,
                            modifier = Modifier.size(42.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Nenhum funcionário encontrado",
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Cadastre um funcionário ou altere os filtros.",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                        )
                    }
                }

            } else {

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(
                        items = funcionariosFiltrados,
                        key = { it.id }
                    ) { funcionario ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 2.dp
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(34.dp)
                                )

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = funcionario.nome,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    funcionario.cargo?.takeIf { it.isNotBlank() }?.let {
                                        Text(
                                            text = it,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                    }

                                    if (
                                        funcionario.horarioEntrada != null ||
                                        funcionario.horarioSaida != null
                                    ) {
                                        Text(
                                            text = "${funcionario.horarioEntrada ?: "--:--"} às ${funcionario.horarioSaida ?: "--:--"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                    }
                                }

                                Column(
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(
                                        text = if (funcionario.ativo) "Ativo" else "Inativo",
                                        color = if (funcionario.ativo)
                                            MaterialTheme.colorScheme.secondary
                                        else
                                            MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )

                                    IconButton(
                                        onClick = {
                                            aoEditar(funcionario.id)
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Editar funcionário",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    TextButton(
                                        onClick = {
                                            scope.launch {
                                                application.container.funcionarioRepository
                                                    .atualizar(
                                                        funcionario.copy(
                                                            ativo = !funcionario.ativo
                                                        )
                                                    )
                                            }
                                        }
                                    ) {
                                        Text(
                                            if (funcionario.ativo) "Inativar" else "Reativar"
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