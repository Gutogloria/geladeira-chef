package com.geladeirachef.feature.ingredients.domain

import java.util.Locale

/** Regras para nomes de ingredientes: espaços limpos, primeira letra maiúscula e sem repetidos. */
object IngredientNames {
    private val locale: Locale = Locale.forLanguageTag("pt-BR")
    private const val MAX_LENGTH = 60

    /** Devolve o nome arrumado, ou `null` se ficar vazio. */
    fun normalize(raw: String): String? {
        val name = raw.trim().replace(Regex("\\s+"), " ").trimEnd('.', ',', ';').take(MAX_LENGTH).trim()
        if (name.isEmpty()) return null
        return name.replaceFirstChar { it.titlecase(locale) }
    }

    /** Arruma cada nome e remove vazios e repetidos (sem diferenciar maiúsculas), mantendo a ordem. */
    fun clean(names: List<String>): List<String> =
        names.mapNotNull(::normalize).distinctBy(::key)

    /** `true` se [name] já está em [names], sem diferenciar maiúsculas. */
    fun contains(names: List<String>, name: String): Boolean =
        names.any { key(it) == key(name) }

    private fun key(name: String): String = name.lowercase(locale)
}
