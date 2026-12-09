# Estado de Survival Atlas

Versión interna 0.1.0, rama `feature/m0-m1-android`. Identifica la revisión de esta documentación con `git rev-parse HEAD`.

| Área | Estado |
|---|---|
| M0 | Proyecto Android, Wrapper, catálogo de versiones, navegación, tokens, documentación y workflow incorporados. |
| Biblioteca | 16 categorías y 16 demos ES. Validación estructural local completada. Room importa por ID e idioma en una transacción. |
| Interfaz | Inicio, filtros y lista/cuadrícula, fichas, búsqueda por texto y alias, guardados, historial opcional y ajustes implementados. |
| Herramientas | Brújula magnética, coordenadas, flash y lista básica persistente implementados. Marcador 112 bajo control de la persona. |
| Arte | Portada vectorial e iconos iniciales. Pendientes arte editorial y revisión humana. |
| Compilación | APK debug y APK instrumentado construidos. Lint y 2 pruebas JVM completados. APK release sin firma comprobado para excluir demos. |
| Dispositivos | Pendientes pruebas en modo avión, reinicio de la app, permisos, sensores, TalkBack y Samsung S25 Ultra. |
| Alcance posterior | Listas editables completas, señales y cuestionarios. Fichas aprobadas y traducciones para hitos posteriores. |
| Distribución | Pendientes firma, verificación de marca e ID, requisitos Play y pruebas cerradas. |

Consulta TEST_REPORT.md para las ejecuciones y artefactos de esta revisión.

## M1.1 / 0.1.1

Rama `feature/premium-ui`, base evaluada `ceb4493`. La revisión visual final corresponde a dirección de producto.

| Área | Estado |
|---|---|
| Identidad | Marca vectorial, portada, 16 imágenes locales, tipografía editorial y paleta explícita en ambos temas. Aprobación de arte pendiente. |
| Biblioteca | Inicio con portada y accesos, explorar con buscador en línea, filtros, selector, ficha editorial con tres diagramas demo y guardados con búsqueda. |
| Instrumentos | Cuatro destinos dedicados, dial vinculado a sensor, panel de coordenadas con copia, switch de flash, lista persistente y emergencia. Los sensores físicos requieren un teléfono. |
| Datos | Se conservan IDs de fichas, base Room y preferencias. Sin nuevos permisos. |
| Evaluación | Dos pruebas JVM y diez instrumentadas superadas. Se conservan 64 capturas de Android 15 y cinco de referencia. Los checks fallaron al subir artefactos por cuota. Pendientes sensores en teléfono, TalkBack y aprobación visual. |

## 0.1.2 · lista de equipo personal

Desde Inicio y Herramientas se puede consultar el progreso, añadir, renombrar, marcar y quitar material, filtrar pendientes y desmarcar todo para reutilizar la lista. Los cambios se guardan en el dispositivo. Explorar e Inicio usan tarjetas de categoría de ancho completo con fuentes grandes.

En Android 15 pasaron once pruebas instrumentadas, incluida la lista en modo avión. Área pendiente de evaluación en hardware: sensores y TalkBack. El catálogo conserva las 16 fichas demo y su ámbito editorial.

## 0.1.3 · listas para distintas salidas

Desde «Preparar mi equipo» → «Mis listas» se puede crear una lista, copiar material de otra, cambiarle el nombre o borrarla con confirmación. El progreso se mantiene por separado y la lista activa se recuerda. La actualización conserva la lista de versiones anteriores.

En Android 15 pasaron las 15 pruebas instrumentadas. También se comprobó el título largo de la cuadrícula adaptada a 360 dp y fuente al 200 %. Sigue pendiente la evaluación de sensores y TalkBack en un teléfono.

## 0.1.4 · notas personales

Las fichas permiten escribir una nota privada. Se puede encontrar, editar o borrar desde «Guardados → Notas personales», incluso si la ficha cambia de catálogo. Los apuntes se guardan en la base de datos local. El flujo de evaluación incluye escritura y búsqueda sin conexión y una prueba de actualización de la base de datos.

En Android 15 pasaron las 17 pruebas instrumentadas. Se verificaron la escritura, búsqueda, edición y borrado de notas en modo avión y la conservación de catálogo, favoritos e historial al migrar Room.

## Propuesta · búsqueda offline por relevancia

Rama `feature/offline-search-relevance`, basada en la revisión 0.1.4 `229d00e`.
Explorar, Buscar y Guardados priorizan coincidencias del título frente a menciones
secundarias; se indexan también materiales, advertencias, errores, limitaciones y
pasos. Se toleran signos de puntuación y acentos. Sin permisos, dependencias, cambios
de esquema ni cambios en contenido editorial. Cuatro pruebas JVM nuevas propuestas.
Validación de Android, lint e instrumentación pendientes de resultados de CI.

