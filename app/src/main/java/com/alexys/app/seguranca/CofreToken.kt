package com.alexys.app.seguranca

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys

// Guarda o token do GitHub no armazenamento criptografado do aparelho.
// O token nunca vai para o código, para o repositório ou para logs.
class CofreToken(contexto: Context) {

    private val prefs = EncryptedSharedPreferences.create(
        "cofre_alexys",
        MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC),
        contexto,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )

    fun salvar(token: String) {
        prefs.edit().putString(CHAVE, token.trim()).apply()
    }

    fun ler(): String? = prefs.getString(CHAVE, null)?.takeIf { it.isNotBlank() }

    fun apagar() {
        prefs.edit().remove(CHAVE).apply()
    }

    fun temToken(): Boolean = ler() != null

    // Mostra só o começo e o fim, para conferir sem expor o valor inteiro.
    fun mascarar(): String? = ler()?.let { t ->
        if (t.length <= 8) "••••" else "${t.take(4)}••••${t.takeLast(4)}"
    }

    private companion object {
        const val CHAVE = "github_token"
    }
}
