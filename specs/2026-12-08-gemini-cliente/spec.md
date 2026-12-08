# Entrega 1 — Chave e cliente do Gemini

Agrupa a Fase 5 do [roteiro](../roteiro.md). Segue [tecnologia.md](../tecnologia.md) (seção "IA: Gemini lendo a foto") e a skill `android-architecture`. Branch `feature/gemini-cliente`.

## Requisitos
- **R1.** `GEMINI_API_KEY` lida do `local.properties` e exposta como `BuildConfig.GEMINI_API_KEY`. Sem a chave, o app compila e o cliente falha com erro de chave ausente, sem fazer a chamada.
- **R2.** Cliente em `core/network` que chama `POST /v1beta/models/{modelo}:generateContent` com a chave no cabeçalho `x-goog-api-key` (nunca na URL), envia texto e, opcionalmente, uma imagem em base64 (`inlineData`), e pede **JSON estruturado** (`responseMimeType = application/json` + `responseJsonSchema`).
- **R3.** Modelo definido num só lugar: `gemini-3.5-flash-lite`, o modelo estável indicado pela documentação para projetos novos em 2026-12-08.
- **R4.** Falhas viram `AiFailure` (Kotlin puro, em `core/common`): sem internet, chave ausente, chave inválida, limite de uso, serviço fora do ar, conteúdo bloqueado e resposta vazia ou fora do formato.
- **R5.** Permissão `INTERNET`. Sem log de requisições, para a chave e as fotos não irem para o logcat.

## Plano
- Catálogo: Retrofit 3.0.0 + `converter-kotlinx-serialization`, OkHttp 5.5.1, kotlinx-serialization-json 1.13.0; testes com JUnit 4.13.2, kotlinx-coroutines-test 1.11.0 e MockWebServer 5.5.1.
- `app/build.gradle.kts`: lê o `local.properties`, cria o `buildConfigField` e liga `buildConfig = true`.
- `core/network/gemini/`: `GeminiApi` (Retrofit), DTOs (`GeminiModels.kt`), `GeminiConfig` (chave, modelo, URL), `GeminiClient.generateJson(prompt, schema, image?)` e `ApiKeyInterceptor`.
- `core/network/di/NetworkModule.kt`: fornece `Json`, `OkHttpClient` (timeouts de 60 s para análise de foto), `Retrofit`, `GeminiApi` e `GeminiConfig`.
- `core/common/AiFailure.kt`: os tipos de falha.
- Testes JVM do `GeminiClient` contra MockWebServer e um teste instrumentado de fumaça (`GeminiSmokeTest`) que só roda se houver chave.

## Validação
| # | Como | Esperado |
|---|---|---|
| V1 | `./gradlew assembleDebug lintDebug` | build ok, 0 erros de lint |
| V2 | `./gradlew testDebugUnitTest` | testes do `GeminiClient` passam: cabeçalho da chave, modelo na URL, schema e imagem no corpo, leitura do JSON e mapeamento de cada erro |
| V3 | `./gradlew connectedDebugAndroidTest` | testes anteriores passam; o `GeminiSmokeTest` passa com chave ou é ignorado sem ela |
| V4 | `git grep` pela chave e `git check-ignore local.properties` | chave fora do Git |
| V5 | `git diff --name-status main` | só `A` e `M` |

## Resultado (2026-12-08)
| # | Status | Observação |
|---|---|---|
| V1 | aprovado | 0 erros; os 3 avisos já aceitos (ícone, Kotlin 2.5.0 para os plugins compose e serialization) |
| V2 | aprovado | `GeminiClientTest`: 14 testes |
| V3 | aprovado | 13 testes anteriores passam. O `GeminiSmokeTest` foi ignorado até a chave ser configurada; com a chave, passou (chamada real ao `gemini-3.5-flash-lite` em cerca de 10 s, JSON no formato pedido) |
| V4 | aprovado | `local.properties` ignorado; nenhuma chave no Git |
| V5 | aprovado | 10 `A`, 3 `M` |

Observação: a documentação do Gemini não mostra um exemplo completo de `generateContent` com `responseJsonSchema`. O formato usado segue a referência REST (`GenerationConfig.responseJsonSchema`, `Part.inlineData {mimeType, data}`), e o `GeminiSmokeTest` confirma o formato na primeira execução com chave.