## Propuesta · material de fichas a listas de equipo

Desde el apartado Equipo de una ficha se puede añadir material a la lista activa
con confirmación. Se omiten nombres duplicados (incluidos acentos, mayúsculas y
espacios) y nombres fuera de los límites existentes. Se preserva el estado de cada
artículo, las demás listas y el almacenamiento local. Las demos conservan su aviso
explícito y no se presentan como recomendaciones revisadas. Tres pruebas JVM nuevas;
pendientes CI e instrumentación. No hay nuevos permisos ni cambios de esquema.

## Lote editorial 001 · preparación de campo

Siete fichas originales de preparación, inspiradas temáticamente en las páginas 16–20 aportadas por dirección de producto, con fuentes externas consultadas. Total de 23 fichas demo ES. Incluye vector original de un kit de respaldo. Se han mantenido IDs previos y actualizado las comprobaciones del catálogo y capturas. No se incluyen fotografías del libro ni pautas antiguas de medicación, trampas o procedimientos de riesgo. Sin revisión humana declarada; solo debug. CI y prueba en dispositivo pendientes.

## Lote editorial 002 · decisiones, agua y diario

Diez fichas originales a partir de los temas de las páginas 21–26, con fuentes oficiales consultadas y advertencias explícitas; 33 demos ES acumuladas. No se trasladan las pruebas de ingestión, dosis salinas ni promesas de potabilidad del libro. Se añade un diagrama didáctico original de condensación. El diario aprovecha las notas personales ya existentes, no incorpora una nueva función de registro automático. Pendiente de revisión humana, pruebas de Android y publicación; solo debug.

## Lote editorial 003 · accidentes de transporte y coordinación del rescate

Once fichas originales de los temas de las páginas 27–32. Total 44 demos ES. Se distinguen inmersión de vehículo y riada, pérdida de frenado y frenada de emergencia; se adapta la seguridad aérea a las órdenes de tripulación y la vial al contexto español. Se omiten saltos de vehículos, colisiones deliberadas, maniobras ferroviarias improvisadas y estereotipos. Se aprovechan las categorías existentes, sin crear categorías nuevas. Fuentes consultadas; revisión humana y CI pendientes, solo debug.

## Lote editorial 004 · clima y frío

Catorce fichas originales basadas temáticamente en páginas 33–39, total 58 demos ES. Se incorpora prevención de riesgos por viento, baja visibilidad, frío, humedad, radiación, hielo y fauna. Diagrama original de vestimenta por capas. Se excluyen pautas antiguas de supervivencia temporal, cruce de hielo, consumo de fauna y flora, caza y trampas. Se enlazan las fichas anteriores de hidratación y refugio sin duplicarlas. Fuentes consultadas, revisión cualificada y pruebas de Android pendientes. Solo debug.

## Lote editorial 005 · montaña, costas y zonas áridas

Diecinueve fichas originales de los temas de páginas 40–49, total 77 demos ES. Se enlaza la prevención del frío con el lote anterior; se añaden planificación de montaña y aludes, formación en cuerdas, seguridad costera, mareas y corrientes, riesgos de alimentos y fauna marina, espera en islas, calor, sombra, polvo y crecidas. Diagrama original de corriente de retorno. Fuentes consultadas, sin revisión humana declarada; solo debug. No se incluyen maniobras improvisadas de rápel o rescate glaciar, captura de fauna, ingestión de especies desconocidas ni tiempos de supervivencia fijos. CI pendiente.

## Lote editorial 006 · trópicos, salud y vehículos

Trece fichas originales de los temas de las páginas 50–54, total 90 demos ES. Incluye prevención de rozaduras, heridas superficiales, conservación de alimentos, planificación tropical, orientación, humedales, refugio ventilado, prevención de picaduras, exposición a agua dulce, preparación de vehículos, sobrecalentamiento y bloqueo por nieve. Referencias externas consultadas. No se incluyen reparaciones improvisadas, ingestión de flora o fauna desconocida ni remedios peligrosos. Sin nuevas ilustraciones en este lote; revisión humana y CI pendientes, solo debug.

## Lote editorial 007 · alimentación y botánica

Nueve fichas originales de los temas de las páginas 55–59, total 99 demos ES. Incluye cálculo de energía de provisiones, macronutrientes, micronutrientes, documentación botánica, mitos de comestibilidad, riesgos por partes vegetales, observación responsable, setas e intoxicaciones. Diagrama original de disposiciones foliares. Se rechazan explícitamente los ensayos de ingestión y contacto de plantas y los remedios caseros del libro; no se incluyen listados de especies comestibles sin revisión. Fuentes consultadas OMS, UE, INTCF, herbarios, AESAN, ACSA, NHS y Poison Control. Revisión cualificada y CI pendientes; solo debug.

