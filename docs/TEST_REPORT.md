# Informe de pruebas de 0.1.0

Entorno local de Codex Cloud (Linux x86_64). La imagen inicial traía OpenJDK 21.0.13 sin `javac`. Se usaron Temurin JDK 21.0.13.1, Gradle Wrapper 8.10.2 con SHA-256 fijado, SDK 35 rev. 2, Build Tools 35.0.0 y ADB 37.0.3. El SDK y las cachés se instalaron fuera del checkout. Se configuró el proxy del entorno y se reutilizó el almacén CA de Debian para conservar la validación TLS de Gradle.

## Catálogo

- `python3 tools/validate_content.py` devolvió `Catálogo válido: 16 fichas, 16 demos en español.`
- Se verificó el rechazo de cinco casos sobre copias temporales: ID duplicado, referencia ausente, recurso ausente, revisión demo incorrecta y traducción huérfana.

## Dispositivo

`emulator -accel-check` devolvió código 3 y `KVM requires a CPU that supports vmx or svm`. Con una imagen Android 35 x86_64, el emulador 37.3.10.0 ignoró `-no-accel` y rechazó el arranque por espacio insuficiente para la partición de datos. No hay un dispositivo conectado a esta sesión. Quedan pendientes `connectedDebugAndroidTest`, capturas, instalación, arranque en modo avión, una prueba de persistencia tras reiniciar y comprobaciones de permisos, linterna, sensores y TalkBack en hardware.

El workflow manual Android instrumentation permite ejecutar las pruebas Compose y Room en un runner con KVM. La siguiente tarea es ejecutar esa comprobación y probar el APK en un teléfono, incluido el Samsung S25 Ultra.

## Contraste

Los ocho pares comprobados de texto y fondo principales, superficies, botones y alertas obtuvieron ratios de 5,08:1 a 14,79:1 en los temas claro y oscuro (mínimo AA de 4,5:1 para texto normal). La revisión de la interfaz completa con TalkBack sigue pendiente.

## Compilación local

```text
./gradlew lintDebug testDebugUnitTest assembleDebug assembleDebugAndroidTest assembleRelease --offline --console=plain
BUILD SUCCESSFUL in 19s
133 actionable tasks: 22 executed, 111 up-to-date
```

