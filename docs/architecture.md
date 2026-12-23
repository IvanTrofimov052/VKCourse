# Архитектура VkCourse

Учебное Android-приложение на Jetpack Compose: каталог приложений и карточка
приложения, данные для которых приходят с сервера. Проект состоит из одного
Gradle-модуля `app`, код внутри разделён на слои Clean Architecture.

```text
presentation   →   domain   ←   data
Compose,           модели,      Retrofit, DTO,
ViewModel          use cases    репозиторий

di — модули Hilt, которые соединяют слои
```

Стрелка здесь означает «зависит от»: `presentation` знает только `domain`,
`data` реализует интерфейсы `domain`. Compose-код не видит Retrofit и DTO,
а `domain` не зависит от Android.

Термины, которые встречаются дальше:

- **Карточка** — экран подробностей приложения (маршрут `app/{appId}`).
  Модель данных этого экрана — `AppDetails`; строка каталога — `CatalogApp`.
- **Витрина** — блок внизу карточки, в котором перечислены другие приложения
  каталога (компонент `Showcase`).

## Пакеты

Исходники лежат в каталоге
[`app/src/main/java/com/example/vkcourse/`](../app/src/main/java/com/example/vkcourse/).
Ниже имена пакетов даны относительно него.

### `presentation` — интерфейс

Compose-вёрстка, навигация и ViewModel.

- [`navigation/`](../app/src/main/java/com/example/vkcourse/presentation/navigation)
  — [`AppDestinations`](../app/src/main/java/com/example/vkcourse/presentation/navigation/AppDestinations.kt)
  хранит имена маршрутов и их аргументов,
  [`AppNavHost`](../app/src/main/java/com/example/vkcourse/presentation/navigation/AppNavHost.kt)
  строит граф навигации (`apps` — каталог, `app/{appId}` — карточка) и
  связывает экраны через `navController.navigate` и `popBackStack`.
- [`applist/`](../app/src/main/java/com/example/vkcourse/presentation/applist)
  — экран каталога: `AppListRoute`, `AppListScreen`, `AppListViewModel`,
  `RatingsPanel` (кнопки «Последовательно» и «Параллельно» для сравнения
  загрузки рейтингов).
- [`appdetails/`](../app/src/main/java/com/example/vkcourse/presentation/appdetails)
  — экран карточки. Его вёрстка вложена так:

  ```text
  AppDetailsRoute          подписка на состояние, выбор ветки Loading / Error / NotFound / Content
  └─ AppDetailsScreen      Scaffold и Snackbar
     └─ AppDetailsContent  прокручиваемый столбец с содержимым карточки
        ├─ Toolbar         кнопки «Назад» и «Поделиться»
        ├─ AppDetailsHeader
        ├─ InstallButton   кнопка установки и индикатор прогресса
        ├─ ScreenshotsList снимки приложения (HorizontalPager)
        ├─ AppDescription
        ├─ Developer
        └─ Showcase        витрина
  ```

  Состояние этого экрана описывает
  [`AppDetailsState`](../app/src/main/java/com/example/vkcourse/presentation/appdetails/AppDetailsState.kt):
  это данные ViewModel, а не вёрстка.
- [`components/`](../app/src/main/java/com/example/vkcourse/presentation/components)
  — общие элементы: `AppListItem` (строка списка и витрины), `CategoryName`
  (русское название категории).
- [`theme/`](../app/src/main/java/com/example/vkcourse/presentation/theme) —
  `VKCourseTheme`, цвета, типографика.

### `domain` — бизнес-логика

Не знает об Android. Здесь нет ни Retrofit, ни Compose.

- [`model/`](../app/src/main/java/com/example/vkcourse/domain/model) —
  `CatalogApp` (строка каталога), `AppDetails` (данные карточки, включая
  адреса снимков `screenshotUrlList`), `Category`, `RatingsLoadResult`.
- [`repository/AppRepository`](../app/src/main/java/com/example/vkcourse/domain/repository/AppRepository.kt)
  — интерфейс репозитория с `suspend`-методами.
