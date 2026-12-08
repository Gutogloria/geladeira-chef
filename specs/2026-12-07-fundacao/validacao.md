# Validação — Fundação (Fase 1: projeto vazio)

## Pré-requisitos do ambiente
- Android Studio instalado, com o Android SDK em `D:\Android\Sdk` (apontado pelo `sdk.dir` do `local.properties`) e a plataforma da API 37.2 (`platforms;android-37.2`).
- Um emulador (AVD) com API 26 ou maior, ou um aparelho com depuração USB.
- JDK 17 (já instalado). Abrir o projeto no Android Studio uma vez cria o `local.properties` com o `sdk.dir`.

## Verificações automáticas
Rodar na raiz do projeto:

| # | Comando | Esperado | Requisito |
|---|---|---|---|
| V1 | `./gradlew assembleDebug` | BUILD SUCCESSFUL e APK em `app/build/outputs/apk/debug/` | RT1–RT8 |
| V2 | `./gradlew lintDebug` | sem erros | RT7, RT8 |
| V3 | `./gradlew connectedDebugAndroidTest` (com emulador ligado) | `MainActivityTest` passa | RF1, RT9 |

## Verificações manuais
| # | Como | Esperado | Requisito |
|---|---|---|---|
| V4 | Instalar e abrir o app no emulador | Abre sem travar e mostra "Geladeira Chef" | RF1, RT6 |
| V5 | Olhar o ícone no launcher | O nome exibido é "Geladeira Chef" | RF2 |
| V6 | Girar o emulador | O texto continua na tela, sem travar | RT6 |

## Regras inegociáveis
| # | Checagem | Esperado |
|---|---|---|
| V7 | Procurar arquivos `*.java` no projeto | nenhum |
| V8 | Procurar a pasta `res/layout` | não existe |
| V9 | `git status` e `git check-ignore local.properties` | `local.properties` ignorado e nenhuma chave nos arquivos versionados |
| V10 | `gradle/libs.versions.toml` | toda versão de dependência e plugin está no catálogo, nenhuma solta nos `build.gradle.kts` |

## Resultado
| Verificação | Status | Observação |
|---|---|---|
| V1 | aprovado (2026-12-07) | `app-debug.apk` gerado. A primeira tentativa falhou porque o Compose BOM exige compileSdk ≥ 37.1; corrigido com a plataforma 37.2 |
| V2 | aprovado (2026-12-07) | 0 erros, 2 avisos aceitos: `MissingApplicationIcon` (ícone fora desta fase) e `NewerVersionAvailable` (Kotlin 2.5.0 existe; mantido 2.4.21) |
| V3 | aprovado (2026-12-07) | `MainActivityTest.mostraONomeDoApp` passou no emulador `Medium_Phone_API_37.0` (API 37) |
| V4 | aprovado (2026-12-07) | abre em cold start e mostra "Geladeira Chef" centralizado, edge-to-edge |
| V5 | aprovado (2026-12-07) | `application-label` do APK é "Geladeira Chef" |
| V6 | aprovado (2026-12-07) | em paisagem o texto continua na tela, o processo segue vivo e não há crash no logcat |
| V7 | aprovado (2026-12-07) | nenhum `.java` |
| V8 | aprovado (2026-12-07) | `res/layout` não existe |
| V9 | aprovado (2026-12-07) | `local.properties` ignorado pela linha 7 do `.gitignore` |
| V10 | aprovado (2026-12-07) | nenhuma coordenada com versão nos `.kts` |

Já verificado sem o SDK (2026-12-07): o wrapper baixa o Gradle 9.9.3 (checksum conferido), os scripts configuram sem erro, todas as dependências de `debugRuntimeClasspath` resolvem e o Kotlin Gradle Plugin fica alinhado em 2.4.21.

Ao fazer o commit, marcar `gradlew` como executável: `git add --chmod=+x gradlew`.

A fase só é concluída, com commit, quando todas as linhas estiverem aprovadas.
