package com.alexys.app.ui.historico

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alexys.app.historico.Conversa
import com.alexys.app.historico.RepositorioConversas
import com.alexys.app.ui.tema.Espacos
import com.alexys.app.ui.tema.LocalCores
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Lista as conversas salvas no aparelho. Tocar numa conversa abre ela no chat.
@Composable
fun TelaHistorico(
    repositorio: RepositorioConversas,
    onVoltar: () -> Unit,
    onAbrir: (Conversa) -> Unit,
) {
    val cores = LocalCores.current
    var lista by remember { mutableStateOf(repositorio.listar()) }
    val formato = remember { SimpleDateFormat("dd/MM HH:mm", Locale("pt", "BR")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cores.fundo)
            .safeDrawingPadding()
            .padding(Espacos.medio),
        verticalArrangement = Arrangement.spacedBy(Espacos.medio),
    ) {
        BasicText(
            text = "Voltar",
            style = TextStyle(color = cores.textoSecundario, fontSize = 15.sp),
            modifier = Modifier.clickable(onClick = onVoltar).padding(Espacos.pequeno),
        )
        BasicText(
            text = "CONVERSAS",
            style = TextStyle(color = cores.textoSecundario, fontSize = 12.sp, fontWeight = FontWeight.Medium),
        )

        if (lista.isEmpty()) {
            BasicText(
                text = "Nenhuma conversa salva ainda.",
                style = TextStyle(color = cores.textoSecundario, fontSize = 14.sp),
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(Espacos.medio)) {
                items(lista, key = { it.id }) { conversa ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAbrir(conversa) }
                            .padding(vertical = Espacos.pequeno),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        BasicText(
                            text = conversa.titulo,
                            style = TextStyle(color = cores.texto, fontSize = 15.sp, fontWeight = FontWeight.Medium),
                        )
                        BasicText(
                            text = formato.format(Date(conversa.atualizadaEm)),
                            style = TextStyle(color = cores.textoSecundario, fontSize = 12.sp),
                        )
                        BasicText(
                            text = "Apagar",
                            style = TextStyle(color = cores.erro, fontSize = 13.sp),
                            modifier = Modifier
                                .clickable {
                                    repositorio.apagar(conversa.id)
                                    lista = repositorio.listar()
                                }
                                .padding(vertical = Espacos.pequeno),
                        )
                    }
                }
            }
        }
    }
}
