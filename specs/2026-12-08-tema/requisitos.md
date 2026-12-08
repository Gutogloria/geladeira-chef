# Requisitos — Tema do Stitch (Fase 3)

Referências: [tecnologia.md](../tecnologia.md) (seção "Telas = Stitch"), [roteiro.md](../roteiro.md) (Fase 3), a skill `android-architecture` (seções 3 e 6) e o design system **"Geladeira Chef - Design System"** do projeto do Stitch "Geladeira Chef App" (id `17908751719867038432`).

## Objetivo
Criar o tema único do app em `core/designsystem`, traduzindo para Compose e Material 3 as cores, a tipografia, as formas e os espaçamentos do design system do Stitch, para que as telas das próximas fases só usem `MaterialTheme`.

## Decisões do usuário (2026-12-08)
- **Tema escuro:** o Stitch só define cores claras. O escuro é derivado das cores do Stitch com o algoritmo de paletas tonais do Material 3 (HCT), e o app segue o modo do sistema.
- **Cores dinâmicas:** suportadas pelo parâmetro `dynamicColor` do tema, com padrão `false`. O app sempre usa as cores do Stitch.
- **Fontes:** arquivos dentro do app (`res/font`), não Google Fonts baixáveis.

## Requisitos funcionais
- **RF1.** O app abre com o fundo papel quente do Stitch (`#FAF9F5`) no modo claro e com o fundo escuro derivado no modo escuro.
- **RF2.** O texto "Geladeira Chef" da tela provisória aparece na fonte de títulos do Stitch (Gilda Display).
- **RF3.** Ao trocar o modo do sistema (claro/escuro), o app troca de paleta, incluindo os ícones da barra de status.

## Requisitos técnicos
- **RT1.** `GeladeiraChefTheme(darkTheme = isSystemInDarkTheme(), dynamicColor = false, content)` em `core/designsystem/theme`, envolvendo `MaterialTheme`.
- **RT2.** `ColorScheme` claro com os valores exatos do Stitch para todos os papéis que ele define; os papéis que ele não define (`tertiaryContainer`, `onTertiaryContainer`, `inversePrimary`) vêm das mesmas paletas tonais.
- **RT3.** `ColorScheme` escuro derivado: tons 80/20/30/90 das paletas primária, secundária, terciária e de erro, e tons de superfície da paleta neutra, conforme o Material 3.
- **RT4.** Cores extras do Stitch (`mintWash`, `peachWash`, `success`, `onSuccess`, `warning`, `onWarning`), em versão clara e escura, acessíveis por `MaterialTheme.extendedColors`.
- **RT5.** `Typography` com Gilda Display (peso 400) nos papéis display/headline e Inter (400, 500, 600) nos papéis title/body/label, com tamanhos, alturas de linha e espaçamento entre letras do Stitch.
- **RT6.** Fontes em `res/font`: Gilda Display Regular e Inter variável (um arquivo para todos os pesos). As licenças OFL vão junto no APK, em `assets/licenses/`.
- **RT7.** `Shapes` do Material 3 com os raios do Stitch (8, 12, 16, 20 e 28 dp).
- **RT8.** Espaçamentos do Stitch (`xs` 4, `sm` 8, `md` 16, `lg` 24, `xl` 32, `section` 40, `pageMargin` 20 dp) acessíveis por `MaterialTheme.spacing`.
- **RT9.** A janela (`themes.xml`) usa a cor de fundo do tema claro ou escuro, para não piscar branco ao abrir no modo escuro.
- **RT10.** `MainActivity` passa a usar `GeladeiraChefTheme`.
- **RT11.** `@Preview` claro e escuro mostrando as cores e a tipografia do tema.
- **RT12.** Teste instrumentado que confere as cores claras e escuras principais, que `dynamicColor = false` mantém as cores do Stitch e que os títulos usam Gilda Display.

## Regras que continuam valendo (skill `android-architecture`)
- Nenhum `.java`, nenhum XML de layout, nenhuma chave de API no código, toda versão no catálogo.
- Nenhuma cor ou tamanho de fonte fixo fora de `core/designsystem`.
- Nenhum arquivo apagado, movido ou renomeado.

## Fora desta fase
- Componentes reutilizáveis do Stitch (botões, cards, listas, campos): entram com as telas que os usam.
- Animações (os tempos de movimento do Stitch).
- Ícones Material Symbols.
- Fundo em degradê da tela inicial (é da tela 1, não do tema).
- Ícone do app.
