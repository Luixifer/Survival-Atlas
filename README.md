# Survival Atlas

Guía de campo Android sin conexión. La versión interna 0.1.8 contiene 205 fichas demo en español y 20 fotografías editoriales de referencia. Consulta [la especificación](MASTER_SURVIVAL_ATLAS.md) y [el estado](docs/STATUS.md).

## Compilar e instalar

Usa JDK 21 con `javac`, Python 3, SDK Android 35, Build Tools 35.0.0 y Platform Tools. Configura `ANDROID_HOME` y añade `$ANDROID_HOME/cmdline-tools/latest/bin` y `$ANDROID_HOME/platform-tools` al PATH. En Android Studio utiliza JDK 21 para Gradle.

```sh
sdkmanager --licenses
sdkmanager "platforms;android-35" "build-tools;35.0.0" "platform-tools"
python3 tools/validate_content.py
./gradlew lintDebug testDebugUnitTest assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Para las pruebas Compose y Room conecta un dispositivo con depuración USB o inicia un emulador Android API 26 o superior. Ejecuta `./gradlew connectedDebugAndroidTest`. El workflow Android debug adjunta el APK y el SHA-256 cuando completa las verificaciones.

## Alcance

El APK debug incluye demostraciones identificadas y herramientas que dependen del hardware. Úsalo para evaluación interna. La versión comercial requiere contenido revisado, comprobaciones en dispositivos y verificación de los requisitos vigentes de Play. El precio previsto en España es un pago único de 4,95 EUR configurado en Play Console.

Consulta [el control de preparación comercial](docs/COMMERCIAL_READINESS.md) antes de generar un AAB. Los borradores no se incluyen en release.
