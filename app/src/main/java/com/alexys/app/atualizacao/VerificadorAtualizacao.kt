package com.alexys.app.atualizacao

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

// Consulta a última release pública do repositório do app. Não precisa de token.
class VerificadorAtualizacao(
    private val repositorio: String = "hellojuicystudio-rgb/Alexys_App",
) {
    data class Atualizacao(val versao: String, val urlApk: String)

    fun buscarUltima(versaoAtual: String): Atualizacao? {
        val conexao = URL("https://api.github.com/repos/$repositorio/releases/latest")
            .openConnection() as HttpURLConnection
        conexao.setRequestProperty("Accept", "application/vnd.github+json")
        conexao.connectTimeout = 10_000
        conexao.readTimeout = 10_000
        return try {
            if (conexao.responseCode != 200) return null
            val json = JSONObject(conexao.inputStream.bufferedReader().readText())
            val tag = json.getString("tag_name").removePrefix("v")
            val apk = json.getJSONArray("assets")
                .let { lista -> (0 until lista.length()).map { lista.getJSONObject(it) } }
                .firstOrNull { it.getString("name").endsWith(".apk") }
                ?: return null
            if (tag != versaoAtual) Atualizacao(tag, apk.getString("browser_download_url")) else null
        } finally {
            conexao.disconnect()
        }
    }
}
