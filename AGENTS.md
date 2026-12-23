# AGENTS.md

Правила для AI-агентов, которые работают с этим репозиторием. Они написаны
по фактическому коду проекта: перед изменением незнакомого места откройте
соседние файлы и действуйте так, как сделано в них.

## С чего начать

1. Прочтите [docs/architecture.md](docs/architecture.md): слои, путь данных
   карточки приложения, внедрение зависимостей и ссылки на исходники.
2. Посмотрите в `specs/` — там требования и критерии проверки отдельных задач.
3. Сверьте план изменений с задачей и только потом меняйте код.

## Команды

Все команды выполняются из корня репозитория. Нужны JDK 17+ и Android SDK
(путь к SDK лежит в `local.properties`, параметр `sdk.dir`).

| Что проверить | Команда |
|---|---|
| Сборка debug-APK | `./gradlew :app:assembleDebug` |
| Модульные (unit) тесты | `./gradlew :app:testDebugUnitTest` |
| Lint | `./gradlew :app:lintDebug` |
| Инструментальные UI-тесты (нужен запущенный эмулятор) | `./gradlew :app:connectedDebugAndroidTest` |
| Быстрая проверка перед коммитом: сборка и unit-тесты | `./gradlew :app:assembleDebug :app:testDebugUnitTest` |
| Полная проверка: сборка, unit-тесты, lint, сборка UI-тестов | `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest` |

Если `java -version` показывает версию младше 17, укажите JDK из Android Studio:

```bash
JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew :app:assembleDebug
```

### Проверка экрана на эмуляторе

`emulator` и `adb` обычно не добавлены в `PATH`, поэтому пути берём из
`local.properties`:

```bash
SDK=$(sed -n 's/^sdk.dir=//p' local.properties)
export PATH="$SDK/platform-tools:$PATH"             # здесь лежит adb

"$SDK/emulator/emulator -list-avds"                 # доступные эмуляторы
"$SDK/emulator/emulator -avd Medium_Phone &         # запустить; подставьте имя из предыдущей команды
adb wait-for-device
adb shell 'while [ -z "$(getprop sys.boot_completed)" ]; do sleep 1; done'

./gradlew :app:installDebug
adb shell am start -n com.example.vkcourse/.MainActivity
adb exec-out screencap -p > /tmp/screen.png          # снимок экрана
adb shell uiautomator dump /sdcard/window_dump.xml   # дерево элементов интерфейса
adb shell cat /sdcard/window_dump.xml               # в нём текст и координаты для «adb shell input tap x y»
```

Телефон — эмулятор с настройками по умолчанию (у `Medium_Phone` это
1080×2400 px при 420 dpi, то есть около 411×914 dp). Чтобы проверить
вёрстку на планшете, не обязательно создавать отдельный AVD — у
запущенного эмулятора можно изменить логический размер и плотность экрана:

```bash
adb shell wm size 1600x2560      # книжная ориентация планшета
adb shell wm density 320         # получается 800×1280 dp, как у 10-дюймового планшета
adb shell wm size reset; adb shell wm density reset   # вернуть как было
```

Для автоматической проверки экрана используйте инструментальные тесты:
они ищут элементы по `testTag` и не зависят от сервера.

## Сеть

Ручная проверка приложения требует доступ к учебному серверу
`http://185.103.109.134/` (адрес задан в `app/build.gradle.kts`).
Unit- и инструментальные тесты сеть не используют: в них репозиторий
заменён подставной реализацией.

## Стиль кода

### Kotlin

- Отступ — 4 пробела; без wildcard-импортов; импорты в алфавитном порядке,
  без пустых строк между группами.
- В многострочных списках аргументов и параметров ставится висячая запятая.
- Комментарии и KDoc — на русском языке и объясняют, *почему* так, а не что
  делает код.
- «Магические» числа и строки выносятся в `private companion object`,
  числовые литералы пишутся с разделителями: `1_500L`.

### Слои

Имена пакетов ниже даны относительно
`app/src/main/java/com/example/vkcourse/`.

- Зависимости направлены только так: `presentation → domain ← data`
  («→» значит «зависит от»). Слой `presentation` не импортирует классы
  из `data.*`, слой `domain` не зависит от Android.
- ViewModel не обращается к `AppRepository` напрямую — только к use case из
  `domain/usecase`. Каждый use case — класс с `suspend operator fun invoke`.
