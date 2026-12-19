package com.alexys.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.alexys.app.atualizacao.VerificadorAtualizacao
import com.alexys.app.historico.Conversa
import com.alexys.app.historico.RepositorioConversas
import com.alexys.app.seguranca.CofreToken
import com.alexys.app.ui.atividade.TelaAtividade
import com.alexys.app.ui.chat.TelaChat
import com.alexys.app.ui.configuracoes.TelaConfiguracoes
import com.alexys.app.ui.historico.TelaHistorico
import com.alexys.app.ui.local.TelaLocal
import com.alexys.app.ui.tema.TemaAlexys

enum class Tela { CHAT, ATIVIDADE, CONFIG, HISTORICO, LOCAL }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TemaAlexys {
                val cofre = remember { CofreToken(applicationContext) }
                val repositorio = remember { RepositorioConversas(applicationContext) }
                var tela by remember { mutableStateOf(Tela.CHAT) }
                var conversaAberta by remember { mutableStateOf<Conversa?>(null) }
                var sessao by remember { mutableStateOf(0) }

                when (tela) {
                    Tela.CHAT -> key(sessao) {
                        TelaChat(
                            verificador = VerificadorAtualizacao(),
                            cofre = cofre,
                            conversaInicial = conversaAberta,
                            onConversaMudou = { repositorio.salvar(it) },
                            onNovaConversa = {
                                conversaAberta = null
                                sessao++
                            },
                            onAbrirHistorico = { tela = Tela.HISTORICO },
                            onAbrirAtividade = { tela = Tela.ATIVIDADE },
                            onAbrirConfiguracoes = { tela = Tela.CONFIG },
                        )
                    }
                    Tela.ATIVIDADE -> TelaAtividade(
                        cofre = cofre,
                        onVoltar = { tela = Tela.CHAT },
                    )
                    Tela.CONFIG -> TelaConfiguracoes(
                        cofre = cofre,
                        onAbrirLocal = { tela = Tela.LOCAL },
                        onVoltar = { tela = Tela.CHAT },
                    )
                    Tela.LOCAL -> TelaLocal(onVoltar = { tela = Tela.CONFIG })
                    Tela.HISTORICO -> TelaHistorico(
                        repositorio = repositorio,
                        onVoltar = { tela = Tela.CHAT },
                        onAbrir = {
                            conversaAberta = it
                            sessao++
                            tela = Tela.CHAT
                        },
                    )
                }
            }
        }
    }
}
