package com.alexys.app.ui.atualizacao

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alexys.app.atualizacao.VerificadorAtualizacao
import com.alexys.app.ui.tema.Espacos
import com.alexys.app.ui.tema.LocalCores
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Mostra um aviso quando existe uma release mais nova no GitHub.
// Nada é instalado sozinho: o usuário toca em "Baixar" e confirma a instalação no Android.
@Composable
fun BannerAtualizacao(verificador: VerificadorAtualizacao) {
    val cores = LocalCores.current
    val contexto = LocalContext.current
    val versaoInstalada = remember { versaoDoApp(contexto) }

    var nova by remember { mutableStateOf<VerificadorAtualizacao.Atualizacao?>(null) }
    var dispensada by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        nova = try {
            withContext(Dispatchers.IO) { verificador.buscarUltima(versaoInstalada) }
        } catch (_: Exception) {
            null // sem internet ou GitHub fora: o app segue normal
        }
    }

    val atualizacao = nova
    if (atualizacao == null || dispensada) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Espacos.medio)
            .background(cores.superficieAlta, RoundedCornerShape(Espacos.raioBolha))
            .border(1.dp, cores.borda, RoundedCornerShape(Espacos.raioBolha))
            .padding(Espacos.medio),
        verticalArrangement = Arrangement.spacedBy(Espacos.pequeno),
    ) {
        BasicText(
            text = "Nova versão ${atualizacao.versao} disponível",
            style = TextStyle(color = cores.texto, fontSize = 15.sp, fontWeight = FontWeight.Medium),
        )
        BasicText(
            text = "Você tinha $versaoInstalada. Baixe e confirme a instalação.",
            style = TextStyle(color = cores.textoSecundario, fontSize = 13.sp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(Espacos.medio), verticalAlignment = Alignment.CenterVertically) {
            BasicText(
                text = "Baixar",
                style = TextStyle(color = cores.textoSobreDestaque, fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                modifier = Modifier
                    .background(cores.destaque, RoundedCornerShape(20.dp))
                    .clickable { abrirNoNavegador(contexto, atualizacao.urlApk) }
                    .padding(horizontal = Espacos.medio, vertical = Espacos.pequeno),
            )
            BasicText(
                text = "Depois",
                style = TextStyle(color = cores.textoSecundario, fontSize = 14.sp),
                modifier = Modifier
                    .clickable { dispensada = true }
                    .padding(Espacos.pequeno),
            )
        }
    }
}

private fun versaoDoApp(contexto: Context): String =
    contexto.packageManager.getPackageInfo(contexto.packageName, 0).versionName ?: "0"

private fun abrirNoNavegador(contexto: Context, url: String) {
    contexto.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}