- Новый экран оформляется как отдельный пакет в `presentation/<экран>/`
  (порядок добавления экрана описан в [docs/architecture.md](docs/architecture.md#как-добавить-новый-экран)):
  - `…State` — `sealed interface` с состояниями экрана; обязательны
    `Loading`, `Error` и `Content`, возможны и другие (у карточки есть ещё
    `NotFound`);
  - `…ViewModel` — `@HiltViewModel`, хранит `MutableStateFlow` и отдаёт его
    через `asStateFlow()`;
  - `…Route` — получает ViewModel через `hiltViewModel()`, собирает
    `StateFlow` через `collectAsStateWithLifecycle()` и передаёт колбэки;
  - `…Screen` и мелкие компоненты — вёрстка без состояния.

### Compose

- Состояние передаётся сверху вниз, события — снизу вверх через лямбды.
  В компонентах вёрстки нет `ViewModel` и `remember { … }` для бизнес-логики.
- `modifier: Modifier = Modifier` — последний параметр компонента.
- Компонент, который используется только внутри своего пакета, помечается
  `internal`.
- Все строки интерфейса — в `app/src/main/res/values/strings.xml`
  (на русском), в коде только `stringResource(R.string.…)`.
- Изображения загружаются через `coil3.compose.AsyncImage`.
- Экраны и интерактивные элементы получают `Modifier.testTag("snake_case")`
  — на них опираются инструментальные тесты.

### Корутины и ошибки

- Асинхронная работа запускается в `viewModelScope`.
- `CancellationException` всегда пробрасывается дальше, остальные ошибки
  переводят экран в состояние `Error`.
- Повторный запрос не должен дублировать выполняющийся: перед запуском
  проверяйте `Job?.isActive`.

### Внедрение зависимостей

- Используется Hilt: `@Inject constructor` в классе, `@HiltViewModel`
  у ViewModel.
- Привязка «интерфейс → реализация» — в `di/AppModule`, сетевые
  зависимости (`OkHttpClient`, `Retrofit`, `CatalogApi`) — в `di/NetworkModule`.
- Аргументы маршрута навигации попадают в `SavedStateHandle` ViewModel.

## Тесты

- Unit-тесты (`app/src/test`): JUnit 4 и `kotlinx-coroutines-test`.
  ViewModel проверяются через подставной `FakeAppRepository` и use case.
  Правило `MainDispatcherRule` подменяет `Dispatchers.Main` (на нём работает
  `viewModelScope`) тестовым диспетчером, поэтому Android в unit-тестах не нужен.
- Инструментальные тесты (`app/src/androidTest`): `@HiltAndroidTest` с
  `@UninstallModules(AppModule::class)`, репозиторий подменяется через
  `@BindValue`, элементы ищутся по `testTag`.
- Имя теста описывает поведение: `opensRequestedScreenshotAndShowsItsNumber`.
- Новая логика в ViewModel или domain → unit-тест; новый экран или
  интерактивный элемент → инструментальный тест.

## Правила коммитов

- Тема коммита: `<тип>: <тема>`, где тип — `feat`, `fix`, `docs`, `test`,
  `refactor` или `chore`. Тема на английском, в повелительном наклонении,
  не длиннее 72 символов. Тело коммита — на русском: что изменено и зачем.
- Один коммит — одно логическое изменение. Код и тесты к нему могут лежать
  в одном коммите; документы и посторонние правки — в отдельных.
- Каждый коммит должен собираться и проходить unit-тесты: перед коммитом
  выполните быструю проверку из таблицы команд.
- Не добавляйте в git `local.properties`, `.idea/`, каталоги `build/` и
  `.DS_Store`.
- Коммиты `solve hw-N` в истории — прежний формат учебных работ; новые
  изменения оформляйте по правилам выше.

## Порядок проверки изменений

1. Полная проверка из таблицы команд — все шаги должны пройти без ошибок.
2. `./gradlew :app:connectedDebugAndroidTest` — на запущенном эмуляторе.
3. Ручная проверка на эмуляторе по критериям из `specs/`: сначала
   в конфигурации телефона, затем в конфигурации планшета (обе описаны
   в разделе «Проверка экрана на эмуляторе»).
4. В описание Pull Request запишите, какие команды выполнялись, их результат
   и что проверено руками. Не указывайте проверку, которую не запускали.

## Ограничения

- Не меняйте версии зависимостей, `minSdk`, `targetSdk` и не добавляйте
  новые библиотеки без необходимости, о которой сказано в задаче.
- Не правьте `README.md` и `ANSWERS.md`, если задача этого не требует.
- Найденные ошибки и неточности вне задачи (например, устаревшее описание
  в `README.md`) перечисляйте в отчёте, а не исправляйте молча.
