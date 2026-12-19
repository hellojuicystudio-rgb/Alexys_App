package com.alexys.app.ui.componentes

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alexys.app.ui.tema.Espacos
import com.alexys.app.ui.tema.LocalCores

// Barra de pergunta: a borda acende ao focar, e o botão de enviar fica à direita.
@Composable
fun CampoEntrada(
    valor: String,
    onValorMudou: (String) -> Unit,
    ocupado: Boolean,
    onEnviar: () -> Unit,
) {
    val cores = LocalCores.current
    var focado by remember { mutableStateOf(false) }
    val corBorda by animateColorAsState(
        targetValue = if (focado) cores.textoSecundario else cores.borda,
        label = "borda",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Espacos.medio)
            .background(cores.superficie, RoundedCornerShape(Espacos.raioCampo))
            .border(1.dp, corBorda, RoundedCornerShape(Espacos.raioCampo))
            .padding(start = Espacos.medio, end = Espacos.pequeno, top = Espacos.pequeno, bottom = Espacos.pequeno),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Espacos.pequeno),
    ) {
        BasicTextField(
            value = valor,
            onValueChange = onValorMudou,
            textStyle = TextStyle(color = cores.texto, fontSize = 15.sp),
            cursorBrush = SolidColor(cores.texto),
            modifier = Modifier
                .weight(1f)
                .padding(vertical = Espacos.pequeno)
                .onFocusChanged { focado = it.isFocused },
            decorationBox = { interno ->
                if (valor.isEmpty()) {
                    BasicText(
                        text = "Pergunte qualquer coisa…",
                        style = TextStyle(color = cores.textoSecundario, fontSize = 15.sp),
                    )
                }
                interno()
            },
        )
        BotaoEnviar(
            ativo = valor.isNotBlank(),
            ocupado = ocupado,
            onClick = onEnviar,
        )
    }
}