## Lote editorial 008 · fauna y rastreo

Diez fichas originales de los temas de las páginas 60–68; total 109 demos ES. Se amplía la categoría tracking con cinco fichas de observación y una de conservación. Se añaden riesgos de encuentros, zoonosis, carne de caza e invertebrados. Diagrama original de patrones abstractos de huellas. Se excluyen instrucciones de captura y métodos de consumo no validados. Validación de referencias e IDs previa al commit; CI y revisión humana pendientes, solo debug.

## Lote editorial 009 · referencias botánicas y seguridad alimentaria

Dieciocho fichas nuevas, total 127 demos ES. Ocho perfiles botánicos educativos, nueve fichas de prevención y una de conservación de fruta. Selección independiente y parcial de temas de las páginas 69–76; referencia a herbarios y autoridades sanitarias. No se incluyen las imágenes del libro ni de terceros, ni se promete identificación o comestibilidad a partir de rasgos visuales. Pendiente de revisión humana, imágenes botánicas autenticadas con permisos comerciales y CI. Solo debug.

## Lote editorial 010 · botánica y prevención de intoxicaciones

Diez fichas originales; total 137 demos ES. Dos perfiles botánicos, siete alertas de flora y hongos y una ficha de primeros auxilios. Temas seleccionados de las páginas 77–81, desarrollados con referencias independientes de Kew, UIB, ANSES, CDC, Poison Control, MedlinePlus y Canal Salut. No se incluyen láminas del libro, reglas simplificadas de comestibilidad ni procedimientos de extracción o ingestión de especies tóxicas. Revisión profesional, auditoría de PI, imágenes verificadas y CI pendientes. Solo debug.

## Lote editorial 011 · micología y flora regional

Trece fichas originales, total 150 demos ES, todas en flora. Selección independiente de los temas generales de las páginas 82–87, con referencias externas de NPS, ANSES, Canal Salut, CDC, US Forest Service, Health Canada, Kew y UIB. Se añaden ecología, prevención de intoxicaciones, seguridad alimentaria y perfiles regionales. No se incorporan ilustraciones del libro ni claves de comestibilidad, recetas de especies silvestres dudosas o métodos de extracción de líquidos vegetales. Validación de identificadores y referencias cruzadas previa al commit; CI, revisión humana y auditoría de PI pendientes. Solo debug.

## Lote editorial 012 · flora tropical, litoral y seguridad de algas

Once fichas originales, total 161 demos ES; diez de flora y una de agua. Perfiles de observación y alertas alimentarias elaborados a partir de referencias independientes de Kew, UIB, OMS, FSANZ, literatura clínica, Poison Control, AESAN, FSA y CDC. Identificadores y referencias cruzadas verificados antes del commit. No se incluyen imágenes del manual ni instrucciones de detoxificación de plantas silvestres. CI, revisión humana cualificada y auditoría de PI pendientes. Solo debug.

## Lote editorial 013 · riesgos de captura y fauna atrapada

Dos fichas originales, total previsto 163 demos ES. Se complementa el rastreo responsable con regulación de métodos no selectivos y aviso seguro ante dispositivos o fauna atrapada. Fuentes públicas independientes consultadas; no se incluyen instrucciones de captura ni ilustraciones del manual. CI, validación integral y revisión cualificada pendientes. Solo debug.

## Lote editorial 014 · riesgos mecánicos, aves y residuos de pesca

Tres fichas originales, total previsto 166 demos ES. Se amplían rastreo y pesca sin crear categorías. Referencias independientes consultadas; no se incluyen mecanismos operativos de trampas, armas automáticas ni ilustraciones del manual. Pruebas de importación y expectativas de captura visual actualizadas; validación integral, CI, revisión profesional y de PI pendientes. Solo debug.

## 0.1.5 · guías de campo y lectura

Inicio incorpora una nueva portada y entradas por momento de la salida.
Secciones y categorías permiten buscar localmente. Explorar compone los
resultados bajo demanda. Las fichas muestran el título y el estado editorial
antes de la imagen, con un índice y acciones de lectura persistentes.
El catálogo conserva 166 fichas demo ES en debug. Continúan pendientes la
revisión cualificada de contenido y las pruebas en hardware físico.

## Próxima iteración · centro de consulta de campo

Rama feature/field-command-center, basada en 0.1.5. Acceso rápido a Emergencias desde la cabecera, ocho selecciones de consulta por situación, exclusión estricta de demos y fichas con revisión incompleta, navegación con estados vacíos seguros y tarjetas editoriales de guías con fotografías ya existentes. No añade protocolos médicos, permisos ni datos persistentes. Se añaden pruebas JVM y se amplía prueba de navegación. Compilación e instrumentación pendientes de CI; sin aprobación comercial ni afirmación de resultado visual verificado.

## Visor de ilustraciones de campo

