package com.geladeirachef.core.network.gemini

/**
 * Configuração do Gemini, num só lugar.
 *
 * @property apiKey vem de `BuildConfig.GEMINI_API_KEY` (local.properties); vazia quando não configurada.
 * @property model modelo de texto usado em todas as chamadas; trocar aqui troca no app inteiro.
 * @property imageModel modelo que gera as fotos dos pratos.
 */
data class GeminiConfig(
    val apiKey: String,
    val model: String = DEFAULT_MODEL,
    val baseUrl: String = DEFAULT_BASE_URL,
    val imageModel: String = DEFAULT_IMAGE_MODEL,
) {
    // A chave nunca aparece em logs nem em mensagens de erro.
    override fun toString(): String =
        "GeminiConfig(model=$model, imageModel=$imageModel, baseUrl=$baseUrl, apiKey=***)"

    companion object {
        /** Modelo estável indicado pela documentação do Gemini para projetos novos (2026-12-08). */
        const val DEFAULT_MODEL = "gemini-3.5-flash-lite"

        /** Nano Banana 2 Lite: estável, o modelo de imagem mais rápido e barato segundo a documentação (2026-12-14). */
        const val DEFAULT_IMAGE_MODEL = "gemini-3.1-flash-lite-image"
        const val DEFAULT_BASE_URL = "https://generativelanguage.googleapis.com/"
    }
}
