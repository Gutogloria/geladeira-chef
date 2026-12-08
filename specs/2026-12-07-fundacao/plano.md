# Plano — Fundação (Fase 1: projeto vazio)

Branch: `feature/fundacao`. Requisitos em [requisitos.md](requisitos.md), validação em [validacao.md](validacao.md).

## Versões (estáveis mais recentes em 2026-12-07)
| Item | Versão |
|---|---|
| Gradle (wrapper) | 9.9.3 |
| Android Gradle Plugin | 9.5.3 (exige Gradle ≥ 9.6 e JDK 17; suporta até a API 37) |
| Kotlin | 2.4.21, embutido no AGP; a versão é alinhada declarando o plugin `org.jetbrains.kotlin.plugin.compose` no `build.gradle.kts` raiz |
| compileSdk | 37.2 (`release(37) { minorApiLevel = 2 }`): o Compose BOM 2026.12.00 exige compilar contra a API 37.1 ou maior |
| targetSdk | 37 |
| minSdk | 26 |
| Compose BOM | 2026.12.00 |
| androidx.core:core-ktx | 1.19.1 |
| androidx.activity:activity-compose | 1.13.0 |
| androidx.test.ext:junit / runner | 1.3.0 / 1.7.0 |
| JDK | 17 (já instalado) |

## Arquivos
```
.gitignore                         (já existe; só conferir)
settings.gradle.kts                repositórios google/mavenCentral, include(":app")
build.gradle.kts                   plugins com apply false
gradle.properties                  JVM do Gradle, AndroidX, estilo Kotlin oficial
gradle/libs.versions.toml          versões, bibliotecas e plugins
gradle/wrapper/                    gradle-wrapper.jar e gradle-wrapper.properties
gradlew, gradlew.bat
app/build.gradle.kts               android { }, compose = true, dependências
app/proguard-rules.pro             vazio (minify desligado nesta fase)
app/src/main/AndroidManifest.xml   MainActivity como launcher
app/src/main/res/values/strings.xml
app/src/main/res/values/themes.xml
app/src/main/java/com/geladeirachef/MainActivity.kt
app/src/androidTest/java/com/geladeirachef/MainActivityTest.kt
```

## Passos
1. Gerar o Gradle Wrapper 9.9.3 numa pasta temporária, com uma distribuição do Gradle baixada só para isso, e copiar os arquivos do wrapper para o projeto.
2. Criar o version catalog e os scripts de build.
3. `app/build.gradle.kts`: `namespace` e `applicationId` `com.geladeirachef`, SDKs da tabela, Java 17 em `compileOptions`, `buildFeatures { compose = true }`, `testInstrumentationRunner` do AndroidX.
4. Manifest, `strings.xml` (`app_name`) e `themes.xml` (`Theme.GeladeiraChef`, herdando de `android:Theme.Material.Light.NoActionBar`).
5. `MainActivity`: `enableEdgeToEdge()`, `setContent { MaterialTheme { Scaffold { Text(stringResource(R.string.app_name)) } } }`, com o conteúdo num composable privado e um `@Preview`.
6. Teste `MainActivityTest` com `createAndroidComposeRule<MainActivity>()` verificando o texto.
7. Rodar a validação; commit quando tudo passar.

## Decisões
- O tema Compose desta fase é o `MaterialTheme` padrão, direto na `MainActivity`. Na Fase 3 ele é substituído pelo tema do Stitch em `core/designsystem`.
- Sem Hilt, sem navegação e sem `core/`/`feature/` ainda, para a fase ficar pequena como pede o roteiro.