Propuesta sobre feature/field-command-center: imágenes de pasos ampliables en diálogo local de pantalla completa, gestos de zoom/desplazamiento, controles accesibles de 48 dp, ampliación 100–400 % y restablecimiento. Conserva texto alternativo y recursos locales. Prueba instrumentada nueva; pendiente de compilación, ejecución y evaluación visual/física. Sin nuevos permisos, contenido ni dependencias.

## Biblioteca editorial y recuperación de búsquedas

Sobre el visor de ilustraciones: tarjetas con categoría, resumen, tiempo, estado editorial visible y miniatura de diagrama existente si está disponible; si no, portada decorativa de categoría. Con fuente grande se prioriza el texto. Búsquedas vacías en Explorar y guías ofrecen reinicio y hasta tres sugerencias ortográficas de una palabra, limitadas al ámbito filtrado, sin aplicar cambios automáticamente. La búsqueda de emergencia no cambia. Nueva prueba JVM; compilación, ejecución y revisión visual pendientes. Sin nuevos recursos ni permisos.

## Academia de campo · prototipo

Tres módulos con nueve preguntas originales de bajo riesgo (uso de la app, organización de equipo y descripción de observaciones), selección, corrección explicada, resultado de sesión y progreso local por ID versionado de pregunta acertada alguna vez. DataStore conserva el progreso; Borrar datos locales lo elimina. Interfaz solo accesible en debug, no se declara revisión ni certificación. No contiene protocolos de emergencia. Dos pruebas JVM nuevas; compilación, instrumentación y revisión visual/editorial pendientes.

## Instrumentos · brújula de campo

Nuevo dial vectorial original dibujado por Compose, escala de 5°, graduación y puntos cardinales sincronizados con el rumbo, marcador superior y aguja norte. Lectura numérica y sector de ocho direcciones; límites de sensor visibles. Se remapea la matriz según rotación de pantalla. Se retira la lectura tras tres segundos sin eventos, al salir de RESUMED, o si Android indica lectura no fiable; no se muestra aguja activa sin rumbo. Dos pruebas JVM y una prueba Compose de estado inicial sin rumbo; pendientes compilación, instrumentación y verificación física de rotación, precisión y lectura. No añade permisos ni datos persistentes; no calcula norte verdadero.

## Instrumentos · panel de posición

Panel original de coordenadas decimales, precisión horizontal estimada, origen de lectura, antigüedad actualizada, aviso a partir de 60 s (criterio visual de producto, no norma de seguridad), altitud opcional con referencia WGS84 o nivel medio del mar si Android lo informa desde API 34, precisión vertical si disponible. Consulta cancelable, actualización manual y borrado en memoria. Copia explícita con contexto opcional y marca de portapapeles sensible. Respeta permiso aproximado, sin altitud en ese modo. Sin seguimiento ni persistencia. Tres pruebas JVM y una Compose nuevas; compilación y pruebas pendientes. Fuente técnica: https://developer.android.com/reference/android/location/Location .

## Instrumentos · barómetro y desnivel relativo

Sensor Android TYPE_PRESSURE, pantalla original con dial semicircular de 300–1100 hPa y lectura numérica independiente, antigüedad, activación voluntaria, estado sin sensor y referencia relativa manual. Estimación de desnivel por diferencia de alturas de atmósfera estándar, no altitud absoluta ni previsión meteorológica. Referencia y lecturas solo en memoria durante la sesión visible; parada y limpieza al dejar RESUMED. Tres pruebas JVM añadidas; compilación, instrumentación y verificación física pendientes. Sensor opcional, sin permisos nuevos. Referencia técnica: https://developer.android.com/reference/android/hardware/SensorManager#getAltitude(float,%20float) .

## Instrumentos · señalización manual

Acceso desde Herramientas y Emergencias a SOS visual estático de alto contraste, aviso sonoro voluntario de 800 ms como máximo solicitado al generador Android y referencia Morse SOS estática. Sin destellos, bucles, modificación de volumen/brillo, envíos ni llamadas automáticas. Se cierra la señal visual al pausar y se detiene/libera el generador por cancelación o salida. Sin nuevos permisos ni recursos externos. Una prueba Compose de apertura/cierre y estado inicial sin sonido; compilación, instrumentación, revisión visual y pruebas físicas de sonido/ciclo de vida pendientes. No se garantiza alcance ni rescate.

## Preparación · plantillas de expedición

Cinco plantillas originales de ejemplo: senderismo de día, acampada, frío y lluvia, paseo por la costa y observación de naturaleza. Tarjetas con arte de categoría, vista previa, nombre editable y creación de una lista independiente mediante DataStore gear_v2. Todos los materiales comienzan pendientes; se conserva el estado de las listas previas. Acceso solo en debug hasta revisión editorial de ejemplos; no son listas completas ni garantías de preparación. Tres pruebas JVM y una Compose nuevas. Compilación, revisión visual e instrumentación pendientes. Sin permisos ni dependencias nuevos.

