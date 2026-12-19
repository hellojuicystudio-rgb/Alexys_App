package com.alexys.app.atualizacao

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

// Consulta as releases públicas do repositório do app. Não precisa de token.
// Releases com "-debug" no nome (ex.: v0.1.2-debug) são versões de teste.
class VerificadorAtualizacao(
    private val repositorio: String = "hellojuicystudio-rgb/Alexys_App",
) {
    data class Atualizacao(val versao: String, val urlApk: String, val debug: Boolean)

    // Devolve as releases mais novas que a versão instalada.
    // incluirDebug=false esconde as versões de teste.
    fun buscarNovas(versaoAtual: String, incluirDebug: Boolean): List<Atualizacao> {
        val conexao = URL("https://api.github.com/repos/$repositorio/releases?per_page=10")
            .openConnection() as HttpURLConnection
        conexao.setRequestProperty("Accept", "application/vnd.github+json")
        conexao.connectTimeout = 10_000
        conexao.readTimeout = 10_000
        return try {
            if (conexao.responseCode != 200) return emptyList()
            val lista: JSONArray = JSONArray(conexao.inputStream.bufferedReader().readText())
            (0 until lista.length())
                .map { lista.getJSONObject(it) }
                .filter { !it.getBoolean("draft") }
                .mapNotNull { converter(it) }
                .filter { it.versao != versaoAtual && (incluirDebug || !it.debug) }
        } finally {
            conexao.disconnect()
        }
    }

    private fun converter(release: JSONObject): Atualizacao? {
        val tag = release.getString("tag_name").removePrefix("v")
        val apk = release.getJSONArray("assets").let { arr ->
            (0 until arr.length()).map { arr.getJSONObject(it) }
        }.firstOrNull { it.getString("name").endsWith(".apk") } ?: return null
        return Atualizacao(tag, apk.getString("browser_download_url"), tag.contains("-debug"))
    }
}
