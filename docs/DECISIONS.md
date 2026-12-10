# Decisiones

- Se usa un módulo `app`, JDK 21, Kotlin 2.0.21, AGP 8.8.2, Gradle 8.10.2, API 35 y mínimo API 26. Confirmar nivel de API y requisitos actuales de Play antes del lanzamiento.
- Room almacena un catálogo local por ID e idioma y gestiona favoritos e historial en tablas independientes. Se importan cambios transaccionalmente y se conservan los IDs personales. DataStore gestiona tema, tamaño, historial habilitado y lista básica.
- El historial de lectura y búsqueda está desactivado inicialmente. Al activarlo se conservan hasta ocho búsquedas recientes en el dispositivo. La ubicación se mantiene en memoria. El marcador del sistema conserva el control de la llamada.
- Se usan vectores propios de campo y una portada provisional. Se mantiene la edición en español y el precio previsto del maestro.

## M1.1

- La base es el código de `ceb4493` del PR #1, evaluado como 0.1.0, más el documento de dirección de `main`. El PR del rediseño se apila sobre esa base.
- La identidad combina Serif del sistema, cifras monoespaciadas, iconos propios, diagramas vectoriales y 17 WebP locales. El tema define explícitamente los contenedores Material 3. No se añadieron fuentes ni SDK externos al runtime.
- Continúan los IDs de catálogo, el mismo esquema Room y las mismas claves DataStore. El checklist se agrupa en la vista sin modificar sus claves ni su orden canónico. La ubicación se copia solo mediante acción explícita y se marca sensible en el portapapeles.
- El dial conserva la orientación magnética de SensorManager. La indicación de precisión procede de `SensorEvent.accuracy` y la aguja aparece solo con una lectura válida.

## 0.1.2 · preparación de salidas

- Se prioriza la preparación repetida de salidas. Inicio muestra el progreso de una lista personal reutilizable, accesible también desde Herramientas.
- Un documento local `gear_v1` en DataStore conserva el nombre, ID y estado de cada elemento. Hasta la primera edición se leen las marcas `check_0` a `check_3` de 0.1.0 y 0.1.1 en su orden original. El esquema Room sigue siendo el mismo.
- La biblioteca adopta una lista de ancho completo con fuentes grandes para evitar cortes de palabra en tarjetas estrechas. El selector lista/cuadrícula sigue disponible con la fuente normal.

## 0.1.3 · varias listas de equipo

- El documento local `gear_v2` guarda cada lista con su nombre, material y avance. Al actualizar, `gear_v1` se interpreta como «Salida de día», conservando los IDs y el progreso. Se mantiene la lectura de las cuatro marcas originales si aún no hay un documento de equipo. Una lista guardada vacía se conserva vacía.
- Inicio sigue mostrando la lista activa. Duplicar crea una lista con el mismo material y todas sus casillas pendientes. Cada edición queda asociada al ID de lista y se aplica en una transacción de DataStore.

## 0.1.4 · apuntes de campo

- Una nota personal por ID de ficha. Se conserva el título de la ficha para que el apunte siga accesible si esa ficha deja de estar en el catálogo. Las notas no modifican el contenido editorial ni el estado de guardado de una ficha.
- Room incorpora la tabla `FieldNote` mediante una migración aditiva de la versión 1 a la 2. La búsqueda de apuntes se ejecuta en el dispositivo y no entra en el historial de búsquedas. El diálogo de borrado de datos locales incluye los apuntes.

## 0.1.5 · guías de campo y lectura

Se incorporan tres selecciones temáticas en Inicio sobre las categorías del
catálogo existente. Explorar muestra fichas directamente cuando hay una
búsqueda o un filtro aplicado. Las categorías y selecciones tienen búsqueda
acotada. Las fichas incorporan un índice y acciones de nota y guardado visibles
durante la lectura. Se mantiene la identificación editorial de las demos y se
sitúan las precauciones antes del equipo y de los pasos. La actualización aumenta
versionCode a 6 y conserva el esquema y el identificador de la aplicación.

## Centro de consulta de campo

La prioridad de dirección es acceso inmediato y diseño editorial visual. Se añade una selección explícita de ocho situaciones que solo ofrece fichas aprobadas con metadatos de revisión y fuentes; si no existen, informa del estado sin mostrar borradores. La llamada sigue siendo manual mediante marcador, sin envío automático de ubicación. Las tarjetas de Inicio reutilizan arte ya registrado, adaptan su presentación al tamaño de fuente y no cambian datos ni permisos. Sin nuevas instrucciones clínicas ni publicación automática.

## Visor editorial

Se prioriza la lectura detallada de diagramas sobre efectos decorativos. El visor no altera la imagen ni la ficha y funciona sin red. Los gestos tienen alternativa de botones, con límites de ampliación y desplazamiento y retorno a escala original. Criterios de referencia: https://developer.android.com/develop/ui/compose/accessibility/scalable-content y https://developer.android.com/develop/ui/compose/accessibility/api-defaults. No supone aprobar las ilustraciones existentes ni sus contenidos.

