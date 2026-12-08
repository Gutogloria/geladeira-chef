# Entrega 2 — Foto da geladeira e lista de ingredientes

Agrupa as fases 6 a 12 do [roteiro](../roteiro.md). Telas 1 e 2 do Stitch "Geladeira Chef App". Segue [tecnologia.md](../tecnologia.md) e a skill `android-architecture`. Branch `feature/foto-ingredientes`.

## Requisitos
- **R1. Tela inicial (Stitch 1):** fundo pastel em degradê, cabeçalho com a marca, selo "Receitas em segundos", título "O que tem na sua geladeira hoje?", texto de apoio, botões "Tirar foto da geladeira" (principal) e "Escolher da galeria" (secundário) e o rodapé com 1. Fotografe, 2. Confirme e 3. Cozinhe.
- **R2. Câmera:** usa o app de câmera do aparelho (`TakePicture`) salvando num arquivo do cache, compartilhado via `FileProvider`. Como o app não declara a permissão `CAMERA`, não há pedido de permissão. Se o aparelho não tiver app de câmera, aparece um aviso. A foto pendente sobrevive à morte do processo enquanto a câmera está aberta.
- **R3. Galeria:** seletor de arquivos do Android (`OpenDocument` com `image/*`), sem permissão de armazenamento. Ele abre direto com pastas como Downloads, onde ficam as imagens arrastadas para o emulador (antes era o Photo Picker, que só mostra a galeria de mídia; ver os ajustes no fim).
- **R4. Envio ao Gemini:** a foto é reduzida (lado maior até 1280 px, JPEG 85) e enviada com um pedido em pt-BR. A resposta é um JSON `{"ingredientes": [..]}`, e os nomes são limpos: sem vazios, sem repetidos (ignorando maiúsculas) e com a primeira letra maiúscula.
- **R5. Ingredientes reconhecidos (Stitch 2):** barra com voltar, "Etapa 2 de 4", título e contador de itens; título "Confira sua lista"; campo "Adicionar outro ingrediente" com o botão "Adicionar"; lista com botão de remover em cada item; botão fixo "Sugerir receitas", desligado com a lista vazia.
- **R6. Estados da tela 2:** carregando ("Analisando sua foto…"), erro com mensagem para cada `AiFailure` e "Tentar de novo", e lista vazia (nenhum ingrediente reconhecido), em que ainda dá para adicionar à mão.
- **R7. Navegação:** `IngredientsDestination(photoUri)` e `RecipesDestination(ingredients)`. A lista editada vai para a tela 3, que continua provisória até a Entrega 3. A lista editada sobrevive à rotação e à morte do processo (`SavedStateHandle`) sem chamar o Gemini de novo.

## Plano
- Dependências: `hilt-lifecycle-viewmodel-compose` 1.4.0 (`hiltViewModel` com *assisted injection*) e `lifecycle-runtime-compose` 2.11.1 (`collectAsStateWithLifecycle`).
- Ícones Material Symbols (oficiais, `google/material-design-icons`) como vetores em `res/drawable`.
- `feature/capture`: `domain/PhotoStorage`, `data/CachePhotoStorage`, `di/CaptureModule`, `ui/CaptureViewModel` + `CaptureUiState` + `CaptureRoute` + `CaptureScreen`.
- `feature/ingredients`: `domain/` (`IngredientRepository`, `RecognizeIngredientsUseCase`, `IngredientNames`), `data/` (`PhotoEncoder`, `IngredientRemoteDataSource`, `IngredientRepositoryImpl`), `di/IngredientsModule`, `ui/` (`IngredientsViewModel` com fábrica assistida, `IngredientsUiState`, `IngredientsRoute`, `IngredientsScreen`).
- `core/designsystem/component/`: barra superior das etapas, estado de carregando e estado de erro, além da mensagem de cada `AiFailure`.
- Testes JVM: `CaptureViewModelTest`, `IngredientsViewModelTest`, `RecognizeIngredientsUseCaseTest` e `IngredientRemoteDataSourceTest`, com `MainDispatcherRule` e fakes.
- Testes instrumentados: `GeladeiraChefNavHostTest` reescrito com Hilt e repositório fake (`@TestInstallIn`), fluxo 2 → 3 com a lista; testes de tela de `CaptureScreen` e `IngredientsScreen`.