## Biblioteca · fundamentos de campo

Cinco borradores originales: un ejercicio de nudo simple sin carga, dos de cartografía y dos de preparación doméstica. Total previsto 171 demos ES, 12 diagramas debug. Se han consultado páginas públicas de Animated Knots by Grog, IGN y Protección Civil de la Generalitat (8-12-2026). Tres vectores originales, con texto alternativo y manifest. No se reutiliza el arte ni texto de fuentes; revisión humana y de PI pendientes. Actualizadas expectativas de importación y captura. Compilación, validación integral y pruebas físicas pendientes.

## Biblioteca · prácticas guiadas de cordones

Tres fichas originales (ocho simple de práctica, llano decorativo y disposición en ocho), total previsto 174 demos ES y 16 diagramas debug. Cuatro nuevos vectores originales conceptuales, no representaciones completas de nudos ni certificación de montaje. Fuentes consultadas el 9-12-2026: Animated Knots by Grog (Figure 8, Square Knot, Figure 8 Flake). Modo paso a paso para fichas de nudos con múltiples pasos, progreso de sesión, avance, retroceso y retorno a guía completa; no califica habilidad. Actualizadas pruebas de importación, captura y navegación. CI, revisión humana técnica/visual y auditoría de PI pendientes. Contenidos solo debug.

## Biblioteca · refugios y protección térmica

Cuatro nuevas fichas originales de emplazamiento, condensación, resistencia térmica de esterilla y cuidados de tienda; 178 demos ES previstas, 19 diagramas debug. Fuentes públicas consultadas: National Park Service y REI Expert Advice (9-12-2026). Tres vectores conceptuales originales con texto alternativo. Se generaliza el modo guiado a refugios con precaución específica; no es una certificación ni un cálculo de temperatura segura. Se actualizan pruebas de catálogo, captura y navegación. CI y revisión técnica/visual/editorial/PI pendientes. Solo debug para las fichas y diagramas nuevos.

## Biblioteca · fuego y habilidades de campo

Cinco fichas originales: extinción de hoguera autorizada, revisión previa de hornillo, parche de tejido de práctica, detección de fuga de esterilla y recogida de residuos propios. Total previsto 183 demos ES y 22 diagramas debug. Fuentes consultadas el 9-12-2026: Smokey Bear, National Park Service, REI Expert Advice y Leave No Trace. Tres vectores originales conceptuales, alt y manifiesto. Actualizadas pruebas de importación y captura. No se enciende fuego para practicar, no se propone extinción de incendio propagado ni se certifican reparaciones. CI y revisión humana técnica/visual/editorial/PI pendientes.

CI anterior: nudos (48183055107) y refugios (48183823833) superaron Validate content, Lint, test and build y APK metadata; falló la subida de artefacto. Instrumentación no ejecutada en esas ramas.

## Biblioteca · pesca responsable

Tres fichas originales: bioseguridad del material, gestión de cebo sobrante y distinción entre licencia y permiso (ejemplo de Cataluña). Total previsto 186 demos ES y 24 diagramas debug. Dos vectores originales conceptuales con alt. Fuentes consultadas el 9-12-2026: ACA, Generalitat de Catalunya y USFWS. No se fijan cuotas, tallas, vedas, protocolos de desinfección ni se enseña captura. Pruebas de importación y captura actualizadas. Revisión humana editorial/visual/PI y CI pendientes. Fuego y bushcraft (48243905745), refugios (48183823833) y nudos (48183055107): validación de contenido, lint, pruebas JVM y compilación correctas; fallo en subida de artefacto. Instrumentación omitida.

## Biblioteca · orientación terrestre

Cuatro nuevas fichas: leyenda, rumbos en grados, nortes de referencia, hoja de ruta sin conexión. Total previsto 190 demos ES y 27 diagramas debug. Fuentes consultadas el 9-12-2026: IGN, Ordnance Survey y Montaña Segura. Tres esquemas vectoriales originales con alt. Lector guiado limitado a los cuatro nuevos ejercicios, con advertencia específica; se conservan las fichas de pérdida de orientación en lectura completa. Sin mapas offline descargables, navegación activa, permisos ni datos de posición persistentes. Se actualizan pruebas de importación, captura y navegación. CI y revisión técnica/visual/editorial/PI pendientes.

## Biblioteca · observación meteorológica

