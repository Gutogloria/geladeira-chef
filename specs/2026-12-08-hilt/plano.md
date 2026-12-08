# Plano — Hilt (Fase 2)

Branch: `feature/hilt`, a partir do `main` com a Fase 1 (`49ab2f1`). Requisitos em [requisitos.md](requisitos.md), validação em [validacao.md](validacao.md).

## Versões novas (estáveis mais recentes em 2026-12-08)
| Item | Versão |
|---|---|
| Hilt (`hilt-android`, `hilt-compiler`, `hilt-android-testing`, plugin `com.google.dagger.hilt.android`) | 2.61 |
| KSP (plugin `com.google.devtools.ksp`) | 2.3.15 |
| `kotlinx-coroutines-android` | 1.11.0 |

As versões da Fase 1 (AGP 9.5.3, Kotlin 2.4.21, Compose BOM 2026.12.00 etc.) não mudam.

## Arquivos
Novos:
```
app/src/main/java/com/geladeirachef/GeladeiraChefApp.kt
app/src/main/java/com/geladeirachef/core/di/DispatcherQualifiers.kt
app/src/main/java/com/geladeirachef/core/di/DispatchersModule.kt
app/src/androidTest/java/com/geladeirachef/HiltTestRunner.kt
app/src/androidTest/java/com/geladeirachef/core/di/DispatchersModuleTest.kt
```
Alterados:
```
gradle/libs.versions.toml           versões, bibliotecas e plugins do Hilt, KSP e coroutines
build.gradle.kts                    plugins do Hilt e do KSP com apply false
app/build.gradle.kts                aplica Hilt e KSP, dependências, runner de teste
app/src/main/AndroidManifest.xml    android:name=".GeladeiraChefApp"
app/src/main/java/com/geladeirachef/MainActivity.kt          @AndroidEntryPoint
app/src/androidTest/java/com/geladeirachef/MainActivityTest.kt  @HiltAndroidTest + HiltAndroidRule
```
Nenhum arquivo é apagado, movido ou renomeado.

## Passos
1. Catálogo: `hilt`, `ksp`, `coroutines`; bibliotecas `hilt-android`, `hilt-compiler`, `hilt-android-testing`, `kotlinx-coroutines-android`; plugins `hilt` e `ksp`.
2. Raiz: `alias(libs.plugins.hilt) apply false` e `alias(libs.plugins.ksp) apply false`.
3. `app/build.gradle.kts`: aplicar os plugins; `implementation(hilt.android)`, `ksp(hilt.compiler)`, `implementation(coroutines)`, `androidTestImplementation(hilt.android.testing)`, `kspAndroidTest(hilt.compiler)`; `testInstrumentationRunner = "com.geladeirachef.HiltTestRunner"`.
4. `GeladeiraChefApp` com `@HiltAndroidApp` e registro no manifest.
5. `@AndroidEntryPoint` na `MainActivity`.
6. `core/di`: qualifiers com `@Qualifier @Retention(AnnotationRetention.BINARY)` e `DispatchersModule` (`object`, `@Module @InstallIn(SingletonComponent::class)`, um `@Provides` para cada dispatcher).
7. Testes: `HiltTestRunner` (troca a Application pela `HiltTestApplication`), `MainActivityTest` com `HiltAndroidRule` na ordem 0 e a regra do Compose na ordem 1, e `DispatchersModuleTest` com `@Inject` dos dois dispatchers.
8. Compilar, rodar lint e testes; registrar em `validacao.md`.

## Decisões
- O módulo de dispatchers usa `@Provides` num `object` porque `Dispatchers.IO` e `Dispatchers.Default` não são classes nossas (regra da skill: `@Provides` para objetos de terceiros).
- Sem `@Singleton` nos dispatchers: eles já são instâncias únicas do kotlinx.coroutines.
- Nenhuma classe ainda recebe dispatcher injetado; o `DispatchersModuleTest` é quem prova que o grafo do Hilt funciona. Os primeiros consumidores chegam com os repositórios.
