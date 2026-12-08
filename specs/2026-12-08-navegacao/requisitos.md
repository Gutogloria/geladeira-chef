# Requisitos — Navegação (Fase 4)

Referências: [tecnologia.md](../tecnologia.md) (tabela "Telas = Stitch" e "Dados entre telas"), [roteiro.md](../roteiro.md) (Fase 4), a skill `android-architecture` (seções 3 e 6) e as fases anteriores ([Hilt](../2026-12-08-hilt/requisitos.md), [tema](../2026-12-08-tema/requisitos.md)).

## Objetivo
Montar a navegação entre as 4 telas do Stitch com Navigation Compose e rotas type-safe, ainda com telas provisórias, para que as próximas fases só troquem o conteúdo de cada tela.

## Requisitos funcionais
- **RF1.** O app abre na tela 1 (Tela inicial).
- **RF2.** Cada tela provisória mostra o nome da tela do Stitch e um botão que leva à próxima: 1 → 2 → 3 → 4.
- **RF3.** A tela 4 (Detalhe da receita) recebe o id de uma receita e o mostra. Na Fase 4 o id é fixo (`exemplo`).
- **RF4.** O voltar do sistema (botão ou gesto) refaz o caminho 4 → 3 → 2 → 1, e na tela 1 fecha o app.
- **RF5.** A tela atual é mantida ao girar o aparelho.

## Requisitos técnicos
- **RT1.** Navigation Compose com rotas `@Serializable` (plugin `org.jetbrains.kotlin.plugin.serialization`), versões no catálogo.
- **RT2.** Uma rota por tela, no pacote `navigation` da feature: `CaptureDestination`, `IngredientsDestination`, `RecipesDestination` (objetos) e `RecipeDetailDestination(recipeId: String)`. O nome `XxxRoute` fica reservado para o composable de rota com ViewModel, como manda a skill.
- **RT3.** Cada feature expõe `NavGraphBuilder.xxxScreen(...)` e, exceto a inicial, `NavController.navigateToXxx(...)`. A navegação passa só o id da receita.
- **RT4.** `GeladeiraChefNavHost` no pacote `com.geladeirachef.navigation`, com início em `CaptureDestination`, usado pela `MainActivity` dentro de `GeladeiraChefTheme`.
- **RT5.** Telas provisórias `XxxScreen` stateless (estado e eventos por parâmetro, `modifier` como primeiro parâmetro opcional), com `@Preview`, textos em `strings.xml` e só cores, fontes e espaçamentos do tema.
- **RT6.** Testes instrumentados da navegação: destino inicial, avanço 1 → 4 com o id certo e voltar até a tela 1, incluindo o voltar do sistema na `MainActivity`.

## Regras que continuam valendo (skill `android-architecture`)
- Nenhum `.java`, nenhum XML de layout, nenhuma chave de API, toda versão no catálogo.
- Nenhuma cor ou tamanho de fonte fixo fora de `core/designsystem`.
- Nenhum arquivo apagado, movido ou renomeado.

## Fora desta fase
- Layout real das telas, ViewModels e `XxxRoute` com `hiltViewModel()` (fases 6 em diante).
- Botão de voltar na barra superior (entra com o layout do Stitch).
- Animações de transição.
- Deep links.
