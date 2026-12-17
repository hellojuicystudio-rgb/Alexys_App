package com.alexys.app.ui.tema

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Paleta própria, escura por padrão. Sem Material 3.
data class Cores(
    val fundo: Color = Color(0xFF000000),
    val superficie: Color = Color(0xFF111113),
    val superficieAlta: Color = Color(0xFF202123),
    val borda: Color = Color(0xFF2B2C2D),
    val texto: Color = Color(0xFFF2F2F2),
    val textoSecundario: Color = Color(0xFF8A8F8E),
    val destaque: Color = Color(0xFFFFFFFF),
    val textoSobreDestaque: Color = Color(0xFF000000),
    val erro: Color = Color(0xFFFF6B6B),
)

val LocalCores = staticCompositionLocalOf { Cores() }

object Espacos {
    val pequeno = 8.dp
    val medio = 16.dp
    val grande = 24.dp
    val raioBolha = 20.dp
    val raioCampo = 28.dp
}

@Composable
fun TemaAlexys(content: @Composable () -> Unit) {
    // O app é escuro independentemente do sistema, por escolha.
    CompositionLocalProvider(LocalCores provides Cores(), content = content)
}
