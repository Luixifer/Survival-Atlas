# Decisiones

- Se usa un módulo `app`, JDK 21, Kotlin 2.0.21, AGP 8.8.2, Gradle 8.10.2, API 35 y mínimo API 26. Confirmar nivel de API y requisitos actuales de Play antes del lanzamiento.
- Room almacena un catálogo local por ID e idioma y gestiona favoritos e historial en tablas independientes. Se importan cambios transaccionalmente y se conservan los IDs personales. DataStore gestiona tema, tamaño, historial habilitado y lista básica.
- El historial de lectura y búsqueda está desactivado inicialmente. Al activarlo se conservan hasta ocho búsquedas recientes en el dispositivo. La ubicación se mantiene en memoria. El marcador del sistema conserva el control de la llamada.
- Se usan vectores propios de campo y una portada provisional. Se mantiene la edición en español y el precio previsto del maestro.
