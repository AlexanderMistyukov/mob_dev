# Лабораторная работа 7 — вариант 9

Проект продолжает лабораторную работу 6: список оценок 1–5, каталог товаров, экран медиа и настройки сохранены.

## Создание ключа подписи

Закрытый ключ и пароль не хранятся в Git и не включаются в архив проекта. Создайте собственный keystore в корне проекта:

```bash
keytool -genkeypair -v -keystore release.keystore -alias release \
  -keyalg RSA -keysize 2048 -validity 10000
```

Скопируйте шаблон и внесите собственные параметры:

```bash
cp keystore.properties.example keystore.properties
```

Проверьте, что `storeFile` указывает на `release.keystore`. Оба файла с секретами исключены из Git.

Можно вместо файла `keystore.properties` задать переменные окружения: `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`.

## Сборка

```bash
./gradlew :androidApp:assembleDebug
./gradlew :androidApp:assembleRelease
./gradlew :desktopApp:compileKotlin
```

Release использует R8 (`isMinifyEnabled = true`) и сжатие ресурсов (`isShrinkResources = true`). При наличии keystore Gradle подписывает релиз собственным ключом. Без локальных ключей задача release может быть собрана без подписи; для сдачи создайте и настройте личный keystore.

## Проверка APK

```bash
apksigner verify --print-certs androidApp/build/outputs/apk/release/androidApp-release.apk
keytool -list -v -keystore release.keystore -alias release
aapt2 dump badging androidApp/build/outputs/apk/release/androidApp-release.apk
apkanalyzer apk summary androidApp/build/outputs/apk/release/androidApp-release.apk
adb shell dumpsys package org.example.project | grep version
```

Для установки сборки с подписью, отличной от текущей, сначала удалите приложение: `adb uninstall org.example.project`.

## Эксперимент с отражением R8

Эксперимент проводится на модели `GradeDistribution`, которая используется главным экраном для вычисления среднего и количества оценок 1–5. В debug метод модели успешно вызывается через отражение; в minified release без keep-правила ожидается ошибка поиска метода; после временного `-keep class org.example.project.model.GradeDistribution { *; }` вызов снова работает. Затем удаляются пробный вызов из MainActivity и временное keep-правило — модель GradeDistribution остаётся в проекте как часть логики варианта 9.
