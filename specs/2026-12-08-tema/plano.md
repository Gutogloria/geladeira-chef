# Plano — Tema do Stitch (Fase 3)

Branch: `feature/tema`, a partir do `main` com a Fase 2 (`1e35e82`). Requisitos em [requisitos.md](requisitos.md), validação em [validacao.md](validacao.md).

## Fonte dos valores
Os tokens vêm do design system "Geladeira Chef - Design System" do Stitch (lido em 2026-12-08 pelo MCP do Stitch).

### Cores
| Papel M3 | Claro (Stitch) | Escuro (derivado) |
|---|---|---|
| primary / onPrimary | `#00552E` / `#FFFFFF` | `#8ED6A4` / `#00391D` |
| primaryContainer / onPrimaryContainer | `#1F6E43` / `#FFFFFF` | `#00522C` / `#A9F3BE` |
| inversePrimary | `#8ED6A4`* | `#226B42` |
| secondary / onSecondary | `#A14000` / `#FFFFFF` | `#FFB694` / `#571F00` |
| secondaryContainer / onSecondaryContainer | `#FFDBCC` / `#571F00` | `#7B2F00` / `#FFDBCC` |
| tertiary / onTertiary | `#7B313A` / `#FFFFFF` | `#FFB2B7` / `#5B1822` |
| tertiaryContainer / onTertiaryContainer | `#FFDADB`* / `#3E030F`* | `#782E38` / `#FFDADB` |
| error / onError | `#BA1A1A` / `#FFFFFF` | `#FFB4AB` / `#690004` |
| errorContainer / onErrorContainer | `#FFDAD6` / `#93000A` | `#930009` / `#FFDAD5` |
| background, surface / on | `#FAF9F5` / `#1B1C1A` | `#121412` / `#E3E2DF` |
| surfaceDim / surfaceBright | `#DBDAD6` / `#FFFFFF` | `#121412` / `#383937` |
| surfaceContainerLowest / Low / (base) / High / Highest | `#FFFFFF` / `#F4F4F0` / `#EFEEEA` / `#E9E8E4` / `#E3E2DF` | `#0D0F0D` / `#1B1C1A` / `#1F201E` / `#292A28` / `#343533` |
| surfaceVariant / onSurfaceVariant | `#DBE5DA` / `#404941` | `#404941` / `#BFC9BF` |
| outline / outlineVariant | `#707A70` / `#BFC9BF` | `#89938A` / `#404941` |
| inverseSurface / inverseOnSurface | `#2F312E` / `#F2F1ED` | `#E3E2DF` / `#2F312E` |
| *extra* mintWash / peachWash | `#E9F4E8` / `#FFEDE6` | `#00391D` / `#571F00` |
| *extra* success / onSuccess | `#1C6C41` / `#FFFFFF` | `#8AD7A3` / `#00391D` |
| *extra* warning / onWarning | `#C85307` / `#070707` | `#FFB694` / `#571F00` |

\* Papéis que o Stitch não define, tirados das mesmas paletas tonais.

**Como o escuro foi derivado:** com `@material/material-color-utilities` 0.4.0 (a biblioteca oficial do Material), cada cor-chave do Stitch vira uma paleta tonal HCT. A primária vem de `#00552E`, a secundária de `#A14000`, a terciária de `#7B313A`, a de erro de `#BA1A1A`, a neutra de `#FAF9F5` e a neutra variante de `#DBE5DA`. Os tons seguem o esquema escuro do Material 3: cores 80/20/30/90 e superfícies 6/4/10/12/17/22/24. Para conferir o método, os tons claros gerados batem com os do Stitch: neutro variante 30 = `#404941`, neutro variante 50 = `#707A70`, neutro 10 = `#1B1C1A` e secundária 40 = `#A14000`. As cores extras escuras usam o tom 20 (washes) e o tom 80/20 (success e warning) das suas paletas.

