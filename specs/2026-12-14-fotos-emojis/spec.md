# Entrega 4 — Foto do prato e emoji nos ingredientes

Duas melhorias visuais para aproximar as telas 2, 3 e 4 do Stitch "Geladeira Chef App". Segue [tecnologia.md](../tecnologia.md) e a skill `android-architecture`. Branch `feature/fotos-emojis`.

## Requisitos
- **R1. Foto do prato:** cada uma das 3 receitas ganha uma foto gerada por um modelo de imagem do Gemini, usando a mesma `GEMINI_API_KEY`. O prompt pede uma foto de comida realista com o nome e a descrição da receita, sem texto nem pessoas.
- **R2. Modelo de imagem:** `gemini-3.1-flash-lite-image` (Nano Banana 2 Lite). É estável, e a documentação oficial o descreve como "o modelo de imagem do Gemini mais rápido e mais barato", o que basta para fotos de cartão. Fica definido num só lugar (`GeminiConfig.imageModel`). A chamada é o mesmo `generateContent` do app, com `generationConfig.responseModalities = ["IMAGE"]` e `imageConfig.aspectRatio = "16:9"`; a imagem vem em `inlineData`.
- **R3. Quando e quantas:** as 3 fotos são pedidas em paralelo, só depois que as receitas chegam. Cada foto é gerada uma vez: fica num arquivo do cache, e o cartão (tela 3) e o detalhe (tela 4) usam o mesmo arquivo. Se o detalhe abrir enquanto a foto ainda está sendo gerada, ele espera a mesma geração, sem pedir outra.
- **R7. Sem fotos de execuções anteriores** (ajuste, branch `fix/cache-fotos`): quando chegam receitas novas do Gemini, as fotos das anteriores são apagadas (arquivos e gerações em memória). O arquivo da foto leva o id e um resumo do conteúdo da receita (nome + descrição), então um arquivo antigo com o mesmo id, ou posto ali por fora, nunca é aceito. Se o arquivo sumir com o app aberto, a foto é gerada de novo em vez de reaproveitar o caminho guardado. Receitas reaproveitadas do cache (mesma lista, volta do detalhe, morte do processo) mantêm as fotos.
- **R4. Exibição:** enquanto a foto não chega, aparece a área ilustrada atual (degradê com ícone). Quando chega, a foto a substitui. Se a geração falhar (sem cota, erro, bloqueio), o ícone fica.
- **R5. Descrição da receita:** o pedido de receitas passa a trazer `descricao`, uma frase curta sobre o prato, usada no prompt da foto. Receitas guardadas antes desta entrega continuam abrindo, com descrição vazia.
- **R6. Emoji nos ingredientes (tela 2):** a mesma chamada que reconhece a foto devolve, para cada item, `{"nome", "emoji"}`, por exemplo 🥔 para batata e 🫑 para pimentão. O emoji aparece no lugar do ícone genérico. Se vier vazio ou inválido (letras, texto longo, nada que seja símbolo), fica o ícone atual. Ingredientes adicionados à mão usam o ícone. Os emojis sobrevivem à rotação e à morte do processo junto com a lista.

## Plano
- `core/network/gemini`: `GenerationConfig.responseModalities` + `ImageConfig`, `GeminiConfig.imageModel` e `GeminiClient.generateImage(prompt, aspectRatio)`, com o mesmo mapeamento de erros do `generateJson`.
- Catálogo: Coil 3.7.0 (`coil-compose`), já previsto no `tecnologia.md` para exibir fotos.
- `feature/recipes`: `Recipe.description`; `domain/RecipeImageRepository` + `GetRecipeImageUseCase`; `data/RecipeImageRemoteDataSource` (prompt) e `data/RecipeImageRepositoryImpl` (`@Singleton`, arquivo em `cache/fotos_receitas/`, uma geração por receita); `RecipesViewModel` e `RecipeDetailViewModel` levam o caminho da foto no estado; `RecipePhoto` mostra a foto sobre o `RecipeArt`.
- `feature/ingredients`: `domain/Ingredient(name, emoji)` e `IngredientEmoji` (validação); schema e prompt com `nome` e `emoji`; `IngredientsUiState.Ready.emojis`; item da lista com o emoji.
- Testes JVM: `GeminiClient.generateImage` (corpo do pedido, bytes, erros), repositório de fotos (uma geração por receita, reuso do arquivo, falha devolve nulo), ViewModels com fotos, data source e use case de ingredientes com emoji, validação de emoji.
- Testes instrumentados: fakes de fotos (sem foto) e de emojis; tela 2 mostra o emoji; telas 3 e 4 continuam com o ícone sem foto.

