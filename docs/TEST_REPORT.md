# Informe de pruebas de la versión 0.1.0

## Entorno

Cloud Linux x86_64. Java del sistema OpenJDK 21.0.13 sin `javac`. Instalé Temurin JDK 21.0.13.1 en el espacio de trabajo, Android Platform 35 (revisión 2), Build Tools 35.0.0 y Platform Tools 37.0.3. Usé Gradle Wrapper 8.10.2 y Python 3.12.14.

El cliente `sdkmanager` devolvió `Failed to download any source lists!` y `Failed to find package 'platforms;android-35'`. Instalé los ZIP oficiales tras comprobar las sumas del catálogo de Android. Para resolver dependencias en este entorno usé una configuración local de Gradle que pasaba las descargas HTTPS por el proxy de Cloud. La configuración de Gradle versionada usa los repositorios oficiales.

## Comprobaciones en Cloud

- `python3 scripts/validate_content.py` devolvió `Contenido válido: 16 fichas.`
- `python3 -m unittest discover -s scripts` ejecutó 4 pruebas y devolvió `OK`.
- El primer conjunto `lintDebug testDebugUnitTest assembleDebug assembleDebugAndroidTest` devolvió `BUILD SUCCESSFUL in 4m 20s`. Las dos advertencias de lint iniciales correspondían al parámetro Modifier y las reglas de copia de Android 12. Ambas se atendieron antes de la comprobación final.
- `actionlint` 1.7.7 finalizó con código 0 para los dos workflows. La suma SHA-256 del JAR del Wrapper coincide con la publicada por Gradle.

- `./gradlew lintDebug testDebugUnitTest assembleDebug assembleDebugAndroidTest mergeReleaseAssets`, con la configuración del proxy local, terminó con `BUILD SUCCESSFUL in 43s` en la última comprobación. Lint devolvió `No issues found.` Los XML de JUnit registraron 5 pruebas, 0 errores y 0 fallos. El APK de instrumentación se generó en `app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`.
- Verifiqué la firma de depuración con `apksigner verify` y la integridad del ZIP con `unzip -t`. AAPT confirmó el paquete `com.lusanstudios.survivalatlas.debug`, versión 0.1.0, minSdk 26 y targetSdk 35. El manifiesto declara los permisos de ubicación en primer plano y el permiso interno de receptor de AndroidX. Las 16 demos aparecen en el APK debug. Los recursos fusionados de release excluyen `demo.json`.

## APK local

- Ruta en el clon `app/build/outputs/apk/debug/app-debug.apk`
- Tamaño de 10 039 499 bytes
- SHA-256 `96f7447c84fa083109b71ed8b312da460225971a9d5a81b9bb002301c45eaa74`

## Verificación en dispositivo pendiente

El entorno carece de `/dev/kvm`. Además, el servidor `adb` de Platform Tools 37.0.3 se detuvo con `Cannot mkdir '/home/agent/.android': Read-only file system`. La instrumentación está compilada para un dispositivo o runner con emulador. Quedan pendientes la instalación, las pruebas Compose y Room en ejecución, las capturas, el recorrido en modo avión, la persistencia tras reinicio, permisos denegados, hardware y TalkBack. El workflow manual de instrumentación queda disponible al incorporar su archivo a la rama por defecto.

La API de GitHub devolvió HTTP 403 al consultar la cuota de Actions con esta integración. El workflow de emulador se mantiene manual.

## GitHub Actions

La primera ejecución (47808462413) terminó con código 127 en la instalación del SDK porque el runner carecía de `sdkmanager`. Los workflows preparan ahora un SDK aislado mediante `scripts/setup_android_sdk.sh`. Ejecuté el script contra un directorio nuevo en Cloud y los cuatro archivos del SDK pasaron la comprobación SHA-256. `actionlint` volvió a finalizar con código 0.
