# Estado de Survival Atlas

Versión 0.1.0 interna. Consulta `git rev-parse HEAD` para identificar el commit que contiene este documento.

| Requisito | Estado |
| --- | --- |
| M0 · base Android | Kotlin, Compose, Navigation, Gradle Wrapper, Room, DataStore y CI incorporados. |
| M1 · biblioteca | 16 categorías y 16 demos en español. Contenido validado. Borradores exclusivos de debug. |
| M1 · navegación | Inicio, cuadrícula y lista de categorías, ficha, búsqueda y filtros, guardados, herramientas, emergencias y ajustes. |
| M1 · datos locales | Importación transaccional, favoritos por ID, lecturas recientes optativas y ajustes locales. Historial de búsquedas optativo y borrable. |
| M1 · instrumentos | Brújula magnética, ubicación, flash, lista de equipo con plantilla fija y acceso al marcador. Requiere pruebas con hardware. |
| M1 · diseño | Tema claro/oscuro, paisaje y marcas de categorías originales provisionales. Validación con TalkBack y escalas grandes pendiente. |
| M1 · aceptación | APK debug construido y firma verificada. Lint sin incidencias y 9 pruebas locales aprobadas. APK de instrumentación compilado. Pendiente recorrido completo en modo avión y en dispositivo físico. |
| Alcance posterior | Arte instructivo, listas editables, señales, cuestionarios, catálogo revisado y traducciones. |
| Lanzamiento | Pendientes requisitos vigentes de Play, API, firma, licencias, revisión humana y dispositivo físico. |

La próxima tarea es ejecutar la instrumentación y probar persistencia, permisos, sensores y modo avión en un Android real.