## Validação
| # | Como | Esperado |
|---|---|---|
| V1 | `./gradlew assembleDebug lintDebug` | build ok, 0 erros |
| V2 | `./gradlew testDebugUnitTest` | todos os testes JVM passam |
| V3 | Testes instrumentados (`am instrument`) | todos passam |
| V4 | Emulador com a chave: foto → tela 2 | emojis ao lado dos ingredientes reconhecidos |
| V5 | Emulador com a chave: tela 3 e tela 4 | ícone enquanto carrega; foto quando chega (ou ícone, se a geração falhar); a mesma foto no cartão e no detalhe, sem nova geração |
| V6 | Regras: `.java`, `res/layout`, chave, cores fixas e `.sp` fora do tema, `git diff --name-status main` | nenhum / nenhum / fora do Git / nenhuma / só `A` e `M` |

## Resultado (2026-12-14)
| # | Status | Observação |
|---|---|---|
| V1 | aprovado | 0 erros; os 3 avisos já aceitos |
| V2 | aprovado | 66 testes JVM (20 novos): `GeminiClientTest` +6 (imagem), `RecipeImageRepositoryTest` 6, ViewModels de receitas +4, ingredientes +4 |
| V3 | aprovado | 34 testes instrumentados (4 novos: emoji na tela 2, foto no cartão, cartão sem foto, foto no detalhe). Numa rodada o `GeminiSmokeTest` falhou com HTTP 503 do próprio Gemini; sozinho, passou 3 vezes seguidas |
| V4 | aprovado | Foto real → 17 ingredientes, todos com emoji (🥛 Leite, 💧 Água, 🧃 Suco de laranja, 🍏 Maçã verde, 🍋 Limão, 🍊 Laranja…) |
| V5 | parcial | **A chave atual não gera imagens:** os modelos de imagem (`gemini-3.1-flash-lite-image`, `gemini-3.1-flash-image`, `gemini-nano-banana-3`, `gemini-2.5-flash-image`) respondem HTTP 429 com cota "limit: 0" no plano gratuito. No app, as 3 receitas chegaram (com `descricao`), as fotos foram pedidas, falharam e os cartões ficaram com o ícone, como pede R4. A exibição foi conferida com uma imagem de teste posta no arquivo que o repositório usa: depois da morte do processo, o cartão 1 e o detalhe mostraram a mesma imagem, sem nova geração, e os outros cartões ficaram com o ícone. A geração real fica pendente até a chave ter cota para imagens (faturamento ativado no Google AI Studio) |
| V6 | aprovado | 0 `.java`, 0 `res/layout`, chave fora do Git e dos fontes, nenhuma cor fixa ou `.sp` fora do tema; só `A` e `M` |

Formato do pedido de imagem: segue a referência REST do `generateContent` (`generationConfig.responseModalities` com `IMAGE`, `imageConfig.aspectRatio`, imagem em `Part.inlineData`). A documentação nova do Gemini mostra os exemplos de imagem na Interactions API, mas o `generateContent` continua na referência; como a cota zerada impede a chamada real, o formato só será confirmado na primeira geração com cota.

### Ajuste R7 — cache de fotos (2026-12-14)
Defeito: a imagem de teste usada na V5 continuou no primeiro cartão mesmo depois de o arquivo ser apagado, porque o processo do app seguia aberto com o caminho em memória (repositório e estado da tela) e a imagem no cache de memória do Coil. O mesmo mecanismo permitia um defeito real: os ids das receitas vêm da lista de ingredientes, então voltar a uma lista já usada gerava receitas novas com ids antigos, que herdariam as fotos antigas.

| # | Como | Status | Observação |
|---|---|---|---|
| A1 | `./gradlew assembleDebug lintDebug` | aprovado | 0 erros; os 3 avisos já aceitos |
| A2 | `./gradlew testDebugUnitTest` | aprovado | 72 testes JVM (6 novos): receitas novas limpam as fotos e as reaproveitadas não; falha ao sugerir não limpa; arquivo antigo com o mesmo id é ignorado; mesmo id com conteúdo novo gera outra foto; `clear` apaga arquivos e esquece gerações (inclusive falhas); arquivo que sumiu é gerado de novo |
| A3 | Testes instrumentados (`am instrument`) | aprovado | 34 testes |
| A4 | Emulador | aprovado | Depois de reinstalar, o app abre limpo e `cache/fotos_receitas/` está vazia |
