# Validação — Tema do Stitch (Fase 3)

## Pré-requisitos do ambiente
Os mesmos das fases anteriores: Android SDK em `D:\Android\Sdk` com a plataforma 37.2, JDK 17+ e o emulador `Medium_Phone_API_37.0`.

## Verificações automáticas
| # | Comando | Esperado | Requisito |
|---|---|---|---|
| V1 | `./gradlew assembleDebug` | BUILD SUCCESSFUL | RT1–RT10 |
| V2 | `./gradlew lintDebug` | 0 erros | RT5, RT6, RT9 |
| V3 | `./gradlew connectedDebugAndroidTest` (emulador ligado) | `GeladeiraChefThemeTest` e os testes das fases anteriores passam | RT2–RT5, RT12 |

## Verificações no emulador
| # | Como | Esperado | Requisito |
|---|---|---|---|
| V4 | `adb shell cmd uimode night no`, instalar e abrir o app | Fundo `#FAF9F5`, "Geladeira Chef" em Gilda Display (serifada), ícones escuros na barra de status | RF1, RF2 |
| V5 | `adb shell cmd uimode night yes` e abrir o app de novo | Fundo `#121412`, texto claro, ícones claros na barra de status, sem piscar branco ao abrir | RF1, RF3, RT9 |
| V6 | Abrir `ThemePreview.kt` no Android Studio (painel Split/Design) | Previews claro e escuro com as amostras de cor e os estilos de texto | RT11 |
| V7 | `adb shell cmd uimode night no` | Volta ao modo claro | — |

## Regras inegociáveis
| # | Checagem | Esperado |
|---|---|---|
| V8 | `*.java` em `app/src`, pasta `res/layout` | nenhum / não existe |
| V9 | `local.properties` ignorado, nenhuma chave nos arquivos | ok |
| V10 | `Color(0x` e `.sp` fora de `core/designsystem` em `app/src/main` | nenhum |
| V11 | `git diff --name-status main` | só `A` e `M` |

## Resultado
| Verificação | Status | Observação |
|---|---|---|
| V1 | aprovado (2026-12-08) | sem avisos de compilação |
| V2 | aprovado (2026-12-08) | 0 erros; os mesmos 2 avisos aceitos nas fases anteriores |
| V3 | aprovado (2026-12-08) | 8 testes no emulador `Medium_Phone_API_37.0`: os 5 do `GeladeiraChefThemeTest`, `MainActivityTest` e os 2 do `DispatchersModuleTest` |
| V4 | aprovado (2026-12-08) | pixel de fundo `#FAF9F5`; título em Gilda Display; ícones escuros na barra de status |
| V5 | aprovado (2026-12-08) | pixel de fundo `#121412`; texto claro; ícones claros na barra de status |
| V6 | pendente | precisa do Android Studio aberto; os previews compilam |
| V7 | aprovado (2026-12-08) | emulador de volta ao modo claro |
| V8 | aprovado (2026-12-08) | nenhum `.java`; `res/layout` não existe |
| V9 | aprovado (2026-12-08) | `local.properties` ignorado; nenhuma chave |
| V10 | aprovado (2026-12-08) | nenhuma `Color(0x` nem `.sp` fora de `core/designsystem` |
| V11 | aprovado (2026-12-08) | `git diff --name-status main`: 18 `A` e 2 `M` |

Os pixels de fundo das capturas foram lidos no ponto (100, 600) da tela, fora do texto.

**Correção posterior (Fase 4, 2026-12-08):** os pesos 500 e 600 da Inter não eram aplicados; todo texto em Inter saía com peso 400. A V3 desta fase não pegou o erro porque só conferia a família da fonte. A correção está em `Type.kt`, com o teste `interAplicaCadaPesoNoEixoWghtDoArquivoVariavel`; detalhes em [../2026-12-08-navegacao/plano.md](../2026-12-08-navegacao/plano.md).
