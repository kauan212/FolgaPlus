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
import androidx.compose.ui.unit.dp
import com.kauan.folgaplus.FolgaPlusApplication
import com.kauan.folgaplus.data.local.entity.Funcionario
import kotlinx.coroutines.launch
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange

private fun formatarHorario(valor: TextFieldValue): TextFieldValue {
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
fun TelaCadastroFuncionario(
    setorId: Int,
    aoVoltar: () -> Unit,
    aoSalvar: () -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as FolgaPlusApplication
    val scope = rememberCoroutineScope()

    var nome by remember { mutableStateOf("") }
    var cargo by remember { mutableStateOf("") }
    var horarioEntrada by remember { mutableStateOf(TextFieldValue("")) }
    var horarioSaida by remember { mutableStateOf(TextFieldValue("")) }

    var erroNome by remember { mutableStateOf(false) }
    var salvando by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Novo funcionário",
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
                text = "Preencha as informações para adicionar um funcionário ao setor selecionado.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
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
                placeholder = { Text("Ex.: Operador") },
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
                    onValueChange = { horarioEntrada = formatarHorario(it) },
                    keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    label = { Text("Entrada") },
                    placeholder = { Text("06:00") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = horarioSaida,
                    onValueChange = { horarioSaida = formatarHorario(it) },
                    keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    label = { Text("Saída") },
                    placeholder = { Text("15:00") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    if (nome.isBlank()) {
                        erroNome = true
                        return@Button
                    }

                    scope.launch {
                        salvando = true

                        try {
                            val funcionario = Funcionario(
                                setorId = setorId,
                                nome = nome.trim(),
                                cargo = cargo.trim().ifBlank { null },
                                horarioEntrada = horarioEntrada.text.trim().ifBlank { null },
                                horarioSaida = horarioSaida.text.trim().ifBlank { null }
                            )

                            application.container.funcionarioRepository.inserir(funcionario)

                            Toast.makeText(
                                context,
                                "Funcionário cadastrado com sucesso!",
                                Toast.LENGTH_SHORT
                            ).show()

                            aoSalvar()

                        } catch (e: Exception) {
                            Toast.makeText(
                                context,
                                "Não foi possível cadastrar o funcionário.",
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
                enabled = !salvando,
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
                        text = "Salvar funcionário",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}