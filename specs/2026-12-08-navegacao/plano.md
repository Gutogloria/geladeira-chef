# Plano — Navegação (Fase 4)

Branch: `feature/navegacao`, a partir do `main` com a Fase 3 (`b725830`). Requisitos em [requisitos.md](requisitos.md), validação em [validacao.md](validacao.md).

## Versões novas (estáveis mais recentes em 2026-12-08)
| Item | Versão |
|---|---|
| `androidx.navigation:navigation-compose` e `navigation-testing` | 2.10.2 |
| Plugin `org.jetbrains.kotlin.plugin.serialization` | 2.4.21 (mesma versão do Kotlin) |
| `org.jetbrains.kotlinx:kotlinx-serialization-core` | 1.13.0 |

## Telas e rotas
| Tela do Stitch | Feature | Rota (`@Serializable`) | Tela provisória | Botão leva para |
|---|---|---|---|---|
| 1. Tela inicial | `capture` | `CaptureDestination` | `CaptureScreen` | 2 |
| 2. Ingredientes reconhecidos | `ingredients` | `IngredientsDestination` | `IngredientsScreen` | 3 |
| 3. Receitas sugeridas | `recipes` | `RecipesDestination` | `RecipesScreen` | 4, com `recipeId = "exemplo"` |
| 4. Detalhe da receita | `recipes` | `RecipeDetailDestination(recipeId)` | `RecipeDetailScreen` | — |

A pilha fica `1 → 2 → 3 → 4`, e o voltar do sistema desempilha uma tela por vez.

## Arquivos
Novos:
```
app/src/main/java/com/geladeirachef/navigation/GeladeiraChefNavHost.kt
app/src/main/java/com/geladeirachef/feature/capture/navigation/CaptureNavigation.kt
app/src/main/java/com/geladeirachef/feature/capture/ui/CaptureScreen.kt
app/src/main/java/com/geladeirachef/feature/ingredients/navigation/IngredientsNavigation.kt
app/src/main/java/com/geladeirachef/feature/ingredients/ui/IngredientsScreen.kt
app/src/main/java/com/geladeirachef/feature/recipes/navigation/RecipesNavigation.kt
app/src/main/java/com/geladeirachef/feature/recipes/ui/RecipesScreen.kt
app/src/main/java/com/geladeirachef/feature/recipes/ui/RecipeDetailScreen.kt
app/src/androidTest/java/com/geladeirachef/navigation/GeladeiraChefNavHostTest.kt
```
Alterados:
```
gradle/libs.versions.toml                                       navegação, serialização, plugin
build.gradle.kts                                                plugin de serialização com apply false
app/build.gradle.kts                                            plugin e dependências
app/src/main/res/values/strings.xml                             títulos e botões das telas provisórias
app/src/main/java/com/geladeirachef/MainActivity.kt             usa GeladeiraChefNavHost
app/src/androidTest/java/com/geladeirachef/MainActivityTest.kt  teste do voltar do sistema
app/src/main/java/com/geladeirachef/core/designsystem/theme/Type.kt                              correção do peso da Inter (ver abaixo)
app/src/androidTest/java/com/geladeirachef/core/designsystem/theme/GeladeiraChefThemeTest.kt   teste de regressão do peso
```

### Correção da Fase 3 feita nesta fase
Na conferência visual das telas provisórias, os textos em Inter 500 e 600 (`titleMedium`, `labelLarge` etc.) saíam com o peso 400. Com o mesmo arquivo variável declarado três vezes, o Android não ajustava o eixo `wght` sozinho. Agora cada peso passa `FontVariation.Settings(FontVariation.weight(...))` explicitamente, e um teste confere o eixo de cada peso. Nenhum arquivo de fonte mudou.
Nenhum arquivo é apagado, movido ou renomeado.

## Passos
1. Catálogo e Gradle: `navigation-compose`, `navigation-testing` (androidTest), `kotlinx-serialization-core` e o plugin de serialização.
2. Rotas e extensões de navegação em cada feature (`xxxScreen`, `navigateToXxx`).
3. Telas provisórias stateless com `@Preview`: título da tela do Stitch em `headlineMedium`, uma frase dizendo que o layout vem numa fase futura e um `Button` (pílula, `primary`) para a próxima tela.
4. `GeladeiraChefNavHost(navController, modifier)` com as 4 telas.
5. `MainActivity`: `GeladeiraChefTheme { GeladeiraChefNavHost(rememberNavController()) }`. A tela 1 mantém o nome do app no topo, então o `MainActivityTest` atual continua válido.
6. Testes: `GeladeiraChefNavHostTest` com `TestNavHostController` (destino inicial, avanço até a tela 4 com o id, `popBackStack` até a tela 1) e um teste novo no `MainActivityTest` para o voltar do sistema.
7. Compilar, rodar lint e testes, conferir no emulador; registrar em `validacao.md`.

## Decisões
- As rotas se chamam `XxxDestination` porque a skill reserva `XxxRoute` para o composable que obtém o ViewModel.
- As extensões de navegação ficam em `feature/<nome>/navigation/`, ao lado de `ui/`. É o pacote que o `NavHost` do app importa.
- Sem `XxxRoute` nem ViewModel nesta fase: as telas ainda não têm estado. Eles entram com o primeiro estado real de cada tela.
- O `GeladeiraChefNavHost` fica em `com.geladeirachef.navigation`, fora de `core/`, porque conhece todas as features.