- [`usecase/`](../app/src/main/java/com/example/vkcourse/domain/usecase) —
  по одному классу на действие: `GetAppsUseCase`, `GetAppDetailsUseCase`,
  `GetShowcaseAppsUseCase`, `LoadRatingsSequentiallyUseCase`,
  `LoadRatingsInParallelUseCase`. ViewModel вызывают только их, а не
  репозиторий напрямую.

### `data` — реализация репозитория и сеть

- [`network/CatalogApi`](../app/src/main/java/com/example/vkcourse/data/network/CatalogApi.kt)
  — Retrofit-интерфейс с тремя адресами: `GET /catalog`,
  `GET /{id}`, `GET /catalog/{id}`.
- [`network/AppApi`](../app/src/main/java/com/example/vkcourse/data/network/AppApi.kt)
  и [`source/EmulatedAppApi`](../app/src/main/java/com/example/vkcourse/data/source/EmulatedAppApi.kt)
  — загрузка рейтингов; запрос эмулируется через `delay`.
- [`dto/`](../app/src/main/java/com/example/vkcourse/data/dto) — ответы сервера
  `CatalogAppDto` и `AppDetailsDto`.
- [`mapper/`](../app/src/main/java/com/example/vkcourse/data/mapper) —
  преобразование DTO в доменные модели: `CatalogAppMapper`,
  `AppDetailsMapper`, `CategoryMapper`.
- [`source/RemoteAppDataSource`](../app/src/main/java/com/example/vkcourse/data/source/RemoteAppDataSource.kt)
  — вызовы `CatalogApi` и резервный путь для карточки.
- [`repository/AppRepositoryImpl`](../app/src/main/java/com/example/vkcourse/data/repository/AppRepositoryImpl.kt)
  — реализует `AppRepository`, кэширует каталог.

### `di` — внедрение зависимостей

- [`AppModule`](../app/src/main/java/com/example/vkcourse/di/AppModule.kt) —
  привязки интерфейсов к реализациям: `AppRepository` ← `AppRepositoryImpl`,
  `AppApi` ← `EmulatedAppApi`.
- [`NetworkModule`](../app/src/main/java/com/example/vkcourse/di/NetworkModule.kt) —
  создаёт `OkHttpClient`, `Retrofit` и `CatalogApi`.
- Точки входа Hilt: [`VKCourseApplication`](../app/src/main/java/com/example/vkcourse/VKCourseApplication.kt)
  (`@HiltAndroidApp`) и [`MainActivity`](../app/src/main/java/com/example/vkcourse/MainActivity.kt)
  (`@AndroidEntryPoint`).

## Как карточка приложения получает данные

Цепочка от нажатия на строку каталога до заполненной карточки:

1. Пользователь нажимает строку в каталоге. `AppListScreen` вызывает
   `onAppClick(app.id)`, `AppListRoute` передаёт этот `id` в лямбду из
   `AppNavHost`, а та вызывает `navController.navigate(...)` с адресом,
   построенным по шаблону маршрута `app/{appId}`.
2. `AppNavHost` открывает маршрут `app/{appId}` и вызывает
   [`AppDetailsRoute`](../app/src/main/java/com/example/vkcourse/presentation/appdetails/AppDetailsRoute.kt).
   Route создаёт ViewModel через `hiltViewModel()`. ViewModel привязана
   к записи этого экрана в back stack, поэтому в её `SavedStateHandle`
   лежит аргумент маршрута с именем `AppDestinations.APP_ID` (строка `"appId"`)
   и значением `id` нажатого приложения.
3. [`AppDetailsViewModel`](../app/src/main/java/com/example/vkcourse/presentation/appdetails/AppDetailsViewModel.kt)
   читает `appId` из `SavedStateHandle` и в блоке `init` вызывает `load()`:
   состояние становится `Loading`, в `viewModelScope` запускается корутина.
4. Корутина вызывает `GetAppDetailsUseCase(appId)`. Use case — тонкая
   обёртка: он только вызывает метод репозитория `getApp(id)`.
5. `AppRepository` — интерфейс из `domain`. Его реализует `AppRepositoryImpl`
   (привязка задана в `AppModule`). Репозиторий обращается к
   `RemoteAppDataSource.getAppDetails(id)`.
