# Decisiones

- JDK 21 para Gradle y compilador. Bytecode Java/Kotlin 17, minSdk 26, compileSdk y targetSdk 35 para esta entrega interna. Verificar requisitos Play antes de release.
- Gradle 8.10.2, AGP 8.7.3, Kotlin 2.0.21, Room 2.6.1 y Compose BOM 2024.12.01 fijados en catálogo. Wrapper con SHA-256.
- Paquete base provisional com.lusanstudios.survivalatlas. El sufijo .debug aísla los datos de las demos de los de una futura versión comercial.
- Room reemplaza el catálogo en una transacción cuando cambia su huella. Los favoritos conservan su ID durante la importación. DataStore guarda apariencia, consentimiento de historial y lista de equipo.
- Los permisos de ubicación se solicitan al pulsar el botón de consulta. Las lecturas viven en memoria. 112 abre ACTION_DIAL.
- Precio comercial previsto de 4,95 EUR en España, administrado desde Play Console.
