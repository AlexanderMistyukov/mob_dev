This is a Kotlin Multiplatform project targeting Android, Desktop (JVM).

* [/shared](./shared/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./shared/src/commonMain/kotlin) is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./shared/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./shared/src/jvmMain/kotlin)
    folder is the appropriate location.

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Android app: `./gradlew :androidApp:assembleDebug`
- Desktop app:
  - Hot reload: `./gradlew :desktopApp:hotRun --auto`
  - Standard run: `./gradlew :desktopApp:run`

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Android tests: `./gradlew :shared:testAndroidHostTest`
- Desktop tests: `./gradlew :shared:jvmTest`

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…
---

## Лабораторная работа 5 (вариант 9)

Что добавлено к лабораторным работам 2–4:

- **Сеть** (`network/`, `network/endpoints/`): `APIEndpoint`, `@CalledWith`, `requestEndpoint`,
  `ProductSearchEndpoint` - `GET https://dummyjson.com/products/search?q=...` (поля `title`, `rating`).
  `HttpClient` (CIO + ContentNegotiation/JSON + Resources + defaultRequest) создаётся один раз
  во вспомогательном объекте `RootComponentImpl`. Разрешение `INTERNET` - в `AndroidManifest.xml`.
- **Каталог** (`CatalogComponent`, `CatalogScreen`): состояния загрузки / успеха / ошибки,
  отдельное сообщение «Ничего не найдено», кнопка «Попробовать ещё раз», первый запрос при открытии
  экрана, успешный результат сохраняется через StateKeeper. Кнопка «+» округляет рейтинг товара
  до целого (`roundToInt().coerceIn(1, 5)`) и добавляет оценку в список, название товара
  становится комментарием.
- **Общее меню** (`CommonDropDownMenu`, `CommonDropDownMenuCallbacks`): «Каталог» и «Настройки»
  на всех четырёх экранах, повторное открытие того же экрана исключено (`navigate`).
- **Настройки в DataStore** (`preferences/Preferences.kt`, Okio + FileKit, файл `preferences.json`):
  - способ округления среднего - вниз / математически / вверх (диалог с радиокнопками и «Установить»);
  - показ гистограммы оценок - переключатель `Switch` в `trailingContent`;
  - тема оформления - системная / светлая / тёмная (диалог).
  Настройки доступны всем экранам через `LocalPreferences.current`.
- **Главный экран**: среднее арифметическое, округлённое среднее по выбранному способу,
  количество каждой оценки (гистограмма или числа), счётчик во множественной строке,
  разметка меняется при ширине окна от 600 dp.
- Все новые строки - в `composeResources/values/strings.xml`, перевод - в `values-en`.

Проверка на Android (команды из методички):

```
./gradlew :androidApp:assembleDebug
adb install -r androidApp/build/outputs/apk/debug/androidApp-debug.apk
adb shell am start -n org.example.project/.MainActivity
adb shell svc wifi disable && adb shell svc data disable   # состояние ошибки
adb shell svc wifi enable && adb shell svc data enable     # повторная попытка
adb shell run-as org.example.project cat databases/preferences.json
adb shell am force-stop org.example.project                # настройки между запусками
```


## Лабораторная работа 6 (вариант 9)

Что добавлено к лабораторной работе 5:

- **Изображения товаров**: поле `thumbnail` в модели API; Coil 3.4.0 с Ktor network fetcher, дисковым и memory-кэшем; круглые миниатюры в каталоге и рядом с оценками; состояния загрузки и ошибки обрабатываются.
- **Экран «Фото и камера»**: доступен через общее меню на всех экранах; FileKit dialogs выбирает изображения; CameraK 0.4 показывает предпросмотр и позволяет сохранить снимок на Android.
- **Разрешение камеры**: CAMERA в Android manifest, `uses-feature required=false`, системный запрос во время работы; отказ не мешает выбрать файл. На Desktop ветка камеры скрыта через expect/actual `cameraSupported()`.
- **Состояние медиа** хранится через Decompose InstanceKeeper, несериализуемые пути файлов не помещаются в StateKeeper. События и освобождение камеры обрабатываются через Compose effects.
- **Среднее значение** на экране медиа вычисляется через `derivedStateOf`; строка событий камеры выделяется и копируется. На экране деталей текст можно выделять, а подписи поля управления исключены из выделения.
- Существующие список оценок, поиск каталога, округление среднего, гистограмма и настройки DataStore сохранены.

Проверка:
```
./gradlew :androidApp:assembleDebug
./gradlew :desktopApp:compileKotlin
adb install -r androidApp/build/outputs/apk/debug/androidApp-debug.apk
```
