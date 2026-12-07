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
