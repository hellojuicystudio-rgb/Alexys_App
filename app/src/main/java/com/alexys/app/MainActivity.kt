package com.alexys.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.alexys.app.atualizacao.VerificadorAtualizacao
import com.alexys.app.ui.chat.TelaChat
import com.alexys.app.ui.tema.TemaAlexys

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TemaAlexys {
                TelaChat(verificador = VerificadorAtualizacao())
            }
        }
    }
}
