# Validação — Hilt (Fase 2)

## Pré-requisitos do ambiente
Os mesmos da Fase 1: Android SDK em `D:\Android\Sdk` com a plataforma 37.2, JDK 17 ou maior e o emulador `Medium_Phone_API_37.0` (ou um aparelho com API 26+).

## Verificações automáticas
| # | Comando | Esperado | Requisito |
|---|---|---|---|
| V1 | `./gradlew assembleDebug` | BUILD SUCCESSFUL, sem `kapt` nas tarefas (`kspDebugKotlin` roda) | RT1–RT5 |
| V2 | `./gradlew lintDebug` | 0 erros | RT1–RT5 |
| V3 | `./gradlew connectedDebugAndroidTest` (emulador ligado) | `MainActivityTest` e `DispatchersModuleTest` passam | RF1, RT6, RT7 |

## Verificações no emulador
| # | Como | Esperado | Requisito |
|---|---|---|---|
| V4 | Instalar (`./gradlew installDebug`) e abrir o app | Abre sem travar e mostra "Geladeira Chef" | RF1, RT3 |
| V5 | Com o app aberto: `adb shell dumpsys activity processes com.geladeirachef \| findstr "class="` | A Application do processo é `class=com.geladeirachef.GeladeiraChefApp` | RT2 |
| V6 | `adb logcat -b crash -d` depois de abrir e girar a tela | Nenhum crash do `com.geladeirachef` (um erro de Hilt mal configurado derruba o app na abertura) | RT2, RT3 |

## Regras inegociáveis
| # | Checagem | Esperado |
|---|---|---|
| V7 | Arquivos `*.java` versionados ou em `app/src` | nenhum |
| V8 | Pasta `res/layout` | não existe |
| V9 | `local.properties` ignorado e nenhuma chave nos arquivos versionados | ok |
| V10 | Versões fora do `libs.versions.toml` nos `.kts` | nenhuma |
| V11 | Nenhum arquivo apagado, movido ou renomeado em relação ao `main` (`git diff --name-status main`) | só `A` e `M` |

## Resultado
| Verificação | Status | Observação |
|---|---|---|
| V1 | aprovado (2026-12-08) | `kspDebugKotlin`, `hiltJavaCompileDebug` e `kspDebugAndroidTestKotlin` rodam; nenhuma tarefa de kapt |
| V2 | aprovado (2026-12-08) | 0 erros; os mesmos 2 avisos aceitos na Fase 1 (`MissingApplicationIcon`, `NewerVersionAvailable` do Kotlin 2.5.0) |
| V3 | aprovado (2026-12-08) | 3 testes no emulador `Medium_Phone_API_37.0`: `MainActivityTest.mostraONomeDoApp`, `DispatchersModuleTest.ioDispatcherEhDispatchersIo` e `defaultDispatcherEhDispatchersDefault` |
| V4 | aprovado (2026-12-08) | cold start sem erro, "Geladeira Chef" na tela |
| V5 | aprovado (2026-12-08) | `class=com.geladeirachef.GeladeiraChefApp` |
| V6 | aprovado (2026-12-08) | depois de girar para paisagem o processo segue o mesmo (pid igual) e o buffer de crash está vazio |
| V7 | aprovado (2026-12-08) | nenhum `.java` versionado nem em `app/src` |
| V8 | aprovado (2026-12-08) | `res/layout` não existe |
| V9 | aprovado (2026-12-08) | `local.properties` ignorado; nenhuma chave nos arquivos |
| V10 | aprovado (2026-12-08) | nenhuma versão fora do catálogo |
| V11 | aprovado (2026-12-08) | `git diff --name-status main` só tem `A` e `M` |

Ajuste feito durante a validação: o `MainActivityTest` passou a importar `androidx.compose.ui.test.junit4.v2.createAndroidComposeRule`, porque a versão antiga foi descontinuada e gerava aviso de compilação.

A fase só é concluída, com commit, quando todas as linhas estiverem aprovadas.
