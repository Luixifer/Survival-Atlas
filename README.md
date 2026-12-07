# Survival Atlas

Versión interna Android 0.1.0 de LUSAN STUDIOS. Manual de campo en español con 16 fichas de demostración sin revisión editorial, búsqueda y herramientas locales.

## Construir e instalar

Usa JDK 21, Python 3 y Android SDK Platform 35 con Build Tools 35.0.0. Configura `JAVA_HOME` y `ANDROID_HOME` para tu instalación. En Linux o macOS, desde la raíz:

```sh
sdkmanager 'platforms;android-35' 'build-tools;35.0.0' 'platform-tools'
python3 scripts/validate_content.py
./gradlew lintDebug testDebugUnitTest assembleDebug assembleDebugAndroidTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

En Windows usa `gradlew.bat`. El APK de depuración usa el paquete `com.lusanstudios.survivalatlas.debug` y admite Android 8 o posterior. El APK se instala en un dispositivo conectado que autorice ADB. Para ejecutar la instrumentación con uno conectado, usa `./gradlew connectedDebugAndroidTest`. CI genera el APK debug y su suma SHA-256 en un artefacto.

Consulta [estado](docs/STATUS.md), [pruebas](docs/TEST_REPORT.md), [decisiones](docs/DECISIONS.md) y [política de contenido](docs/CONTENT_POLICY.md).