## Biblioteca editorial y búsqueda explícita

No confundir portada decorativa con identificación de especies. Las tarjetas utilizan diagramas locales existentes cuando están disponibles; no se generan imágenes de identificación. Las sugerencias de búsqueda no son resultados difusos automáticos: solo términos de títulos del ámbito visible a una edición ortográfica, si no hay coincidencias. Deben elegirse explícitamente; no se aplican al centro de emergencias. Se mantiene la etiqueta de borrador.

## Academia de campo

Se implementa una práctica inicial separada de la biblioteca y de Emergencias. Acceso solo en debug hasta aprobar contenido y mecanismos de revisión. Progreso local por pregunta acertada al menos una vez, sin cuentas, rachas, premios ni certificaciones. IDs versionados permiten invalidar progreso al cambiar una pregunta. El borrado global incluye el progreso. Sin permisos ni dependencias nuevos. Los recursos de categoría son decorativos y no identifican especies.

## Brújula de campo

Se prioriza una presentación original de instrumento legible y coherente con la física: anillo móvil y marcador superior fijo, norte magnético explícito, sin prometer precisión certificada. La orientación se remapea a la pantalla; las lecturas no fiables, antiguas o fuera de la actividad visible no se presentan como rumbo. El texto accesible acompaña al dial decorativo, con menos graduaciones numéricas cuando la fuente es grande. Sin nuevos permisos ni recursos externos. Se exige comprobación con dispositivo y referencias independientes antes de aprobación visual y funcional.

## Panel de posición

Se conserva la consulta puntual y el acceso desde Emergencias. No se inventan coordenadas, altitud ni precisión; el valor de Location.altitude es elipsoidal WGS84, no nivel del mar. Se usa MSL solo si disponible explícitamente en API 34+. El aviso de 60 s indica antigüedad, no una garantía de fiabilidad. El permiso aproximado limita decimales visibles y no presenta altitud. No se añaden permisos, almacenamiento ni servicios externos. La copia es voluntaria y no envía datos. Se requiere validación física.

## Instrumento barométrico

Ampliación incremental del instrumental: presión ambiente medida, no presión reducida al nivel del mar. El desnivel es una estimación relativa según atmósfera estándar y requiere referencia voluntaria. No se interpreta el clima, no hay alertas de tormenta, no se presenta altitud absoluta. Se distingue dato anterior de nuevo evento; no se exige flujo continuo porque el sensor puede emitir por cambios. Sensor opcional, sin permisos ni persistencia. El dial es vectorial original; exige pruebas reales y revisión visual.

## Señalización local

Se priorizan señales manuales, no estroboscopio ni alarma continua. SOS fijo, aviso sonoro breve con STREAM_MUSIC respetando ajustes y rutas del usuario, y referencia Morse sin reproducción automática. Ninguna señal sustituye la llamada al servicio de emergencia. Sin modificar permisos, persistencia, brillo o volumen globales. Prueba real de audio y accesibilidad requerida antes de aprobación.

## Plantillas de expedición

Se utiliza la estructura local existente de listas, sin otra base de datos. Cada plantilla es un ejemplo original y parcial, con previsualización y confirmación de creación. No modifica ninguna lista anterior. Se restringe el catálogo de ejemplos a debug hasta revisión humana, sin recomendaciones de cantidades, actividades técnicas ni garantías de seguridad. Las fotografías de categoría son decorativas. Las listas creadas quedan bajo control del usuario.

## Fundamentos de campo

Se prioriza equilibrar categorías con menor catálogo: nudos, orientación y emergencias domésticas. Cinco fichas demo originales con referencias independientes y tres diagramas conceptuales; el dibujo de cuerda muestra exclusivamente el bucle inicial. No se autorizan usos de seguridad con carga, ni se afirma preparación suficiente de un hogar. Solo debug hasta revisión cualificada y de derechos. No se copian imágenes del libro ni de fuentes.

## Práctica guiada de cordones

Se añade navegación manual por pasos a fichas de nudos sin ocultar las precauciones editoriales. Sin temporizadores, puntuaciones, cargas o afirmaciones de competencia. Las nuevas fichas son ejercicios de mesa con cordones sueltos; los diagramas de cruces son conceptuales, no ilustraciones de un montaje terminado. Se exige revisión visual y técnica antes de aprobarlos. No se copian recursos externos ni material del libro.

## Refugio y aislamiento

Se amplía el lector guiado de nudos a refugio sin trasladar el aviso de carga a una categoría diferente. Se evita duplicar la ficha de capas de ropa; el contenido nuevo cubre aislamiento bajo el cuerpo, condensación, evaluación del emplazamiento y mantenimiento. No se proponen estructuras improvisadas peligrosas ni temperaturas de uso garantizadas. Diagramas abstractos propios, sin material del libro ni de fuentes. Revisión humana y de PI obligatorias antes de publicación.

