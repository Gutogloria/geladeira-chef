package com.geladeirachef.feature.recipes.domain

import javax.inject.Inject

/** Fotos dos pratos, geradas por IA uma única vez por receita. */
interface RecipeImageRepository {
    /**
     * Caminho do arquivo com a foto de [recipe]. Gera a foto na primeira vez; depois, ou se
     * uma geração para a mesma receita já estiver em andamento, reusa o resultado.
     * Devolve `null` se a foto não puder ser gerada (a tela mantém o ícone).
     */
    suspend fun getImage(recipe: Recipe): String?

    /**
     * Esquece todas as fotos (arquivos e gerações em andamento). Chamado quando chegam receitas
     * novas, para nenhuma foto de sugestões anteriores aparecer nelas.
     */
    suspend fun clear()
}

/** Foto do prato de uma receita, ou `null` se não houver. */
class GetRecipeImageUseCase @Inject constructor(
    private val repository: RecipeImageRepository,
) {
    suspend operator fun invoke(recipe: Recipe): String? = repository.getImage(recipe)
}