- JVM: 2 pruebas, 0 errores, 0 fallos, 0 omitidas. Lint completado. El informe local conservó 1 aviso de compatibilidad de las reglas de backup con Android anterior a 12. El manifiesto declara `allowBackup=false` y `fullBackupContent=false` y excluye datos de usuario de las reglas de Android 12+.
- Instrumentación: APK de pruebas construido. La ejecución en dispositivo sigue pendiente.
- APK debug de Cloud: `app/build/outputs/apk/debug/app-debug.apk`, 10 694 722 bytes, SHA-256 `d15e2778249653c0cb4bd5ad5fb9bcfb3bdca0d2c5a597ed66984d3bd58732a6`. `apksigner verify` confirmó la firma debug. El ZIP contiene `assets/demos_es.json`.
- El APK release sin firmar se generó para comprobar el empaquetado. Su ZIP excluye `assets/demos_es.json` y su manifiesto no solicita `INTERNET`.
- El primer [run de CI](https://github.com/Luixifer/Survival-Atlas/actions/runs/47807993011) falló con `sdkmanager: command not found`. Se añadió el aprovisionamiento explícito del SDK. El artefacto de GitHub usa una clave debug del runner y tiene su propio SHA-256. Consulta los [checks del PR](https://github.com/Luixifer/Survival-Atlas/pull/1/checks) para ver la ejecución asociada al commit de la rama.

## 0.1.1 · comparación con 0.1.0

| Pantalla | 0.1.0 evaluada | 0.1.1 |
|---|---|---|
| Inicio | Ilustración geométrica y botones apilados | Paisaje editorial, titular integrado, buscador y accesos compactos |
| Explorar | Tarjetas de iconos y controles separados | 16 ilustraciones, consulta en línea, filtros con estado y selector junto al recuento |
| Ficha | Icono y secciones textuales | Portada temática, metadatos, precauciones y tarjetas de pasos. Tres diagramas demo |
| Herramientas y emergencias | Herramientas en una columna y acceso al marcador | Cuadrícula, cuatro instrumentos dedicados y panel 112 con ubicación bajo demanda |
| Guardados y ajustes | Lista básica y opciones seguidas | Estado vacío con CTA, búsqueda en favoritos y preferencias agrupadas |

La foto editorial y los diagramas demo requieren aprobación antes de publicación. La precisión física de sensores y la prueba en Samsung S25 Ultra quedan para evaluación en hardware.

### Compilación y controles locales

- La APK evaluada corresponde al commit `2cbe190`. `python3 tools/validate_content.py` validó 16 fichas y 16 demos ES.
- `./gradlew lintDebug testDebugUnitTest assembleDebug assembleDebugAndroidTest assembleRelease -Pkotlin.incremental=false --offline --console=plain` terminó con `BUILD SUCCESSFUL in 2m 28s`. Pasaron dos pruebas JVM. Lint registró cero errores y tres avisos `UnusedResources` por diagramas que se resuelven desde los IDs de los pasos JSON.
- APK debug de Cloud: 11 255 518 bytes. SHA-256 `15c54c923ae98025308586f53b1a4066b8f6abaa2efe27a4cb0aa6ff26062eb1`. Firma verificada con `apksigner verify`. La revisión release sin firma excluye los JSON y diagramas demo.
- Doce pares de texto y fondo de la paleta se midieron entre 7,22:1 y 14,79:1. Pendiente revisión con TalkBack y comprobación física de sensores.
- Se intentó reproducir el Inicio de 0.1.0 en un emulador Android 11 por software. Tras cerrar un aviso de System UI se capturaron las vistas de referencia de 0.1.0 a 360 dp y tamaño de texto normal. La captura de referencia usa Android 11; las de 0.1.1 usan Android 15.

### Instrumentación y capturas

- En Android 15 (API 35), con KVM, pasaron diez pruebas instrumentadas. Cuatro recorridos capturaron 16 vistas cada uno. Tres pruebas verificaron búsqueda, navegación, guardados e importación Room en modo avión. Pasaron también la denegación del permiso desde el diálogo del sistema y las dos fases de escritura y lectura de un favorito con `am force-stop` entre ambas. [Instrumentación de 2cbe190](https://github.com/Luixifer/Survival-Atlas/actions/runs/47862011233)
- Se revisaron las capturas de cuatro perfiles combinados. Hay tema claro a 360 dp y 100 %, tema oscuro a 430 dp y 100 %, tema oscuro a 360 dp y 200 % y tema claro a 430 dp y 200 %. La captura de Explorar al final del desplazamiento incluye la última categoría. A 360 dp y 200 %, algunos nombres largos todavía se dividen en la cuadrícula. La vista de lista ofrece más espacio.
- El [ZIP de evidencia](evidence/capturas-0.1.1.zip) contiene 64 capturas JPEG compactas recuperadas del paso de respaldo del job, ocho archivos de resultados y cinco vistas PNG de referencia de la 0.1.0.
- En CI, lint, pruebas JVM y compilación terminaron con `BUILD SUCCESSFUL in 6m 3s`. El runner produjo un APK de 11 087 625 bytes con SHA-256 `449f086882fe0c201d14ef919df9a57f274643195a0c3ec471629692efb39d78`. Los dos checks quedaron en rojo al alcanzar la cuota de artefactos de GitHub. [Build de 2cbe190](https://github.com/Luixifer/Survival-Atlas/actions/runs/47862011549)

## 0.1.2 · preparación de salidas

La nueva prueba instrumentada recorre alta, edición, selección, reapertura de la actividad, filtro de pendientes, reinicio de marcas y eliminación. El workflow la ejecuta en modo avión, junto con las pruebas instrumentadas de la biblioteca y los cuatro perfiles de captura.
