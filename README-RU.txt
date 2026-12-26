SONOR ADB Checker — исходный проект диагностического Android-приложения.

Важно:
- Это не средство обхода защиты и не включает ADB самостоятельно.
- Приложение только читает доступные системные сведения и пробует открыть стандартную страницу настроек разработчика.
- Некоторые прошивки запрещают чтение отдельных флагов; в таком случае будет показано, что значение недоступно.
- Совместимость: Android 4.4 (API 19) и новее по minSdk, но для сборки требуется Android SDK и Android Gradle Plugin.

Сборка в Android Studio:
1. Открой папку проекта.
2. Дождись синхронизации Gradle.
3. Build -> Build Bundle(s) / APK(s) -> Build APK(s).
4. APK появится в app/build/outputs/apk/debug/app-debug.apk.

На Windows при установленном Android SDK и Gradle можно также выполнить:
    gradlew.bat assembleDebug

Для этой сборки Gradle wrapper не включён. Открой проект через Android Studio с установленным Gradle/SDK.