Cuatro nuevas fichas: formas de nubes, desarrollo de tormenta, viento y rachas, presión ambiente y altitud. Total previsto 194 demos ES y 31 diagramas debug. Fuentes consultadas el 9-12-2026: OMM (https://cloudatlas.wmo.int/es/cloud-identification-guide.html), NWS (https://www.weather.gov/spotterguide/life, https://www.weather.gov/safety/lightning-safety-overview, https://www.weather.gov/bou/pressure_definitions) y Met Office (https://weather.metoffice.gov.uk/guides/what-does-this-forecast-mean, https://weather.metoffice.gov.uk/guides/observations/how-we-measure-wind). Cuatro vectores conceptuales originales con alt. No se añade predicción, alerta automática ni medición de viento. Actualizadas pruebas de importación y captura. CI, revisión meteorológica/visual/editorial/PI pendientes. Orientación (48252388377): validación, lint, pruebas JVM, compilación y metadatos APK superados; fallo de subida de artefacto, instrumentación omitida.

## Biblioteca · higiene alimentaria y prevención de contactos con fauna

Cinco borradores originales, inspirados temáticamente en páginas 105–114 aportadas por dirección de producto: aves enfermas o muertas, separación de alimentos, casquería de procedencia controlada, pérdida de cadena de frío y almacenamiento de provisiones frente a fauna. Total previsto 199 demos ES y 31 diagramas (sin nuevos recursos gráficos). Fuentes independientes consultadas el 9-12-2026: OMS, AESAN, CDC, USDA FSIS y National Park Service. No se reutiliza texto ni arte del manual, ni se incluyen instrucciones de fabricación de armas, captura, sacrificio o consumo de animales sin control sanitario. Pruebas de catálogo y captura actualizadas. Revisión humana, CI y auditoría de PI pendientes. Solo debug.

## Biblioteca · pesca de campo

Seis borradores originales inspirados temáticamente en páginas 115–122: hábitat de ribera, montaje convencional con flotador, familias de señuelos comerciales, contaminación del agua, prevención en hielo y conservación/cocción del pescado. Total previsto 205 demos ES y 33 diagramas debug. Fuentes consultadas el 9-12-2026: Generalitat (artes autorizadas), Take Me Fishing, NWS, EPA, Minnesota DNR, FDA, USDA FSIS y AESAN. Dos vectores originales conceptuales. No se incluyen métodos destructivos, sustancias tóxicas, trampas indiscriminadas, armas ni instrucciones para cruzar o perforar hielo. Pruebas de importación y captura actualizadas. Revisión humana, de derechos y CI pendientes. Solo debug.

## Academia · aprendizaje por repaso

Seis módulos y 18 preguntas originales de bajo riesgo (antes tres y nueve). Se preservan IDs y progreso anterior. El resultado permite repetir solo los errores de la sesión o reiniciar el módulo completo. Índices de preguntas estables y estado de sesión guardable; no se añade persistencia de errores entre sesiones, permisos ni dependencias. Indicador de módulos completados y estado individual. Pruebas JVM ampliadas y recorrido Compose offline añadido al emulador. Compilación y verificación física/visual pendientes; academia sigue siendo debug no revisado, no certificación.

## Inicio · panel de acceso directo

Inicio prioriza la preparación de material y cuatro accesos directos a brújula, coordenadas, linterna y barómetro, con adaptación a texto grande y enlace al resto de herramientas. El contador visible de fichas depende del catálogo real. Sin nuevas solicitudes de permiso ni activación automática de sensores. Pruebas de navegación añadidas, captura adaptada a indicador no fusionado y espera de listas tras navegación. PR #28: validación, lint, JVM y compilación correctos; academia offline y prueba de equipo pasaron. Persisten cuatro fallos de captura y dos de listas, además de cuota de artefactos. Las correcciones propuestas aún requieren ejecución.

## Instrumentos · tiempo de campo

Cronómetro y cuenta atrás con seis duraciones predefinidas (1, 5, 10, 15, 30 y 60 min), pausa, continuación, reinicio y estado de finalización. Reloj monotónico Android, actualización visual solo en RESUMED, sin alarmas ni notificaciones de fondo, permisos o persistencia. Al salir o recrear la pantalla se pierde la sesión. Uso no crítico. Pruebas JVM y Compose añadidas; compilación, ejecución y revisión visual pendientes.

## Instrumentos · calculadoras de expedición

Tres cálculos offline: duración de trayecto (distancia, velocidad y pausas), velocidad media y total de provisiones según cantidad diaria introducida por el usuario, personas, días y margen. Validación de rangos y coma/punto decimal, sin sugerir cantidades mínimas, autonomía ni seguridad de ruta. Sin permisos ni dependencias. Se añaden pruebas JVM y Compose y se ajusta captura para etiquetas repetidas. PR #30: compilación, lint, validación y pruebas JVM correctos; 22 pruebas funcionales de Android pasaron (incluidos cronómetro, academia y listas). Fallaron cuatro perfiles de captura por etiqueta ambigua y la subida de artefactos. Nuevos cambios pendientes de CI.


## Campo nocturno de lectura

Rama `feature/night-field-mode`, basada en PR #31. Tema cálido independiente del oscuro convencional, acceso rápido por icono lunar en pestañas principales, persistencia local y recuperación del tema anterior. Disponible en Ajustes. Sin permisos nuevos ni control del brillo del sistema. Las fotos y señales luminosas no se atenúan; no garantiza adaptación visual a la oscuridad. Prueba instrumentada añadida para recreación de actividad y restauración de tema. Pendientes CI y revisión visual en dispositivo real. No fusionado ni publicado.


## Asistente de preparación de expediciones

Rama `feature/expedition-planner`, base PR #32. Cuatro criterios de selección: entorno, pernoctación, condiciones previstas y actividad. Combina plantillas existentes, elimina duplicados y crea una nueva lista editable sin modificar las anteriores. Enlaza categorías de la biblioteca y recordatorios de planificación. No consulta pronósticos ni valida rutas; las sugerencias son orientativas. Dos pruebas JVM y una prueba instrumentada añadidas; CI y revisión visual pendientes. Sin nuevos permisos ni dependencias. No publicado.


## Diario de expedición

Registro local de hasta 100 anotaciones con nombre de salida, categoría, texto, fecha de última edición y coordenadas decimales opcionales introducidas manualmente. Búsqueda sin conexión, edición, borrado confirmado e integración con el borrado de datos locales. Sin rastreo de fondo, avisos automáticos, permisos adicionales ni sincronización. Dos pruebas JVM y un recorrido instrumentado de persistencia añadidos. Se ajustan los tests de tema nocturno (etiqueta Sistema duplicada) y del planificador (limpieza de lista de prueba que interfería con GearTest). Pendientes CI y revisión visual. PR #33 compiló y pasó la prueba específica del planificador, pero fallaron esas pruebas de regresión y la cuota de artefactos.


## Puntos de referencia offline

Hasta 50 lugares privados, guardados voluntariamente desde coordenadas manuales o una lectura precisa reciente del dispositivo. Reutiliza el lector y los permisos existentes, sin rastreo de fondo. Distancia esférica en línea recta y rumbo verdadero inicial aproximado, no navegación ni evaluación de terreno; oculta rumbo cuando la geometría o precisión no lo permite. Borrado individual confirmado y borrado global integrado. Tres pruebas JVM y una instrumentada añadidas; compilación, ejecución de pruebas y revisión visual pendientes. Rama `feature/offline-waypoints`, basada en PR #34. No publicado.


## Orientación de regreso a un punto

Modo dedicado al destino seleccionado, con rosa de los vientos fija al norte verdadero, flecha geográfica, distancia recta y datos de precisión. Sin navegación, brújula dinámica ni garantía de llegada. Lectura GPS puntual y caducidad ajustada a la antigüedad real; la flecha se oculta cerca del destino o cuando no hay lectura. Tres pruebas unitarias nuevas y recorrido instrumentado ampliado. Pendientes CI y revisión visual y física. Rama `feature/return-bearing`, basada en PR #35.


## Brújula dinámica de regreso

Vista relativa al borde superior de la pantalla activada voluntariamente; corrección de declinación con GeomagneticField de Android y una lectura GPS reciente. Descarta sensor de baja precisión, inclinación mayor de 25 grados, pantalla hacia abajo y lecturas antiguas. Detiene el sensor al perder posición, cerrar vista o salir del primer plano; alternativa geográfica fija. Tres pruebas JVM y comprobación instrumentada de desactivación sin GPS. Pendiente CI, calibración y pruebas físicas. Modelo magnético del sistema aproximado. No calcula rutas seguras. Referencias: https://developer.android.com/reference/android/hardware/GeomagneticField y https://developer.android.com/reference/android/hardware/SensorManager . Rama `feature/dynamic-return-compass` basada en PR #36.


## Orientación · ruta de regreso manual

Primer registro local de hasta 200 puntos GPS voluntarios, con precisión estimada máxima de 30 m, filtro de separación, recorrido en orden inverso y selección manual de punto. Reutiliza brújula de regreso y DataStore, incluido borrado de datos locales. Sin permisos nuevos, mapa de terreno ni seguimiento automático. La suma de segmentos rectos no representa distancia caminada. Tres pruebas JVM propuestas; compilación, instrumentación y verificación física pendientes. No es una ruta navegable ni garantiza regreso seguro.


## Orientación · captura automática visible

Ampliación del registro manual: activación voluntaria, permiso preciso, consultas secuenciales separadas al menos 15 s, persistencia inmediata de muestras válidas, cancelación al abandonar la pantalla activa, parada ante errores y límite. No funciona en segundo plano ni con pantalla bloqueada; pueden faltar tramos incluso durante el registro. Sin nuevos permisos. Se añade prueba JVM de antigüedad monotónica y se habilita instrumentación de la rama. CI y prueba física de ciclo de vida, GPS y batería pendientes.


## Orientación · croquis offline del recorrido

Representación vectorial de puntos registrados, norte arriba, escala orientativa, tramos discontinuos, selección táctil y alternativa mediante controles de regreso, zoom 100–400 % y desplazamiento. Proyección local a partir del primer punto; se omite el croquis si supera 20 km de radio o latitud absoluta de 80 grados. No contiene mapas, obstáculos ni información de transitabilidad. Tres pruebas JVM nuevas de proyección, antimeridiano y límites; compilación, accesibilidad, gestos y validación física pendientes.


## Orientación · regreso asistido

Consulta GPS automática voluntaria en pantalla activa, con espera mínima de 10 s entre consultas, caducidad de lecturas, precisión máxima estimada de 30 m y parada al salir o perder permiso. Distancia y rumbo al punto seleccionado mediante la brújula existente; suma de tramos restantes registrados desde ese punto, no distancia caminada. Aviso de posible separación del segmento recto seleccionado si excede el umbral orientativo de precisión (mínimo 30 m); no compara segmentos superiores a 500 m ni declara ruta segura. Proximidad orientativa sin avance automático; confirmación manual para consultar punto anterior. Tres pruebas JVM nuevas; CI, GPS, gestos y validación física pendientes.


## Orientación · servicio de registro con pantalla apagada

Servicio Android en primer plano de tipo location, no exportado, inicio voluntario desde pantalla visible con ubicación precisa y notificaciones habilitadas. Notificación de control con parada explícita, consultas GPS espaciadas al menos 30 s, sin wakelock ni permiso ACCESS_BACKGROUND_LOCATION, guarda cada muestra aceptada en DataStore. Sin reinicio automático tras interrupciones (START_NOT_STICKY); los puntos se conservan y se puede iniciar otra sesión manualmente. El borrado invalida el token de sesión, reset detiene el servicio. Puede haber huecos por batería, suspensión, falta de señal o cierre del proceso. Límite existente de 200 puntos. Una prueba JVM adicional de aislamiento de sesión. CI, emulador, pruebas físicas con pantalla bloqueada, notificación, revocación, interrupción y batería pendientes. Referencia: https://developer.android.com/develop/background-work/services/fgs/service-types . Declaración de uso de servicio en Play Console pendiente.


## Orientación · historial de expediciones

Archivo privado de hasta 30 expediciones, cada una de hasta 200 puntos; nombre editable, fecha, cantidad de muestras, distancia aproximada entre puntos, intervalo temporal entre primera y última muestra y croquis offline. Archivar guarda y vacía el recorrido activo en una sola transacción DataStore, invalida token de sesión, no sobrescribe al alcanzar el límite. Recuperar copia únicamente sobre recorrido activo vacío, preserva original y no inicia GPS. Borrado individual confirmado y reset general integrado; gestión del historial oculta durante registro activo. Tres pruebas JVM adicionales. Pendientes compilación, pruebas de persistencia/gestos, verificación física y cuota de artefactos.


## Orientación · intercambio GPX

Exportación GPX 1.1 de expediciones mediante selector de documentos Android, sin nuevos permisos de almacenamiento; contiene nombre, coordenadas, horas y extensión de precisión Atlas. Importación inicial acotada a UTF-8, pista y segmento únicos, 200 puntos, 512 KiB, fechas crecientes y metadatos de precisión Atlas válidos; sin DTD ni entidades externas. Confirmación previa, nueva copia marcada como importada y solo de consulta, no se activa para regreso asistido ni reemplaza ruta activa. No admite GPX genéricos sin precisión ni múltiples segmentos. Aviso de privacidad de coordenadas y proveedor elegido. Tres pruebas JVM añadidas; CI, interoperabilidad y pruebas de archivos físicos pendientes.


## Orientación · estabilización y validación

Se verifica la vigencia del token de sesión incluso sin muestra GPS y se vuelve a comprobar permiso/notificación antes de guardar. Exportación GPX usa decimales sin notación científica. Nueva prueba JVM para coordenadas pequeñas y prueba Android real de persistencia, archivo, restauración, intercambio GPX y bloqueo de rutas importadas, incluida en evaluación offline. CI separa fallos de subida de artefactos de compilación/pruebas, conserva advertencias y estado de entrega explícitos; no libera cuota ni recupera el APK. Pendiente ejecución de la revisión completa, validación física y almacenamiento.

Se ha observado además un fallo intermitente de AtlasTest.categoryAndEmergencyNavigation (fire_intro no encontrado al desplazar) en ejecución 48326389135. Se introduce una espera acotada para la carga del catálogo, manteniendo la comprobación de la ficha y las emergencias. Causa asíncrona plausible, pendiente de confirmación por CI.
