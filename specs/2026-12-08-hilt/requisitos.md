# Requisitos — Hilt (Fase 2)

Referências: [missao.md](../missao.md), [tecnologia.md](../tecnologia.md), [roteiro.md](../roteiro.md) (Fase 2), a skill `android-architecture` (seção 5) e a fase anterior, [2026-12-07-fundacao](../2026-12-07-fundacao/requisitos.md).

## Objetivo
Ligar a injeção de dependência com Hilt em todo o app, para que as próximas fases só precisem anotar classes e escrever módulos. O comportamento visível do app não muda.

## Requisitos funcionais
- **RF1.** O app continua abrindo e mostrando "Geladeira Chef", como na Fase 1.

## Requisitos técnicos
- **RT1.** Hilt com o compilador rodando pelo **KSP** (não kapt), com versões no `gradle/libs.versions.toml`.
- **RT2.** Classe `GeladeiraChefApp : Application` anotada com `@HiltAndroidApp`, registrada no `AndroidManifest.xml` como `android:name`.
- **RT3.** `MainActivity` anotada com `@AndroidEntryPoint`.
- **RT4.** Em `core/di`, os qualifiers `@IoDispatcher` e `@DefaultDispatcher` e um módulo Hilt (`DispatchersModule`, instalado no `SingletonComponent`) que fornece `Dispatchers.IO` e `Dispatchers.Default` como `CoroutineDispatcher`.
- **RT5.** `kotlinx-coroutines-android` declarado explicitamente, já que o módulo de dispatchers depende dele.
- **RT6.** Testes instrumentados rodam com Hilt: um runner próprio que usa a `HiltTestApplication`, e o `MainActivityTest` adaptado com `@HiltAndroidTest`.
- **RT7.** Um teste instrumentado injeta os dois dispatchers pelo Hilt e confirma que cada qualifier entrega o dispatcher certo.

## Regras que continuam valendo (skill `android-architecture`)
- Nenhum arquivo `.java` escrito à mão (o Hilt gera Java em `build/`, o que é esperado).
- Nenhum XML de layout.
- Nenhuma chave de API no código ou no Git.
- Toda versão no catálogo.

## Fora desta fase
- `hilt-navigation-compose` e `hiltViewModel()`: entram com o primeiro ViewModel.
- Módulos de rede e repositórios (Fase 5 em diante).
- Tema do Stitch (Fase 3) e navegação (Fase 4).
- Ícone do app.
