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

- Build local de `db0d562` completado con `lintDebug testDebugUnitTest assembleDebug assembleDebugAndroidTest -Pkotlin.incremental=false --offline`. Dos pruebas JVM superadas. Lint registró cero errores y tres avisos de diagramas referenciados por JSON.
- APK debug firmada de 11 293 821 bytes. SHA-256 `3ea5acb196783fbba83d451200b7d55e05c7a9cbfc46497100d5eefed9ee4449`. Firma verificada con `apksigner verify` y descarga local comparada por SHA-256.
- `assembleRelease` terminó correctamente. Se inspeccionaron ambos APK y se confirmó que los JSON y diagramas demo solo se empaquetan en debug.
- Android 15 completó once pruebas instrumentadas de `db0d562`. La prueba de equipo pasó en modo avión y el marcado se conservó tras recrear la actividad. CI solo falló al cargar artefactos por cuota. [Instrumentación](https://github.com/Luixifer/Survival-Atlas/actions/runs/47865140236) · [Build](https://github.com/Luixifer/Survival-Atlas/actions/runs/47865140246)
- Las capturas confirmaron el uso de una columna a 360 dp y 200 % y revelaron un corte en «Desplazamiento». En el ajuste posterior se redujo la miniatura y se quitó la flecha decorativa en ese modo. Pasaron lint, dos pruebas JVM y el build debug tras el ajuste. Queda pendiente repetir la captura de la cuadrícula adaptada con este último cambio.
- APK debug de entrega de 11 293 759 bytes. SHA-256 `8178e9980110bea9c685b40e9be9b14046edf8619d181c7d7becf56fd6589db9`. Firma verificada y hash confirmado en la descarga.

## 0.1.3 · varias listas offline

Se amplió la prueba de Android para cubrir creación y renombrado, copia con casillas pendientes, progreso independiente, reapertura de la actividad y borrado. Dos pruebas de almacenamiento cubren la lectura de formatos anteriores, incluida una lista vacía. El flujo de evidencia también captura «Mis listas de equipo».

- En `1e0fd58`, el validador confirmó 16 demos ES. `lintDebug testDebugUnitTest assembleDebug assembleDebugAndroidTest -Pkotlin.incremental=false --offline` terminó correctamente en 1 min 21 s. Pasaron dos pruebas JVM. Lint registró cero errores y tres avisos por los diagramas referenciados desde JSON.
- `assembleRelease` terminó correctamente. Se verificó que el APK release sin firmar excluye las demos y sus diagramas.
- APK debug de entrega de 11 136 781 bytes con SHA-256 `a2a76b684d5d74c7bee8fd5e349ebd59af949600f59e15c35f75be61618ac529`. La descarga devuelve el mismo hash y la firma debug coincide con la de la 0.1.2.
- GitHub Actions compiló y pasó lint y las pruebas JVM en 5 min 8 s. El paso de publicación falló por cuota de artefactos. [Build de CI](https://github.com/Luixifer/Survival-Atlas/actions/runs/48011601936)
- Pasaron 15 pruebas instrumentadas en Android 15. Las cuatro nuevas comprobaron creación, renombrado, copia con casillas pendientes, progreso separado, reapertura de la actividad, borrado y lectura de los formatos anteriores. La ejecución se hizo en modo avión. [Instrumentación](https://github.com/Luixifer/Survival-Atlas/actions/runs/48011601776)
- Se recuperaron 68 capturas del respaldo del job tras el fallo de cuota. La captura a 360 dp y fuente al 200 % muestra «Desplazamiento» completo y la última categoría visible. [Mis listas](evidence/0.1.3-mis-listas.jpg) · [Categorías al 200 %](evidence/0.1.3-categorias-200.jpg)

## 0.1.4 · notas personales

Se añadió un recorrido instrumentado de escritura, reapertura de la actividad, búsqueda sin acentos, edición y borrado en modo avión. La prueba de migración abre una base histórica de versión 1, comprueba los datos de las tres tablas existentes y verifica la escritura de una nota tras actualizar a la versión 2.

- En `d5f2f1b` pasaron la validación del catálogo, lint, dos pruebas JVM y los builds debug, de instrumentación y release sin firma. Lint registró cero errores y tres avisos de diagramas referenciados desde JSON. El esquema exportado añade `FieldNote` sin modificar las otras entidades. Se comprobó que los APK release excluyen las demos.
- El APK debug pesa 11 169 549 bytes. La firma se verificó con `apksigner`. Su SHA-256 es `fe77b78faa5de29f864ef44d0eabcc96d9c39f9d03585249890da4baeb84cc57` y coincide con el de la descarga.
- GitHub Actions completó lint, pruebas JVM y compilación en 4 min 30 s. La subida de artefactos falló por cuota. [Build de CI](https://github.com/Luixifer/Survival-Atlas/actions/runs/48014937905)
- La primera ejecución en Android 15 completó las dos pruebas específicas de notas y migración y capturó los cuatro perfiles de pantalla. Una prueba antigua de listas comprobó una casilla antes de que terminara la navegación. En `6b2e67c` se ajustó esa prueba para esperar a la lista y desplazar la casilla a la vista. El código de la APK permanece igual. [Primera instrumentación](https://github.com/Luixifer/Survival-Atlas/actions/runs/48014937898) · [Captura de Notas personales](evidence/0.1.4-notas.jpg)
- La repetición de `6b2e67c` superó las 17 pruebas instrumentadas en Android 15. Pasaron el recorrido de notas, la actualización de la base de datos desde la versión 1 y las pruebas de listas, navegación, permisos y favoritos. La conclusión del job refleja el fallo posterior de subida por cuota. [Instrumentación final](https://github.com/Luixifer/Survival-Atlas/actions/runs/48016384658)
