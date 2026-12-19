package com.alexys.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.alexys.app.atualizacao.VerificadorAtualizacao
import com.alexys.app.seguranca.CofreToken
import com.alexys.app.ui.atividade.TelaAtividade
import com.alexys.app.ui.chat.TelaChat
import com.alexys.app.ui.configuracoes.TelaConfiguracoes
import com.alexys.app.ui.tema.TemaAlexys

enum class Tela { CHAT, ATIVIDADE, CONFIG }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TemaAlexys {
                val cofre = remember { CofreToken(applicationContext) }
                var tela by remember { mutableStateOf(Tela.CHAT) }

                when (tela) {
                    Tela.CHAT -> TelaChat(
                        verificador = VerificadorAtualizacao(),
                        cofre = cofre,
                        onAbrirAtividade = { tela = Tela.ATIVIDADE },
                        onAbrirConfiguracoes = { tela = Tela.CONFIG },
                    )
                    Tela.ATIVIDADE -> TelaAtividade(
                        token = cofre.ler(),
                        onVoltar = { tela = Tela.CHAT },
                    )
                    Tela.CONFIG -> TelaConfiguracoes(
                        cofre = cofre,
                        onVoltar = { tela = Tela.CHAT },
                    )
                }
            }
        }
    }
}
