# Roteiro — Geladeira Chef

Fases pequenas, em ordem. Cada fase termina com o app compilando, os testes passando e um commit. Não comece uma fase antes de a anterior estar pronta. Toda fase segue a skill `android-architecture` e [tecnologia.md](tecnologia.md).

## Fundação

**Fase 1 — Projeto vazio**
Projeto Android em Kotlin com Compose, Gradle Kotlin DSL, version catalog, minSdk 26, pacote base e `.gitignore`. Uma `MainActivity` mostrando um texto.
*Pronto quando:* o app abre no emulador.

**Fase 2 — Hilt**
`Application` com `@HiltAndroidApp`, `MainActivity` com `@AndroidEntryPoint`, KSP e módulo de dispatchers em `core/di`.
*Pronto quando:* o app abre com Hilt ativo.

**Fase 3 — Tema do Stitch**
`core/designsystem` com cores, tipografia e formas tiradas do projeto "Geladeira Chef App" no Stitch, e tema claro/escuro.
*Pronto quando:* um `@Preview` mostra o tema com as cores do Stitch.

**Fase 4 — Navegação**
Navigation Compose com rotas type-safe para as 4 telas, cada uma ainda como placeholder.
*Pronto quando:* dá para navegar 1 → 2 → 3 → 4 e voltar.

**Fase 5 — Chave e cliente do Gemini**
`GEMINI_API_KEY` lida de `local.properties` via `BuildConfig`; Retrofit + OkHttp + kotlinx.serialization configurados em `core/network`, com o modelo definido em um só lugar.
*Pronto quando:* o projeto compila com a chave fora do código e do Git.

## Tela 1 — Tela inicial (`capture`)

**Fase 6 — Layout**
`CaptureScreen` stateless igual à tela 1 do Stitch, com `@Preview`.

**Fase 7 — Escolher da galeria**
Photo Picker, foto guardada no `CaptureViewModel` e exibida.

**Fase 8 — Tirar foto**
Captura pela câmera, com pedido de permissão e estado de permissão negada.

## Tela 2 — Ingredientes reconhecidos (`ingredients`)

**Fase 9 — Domínio**
Modelo `Ingredient`, interface `IngredientRepository` e `RecognizeIngredientsUseCase`, com testes usando repositório fake.

**Fase 10 — Reconhecimento pelo Gemini**
Data source remoto que envia a foto reduzida e recebe JSON estruturado; DTOs, mappers e erros do domínio; `IngredientRepositoryImpl` ligado no Hilt.

**Fase 11 — Tela de ingredientes**
`IngredientsScreen` igual à tela 2 do Stitch, com estados de carregamento, erro (tentar de novo) e lista vazia; `IngredientsViewModel` com testes.

**Fase 12 — Editar a lista**
Remover e adicionar ingredientes, com testes do ViewModel.

## Tela 3 — Receitas sugeridas (`recipes`)

**Fase 13 — Domínio**
Modelo `Recipe` (tempo, dificuldade, ingredientes que faltam, passos), `RecipeRepository` e `SuggestRecipesUseCase`, com testes.

**Fase 14 — Sugestão pelo Gemini**
Data source remoto que envia a lista editada e recebe exatamente 3 receitas em JSON estruturado; DTOs, mappers e erros.

**Fase 15 — Tela de receitas**
`RecipesScreen` igual à tela 3 do Stitch, com estados de carregamento e erro; `RecipesViewModel` com testes.

## Tela 4 — Detalhe da receita (`recipes`)

**Fase 16 — Tela de detalhe**
`RecipeDetailScreen` igual à tela 4 do Stitch: tempo de preparo, dificuldade, ingredientes que faltam e passo a passo; `RecipeDetailViewModel` com testes.

## Acabamento

**Fase 17 — Fluxo completo**
Revisar o caminho foto → ingredientes → receitas → detalhe, incluindo voltar e tentar de novo, rotação de tela e morte do processo.

**Fase 18 — Revisão final**
Comparar cada tela com o Stitch, conferir acessibilidade (descrições, alvos de toque) e textos em `strings.xml`, e checar as regras inegociáveis: nenhum `.java`, nenhum XML de layout, nenhuma chave no código.
*Pronto quando:* o critério de sucesso de [missao.md](missao.md) é atendido no aparelho.
