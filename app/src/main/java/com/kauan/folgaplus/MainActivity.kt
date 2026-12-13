package com.kauan.folgaplus

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.rememberNavController
import com.kauan.folgaplus.data.PreferenciasTema
import com.kauan.folgaplus.navigation.NavGraph
import com.kauan.folgaplus.navigation.Rotas
import com.kauan.folgaplus.ui.theme.FolgaPlusTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val AzulMarinho = Color(0xFF001543)
private val AzulPrincipal = Color(0xFF0868F5)
private val Verde = Color(0xFF20B486)
private val CinzaTexto = Color(0xFF8491A3)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT

        setContent {
            val preferencias = remember {
                PreferenciasTema(applicationContext)
            }

            val temaEscuro by preferencias.temaEscuro.collectAsState(
                initial = false
            )

            val escopo = rememberCoroutineScope()

            FolgaPlusTheme(darkTheme = temaEscuro) {

                val navController = rememberNavController()

                NavGraph(
                    navController = navController,
                    temaEscuro = temaEscuro,

                    aoAlterarTema = { novoTema ->
                        escopo.launch {
                            preferencias.salvarTema(novoTema)
                        }
                    },

                    aoEntrar = {
                        escopo.launch {
                            try {
                                val container =
                                    (application as FolgaPlusApplication).container

                                val empresas = container.empresaRepository
                                    .listarTodas()
                                    .first()

                                val destino = if (empresas.isEmpty()) {
                                    Rotas.CONFIGURACAO_INICIAL
                                } else {
                                    Rotas.INICIO
                                }

                                navController.navigate(destino) {
                                    popUpTo(Rotas.LOGIN) {
                                        inclusive = true
                                    }
                                }

                            } catch (e: Exception) {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Não foi possível verificar os dados.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    },

                    aoSalvarConfiguracao = {
                            nomeEmpresa,
                            cnpj,
                            nomeLoja,
                            nomeSetor ->

                        escopo.launch {
                            try {
                                val container =
                                    (application as FolgaPlusApplication).container

                                container.configuracaoInicialRepository
                                    .salvarConfiguracao(
                                        nomeEmpresa = nomeEmpresa,
                                        cnpj = cnpj,
                                        nomeLoja = nomeLoja,
                                        nomeSetor = nomeSetor
                                    )

                                navController.navigate(Rotas.INICIO) {
                                    popUpTo(Rotas.CONFIGURACAO_INICIAL) {
                                        inclusive = true
                                    }
                                }

                            } catch (e: Exception) {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Não foi possível salvar a configuração.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun TelaLogin(
    temaEscuro: Boolean,
    aoAlterarTema: (Boolean) -> Unit,
    aoEntrar: () -> Unit
) {

    var usuario by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var mostrarSenha by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = if (temaEscuro) {
                        listOf(
                            Color(0xFF080F1B),
                            Color(0xFF0D1625),
                            Color(0xFF14243A)
                        )
                    } else {
                        listOf(
                            Color(0xFF061C4A),
                            AzulMarinho,
                            Color(0xFF00245F)
                        )
                    }
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                IconButton(
                    onClick = {
                        aoAlterarTema(!temaEscuro)
                    }
                ) {
                    Icon(
                        imageVector = if (temaEscuro) {
                            Icons.Default.LightMode
                        } else {
                            Icons.Default.DarkMode
                        },
                        contentDescription = "Alternar tema",
                        tint = Color.White,
                        modifier = Modifier.size(27.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(45.dp))

            // Logotipo oficial
            Image(
                painter = painterResource(
                    id = R.drawable.folga_plus_logo
                ),
                contentDescription = "Folga+",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp),
                contentScale = androidx.compose.ui.layout.ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(12.dp))
            Spacer(modifier = Modifier.height(20.dp))

            // Cartão de login
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = if (temaEscuro) {
                            Color(0xFF172438)
                        } else {
                            Color.White
                        },
                        shape = RoundedCornerShape(28.dp)
                    )
                    .padding(24.dp)
            ) {

                Text(
                    text = "Bem-vindo!",
                    color = if (temaEscuro) Color(0xFFF3F5F9) else AzulMarinho,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Entre com seus dados para continuar.",
                    color = if (temaEscuro) Color(0xFFB0BDCE) else CinzaTexto,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(30.dp))

                Text(
                    text = "Usuário ou e-mail",
                    color = if (temaEscuro) Color(0xFFF3F5F9) else AzulMarinho,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = usuario,
                    onValueChange = { usuario = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Digite seu usuário")
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = if (temaEscuro) Color.White else AzulMarinho,
                        unfocusedTextColor = if (temaEscuro) Color.White else AzulMarinho,
                        focusedBorderColor = AzulPrincipal,
                        unfocusedBorderColor = if (temaEscuro) Color(0xFF52647A) else Color(0xFFD5DCE5),
                        focusedLeadingIconColor = AzulPrincipal,
                        unfocusedLeadingIconColor = CinzaTexto,
                        focusedPlaceholderColor = CinzaTexto,
                        unfocusedPlaceholderColor = CinzaTexto,
                        cursorColor = AzulPrincipal
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    )
                )

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "Senha",
                    color = if (temaEscuro) Color(0xFFF3F5F9) else AzulMarinho,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = senha,
                    onValueChange = { senha = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Digite sua senha")
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                mostrarSenha = !mostrarSenha
                            }
                        ) {
                            Icon(
                                imageVector = if (mostrarSenha) {
                                    Icons.Default.Visibility
                                } else {
                                    Icons.Default.VisibilityOff
                                },
                                contentDescription = "Mostrar ou ocultar senha"
                            )
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (mostrarSenha) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = if (temaEscuro) Color.White else AzulMarinho,
                        unfocusedTextColor = if (temaEscuro) Color.White else AzulMarinho,
                        focusedBorderColor = AzulPrincipal,
                        unfocusedBorderColor = if (temaEscuro) Color(0xFF52647A) else Color(0xFFD5DCE5),
                        focusedLeadingIconColor = AzulPrincipal,
                        unfocusedLeadingIconColor = CinzaTexto,
                        focusedTrailingIconColor = AzulPrincipal,
                        unfocusedTrailingIconColor = CinzaTexto,
                        focusedPlaceholderColor = CinzaTexto,
                        unfocusedPlaceholderColor = CinzaTexto,
                        cursorColor = AzulPrincipal
                    )
                )

                Spacer(modifier = Modifier.height(30.dp))

                Button(
                    onClick = aoEntrar,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AzulPrincipal
                    )
                ) {
                    Text(
                        text = "Entrar",
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(45.dp))

            Text(
                text = "FOLGA+   •   GESTÃO DE ESCALAS",
                color = if (temaEscuro) {
                    Color(0xFFB0BDCE)
                } else {
                    Color.White.copy(alpha = 0.75f)
                },
                fontSize = 12.sp,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}