## Validação
| # | Como | Esperado |
|---|---|---|
| V1 | `./gradlew assembleDebug lintDebug` | build ok, 0 erros |
| V2 | `./gradlew testDebugUnitTest` | todos os testes JVM passam |
| V3 | `./gradlew connectedDebugAndroidTest` | todos os testes instrumentados passam |
| V4 | Emulador: abrir o app | Tela 1 igual ao Stitch (degradê, título serifado, 2 botões, rodapé) |
| V5 | Emulador: "Escolher da galeria" e escolher uma foto | Vai para a tela 2. Sem chave: mensagem de chave não configurada com "Tentar de novo". Com chave: lista de ingredientes |
| V6 | Emulador: "Tirar foto da geladeira" | Abre a câmera; ao confirmar, vai para a tela 2 |
| V7 | Regras: `.java`, `res/layout`, chave, cores fixas fora do tema, `git diff --name-status main` | nenhum / nenhum / fora do Git / nenhuma / só `A` e `M` |

## Resultado (2026-12-08)
| # | Status | Observação |
|---|---|---|
| V1 | aprovado | 0 erros; avisos aceitos: ícone do app, Kotlin 2.5.0 para os plugins e 5 ícones que só serão usados nas telas 3 e 4 (Entrega 3) |
| V2 | aprovado | 34 testes JVM (`GeminiClientTest` 14, `CaptureViewModelTest` 6, `IngredientsViewModelTest` 7, `RecognizeIngredientsUseCaseTest` 4, `IngredientRemoteDataSourceTest` 3) |
| V3 | aprovado | 24 testes instrumentados; o `GeminiSmokeTest` foi ignorado porque ainda não há chave |
| V4 | aprovado | Tela 1 igual ao Stitch: degradê pastel, marca, selos, título Gilda, 2 botões e rodapé |
| V5 | aprovado sem chave | Photo Picker → tela 2 → "A chave do Gemini não está configurada" + "Tentar de novo". O caminho com chave (lista real) fica pendente até a `GEMINI_API_KEY` ser configurada |
| V6 | aprovado | Câmera do emulador abre, a foto é confirmada e o app volta para a tela 2 com a foto lida |
| V7 | aprovado | 0 `.java`, 0 `res/layout`, chave fora do Git, nenhuma cor fixa ou `.sp` fora do tema, 47 `A` / 12 `M` |

Defeito encontrado e corrigido na validação: com `inJustDecodeBounds` o `BitmapFactory.decodeStream` sempre devolve `null`, e o encoder tratava isso como foto ilegível. Coberto agora por `AndroidPhotoEncoderTest`.

Ajuste (branch `fix/galeria-seletor-arquivos`): o Photo Picker não mostrava as imagens arrastadas para o emulador, que vão para Downloads e não entram na galeria de mídia. "Escolher da galeria" passou a abrir o seletor de arquivos (`ActivityResultContracts.GetContent`, `image/*`). O resto do fluxo não muda: o URI escolhido vai para `CaptureViewModel.onGalleryPhotoPicked`, e cancelar não faz nada.

| # | Como | Esperado |
|---|---|---|
| A1 | `./gradlew assembleDebug lintDebug` | build ok, 0 erros |
| A2 | `./gradlew testDebugUnitTest` | todos os testes JVM passam |
| A3 | Testes instrumentados (`am instrument`) | todos passam |
| A4 | Emulador: arrastar uma imagem, tocar em "Escolher da galeria" | O seletor de arquivos abre, Downloads aparece e a imagem leva à tela 2 |

| # | Status | Observação |
|---|---|---|
| A1 | aprovado | 0 erros; os 3 avisos já aceitos |
| A2 | aprovado | 46 testes JVM |
| A3 | aprovado | 30 testes instrumentados, incluindo o `GeminiSmokeTest` com a chave |
| A4 | aprovado, com um toque a mais | No emulador (API 37), o próprio Android redireciona `GET_CONTENT` com `image/*` para a tela do Photo Picker, e a imagem em Downloads não aparece na grade. O menu ⋮ → "Browse…" abre o seletor de arquivos; em Downloads, a imagem enviada aparece, e escolhê-la levou à tela 2 com 23 ingredientes reconhecidos pelo Gemini |

Ajuste 2 (branch `fix/galeria-open-document`): para tirar o toque a mais, "Escolher da galeria" passou a usar `ActivityResultContracts.OpenDocument` com `image/*` (`ACTION_OPEN_DOCUMENT`), que o Android não redireciona ao Photo Picker. A skill `android-architecture` cita essa escolha. Mesmas validações A1 a A4:

| # | Status | Observação |
|---|---|---|
| A1 | aprovado | 0 erros; os 3 avisos já aceitos |
| A2 | aprovado | 46 testes JVM |
| A3 | aprovado | 30 testes instrumentados. Numa das rodadas o `GeminiSmokeTest` falhou: era um erro momentâneo do próprio Gemini. Sozinho, ele passou 6 vezes seguidas |
| A4 | aprovado | O botão abre direto o seletor de arquivos em Downloads; a imagem enviada leva à tela 2. O Gemini estava instável ("O Gemini está fora do ar…"); após "Tentar de novo", vieram 20 ingredientes, o que mostra que o app continua lendo a imagem escolhida |
