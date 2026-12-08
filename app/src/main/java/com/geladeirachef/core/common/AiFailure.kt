package com.geladeirachef.core.common

/**
 * Falhas ao pedir algo à IA, já no vocabulário do app (sem tipos de rede).
 * As telas mostram uma mensagem para cada caso.
 */
sealed class AiFailure(message: String, cause: Throwable? = null) : Exception(message, cause) {
    /** Sem conexão ou tempo esgotado. */
    class NoInternet(cause: Throwable? = null) : AiFailure("Sem conexão com a internet", cause)

    /** `GEMINI_API_KEY` não foi configurada no local.properties. */
    class MissingApiKey : AiFailure("Chave do Gemini não configurada")

    /** A chave foi recusada pelo serviço. */
    class InvalidApiKey : AiFailure("Chave do Gemini inválida")

    /** Limite de uso atingido; tentar mais tarde. */
    class RateLimited : AiFailure("Limite de uso do Gemini atingido")

    /** Erro do lado do serviço (5xx) ou outro erro HTTP inesperado. */
    class ServiceUnavailable(val httpCode: Int) : AiFailure("Gemini indisponível (HTTP $httpCode)")

    /** O pedido ou a resposta foi bloqueado pelos filtros de segurança. */
    class Blocked(val reason: String) : AiFailure("Pedido bloqueado pelo Gemini: $reason")

    /** A resposta veio vazia ou não segue o formato pedido. */
    class InvalidResponse(cause: Throwable? = null) : AiFailure("Resposta do Gemini fora do formato", cause)

    /** A foto não pôde ser lida do aparelho. */
    class ImageUnreadable(cause: Throwable? = null) : AiFailure("Não foi possível ler a foto", cause)
}
