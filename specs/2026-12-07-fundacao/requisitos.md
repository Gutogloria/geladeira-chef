# Requisitos — Fundação (Fase 1: projeto vazio)

Referências: [missao.md](../missao.md), [tecnologia.md](../tecnologia.md), [roteiro.md](../roteiro.md) (Fase 1) e a skill `android-architecture`.

## Objetivo
Ter um projeto Android que compila e abre no emulador, já com a base de build que todas as próximas fases vão usar. Nada de funcionalidade do app ainda.

## Requisitos funcionais
- **RF1.** Ao abrir, o app mostra uma única tela em Compose com o texto "Geladeira Chef".
- **RF2.** O nome do app no launcher é "Geladeira Chef".

## Requisitos técnicos
- **RT1.** Projeto de módulo único `:app`, pacote e `applicationId` `com.geladeirachef`.
- **RT2.** Build só em Gradle Kotlin DSL (`settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts`), com todas as versões e dependências em `gradle/libs.versions.toml`.
- **RT3.** Gradle Wrapper versionado no repositório (`gradlew`, `gradlew.bat`, `gradle/wrapper/`), para compilar sem Gradle instalado.
- **RT4.** `minSdk = 26`; `compileSdk` e `targetSdk` na API estável mais recente suportada pelo Android Gradle Plugin usado.
- **RT5.** Kotlin pelo suporte embutido do AGP 9 e Jetpack Compose com Material 3 via Compose BOM.
- **RT6.** Uma única `MainActivity` (`ComponentActivity`) com `setContent { }` e edge-to-edge.
- **RT7.** O texto exibido vem de `res/values/strings.xml`, não de literal no código.
- **RT8.** Tema da janela em `themes.xml` mínimo, baseado no tema da plataforma, sem AppCompat nem Material Components (o tema do app é Compose).
- **RT9.** Um teste instrumentado de Compose confirma que o texto aparece na tela.

## Regras que valem desde já (skill `android-architecture`)
- Nenhum arquivo `.java`.
- Nenhum XML de layout (`res/layout` não existe).
- Nenhuma chave de API no código ou no Git; `local.properties` continua ignorado.

## Fora desta fase
- Hilt, `Application` com `@HiltAndroidApp` e dispatchers (Fase 2).
- Tema do Stitch em `core/designsystem` (Fase 3). Nesta fase a tela usa o `MaterialTheme` padrão.
- Navegação (Fase 4).
- `GEMINI_API_KEY`, `BuildConfig` e Retrofit (Fase 5).
- Ícone próprio do app (usa o ícone padrão do sistema por enquanto).
- Pastas `core/` e `feature/` vazias: elas são criadas quando a primeira classe for para lá.
