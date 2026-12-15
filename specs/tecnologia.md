# Tecnologia — Geladeira Chef

## Regra principal
O projeto segue **obrigatoriamente** a skill [`android-architecture`](../.claude/skills/android-architecture/SKILL.md). Ela define camadas, MVVM, estado, injeção de dependência, organização de pastas e boas práticas de Compose. Se este documento e a skill parecerem conflitar, a skill vale e o conflito deve ser levado ao usuário.

## Stack
| Item | Escolha |
|---|---|
| Linguagem | Kotlin (proibido Java) |
| UI | Jetpack Compose + Material 3 (proibido XML de layout) |
| Arquitetura | Clean Architecture em camadas `ui` / `domain` / `data`, MVVM, `StateFlow` |
| Injeção de dependência | Hilt (com KSP) |
| Navegação | Navigation Compose com rotas type-safe |
| Assíncrono | Coroutines e Flow |
| Rede | Retrofit + OkHttp + kotlinx.serialization |
| Imagens | Coil 3 (`AsyncImage`) para exibir as fotos dos pratos |
| Foto | Seletor de arquivos do Android (`OpenDocument`, `image/*`) e captura pela câmera via Activity Result |
| Build | Gradle Kotlin DSL + version catalog |
| minSdk | 26 (Android 8.0) |
| targetSdk / compileSdk | a versão estável mais recente no início da implementação |
| Testes | JUnit, kotlinx-coroutines-test, Compose UI testing |

## IA: Gemini lendo a foto
- A IA do app é o **Gemini**, chamado direto pela **API REST** com Retrofit. Não há servidor intermediário.
- A chave é `GEMINI_API_KEY`, em `local.properties`, exposta via `BuildConfig` (conforme a skill). A limitação de a chave ficar extraível do APK foi aceita para este projeto.
- Os modelos ficam definidos num único lugar (`GeminiConfig`, em `core/network`), para poderem ser trocados sem mexer nas features: um modelo multimodal de texto e um modelo de imagem (`gemini-3.1-flash-lite-image`, desde a Entrega 4).
- São três tipos de chamada, uma para cada etapa do fluxo:
  1. **Reconhecer ingredientes:** envia a foto (reduzida e comprimida antes do envio) e recebe a lista de ingredientes, cada um com um emoji que o represente.
  2. **Sugerir receitas:** envia a lista **já editada pelo usuário** e recebe exatamente 3 receitas, cada uma com nome, descrição curta, tempo de preparo, dificuldade, ingredientes usados, ingredientes que faltam e passo a passo.
  3. **Foto do prato:** depois que as receitas chegam, pede ao modelo de imagem as 3 fotos em paralelo. Cada foto é gerada uma vez, guardada no cache e usada no cartão e no detalhe. Se falhar, a tela mantém a área ilustrada com ícone; a falha não vira estado de erro.
- As respostas são pedidas em **JSON estruturado** (com schema de resposta) e convertidas em DTOs na camada `data`, depois em modelos de domínio. Prompts e textos da resposta em pt-BR.
- Falhas (sem internet, chave inválida, limite de uso, resposta fora do formato, foto sem ingredientes) viram erros do domínio e aparecem como estado de erro na tela, com opção de tentar de novo.

## Telas = Stitch
Cada tela do app corresponde a uma tela do projeto do Stitch **"Geladeira Chef App"** (id `17908751719867038432`). Layout, hierarquia, textos, cores e tipografia seguem o Stitch, traduzidos para Compose e Material 3 (o tema em `core/designsystem` sai das cores e fontes do Stitch).

| Tela do Stitch | Feature | Composables |
|---|---|---|
| 1. Tela inicial | `capture` | `CaptureRoute` / `CaptureScreen` |
| 2. Ingredientes reconhecidos | `ingredients` | `IngredientsRoute` / `IngredientsScreen` |
| 3. Receitas sugeridas | `recipes` | `RecipesRoute` / `RecipesScreen` |
| 4. Detalhe da receita | `recipes` | `RecipeDetailRoute` / `RecipeDetailScreen` |

- Não se cria tela que não exista no Stitch. Carregamento, erro, lista vazia e permissão de câmera negada são **estados** dessas 4 telas (no `UiState`), desenhados no mesmo estilo visual.
- Se uma tela nova for necessária, ela é criada primeiro no Stitch e depois implementada.
- Antes de implementar uma tela, consulte a tela correspondente no Stitch (via MCP do Stitch) e compare o resultado com ela.

## Dados entre telas
Sem persistência (não há histórico nem favoritos). A foto, a lista de ingredientes e as receitas sugeridas vivem em memória durante o fluxo, compartilhadas pelos repositórios (singletons do Hilt). A navegação passa só IDs ou dados simples.
