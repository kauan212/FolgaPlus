package com.kauan.folgaplus.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Identidade visual Folga+

private val AzulMarinho = Color(0xFF14243A)
private val AzulPrincipal = Color(0xFF3478F6)
private val Verde = Color(0xFF20B486)

private val FundoClaro = Color(0xFFF3F5F9)
private val Branco = Color(0xFFFFFFFF)
private val CinzaTexto = Color(0xFF8491A3)

private val FundoEscuro = Color(0xFF0D1625)
private val CartaoEscuro = Color(0xFF172438)
private val TextoClaro = Color(0xFFF3F5F9)

// Tema claro

private val LightColorScheme = lightColorScheme(
    primary = AzulPrincipal,
    secondary = Verde,
    tertiary = AzulMarinho,
    background = FundoClaro,
    surface = Branco,
    onPrimary = Branco,
    onSecondary = Branco,
    onBackground = AzulMarinho,
    onSurface = AzulMarinho
)

// Tema escuro

private val DarkColorScheme = darkColorScheme(
    primary = AzulPrincipal,
    secondary = Verde,
    tertiary = Verde,
    background = FundoEscuro,
    surface = CartaoEscuro,
    onPrimary = Branco,
    onSecondary = AzulMarinho,
    onBackground = TextoClaro,
    onSurface = TextoClaro
)

@Composable
fun FolgaPlusTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}