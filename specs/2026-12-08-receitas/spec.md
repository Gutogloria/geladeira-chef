# Entrega 3 — Receitas sugeridas e detalhe

Agrupa as fases 13 a 17 do [roteiro](../roteiro.md). Telas 3 e 4 do Stitch "Geladeira Chef App". Segue [tecnologia.md](../tecnologia.md) e a skill `android-architecture`. Branch `feature/receitas`.

## Requisitos
- **R1. Sugestão:** a lista confirmada na tela 2 vai ao Gemini, que devolve **exatamente 3 receitas** em JSON estruturado, cada uma com nome, tempo em minutos, dificuldade, porções, ingredientes que o usuário tem (com quantidade), ingredientes que faltam e passo a passo (título e descrição). Receitas sem nome ou sem passos são descartadas; se nenhuma sobrar, a resposta é tratada como inválida.
- **R2. Receitas sugeridas (Stitch 3):** barra com voltar, "Etapa 3 de 4" e selo "3 opções"; título "Pratos para fazer agora"; "Selecionadas a partir dos N ingredientes da sua geladeira."; 3 cartões clicáveis com imagem, nome, seta, tempo e dificuldade. Como o app não gera fotos, a imagem dá lugar a uma área ilustrada com as cores do tema.
- **R3. Estados da tela 3:** carregando ("Criando receitas com seus ingredientes…") e erro com a mensagem de cada `AiFailure` e "Tentar de novo".
- **R4. Detalhe (Stitch 4):** barra "Etapa 4 de 4"; destaque com nome, tempo, dificuldade e porções; "Ingredientes que tenho" com contador e ícone de confirmado; "Ingredientes que faltam" com contador e ícone de compra (ou um aviso de que não falta nada); "Passo a passo" numerado.
- **R5. Sem nova chamada à toa:** as receitas ficam guardadas (memória + arquivo no cache), indexadas pela lista de ingredientes. Voltar do detalhe, rodar a tela ou ter o processo morto não chama o Gemini de novo; o detalhe é lido desse cache pelo id. Se o id não existir mais, o detalhe mostra um aviso com o botão de voltar.

## Plano
- `feature/recipes/domain/`: `Recipe` + `RecipeStep`, `RecipeRepository`, `SuggestRecipesUseCase`, `GetRecipeUseCase`.
- `feature/recipes/data/`: `RecipeRemoteDataSource` (prompt, schema, DTOs e mapeamento), `RecipeLocalDataSource` (JSON em `cache/receitas.json`), `RecipeRepositoryImpl` (`@Singleton`, cache por lista de ingredientes).
- `feature/recipes/di/RecipesModule`.
- `feature/recipes/ui/`: `RecipesViewModel` e `RecipeDetailViewModel` (fábricas assistidas), `RecipesRoute`/`RecipesScreen`, `RecipeDetailRoute`/`RecipeDetailScreen` e um `RecipeArt` compartilhado (área ilustrada).
- Navegação: `recipesScreen(onBackClick, onRecipeClick)` e `recipeDetailScreen(onBackClick)`.
- Testes JVM: data source remoto (mapeamento, filtro, limite de 3), repositório (cache em memória e em arquivo), use case e os dois ViewModels.
- Testes instrumentados: repositório de receitas falso via `@TestInstallIn`; fluxo 1 → 4 no NavHost; testes das telas 3 e 4.

## Validação
| # | Como | Esperado |
|---|---|---|
| V1 | `./gradlew assembleDebug lintDebug` | build ok, 0 erros |
| V2 | `./gradlew testDebugUnitTest` | todos os testes JVM passam |
| V3 | `./gradlew connectedDebugAndroidTest` | todos os testes instrumentados passam (fluxo completo com fakes) |
| V4 | Emulador sem chave | Fluxo até a tela 2 com a mensagem de chave ausente (telas 3 e 4 cobertas pelos testes com fakes) |
| V5 | Emulador **com** chave (quando o usuário configurar) | Foto → ingredientes → 3 receitas → detalhe, com dados reais do Gemini |
| V6 | Regras: `.java`, `res/layout`, chave, cores fixas, `git diff --name-status main` | nenhum / nenhum / fora do Git / nenhuma / só `A` e `M` |

## Resultado (2026-12-08)
| # | Status | Observação |
|---|---|---|
| V1 | aprovado | 0 erros; só os 3 avisos já aceitos (ícone do app, Kotlin 2.5.0 para os plugins) |
| V2 | aprovado | 46 testes JVM (12 novos: `RecipeDataTest` 6, `RecipesViewModelsTest` 6) |
| V3 | aprovado | 31 testes instrumentados, entre eles o fluxo completo 1 → 4 e a volta pelas barras; o `GeminiSmokeTest` foi ignorado porque ainda não há chave |
| V4 | aprovado | Sem chave, o app para na tela 2 com a mensagem de chave ausente. As capturas das telas 2, 3 e 4 com dados falsos (`saveScreenshot` no `GeladeiraChefNavHostTest`) batem com o Stitch, exceto a foto do prato, que virou a área ilustrada (R2) |
| V5 | aprovado | Com a chave e uma foto real de geladeira: o Gemini reconheceu iogurte, queijo, ovos, sucos e outros itens; a lista foi editada (remover e adicionar); vieram 3 receitas; o detalhe mostrou ingredientes que tem, que faltam e os passos. Voltar e a morte do processo (`am kill`) trouxeram as mesmas receitas, sem nova chamada. Um 5xx momentâneo do Gemini mostrou "O Gemini está fora do ar…", e "Tentar de novo" recuperou |
| V6 | aprovado | 0 `.java`, 0 `res/layout`, chave fora do Git, nenhuma cor fixa ou `.sp` fora do tema, nenhum resto das telas provisórias, 18 `A` / 6 `M` |

Ajuste após o teste com a chave (branch `fix/textos-gemini`): o Gemini às vezes escrevia sem acento ("xicara", "oleo") e começava itens com minúscula ("manteiga"). Os prompts agora pedem acentuação correta, e as linhas de ingredientes recebem a primeira letra maiúscula. Conferido de novo no emulador ("até", "homogêneos", "Sal a gosto").
