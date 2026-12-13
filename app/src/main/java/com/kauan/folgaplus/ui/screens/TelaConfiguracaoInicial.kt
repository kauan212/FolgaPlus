package com.kauan.folgaplus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AzulFolga = Color(0xFF3478F6)
private val AzulMarinhoFolga = Color(0xFF14243A)
private val CinzaFolga = Color(0xFF8491A3)

@Composable
fun TelaConfiguracaoInicial(
    onContinuar: (String, String, String, String) -> Unit
) {
    var nomeEmpresa by remember { mutableStateOf("") }
    var cnpj by remember { mutableStateOf("") }
    var nomeLoja by remember { mutableStateOf("") }
    var nomeSetor by remember { mutableStateOf("") }

    val formularioValido =
        nomeEmpresa.isNotBlank() &&
                nomeLoja.isNotBlank() &&
                nomeSetor.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Vamos começar!",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Configure sua empresa para começar a organizar suas escalas.",
            fontSize = 15.sp,
            color = CinzaFolga,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Empresa
        Text(
            text = "1. Dados da empresa",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = AzulFolga
        )

        Spacer(modifier = Modifier.height(16.dp))

        CampoConfiguracao(
            titulo = "Nome da empresa *",
            valor = nomeEmpresa,
            aoAlterar = { nomeEmpresa = it },
            dica = "Ex.: Grupo Superviza"
        )

        Spacer(modifier = Modifier.height(16.dp))

        CampoConfiguracao(
            titulo = "CNPJ (opcional)",
            valor = cnpj,
            aoAlterar = { cnpj = it },
            dica = "00.000.000/0000-00",
            tipo = KeyboardType.Number
        )

        Spacer(modifier = Modifier.height(28.dp))

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Spacer(modifier = Modifier.height(28.dp))

        // Loja
        Text(
            text = "2. Primeira loja",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = AzulFolga
        )

        Spacer(modifier = Modifier.height(16.dp))

        CampoConfiguracao(
            titulo = "Nome da loja *",
            valor = nomeLoja,
            aoAlterar = { nomeLoja = it },
            dica = "Ex.: Loja Centro"
        )

        Spacer(modifier = Modifier.height(28.dp))

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Spacer(modifier = Modifier.height(28.dp))

        // Setor
        Text(
            text = "3. Primeiro setor",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = AzulFolga
        )

        Spacer(modifier = Modifier.height(16.dp))

        CampoConfiguracao(
            titulo = "Nome do setor *",
            valor = nomeSetor,
            aoAlterar = { nomeSetor = it },
            dica = "Ex.: Frios, Laticínios e Congelados"
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                onContinuar(
                    nomeEmpresa.trim(),
                    cnpj.trim(),
                    nomeLoja.trim(),
                    nomeSetor.trim()
                )
            },
            enabled = formularioValido,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AzulFolga
            )
        ) {
            Text(
                text = "Continuar",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun CampoConfiguracao(
    titulo: String,
    valor: String,
    aoAlterar: (String) -> Unit,
    dica: String,
    tipo: KeyboardType = KeyboardType.Text
) {
    Column {
        Text(
            text = titulo,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = valor,
            onValueChange = aoAlterar,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = dica,
                    color = CinzaFolga
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = tipo
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AzulFolga,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                unfocusedTextColor = MaterialTheme.colorScheme.onBackground
            )
        )
    }
}