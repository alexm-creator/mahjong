# Mahjong Classic

Пасьянс маджонг для Android на Kotlin и Jetpack Compose, по дизайну из `design/`.

## Модули

- `engine`: правила на чистом Kotlin. Здесь раскладки, генерация решаемых раздач, ходы, подсказки, перемешивание и кампания (60 уровней в 3 главах).
- `app`: Android-приложение на Compose. Экраны: главный, уровни, игра, победа, настройки, «Как играть» и профиль. Прогресс и незаконченная партия хранятся в SharedPreferences.

## Сборка

Нужны JDK 17+ и Android SDK (API 35). Проще всего открыть проект в Android Studio.

```bash
./gradlew :app:assembleDebug
```

APK будет в `app/build/outputs/apk/debug/`.

Тесты движка (Android SDK не нужен):

```bash
./gradlew -PengineOnly=true :engine:test
```

Скриншоты всех экранов и прохождение уровня целиком (Robolectric + Roborazzi, эмулятор не нужен). Картинки появятся в `app/build/outputs/roborazzi/`, копии лежат в `screenshots/`:

```bash
./gradlew :app:recordRoborazziDebug
```

Шрифты Marcellus и Manrope распространяются по лицензии SIL OFL (см. `app/licenses/`).
