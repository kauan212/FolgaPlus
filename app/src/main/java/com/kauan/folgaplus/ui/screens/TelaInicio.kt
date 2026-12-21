package com.kauan.folgaplus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.kauan.folgaplus.FolgaPlusApplication

private val AzulFolga = Color(0xFF3478F6)
private val AzulMarinhoFolga = Color(0xFF14243A)
private val VerdeFolga = Color(0xFF20B486)
private val CinzaFolga = Color(0xFF8491A3)

@Composable
fun TelaInicio(
    aoAbrirFuncionarios: () -> Unit,
    aoAbrirEscalas: () -> Unit
) {

    val context = LocalContext.current
    val application = context.applicationContext as FolgaPlusApplication
    val container = application.container

    val empresasFlow = remember {
        container.empresaRepository.listarTodas()
    }

    val lojasFlow = remember {
        container.lojaRepository.listarTodas()
    }

    val setoresFlow = remember {
        container.setorRepository.listarTodos()
    }

    val funcionariosFlow = remember {
        container.funcionarioRepository.listarTodos()
    }

    val escalasFlow = remember {
        container.escalaRepository.listarTodas()
    }

    val empresas by empresasFlow.collectAsState(initial = emptyList())
    val lojas by lojasFlow.collectAsState(initial = emptyList())
    val setores by setoresFlow.collectAsState(initial = emptyList())
    val funcionarios by funcionariosFlow.collectAsState(initial = emptyList())
    val escalas by escalasFlow.collectAsState(initial = emptyList())

    val totalEmpresas = empresas.count { it.ativa }
    val totalLojas = lojas.count { it.ativa }
    val totalSetores = setores.count { it.ativo }
    val totalFuncionarios = funcionarios.count { it.ativo }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = {
                        Icon(Icons.Default.Home, contentDescription = "Início")
                    },
                    label = { Text("Início") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = aoAbrirEscalas,
                    icon = {
                        Icon(
                            Icons.Default.CalendarMonth,
                            contentDescription = "Escalas"
                        )
                    },
                    label = { Text("Escalas") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {},
                    icon = {
                        Icon(Icons.Default.MoreHoriz, contentDescription = "Mais")
                    },
                    label = { Text("Mais") }
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {

            Spacer(modifier = Modifier.height(22.dp))

            // Cabeçalho
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column {
                    Text(
                        text = "Olá!",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f)
                    )

                    Text(
                        text = "Bem-vindo ao Folga+",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Configurações",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Visão geral com dados reais
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = AzulMarinhoFolga
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {

                    Text(
                        text = "VISÃO GERAL",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {

                        ResumoItem(
                            icone = Icons.Default.Groups,
                            quantidade = totalFuncionarios.toString(),
                            descricao = "Funcionários"
                        )

                        ResumoItem(
                            icone = Icons.Default.Business,
                            quantidade = totalEmpresas.toString(),
                            descricao = "Empresas"
                        )

                        ResumoItem(
                            icone = Icons.Default.Store,
                            quantidade = totalLojas.toString(),
                            descricao = "Lojas"
                        )

                        ResumoItem(
                            icone = Icons.Default.Category,
                            quantidade = totalSetores.toString(),
                            descricao = "Setores"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Acessos rápidos
            Text(
                text = "Acessos rápidos",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AtalhoCard(
                        modifier = Modifier.weight(1f),
                        icone = Icons.Default.Groups,
                        titulo = "Funcionários",
                        descricao = "Gerenciar equipe",
                        cor = AzulFolga,
                        aoClicar = aoAbrirFuncionarios
                    )

                    AtalhoCard(
                        modifier = Modifier.weight(1f),
                        icone = Icons.Default.CalendarMonth,
                        titulo = "Escalas",
                        descricao = "Criar e consultar",
                        cor = VerdeFolga,
                        aoClicar = aoAbrirEscalas
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AtalhoCard(
                        modifier = Modifier.weight(1f),
                        icone = Icons.Default.Business,
                        titulo = "Empresas",
                        descricao = "Gerenciar empresas",
                        cor = Color(0xFF8B63D9)
                    )

                    AtalhoCard(
                        modifier = Modifier.weight(1f),
                        icone = Icons.Default.Store,
                        titulo = "Lojas",
                        descricao = "Gerenciar lojas",
                        cor = Color(0xFFE49A36)
                    )
                }

                AtalhoCard(
                    modifier = Modifier.fillMaxWidth(),
                    icone = Icons.Default.Category,
                    titulo = "Setores",
                    descricao = "Organizar setores da loja",
                    cor = Color(0xFF269FA5)
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Escalas recentes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Escalas recentes",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                TextButton(onClick = aoAbrirEscalas) {
                    Text(
                        text = "Ver todas",
                        color = AzulFolga
                    )
                }
            }

            if (escalas.isEmpty()) {

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = CinzaFolga,
                            modifier = Modifier.size(42.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Nenhuma escala criada",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Suas escalas aparecerão aqui.",
                            fontSize = 14.sp,
                            color = CinzaFolga
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = aoAbrirEscalas,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AzulFolga
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {

                            Icon(
                                Icons.Default.Add,
                                contentDescription = null
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text("Criar primeira escala")
                        }
                    }
                }

            } else {

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(bottom = 24.dp)
                ) {

                    escalas.take(3).forEach { escala ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { aoAbrirEscalas },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = AzulFolga,
                                    modifier = Modifier.size(32.dp)
                                )

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    Text(
                                        text = escala.nome,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Text(
                                        text = escala.modelo,
                                        fontSize = 13.sp,
                                        color = CinzaFolga
                                    )
                                }

                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = CinzaFolga
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResumoItem(
    icone: androidx.compose.ui.graphics.vector.ImageVector,
    quantidade: String,
    descricao: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Icon(
            imageVector = icone,
            contentDescription = null,
            tint = VerdeFolga,
            modifier = Modifier.size(23.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = quantidade,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Text(
            text = descricao,
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.75f)
        )
    }
}

@Composable
private fun AtalhoCard(
    modifier: Modifier = Modifier,
    icone: androidx.compose.ui.graphics.vector.ImageVector,
    titulo: String,
    descricao: String,
    cor: Color,
    aoClicar: () -> Unit = {}
) {
    Card(
        modifier = modifier
            .height(125.dp)
            .clickable { aoClicar() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {

            Icon(
                imageVector = icone,
                contentDescription = null,
                tint = cor,
                modifier = Modifier.size(27.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = titulo,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = descricao,
                fontSize = 11.sp,
                color = CinzaFolga
            )
        }
    }
}