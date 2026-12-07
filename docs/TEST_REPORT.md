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
