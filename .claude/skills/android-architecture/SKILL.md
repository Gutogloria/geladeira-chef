---
name: android-architecture
description: Regras de arquitetura do app Android Geladeira Chef (Kotlin nativo + Jetpack Compose) — camadas ui/domain/data no estilo Clean Architecture, MVVM com um ViewModel por tela, estado em StateFlow, injeção de dependência com Hilt, pastas por feature e boas práticas oficiais de Compose. Use ao estruturar o projeto ou ao criar uma tela, ViewModel, caso de uso, repositório, fonte de dados, módulo Hilt ou rota de navegação.
---

# Arquitetura Android — Geladeira Chef

Estas regras seguem o [Guia de arquitetura de apps](https://developer.android.com/topic/architecture) do Android, a documentação oficial do Jetpack Compose, do Hilt e as convenções de código do Kotlin. Siga todas ao escrever qualquer código do app. Se uma regra precisar ser quebrada, pergunte ao usuário antes.

## 1. Regras inegociáveis

1. **Só Kotlin.** É proibido criar arquivos `.java`. Scripts de build em Kotlin DSL (`build.gradle.kts`, `settings.gradle.kts`) e dependências no version catalog (`gradle/libs.versions.toml`).
2. **Só Jetpack Compose para UI.** É proibido usar XML de layout (`res/layout`), `View`, `Fragment`, ViewBinding ou DataBinding. Uma única `ComponentActivity` com `setContent { }`. XML só onde a plataforma exige: `AndroidManifest.xml` e recursos de valores (`strings.xml`, `themes.xml` mínimo para a splash/janela, ícones, `network_security_config` etc.).
3. **A chave de API nunca fica no código nem no Git.**
   - Fica em `local.properties` (já ignorado pelo Git — confirme no `.gitignore`), por exemplo `GEMINI_API_KEY=...`.
   - O `app/build.gradle.kts` lê o arquivo e expõe a chave via `BuildConfig`:
     ```kotlin
     val localProps = Properties().apply {
         rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
     }
     android {
         buildFeatures { buildConfig = true }
         defaultConfig {
             buildConfigField("String", "GEMINI_API_KEY", "\"${localProps.getProperty("GEMINI_API_KEY", "")}\"")
         }
     }
     ```
   - O código usa só `BuildConfig.GEMINI_API_KEY`, e apenas na camada `data` (ou num `@Provides` em `core/network`). Nunca escreva a chave literal em `.kt`, testes, logs, commits ou mensagens.
   - Saiba que um valor em `BuildConfig` vai dentro do APK e pode ser extraído. Isso tira a chave do repositório, mas não a protege de quem baixa o app. Avise o usuário disso se o app for publicado.

## 2. Camadas

Três camadas, com dependências sempre apontando para dentro: **ui → domain ← data**.

| Camada | Contém | Pode depender de |
|---|---|---|
| `ui` | Composables, ViewModels, `UiState`, mapeamento domínio → UI | `domain` |
| `domain` | Modelos de negócio, interfaces de repositório, casos de uso | nada (Kotlin puro, sem `android.*`) |
| `data` | Implementações de repositório, data sources (remoto/local), DTOs, mappers | `domain` |

- **Fluxo de dados unidirecional (UDF):** o estado desce (ViewModel → UI) e os eventos sobem (UI → ViewModel).
- **domain:** casos de uso com nome `VerboSubstantivoUseCase` (ex.: `SuggestRecipesUseCase`), uma única responsabilidade e `operator fun invoke(...)`. Modelos são `data class` imutáveis. O guia oficial trata essa camada como opcional; aqui ela é adotada para isolar a regra de negócio.
- **data:** o repositório é a fonte única da verdade dos seus dados, expõe `suspend fun` ou `Flow` e esconde de onde vêm os dados. DTOs de rede/banco nunca saem da camada `data`: converta para modelos de domínio com mappers (`fun IngredientDto.toDomain()`). Erros viram `Result`/tipos de erro do domínio, não exceções de biblioteca vazando para cima.
- O ViewModel fala com casos de uso (ou, em telas triviais, diretamente com a interface do repositório) — nunca com data sources, Retrofit, Room ou SDKs.

## 3. Organização de pastas por feature

```
app/src/main/java/<pacote-base>/
├── GeladeiraChefApp.kt          // @HiltAndroidApp
├── MainActivity.kt              // @AndroidEntryPoint, setContent, NavHost
├── core/
│   ├── designsystem/            // tema Material 3, cores, tipografia, componentes reutilizáveis
│   ├── network/                 // cliente HTTP/SDK de IA, módulos Hilt de rede
│   ├── di/                      // módulos comuns (dispatchers, qualifiers)
│   └── common/                  // utilitários sem dependência de feature
└── feature/
    ├── capture/                 // foto da geladeira (câmera/galeria)
    ├── ingredients/             // lista de ingredientes reconhecidos e edição
    └── recipes/                 // sugestões de receitas e detalhe
        ├── ui/                  // RecipesRoute, RecipesScreen, RecipesViewModel, RecipesUiState
        ├── domain/              // Recipe, RecipeRepository, SuggestRecipesUseCase
        ├── data/                // RecipeRepositoryImpl, RecipeRemoteDataSource, dto/, mapper
        └── di/                  // RecipesModule (@Binds)
```

- Uma feature não importa a `ui` ou a `data` de outra. Compartilhe via `domain` ou mova o código para `core/`.
- Nomes: `XxxRoute`, `XxxScreen`, `XxxViewModel`, `XxxUiState`, `XxxRepository` / `XxxRepositoryImpl`, `XxxRemoteDataSource` / `XxxLocalDataSource`, `XxxDto`, `XxxModule`.
- Se o projeto crescer, cada `feature/*` e `core/*` pode virar um módulo Gradle, mantendo a mesma estrutura.

## 4. MVVM e estado

- **Um ViewModel por tela**, anotado com `@HiltViewModel` e injetado por construtor.
- **Estado em `StateFlow`**, um único objeto imutável por tela:
  ```kotlin
  private val _uiState = MutableStateFlow(RecipesUiState())
  val uiState: StateFlow<RecipesUiState> = _uiState.asStateFlow()
  // alterações: _uiState.update { it.copy(...) }
  ```
  Quando o estado vem de `Flow`s do repositório, use `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)`.
- `UiState` é `data class` (ou `sealed interface` para estados exclusivos: `Loading`, `Success`, `Error`). Use listas imutáveis.
- Eventos do usuário são funções públicas do ViewModel (`onIngredientRemoved(id)`, `onSuggestClicked()`).
- Eventos únicos (navegar, mostrar snackbar) são modelados **no estado** e consumidos pela UI, que avisa o ViewModel (`onNavigated()`), conforme a recomendação oficial sobre eventos de UI. Não use `Channel`/`SharedFlow` para isso.
- O ViewModel não guarda `Context`, `Activity`, `View` nem tipos do Compose. Corrotinas rodam em `viewModelScope`; trabalho de IO roda em dispatcher injetado (`@IoDispatcher`), nunca `Dispatchers.IO` fixo no código.
- Na UI, colete com `collectAsStateWithLifecycle()` (`androidx.lifecycle:lifecycle-runtime-compose`).
- Dados que precisam sobreviver à morte do processo (ex.: URI da foto escolhida) vão para `SavedStateHandle`.

## 5. Injeção de dependência com Hilt

- `@HiltAndroidApp` na classe `Application`; `@AndroidEntryPoint` na `MainActivity`.
- ViewModels obtidos com `hiltViewModel()` (`androidx.hilt:hilt-navigation-compose`) **apenas** no composable de rota.
- Prefira injeção por construtor (`@Inject constructor`). Nada de service locator nem `object` singleton com estado.
- Módulos: `@Module @InstallIn(SingletonComponent::class)`; `@Binds` para ligar interface → implementação (repositórios, data sources); `@Provides` para objetos de bibliotecas de terceiros (cliente HTTP, SDK de IA, Room). Use `@Singleton` só onde precisa de uma instância única.
- Qualifiers (`@IoDispatcher`, `@DefaultDispatcher`) para dispatchers em `core/di`.
- Use KSP (não kapt) para o compilador do Hilt.

## 6. Boas práticas de Jetpack Compose

- **State hoisting em dois níveis:**
  - `XxxRoute(onNavigate..., viewModel: XxxViewModel = hiltViewModel())` — coleta o estado e liga eventos.
  - `XxxScreen(uiState, onEvento..., modifier: Modifier = Modifier)` — stateless, sem ViewModel, fácil de testar e de visualizar no `@Preview`.
- Todo composable que emite UI recebe `modifier: Modifier = Modifier` como primeiro parâmetro opcional e o aplica no elemento raiz.
- Composables são funções sem efeitos colaterais e podem recompor a qualquer momento. Efeitos ficam em `LaunchedEffect`, `DisposableEffect`, `rememberCoroutineScope` (para eventos de clique) e `rememberUpdatedState`.
- Estado local de UI: `remember`; o que deve sobreviver à rotação: `rememberSaveable`. Estado de negócio fica no ViewModel.
- Desempenho: tipos imutáveis/estáveis nos parâmetros, `derivedStateOf` para valores calculados de estado que muda rápido, leitura de estado o mais tarde possível (lambdas em modifiers), `LazyColumn`/`LazyRow` com `key` e `contentType`.
- Material 3: tema único em `core/designsystem`, cores e tipografia via `MaterialTheme`, suporte a tema escuro e cores dinâmicas. Nada de cor ou tamanho de fonte fixo espalhado pelas telas.
- Textos na UI vêm de `strings.xml` (`stringResource`), nunca literais em `.kt`. Imagens com `contentDescription` (ou `null` se forem decorativas) e alvos de toque de no mínimo 48dp.
- Imagens geradas ou baixadas: a camada `data` grava o arquivo no cache e o domínio expõe só o caminho (`String`), sem tipos do Android; a UI exibe com o Coil (`AsyncImage`) por cima de um placeholder do tema, que continua visível enquanto carrega ou se falhar. Uma mesma imagem é gerada uma única vez e compartilhada entre as telas pelo repositório (`@Singleton`).
- Navegação com Navigation Compose e rotas type-safe (`@Serializable`). Cada feature expõe uma extensão `NavGraphBuilder.xxxScreen(...)` e uma `NavController.navigateToXxx(...)`; passe só IDs ou dados simples como argumento.
- Câmera/galeria com as APIs de Activity Result no Compose (`rememberLauncherForActivityResult`): câmera com `TakePicture` e galeria com o seletor de arquivos do Android (`OpenDocument` com `image/*`), que mostra pastas como Downloads. Não use `GetContent` com `image/*` nem `PickVisualMedia`: no Android 14+ os dois abrem o Photo Picker, que não lista Downloads. Permissões, quando houver, são pedidas em tempo de execução.
- Cada `XxxScreen` tem ao menos um `@Preview` com estado de exemplo.

## 7. Kotlin

- Siga as [convenções de código do Kotlin](https://kotlinlang.org/docs/coding-conventions.html).
- `val` por padrão; `data class`, `sealed interface` e `enum class` para modelar estado e resultados.
- Null-safety: proibido `!!`. Use `?.`, `?:`, `requireNotNull` com mensagem ou tipos não nulos.
- Assíncrono só com Coroutines e Flow, nunca callbacks, `AsyncTask` ou RxJava. Funções `suspend` são main-safe: a própria função troca para o dispatcher certo.
- Nada de `GlobalScope`. Respeite cancelamento e trate exceções na fronteira (repositório/ViewModel).
- Visibilidade mínima (`private`/`internal` sempre que possível).

## 8. Testes

- Unitários (JVM) para ViewModels e casos de uso, com **fakes** das interfaces de repositório (prefira fakes a mocks), `kotlinx-coroutines-test` (`runTest`, `StandardTestDispatcher`) e verificação do `uiState`.
- Repositórios testados com data sources fake.
- UI com Compose testing (`createComposeRule`) contra o `XxxScreen` stateless.

## 9. Checklist para uma nova tela

1. Modelos e interface de repositório em `feature/<nome>/domain` (se ainda não existirem) e o caso de uso.
2. Implementação em `feature/<nome>/data` com DTOs e mappers, e binding `@Binds` no módulo Hilt da feature.
3. `XxxUiState` imutável.
4. `XxxViewModel` (`@HiltViewModel`) expondo `StateFlow<XxxUiState>` e funções de evento.
5. `XxxScreen` stateless + `@Preview`, e `XxxRoute` ligando ViewModel e navegação.
6. Rota type-safe e registro no `NavHost`.
7. Strings em `strings.xml`.
8. Testes do ViewModel (e do caso de uso, se houver lógica).
9. Conferir: nenhum `.java`, nenhum XML de layout, nenhuma chave de API no código.

## Referências oficiais

- Guia de arquitetura: https://developer.android.com/topic/architecture
- Recomendações de arquitetura: https://developer.android.com/topic/architecture/recommendations
- Camada de UI e eventos: https://developer.android.com/topic/architecture/ui-layer
- Camada de domínio: https://developer.android.com/topic/architecture/domain-layer
- Camada de dados: https://developer.android.com/topic/architecture/data-layer
- Jetpack Compose (estado, efeitos, desempenho): https://developer.android.com/develop/ui/compose
- Hilt: https://developer.android.com/training/dependency-injection/hilt-android
- Navigation Compose type-safe: https://developer.android.com/guide/navigation/design/type-safety
- Coroutines no Android: https://developer.android.com/kotlin/coroutines/coroutines-best-practices
- Convenções do Kotlin: https://kotlinlang.org/docs/coding-conventions.html
