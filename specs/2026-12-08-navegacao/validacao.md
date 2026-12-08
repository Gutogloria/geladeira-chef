# Validação — Navegação (Fase 4)

## Pré-requisitos do ambiente
Os mesmos das fases anteriores: Android SDK em `D:\Android\Sdk` com a plataforma 37.2, JDK 17+ e o emulador `Medium_Phone_API_37.0` ligado.

## Verificações automáticas
| # | Comando | Esperado | Requisito |
|---|---|---|---|
| V1 | `./gradlew assembleDebug` | BUILD SUCCESSFUL, sem avisos de compilação | RT1–RT5 |
| V2 | `./gradlew lintDebug` | 0 erros | RT5 |
| V3 | `./gradlew connectedDebugAndroidTest` | `GeladeiraChefNavHostTest`, `MainActivityTest` e os testes das fases anteriores passam | RF1–RF4, RT6 |

## Verificações no emulador
| # | Como | Esperado | Requisito |
|---|---|---|---|
| V4 | `./gradlew installDebug` e abrir o app | Tela 1: "Geladeira Chef" no topo, título "Tela inicial" e botão | RF1, RF2 |
| V5 | Tocar no botão de cada tela | Passa por "Ingredientes reconhecidos", "Receitas sugeridas" e "Detalhe da receita", que mostra "Receita: exemplo" | RF2, RF3 |
| V6 | Na tela 4, girar o aparelho | Continua na tela 4, com "Receita: exemplo" | RF5 |
| V7 | Voltar do sistema 4 vezes | 4 → 3 → 2 → 1 e, no último, o app fecha | RF4 |

## Regras inegociáveis
| # | Checagem | Esperado |
|---|---|---|
| V8 | `*.java` em `app/src`, pasta `res/layout` | nenhum / não existe |
| V9 | `local.properties` ignorado, nenhuma chave nos arquivos | ok |
| V10 | `Color(0x` e `.sp` fora de `core/designsystem`; textos literais em `Text(` nas telas | nenhum |
| V11 | `git diff --name-status main` | só `A` e `M` |

## Resultado
| Verificação | Status | Observação |
|---|---|---|
| V1 | aprovado (2026-12-08) | sem avisos de compilação |
| V2 | aprovado (2026-12-08) | 0 erros; 3 avisos aceitos: os 2 das fases anteriores e o mesmo `NewerVersionAvailable` (Kotlin 2.5.0) para o plugin de serialização |
| V3 | aprovado (2026-12-08) | 13 testes no emulador `Medium_Phone_API_37.0`: `GeladeiraChefNavHostTest` (3), `MainActivityTest` (2), `GeladeiraChefThemeTest` (6, com o novo teste de peso da Inter) e `DispatchersModuleTest` (2) |
| V4 | aprovado (2026-12-08) | "Geladeira Chef", "Tela inicial" e o botão "Ir para ingredientes" |
| V5 | aprovado (2026-12-08) | toques pelo adb passam pelas 4 telas; a tela 4 mostra "Receita: exemplo" |
| V6 | aprovado (2026-12-08) | em paisagem segue na tela 4 com "Receita: exemplo" |
| V7 | aprovado (2026-12-08) | voltar 4 → 3 → 2 → 1; no 4º voltar o launcher fica em primeiro plano; nenhum crash |
| V8 | aprovado (2026-12-08) | nenhum `.java`; `res/layout` não existe |
| V9 | aprovado (2026-12-08) | `local.properties` ignorado; nenhuma chave |
| V10 | aprovado (2026-12-08) | nenhuma `Color(0x` nem `.sp` fora de `core/designsystem`; nenhum `Text("...")` literal nas telas |
| V11 | aprovado (2026-12-08) | `git diff --name-status main`: só `A` e `M` |

Durante a V4 a captura mostrou que os textos em Inter 500/600 saíam com peso 400, um bug da Fase 3. A correção e o teste de regressão estão descritos no [plano](plano.md#correção-da-fase-3-feita-nesta-fase).