6. `RemoteAppDataSource` выполняет запрос `CatalogApi.getAppDetails(id)` —
   `GET /{id}`. Если сервер отвечает `404`, источник запоминает это в поле
   `rootDetailsAvailable` и повторяет запрос по резервному адресу
   `GET /catalog/{id}` (`CatalogApi.getCatalogAppDetails`); при следующих
   запросах он сразу идёт по резервному адресу. `404` на этом пути означает,
   что приложения нет: источник и репозиторий возвращают `null`.
7. Ответ `AppDetailsDto` превращается в модель `AppDetails` методом
   [`AppDetailsMapper.toDomain`](../app/src/main/java/com/example/vkcourse/data/mapper/AppDetailsMapper.kt).
   Внутри него название категории («Игры», «Фото и видео») переводится
   в enum `Category` функцией `CategoryMapper.toDomain`, а отсутствующий
   список снимков — в пустой список (`screenshotUrlList.orEmpty()`).
8. Затем та же корутина загружает витрину: `GetShowcaseAppsUseCase()` →
   `AppRepository.getShowcaseApps()`. Репозиторий берёт каталог из метода
   `getApps()` (первый вызов выполняет `GET /catalog` и кэширует результат,
   `Mutex` не даёт двум корутинам загрузить каталог одновременно) и
   возвращает `drop(1).take(9)`: первое приложение каталога считается
   избранным, поэтому в витрине показывают следующие девять. Если витрина
   не загрузилась, это не ошибка экрана: список останется пустым,
   и блок `Showcase` не отрисуется.
9. ViewModel один раз записывает результат: `AppDetailsState.Content(app, showcaseApps)`
   — к этому моменту загружены и карточка, и витрина. Если приложение
   не нашлось — `NotFound`. Если сеть или сервер ответили другой ошибкой,
   исключение перехватывается в блоке `catch` метода `load()`, и состояние
   становится `Error`. `CancellationException` пробрасывается дальше.

Схема тех же шагов:

```text
AppNavHost: navigate по маршруту app/{appId}
  → AppDetailsRoute (hiltViewModel)
  → AppDetailsViewModel.load()
  → GetAppDetailsUseCase
  → AppRepository (интерфейс), реализует AppRepositoryImpl
  → RemoteAppDataSource → CatalogApi (GET /{id}, резерв: GET /catalog/{id})
  → AppDetailsDto → AppDetailsMapper → AppDetails
  → AppDetailsState.Content → StateFlow → AppDetailsScreen
```

Обратите внимание: репозиторий кэширует только каталог. Карточка
запрашивается заново при каждом открытии экрана.

## Как Compose узнаёт об изменении состояния

Данные идут сверху вниз, события — снизу вверх. ViewModel не обращается
к Compose напрямую, а Compose не вызывает репозиторий.

1. ViewModel хранит состояние в `MutableStateFlow`:

   ```kotlin
   private val _state = MutableStateFlow<AppDetailsState>(AppDetailsState.Loading)
   val uiState = _state.asStateFlow()
   ```

   Наружу отдаётся только `StateFlow` для чтения. Изменения записываются
   присваиванием `_state.value = …` или функцией `_state.update { … }`.

2. [`AppDetailsRoute`](../app/src/main/java/com/example/vkcourse/presentation/appdetails/AppDetailsRoute.kt)
   подписывается на поток:

   ```kotlin
   val uiState by viewModel.uiState.collectAsStateWithLifecycle()
   ```

   Подписка живёт, пока экран активен (состояние lifecycle не ниже
   `STARTED`), а последнее значение потока лежит в Compose-состоянии `State`.

3. Route выбирает вёрстку по значению состояния:

   ```kotlin
   when (val state = uiState) {
       AppDetailsState.Loading -> { /* индикатор загрузки */ }
       AppDetailsState.Error -> { /* сообщение и «Повторить» */ }
       AppDetailsState.NotFound -> { /* «Приложение не найдено» */ }
       is AppDetailsState.Content -> AppDetailsScreen(app = state.app, …)
   }
   ```

4. Когда ViewModel записывает во `StateFlow` новое значение, не равное
   прежнему, Compose видит, что `uiState` изменился, и выполняет `Route`
   заново. Для `Loading` и `Content` выбираются разные ветки `when`, поэтому
   вместо индикатора появляется карточка.

