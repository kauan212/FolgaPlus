package com.kauan.folgaplus.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import com.kauan.folgaplus.FolgaPlusApplication
import com.kauan.folgaplus.data.local.entity.Funcionario
import kotlinx.coroutines.launch

private fun formatarHorarioEdicao(
    valor: TextFieldValue
): TextFieldValue {

    val numerosAntesDoCursor = valor.text
        .take(valor.selection.start)
        .count { it.isDigit() }

    val numeros = valor.text
        .filter { it.isDigit() }
        .take(4)

    val horario = when {
        numeros.length <= 2 -> numeros
        else -> "${numeros.substring(0, 2)}:${numeros.substring(2)}"
    }

    val novaPosicao = (
            numerosAntesDoCursor +
                    if (numeros.length > 2 && numerosAntesDoCursor >= 2) 1 else 0
            ).coerceAtMost(horario.length)

    return TextFieldValue(
        text = horario,
        selection = TextRange(novaPosicao)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelaEdicaoFuncionario(
    funcionarioId: Int,
    aoVoltar: () -> Unit,
    aoSalvar: () -> Unit
) {
    val context = LocalContext.current
    val application =
        context.applicationContext as FolgaPlusApplication
    val scope = rememberCoroutineScope()

    var funcionarioOriginal by remember {
        mutableStateOf<Funcionario?>(null)
    }

    var nome by remember { mutableStateOf("") }
    var cargo by remember { mutableStateOf("") }

    var grupoEscala by remember {
        mutableStateOf<Int?>(null)
    }

    var folgaFixa by remember { mutableStateOf("") }
    var preferenciaFolgaExtra by remember { mutableStateOf("") }

    var menuGrupoAberto by remember { mutableStateOf(false) }
    var menuFolgaFixaAberto by remember { mutableStateOf(false) }
    var menuFolgaExtraAberto by remember { mutableStateOf(false) }

    val diasSemana = listOf(
        "Segunda-feira",
        "Terça-feira",
        "Quarta-feira",
        "Quinta-feira",
        "Sexta-feira",
        "Sábado",
        "Domingo"
    )

    var horarioEntrada by remember {
        mutableStateOf(TextFieldValue(""))
    }

    var horarioSaida by remember {
        mutableStateOf(TextFieldValue(""))
    }

    var erroNome by remember { mutableStateOf(false) }
    var carregando by remember { mutableStateOf(true) }
    var salvando by remember { mutableStateOf(false) }

    LaunchedEffect(funcionarioId) {
        try {
            val funcionario = application.container
                .funcionarioRepository
                .buscarPorId(funcionarioId)

            funcionarioOriginal = funcionario

            if (funcionario != null) {
                nome = funcionario.nome
                cargo = funcionario.cargo.orEmpty()

                grupoEscala = funcionario.grupoEscala
                folgaFixa = funcionario.folgaFixa.orEmpty()
                preferenciaFolgaExtra =
                    funcionario.preferenciaFolgaExtra.orEmpty()

                horarioEntrada = TextFieldValue(
                    funcionario.horarioEntrada.orEmpty()
                )

                horarioSaida = TextFieldValue(
                    funcionario.horarioSaida.orEmpty()
                )
            } else {
                Toast.makeText(
                    context,
                    "Funcionário não encontrado.",
                    Toast.LENGTH_LONG
                ).show()

                aoVoltar()
            }
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Erro ao carregar funcionário.",
                Toast.LENGTH_LONG
            ).show()

            aoVoltar()
        } finally {
            carregando = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Editar funcionário",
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
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->

        if (carregando) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Text(
                    text = "Dados do funcionário",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Altere as informações do funcionário cadastrado.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(
                        alpha = 0.7f
                    )
                )

                OutlinedTextField(
                    value = nome,
                    onValueChange = {
                        nome = it
                        erroNome = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nome completo *") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null
                        )
                    },
                    singleLine = true,
                    isError = erroNome,
                    supportingText = {
                        if (erroNome) {
                            Text("Informe o nome do funcionário.")
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words
                    ),
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = cargo,
                    onValueChange = { cargo = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Cargo") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words
                    ),
                    shape = RoundedCornerShape(14.dp)
                )

                Text(
                    text = "Horário de trabalho",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    OutlinedTextField(
                        value = horarioEntrada,
                        onValueChange = {
                            horarioEntrada = formatarHorarioEdicao(it)
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        modifier = Modifier.weight(1f),
                        label = { Text("Entrada") },
                        placeholder = { Text("06:00") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )

                    OutlinedTextField(
                        value = horarioSaida,
                        onValueChange = {
                            horarioSaida = formatarHorarioEdicao(it)
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        modifier = Modifier.weight(1f),
                        label = { Text("Saída") },
                        placeholder = { Text("15:00") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                Text(
                    text = "Configuração da escala 5x2",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                // GRUPO DE ESCALA
                ExposedDropdownMenuBox(
                    expanded = menuGrupoAberto,
                    onExpandedChange = {
                        menuGrupoAberto = !menuGrupoAberto
                    }
                ) {
                    OutlinedTextField(
                        value = grupoEscala?.let {
                            "Grupo $it"
                        } ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Grupo de escala") },
                        placeholder = { Text("Selecione o grupo") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(
                                expanded = menuGrupoAberto
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    ExposedDropdownMenu(
                        expanded = menuGrupoAberto,
                        onDismissRequest = {
                            menuGrupoAberto = false
                        }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Não definido") },
                            onClick = {
                                grupoEscala = null
                                menuGrupoAberto = false
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Grupo 1") },
                            onClick = {
                                grupoEscala = 1
                                menuGrupoAberto = false
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Grupo 2") },
                            onClick = {
                                grupoEscala = 2
                                menuGrupoAberto = false
                            }
                        )
                    }
                }

                // FOLGA FIXA
                ExposedDropdownMenuBox(
                    expanded = menuFolgaFixaAberto,
                    onExpandedChange = {
                        menuFolgaFixaAberto = !menuFolgaFixaAberto
                    }
                ) {
                    OutlinedTextField(
                        value = folgaFixa,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Folga fixa") },
                        placeholder = { Text("Selecione o dia") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(
                                expanded = menuFolgaFixaAberto
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    ExposedDropdownMenu(
                        expanded = menuFolgaFixaAberto,
                        onDismissRequest = {
                            menuFolgaFixaAberto = false
                        }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Não definido") },
                            onClick = {
                                folgaFixa = ""
                                menuFolgaFixaAberto = false
                            }
                        )

                        diasSemana.forEach { dia ->
                            DropdownMenuItem(
                                text = { Text(dia) },
                                onClick = {
                                    folgaFixa = dia
                                    menuFolgaFixaAberto = false
                                }
                            )
                        }
                    }
                }

                // PREFERÊNCIA DE FOLGA EXTRA
                ExposedDropdownMenuBox(
                    expanded = menuFolgaExtraAberto,
                    onExpandedChange = {
                        menuFolgaExtraAberto = !menuFolgaExtraAberto
                    }
                ) {
                    OutlinedTextField(
                        value = preferenciaFolgaExtra,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Preferência de folga extra") },
                        placeholder = { Text("Selecione o dia") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(
                                expanded = menuFolgaExtraAberto
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    ExposedDropdownMenu(
                        expanded = menuFolgaExtraAberto,
                        onDismissRequest = {
                            menuFolgaExtraAberto = false
                        }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Não definido") },
                            onClick = {
                                preferenciaFolgaExtra = ""
                                menuFolgaExtraAberto = false
                            }
                        )

                        diasSemana.forEach { dia ->
                            DropdownMenuItem(
                                text = { Text(dia) },
                                onClick = {
                                    preferenciaFolgaExtra = dia
                                    menuFolgaExtraAberto = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        if (nome.isBlank()) {
                            erroNome = true
                            return@Button
                        }

                        val original = funcionarioOriginal
                            ?: return@Button

                        scope.launch {
                            salvando = true

                            try {
                                val atualizado = original.copy(
                                    nome = nome.trim(),
                                    cargo = cargo.trim().ifBlank { null },
                                    horarioEntrada = horarioEntrada.text
                                        .trim()
                                        .ifBlank { null },
                                    horarioSaida = horarioSaida.text
                                        .trim()
                                        .ifBlank { null },
                                    grupoEscala = grupoEscala,
                                    folgaFixa = folgaFixa.ifBlank { null },
                                    preferenciaFolgaExtra =
                                        preferenciaFolgaExtra.ifBlank { null }
                                )

                                application.container
                                    .funcionarioRepository
                                    .atualizar(atualizado)

                                Toast.makeText(
                                    context,
                                    "Funcionário atualizado com sucesso!",
                                    Toast.LENGTH_SHORT
                                ).show()

                                aoSalvar()

                            } catch (e: Exception) {
                                Toast.makeText(
                                    context,
                                    "Não foi possível atualizar o funcionário.",
                                    Toast.LENGTH_LONG
                                ).show()
                            } finally {
                                salvando = false
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    enabled = !salvando && funcionarioOriginal != null,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (salvando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Salvar alterações",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}