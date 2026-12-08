package com.geladeirachef.core.network.gemini

/**
 * Configuração do Gemini, num só lugar.
 *
 * @property apiKey vem de `BuildConfig.GEMINI_API_KEY` (local.properties); vazia quando não configurada.
 * @property model modelo usado em todas as chamadas; trocar aqui troca no app inteiro.
 */
data class GeminiConfig(
    val apiKey: String,
    val model: String = DEFAULT_MODEL,
    val baseUrl: String = DEFAULT_BASE_URL,
) {
    // A chave nunca aparece em logs nem em mensagens de erro.
    override fun toString(): String = "GeminiConfig(model=$model, baseUrl=$baseUrl, apiKey=***)"

    companion object {
        /** Modelo estável indicado pela documentação do Gemini para projetos novos (2026-12-08). */
        const val DEFAULT_MODEL = "gemini-3.5-flash-lite"
        const val DEFAULT_BASE_URL = "https://generativelanguage.googleapis.com/"
    }
}