5. События идут в обратном направлении — только через лямбды. Пример
   с установкой: поле `installState` в `AppDetailsState.Content` хранит
   состояние кнопки (`InstallState`). `InstallButton(onClick = onInstallClick)`
   вызывает `AppDetailsViewModel.onInstallClick()`, корутина `emulateInstall()`
   меняет `installState` через `_state.update { … }`, и `Route` выполняется
   заново. Заново отрисовываются только те компоненты, которые получили
   изменившееся значение, — здесь это `InstallButton`. Параметры остальных
   (`AppDetailsHeader`, `ScreenshotsList` и других) не изменились, поэтому
   Compose пропускает их.

Однократные события, которые не являются состоянием (например, Snackbar
в каталоге), передаются отдельным `SharedFlow` с `replay = 0` —
см. [`AppListViewModel`](../app/src/main/java/com/example/vkcourse/presentation/applist/AppListViewModel.kt)
и подписку на `viewModel.events` в
[`AppListRoute`](../app/src/main/java/com/example/vkcourse/presentation/applist/AppListRoute.kt).

## Как ViewModel получает зависимости

Зависимости приходят через конструктор, а собирает их Hilt:

```kotlin
@HiltViewModel
class AppDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getAppDetails: GetAppDetailsUseCase,
    private val getShowcaseApps: GetShowcaseAppsUseCase,
) : ViewModel()
```

Каждый вложенный элемент списка ниже — это то, что нужно элементу
выше: `AppDetailsViewModel` для создания запрашивает `SavedStateHandle`,
`GetAppDetailsUseCase` и `GetShowcaseAppsUseCase`, и так далее.

```text
AppDetailsViewModel
 ├─ SavedStateHandle          аргументы маршрута «app/{appId}»
 ├─ GetAppDetailsUseCase
 │   └─ AppRepository         интерфейс; реализацию задаёт AppModule.bindAppRepository
 │       └─ AppRepositoryImpl
 │           ├─ RemoteAppDataSource
 │           │   └─ CatalogApi      создаёт NetworkModule вместе с Retrofit и OkHttpClient
 │           ├─ AppApi              реализацию задаёт AppModule.bindAppApi — это EmulatedAppApi
 │           ├─ CatalogAppMapper
 │           └─ AppDetailsMapper
 └─ GetShowcaseAppsUseCase
     └─ AppRepository         тот же интерфейс и та же реализация, что и выше
```

Как это работает:

- Use case — обычный класс с `@Inject constructor`, который сам запрашивает
  интерфейс `AppRepository` (см.
  [`GetAppDetailsUseCase`](../app/src/main/java/com/example/vkcourse/domain/usecase/GetAppDetailsUseCase.kt)).
  Он не знает, какая реализация будет подставлена.
- `RemoteAppDataSource`, `AppDetailsMapper`, `EmulatedAppApi` и остальные
  классы тоже имеют `@Inject constructor`, поэтому Hilt создаёт их сам.
- `AppModule` объявляет привязку
  `@Binds abstract fun bindAppRepository(impl: AppRepositoryImpl): AppRepository`.
  Поэтому Hilt создаёт `AppRepositoryImpl` там, где просят `AppRepository`.
- `NetworkModule` поставляет `OkHttpClient`, `Retrofit` и `CatalogApi`
  через `@Provides`. Базовый адрес сервера попадает в `BuildConfig.BASE_URL`
  из `buildConfigField` в `app/build.gradle.kts`.
- Привязки и поставщики в обоих модулях помечены `@Singleton` и установлены
  в `SingletonComponent`, поэтому `AppRepositoryImpl` и его зависимости
  существуют в одном экземпляре на всё приложение.
- `hiltViewModel()` в `AppDetailsRoute` просит Hilt собрать ViewModel.
  Hilt создаёт `SavedStateHandle` для записи back stack и передаёт его
  в конструктор.

В тестах Hilt не участвует — зависимости подставляются вручную:

```kotlin
AppDetailsViewModel(
    savedStateHandle = SavedStateHandle(mapOf(AppDestinations.APP_ID to appId)),
    getAppDetails = GetAppDetailsUseCase(repository),
    getShowcaseApps = GetShowcaseAppsUseCase(repository),
)
```