## Fuego y habilidades de campo

Se priorizan prevención, extinción de hoguera de leña autorizada y controlada, comprobaciones sin encender equipos y reparación no estructural de material de práctica. No se añaden procedimientos de ignición improvisada ni se confunde el apagado de brasas con lucha contra incendios propagados. Diagramas propios, sin copiar libro o fuentes; solo debug hasta revisión. Las fuentes extranjeras son referencias técnicas, no normativa española.

## Pesca responsable

Se amplía el catálogo con bioseguridad y gestión de material y documentación. Las fuentes oficiales regionales se identifican explícitamente y no se extrapolan a otros territorios. No se congelan límites legales variables ni se suministran protocolos químicos. Dos esquemas originales, no documentación oficial ni imágenes del libro. Solo debug, revisión humana antes de aprobar.

## Orientación terrestre

Se amplían fundamentos cartográficos con esquemas originales ficticios y preparación manual de itinerario. No se implanta cartografía offline, cálculo de declinación, seguimiento ni tiempos de ruta. Se aclara la diferencia entre brújula magnética y referencias geográficas. El lector guiado se limita a ejercicios de preparación nuevos; no cambia instrucciones de situaciones de pérdida de orientación. Revisión humana y de derechos obligatoria antes de aprobación.

## Observación meteorológica

Se diferencia observación educativa de predicción meteorológica. Los esquemas no son atlas de identificación definitiva ni datos instrumentales. Se mantienen los contenidos nuevos en debug, con referencia a avisos oficiales y sin inferir seguridad de una nube, viento o lectura de presión. No se modifica la herramienta barométrica ni se añaden permisos. Revisión humana cualificada y de derechos obligatoria.

## 0.1.6 · dirección visual de los conceptos

Las tres capturas de referencia de la versión anterior muestran un Inicio
dominado por la imagen, un explorador de tarjetas claras y unas herramientas
con contornos uniformes. Los dos conceptos priorizan una cabecera de marca
compacta, superficies oscuras de bosque y accesos seguidos a emergencias,
regreso, señalización y preparación. En lectura, proponen una entrada breve
con título contundente, aviso ámbar e índice antes de la fotografía y una
barra fija con nota y guardado.

Se conserva la portada existente dentro de Inicio y se adelantan las acciones
de campo. La cabecera, la navegación seleccionable, los títulos de destino y
los paneles compartidos se implementan en Compose. El tema oscuro es el valor
inicial cuando aún no hay preferencia. Se respetan las elecciones anteriores
y siguen disponibles Claro, Sistema y Campo nocturno. Se conservan
los textos de seguridad, las fuentes, los recursos, el almacenamiento y
la lógica GPS.

## 0.1.7 · segunda iteración artística

La panorámica recupera la primera posición en Inicio con la búsqueda integrada.
Emergencias mantiene el acceso fijo en cabecera y un botón directamente bajo
la portada. Con texto ampliado la cabecera separa marca y acciones en dos filas.
Las categorías conservan sus fotografías y reciben insignias propias. El diario
usa un motivo de papel pautado, Guardados un paisaje y Notas un motivo de hojas.

Los paneles cartográficos distinguen adquisición, lectura GPS, registro activo
y regreso asistido sin modificar proveedores, permisos, cálculos, almacenamiento
ni advertencias. Las capturas con datos usan registros de ejemplo en el emulador.

## 0.1.8 · integración del bloque fotográfico 02

La entrega se basa en `a1e902b` (PR #41), descendiente de `115a019` (PR #40).
El instalador acumulativo incorpora doce WebP a nueve fichas demo en debug.
Las cabeceras priorizan una fotografía existente si la ficha también tiene
diagramas, que siguen disponibles en sus pasos. Se mantienen los textos
alternativos y el aviso de procedencia en la guía. No consta aprobación humana.

En el paquete adjunto solo se recibió el bloque fotográfico. La validación GPX
emplea datos sintéticos, incluidos 3.060 puntos con CDATA y sin precisión,
y pruebas de frontera para 10.000 y 10.001 puntos. Ningún recorrido privado
forma parte del código ni de la APK.

## 0.1.9 · fidelidad del lector de fichas

El lector compartido aplica la nueva composición a las 16 categorías. La cabecera
usa fotografía ambiental, degradado lateral y metadatos sobre la misma tarjeta.
Las fotos y diagramas didácticos se conservan en sus pasos, con ampliación y
descripción. Los accesos pasan a una columna cuando el ancho o el texto lo
requieren. El icono de guardado y el botón de compartir viven en la cabecera.
El menú conserva notas, emergencias y ajustes. Compartir abre el selector del
sistema con el título y el estado editorial, sin incluir datos personales.

Las casillas individuales empiezan vacías y guardan en DataStore las marcas
introducidas por el usuario para cada ficha. La importación a la lista de
expedición permanece como operación separada y confirmada.
