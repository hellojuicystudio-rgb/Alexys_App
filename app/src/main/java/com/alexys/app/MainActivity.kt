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
import com.alexys.app.ui.chat.TelaChat
import com.alexys.app.ui.configuracoes.TelaConfiguracoes
import com.alexys.app.ui.tema.TemaAlexys

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TemaAlexys {
                val cofre = remember { CofreToken(applicationContext) }
                var emConfiguracoes by remember { mutableStateOf(false) }

                if (emConfiguracoes) {
                    TelaConfiguracoes(cofre = cofre, onVoltar = { emConfiguracoes = false })
                } else {
                    TelaChat(
                        verificador = VerificadorAtualizacao(),
                        onAbrirConfiguracoes = { emConfiguracoes = true },
                    )
                }
            }
        }
    }
}