Здесь `repository` — [`FakeAppRepository`](../app/src/test/java/com/example/vkcourse/FakeAppRepository.kt)
из unit-тестов (см.
[`AppDetailsViewModelTest`](../app/src/test/java/com/example/vkcourse/presentation/appdetails/AppDetailsViewModelTest.kt)).
В инструментальных тестах репозиторий заменяется аннотацией `@BindValue` —
см. [`AppNavigationTest`](../app/src/androidTest/java/com/example/vkcourse/AppNavigationTest.kt).

## Как добавить новый экран

Все экраны устроены одинаково. Чтобы добавить новый, нужно изменить четыре
места; в скобках — как это сделано для карточки.

1. **Маршрут.** Добавьте в
   [`AppDestinations`](../app/src/main/java/com/example/vkcourse/presentation/navigation/AppDestinations.kt)
   константы с шаблоном маршрута и именами его аргументов
   (`APP_DETAILS = "app/{$APP_ID}"`, `APP_ID = "appId"`).
2. **Экран.** Создайте пакет в `presentation/` с четырьмя частями:
   `…State`, `…ViewModel`, `…Route` и `…Screen` (`presentation/appdetails`).
   ViewModel пометьте `@HiltViewModel`, зависимости запросите в конструкторе
   через `@Inject`, аргументы маршрута прочитайте из `SavedStateHandle`
   по тем же именам, что заданы в `AppDestinations`.
3. **Граф навигации.** Добавьте в
   [`AppNavHost`](../app/src/main/java/com/example/vkcourse/presentation/navigation/AppNavHost.kt)
   элемент `composable(route, arguments = listOf(navArgument(…) { type = … }))`,
   внутри которого вызывается `…Route` с колбэками
   (`navController.navigate(...)` для перехода и `popBackStack()` для возврата).
4. **Вход на экран.** Вызовите `navController.navigate(...)` из того места,
   где происходит событие: `AppNavHost` передаёт лямбду в экран-источник,
   а тот вызывает её из колбэка кнопки или строки
   (`onAppClick` в `AppListRoute`).

Аргументы маршрута попадут в `SavedStateHandle` ViewModel автоматически.
Данные экран получает только через use case из `domain/usecase`; если нужно
обратиться к репозиторию по-новому, добавьте новый use case.

## Тесты

| Вид | Каталог | Инфраструктура |
|---|---|---|
| Unit | `app/src/test` | JUnit 4, `kotlinx-coroutines-test`, правило [`MainDispatcherRule`](../app/src/test/java/com/example/vkcourse/MainDispatcherRule.kt), подставной репозиторий [`FakeAppRepository`](../app/src/test/java/com/example/vkcourse/FakeAppRepository.kt) с данными `TestApps` (объявлены в том же файле) |
| Инструментальные | `app/src/androidTest` | Hilt (`HiltAndroidRule`, `@UninstallModules(AppModule::class)`, `@BindValue`), Compose Test Rule, данные [`AndroidTestData`](../app/src/androidTest/java/com/example/vkcourse/AndroidTestData.kt), запуск через [`HiltTestRunner`](../app/src/androidTest/java/com/example/vkcourse/HiltTestRunner.kt) |

Unit-тесты проверяют мапперы, репозиторий, use case и ViewModel без сети:
`AppRepository` заменяется классом `FakeAppRepository`, а `CatalogApi` в
[`AppRepositoryImplTest`](../app/src/test/java/com/example/vkcourse/data/repository/AppRepositoryImplTest.kt) —
фейковым классом, объявленным прямо в тесте.

Инструментальные тесты подменяют `AppRepository`, ищут элементы интерфейса
по `testTag` и проверяют навигацию, пересоздание экрана и поведение
интерфейса.

Команды для запуска — в [AGENTS.md](../AGENTS.md).

## Известные особенности

- На учебном сервере `GET /{id}` отвечает `404`, поэтому карточка
  загружается по резервному пути `GET /catalog/{id}`.
- Раздел «Слои» в [`README.md`](../README.md) описывает раннюю версию
  проекта: сейчас ViewModel обращаются к репозиторию не напрямую, а через
  use case из `domain/usecase`.