### Tipografia
| Papel M3 | Token do Stitch | Fonte | Tamanho / linha | Peso | Espaçamento |
|---|---|---|---|---|---|
| displayLarge | display-lg | Gilda Display | 44 / 48 sp | 400 | -0.5 sp |
| displayMedium | headline-lg | Gilda Display | 34 / 40 | 400 | -0.25 |
| displaySmall | display-lg-mobile | Gilda Display | 32 / 36 | 400 | -0.25 |
| headlineLarge | headline-lg-mobile | Gilda Display | 28 / 34 | 400 | -0.2 |
| headlineMedium | headline-md | Gilda Display | 24 / 30 | 400 | -0.1 |
| headlineSmall | (sem token) | Gilda Display | 22 / 28 | 400 | 0 |
| titleLarge | title-lg | Inter | 20 / 26 | 600 | -0.1 |
| titleMedium | title-md | Inter | 16 / 22 | 600 | 0 |
| titleSmall | (sem token) | Inter | 14 / 20 | 600 | 0 |
| bodyLarge | body-lg | Inter | 16 / 24 | 400 | 0 |
| bodyMedium | body-md | Inter | 14 / 20 | 400 | 0 |
| bodySmall | (sem token) | Inter | 12 / 16 | 400 | 0 |
| labelLarge | label-lg | Inter | 15 / 20 | 600 | 0 |
| labelMedium | label-md | Inter | 13 / 18 | 500 | 0.1 |
| labelSmall | label-sm | Inter | 12 / 16 | 500 | 0.2 |

Gilda Display sempre em peso regular, sem itálico, como pede o Stitch.

### Formas e espaçamentos
- `Shapes`: extraSmall 8, small 12, medium 16, large 20, extraLarge 28 dp. Pílulas (`full`) usam `CircleShape` direto nos componentes.
- `Spacing`: xs 4, sm 8, md 16, lg 24, xl 32, section 40, pageMargin 20 dp.

## Arquivos
Novos:
```
app/src/main/java/com/geladeirachef/core/designsystem/theme/Color.kt         esquemas claro e escuro
app/src/main/java/com/geladeirachef/core/designsystem/theme/ExtendedColors.kt cores extras + MaterialTheme.extendedColors
app/src/main/java/com/geladeirachef/core/designsystem/theme/Type.kt          famílias de fonte e Typography
app/src/main/java/com/geladeirachef/core/designsystem/theme/Shape.kt         Shapes
app/src/main/java/com/geladeirachef/core/designsystem/theme/Spacing.kt       Spacing + MaterialTheme.spacing
app/src/main/java/com/geladeirachef/core/designsystem/theme/Theme.kt         GeladeiraChefTheme
app/src/main/java/com/geladeirachef/core/designsystem/theme/ThemePreview.kt  @Preview claro e escuro
app/src/main/res/font/gilda_display_regular.ttf
app/src/main/res/font/inter_variable.ttf
app/src/main/res/values/colors.xml          cor de fundo da janela (claro)
app/src/main/res/values-night/colors.xml    cor de fundo da janela (escuro)
app/src/main/res/values-night/themes.xml    tema da janela no modo escuro
app/src/main/assets/licenses/OFL-GildaDisplay.txt
app/src/main/assets/licenses/OFL-Inter.txt
app/src/androidTest/java/com/geladeirachef/core/designsystem/theme/GeladeiraChefThemeTest.kt
```
Alterados:
```
app/src/main/res/values/themes.xml                   windowBackground com a cor do tema
app/src/main/java/com/geladeirachef/MainActivity.kt  usa GeladeiraChefTheme
```
Nenhum arquivo é apagado, movido ou renomeado. Nenhuma dependência nova.

## Passos
1. Copiar as fontes (repositório oficial `google/fonts`, pastas `ofl/gildadisplay` e `ofl/inter`) para `res/font` e as licenças para `assets/licenses`.
2. Escrever `Color.kt`, `ExtendedColors.kt`, `Type.kt`, `Shape.kt` e `Spacing.kt` com as tabelas acima.
3. `Theme.kt`: escolhe o esquema (dinâmico só se `dynamicColor` e API 31+; senão o do Stitch claro ou escuro) e fornece `LocalExtendedColors` e `LocalSpacing`.
4. `ThemePreview.kt` com amostras de cor e tipografia em `@Preview` claro e escuro.
5. Recursos da janela: `colors.xml` e `themes.xml` claro e escuro.
6. `MainActivity` com `GeladeiraChefTheme`; o texto provisório passa a usar `displaySmall` (o estilo do título da tela 1 do Stitch).
7. Teste `GeladeiraChefThemeTest`.
8. Compilar, rodar lint e testes, conferir no emulador em claro e escuro; registrar em `validacao.md`.
