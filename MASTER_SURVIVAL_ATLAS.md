# SURVIVAL ATLAS — Documento maestro
**LUSAN STUDIOS | Versión 1.0 de especificación | 7 de diciembre de 2026**

Estado: propuesta de producto, no software construido. Responsable de aprobación comercial: Luis. Nombre e identificador provisionales, pendientes de verificar disponibilidad. Este documento es la fuente de verdad del proyecto; cualquier cambio material requiere registro de decisión y aprobación.

## 1. Visión y negocio
Guía de campo interactiva, visual, rápida y disponible sin conexión para senderistas adultos, campistas, aficionados al bushcraft y personas interesadas en preparación ante emergencias. No es un sustituto de profesionales, servicios de rescate, formación presencial ni instrumentos certificados. Diferenciación: contenido revisado, imágenes instructivas originales, búsqueda inmediata y herramientas locales. Android primero; iOS fuera del alcance inicial. Pago único de 4,95 EUR en España, precio final configurado en Play Console; sin anuncios, suscripción, compras internas ni cuentas obligatorias. No implementar un muro de pago propio: distribución como aplicación de pago en Google Play. No prometer ventas ni resultados de supervivencia.

## 2. Alcance y entregas
- M0: repositorio, entorno reproducible, arquitectura, tokens de diseño, navegación, CI y documentación.
- M1 / 0.1.0: APK debug instalable, 16 categorías, 16 fichas de demostración identificadas, búsqueda, favoritos, ajustes, pantalla de emergencia y herramientas básicas verificables. Español. Ilustraciones iniciales originales o diagramas simples claramente marcados para sustitución; no simular contenido terminado.
- M2 / 0.2.0: motor editorial completo, 100 fichas revisadas, navegación offline, 20 diagramas o animaciones originales, brújula, ubicación, linterna, listas y cuestionarios.
- M3 / beta: mínimo 300 fichas revisadas (objetivo ampliable a 500), arte completo, español e inglés revisados, pruebas reales; francés, alemán, italiano y portugués tras revisión lingüística, objetivo de expansión internacional.
- M4 / 1.0: versión firmada AAB, contenido y traducciones anunciados realmente disponibles, ficha comercial y pruebas cerradas completadas. No publicar si hay defectos críticos, información de riesgo sin revisar o arte provisional.

## 3. Arquitectura de información
| ID | Categoría | Objetivo de fichas comerciales |
|---|---|---:|
| fire | Fuego y prevención de incendios | 18 |
| water | Agua e higiene | 24 |
| knots | Nudos y cuerdas no destinados a asegurar vidas | 26 |
| shelter | Refugios y protección térmica | 24 |
| navigation | Orientación | 24 |
| plants | Flora, identificación y riesgos | 18 |
| tracking | Rastros y observación | 16 |
| fishing | Pesca responsable y normativa | 12 |
| bushcraft | Habilidades de campo | 20 |
| rescue | Señalización y rescate | 18 |
| first_aid | Primeros auxilios | 24 |
| weather | Meteorología | 16 |
| equipment | Equipamiento | 18 |
| mobility | Desplazamiento seguro y riesgos acuáticos | 12 |
| environments | Entornos extremos | 18 |
| home | Emergencias domésticas | 12 |

Total objetivo: 300 fichas. Sin cuotas artificiales ni duplicados. Trampas: tratamiento histórico, ecológico y legal, sin instrucciones para lesionar animales o personas. Las plantas se enseñan como reconocimiento y prevención, no como garantías de comestibilidad. Evitar procedimientos peligrosos improvisados, tratamientos invasivos y consejos médicos no respaldados.

## 4. Pantallas y navegación
Barra inferior: Inicio, Explorar, Herramientas, Guardados. Ajustes desde cabecera. Emergencias accesibles desde Inicio y Herramientas, con texto inequívoco.
- Inicio: marca pequeña, cabecera editorial con paisaje original, buscador visible, continuar leyendo, categorías visuales, acceso rápido a emergencias. No carruseles obligatorios ni anuncios.
- Explorar: cuadrícula de 16 categorías con iconografía coherente y conteo real; filtros por dificultad, entorno y tipo; vista de lista alternativa.
- Categoría: descripción, filtros, fichas con miniatura, título, duración y dificultad; estados vacíos útiles.
- Búsqueda: resultados instantáneos en contenido local, insensible a mayúsculas y acentos, sinónimos, filtros; historial opcional y borrable.
- Ficha: título, ilustración, objetivo, dificultad, tiempo aproximado si verificable, equipo, precauciones antes de pasos, guía visual, errores, límites, referencias, revisión, favorito y relacionadas. Texto ampliable, sin depender de color.
- Herramientas: brújula, posición, linterna, listas de equipo, señales y cuestionarios. Cada herramienta incluye limitaciones y estados sin sensor/permiso.
- Guardados: favoritos y lecturas recientes, eliminación y acceso sin red.
- Emergencias: acceso a llamada mediante marcador del sistema (112 en España/UE donde corresponda), coordenadas si disponibles y pautas breves revisadas. No afirmar que una llamada se ha completado ni que se ha enviado ubicación. No requerir cuenta.
- Ajustes: idioma, tema, tamaño de texto, privacidad, fuentes, licencias, versión, borrar datos locales con confirmación.

## 5. Dirección artística
Identidad premium de manual de campo moderno, no interfaz militar agresiva ni clon de terceros. Paleta propuesta: fondo oscuro #15231D, superficie #24362B, verde #667E52, arena #E9DFC7, texto claro #F5F2E9; alerta #B53B32 únicamente para riesgos. Tema claro con fondo #F5F0E4 y texto #182820. Verificar contraste WCAG AA y ajustar tokens si hace falta. Tipografía sans del sistema o fuente con licencia redistribuible; títulos robustos, cuerpo muy legible. Retícula de 8 dp, márgenes 16–20 dp, esquinas 12–16 dp, objetivos táctiles >=48 dp, iconos vectoriales consistentes. Soportar tamaños de fuente grandes y TalkBack. Sin emojis como iconos principales, sin sombras exageradas, sin texto incrustado en imágenes instructivas. Diseñar 360–430 dp, pantallas mayores y orientación adaptable.

## 6. Biblioteca gráfica
Portadas horizontales 1200x800 como originales de producción; exportaciones WebP optimizadas según calidad y detalle, miniaturas separadas; diagramas vectoriales cuando sean más claros. Iconos de categorías en vectores de estilo uniforme. Animaciones de nudos sencillos con etapas y pausa, no presentarlos como aptos para escalada o rescate. Mantener manifest con id, autor/origen, licencia, versión, alt, ficha asociada y estado de revisión. Prohibido copiar fotografías, diagramas o páginas del libro antiguo sin permiso. Generar arte original y verificar que representa el paso correcto. No fabricar material visual mediante simple reetiquetado de imágenes de terceros. Presupuesto orientativo AAB/base: menos de 150 MB si resulta compatible con calidad y entrega offline; medir tamaño real, no degradar diagramas legibles.

## 7. Modelo editorial y seguridad
Fuente canónica en content/ con JSON UTF-8 y esquema versionado. Campos: id estable, categoryId, locale, title, summary, tags, aliases, difficulty, environments, materials, warnings, steps (texto, assetId, alt), limitations, relatedIds, sources (organización, título, URL, fecha de consulta), revisionDate, reviewStatus, reviewerRole, schemaVersion. Separar contenido draft y approved; no introducir borradores en compilación release. Validar enlaces internos, duplicados, recursos faltantes y traducciones. Fichas críticas necesitan revisión humana cualificada antes de publicación. Citar fuentes oficiales aplicables: protección civil, servicios de emergencias, Cruz Roja, autoridades sanitarias, meteorológicas y de parques; verificar enlaces y recomendaciones regionales. No inventar fuentes, fechas ni aprobaciones. El libro del usuario aún no está disponible para inspección: solo inspiración temática, no transcripción. Textos propios, con registro de derechos. Advertencias específicas, no solo descargo genérico.

## 8. Herramientas y límites
Brújula: SensorManager, disponibilidad de sensores, aviso de interferencias, distinguir norte magnético y verdadero solo si calculado y etiquetado. Posición: permiso de ubicación en primer plano solicitado al pulsar; coordenadas, precisión, edad de lectura y estado sin señal. GPS sin red puede tardar y no está garantizado en interiores. No mapas offline en v1 salvo que se diseñe y licencie un módulo independiente. Linterna: CameraManager, detección de flash, apagado seguro, gestionar errores. No estroboscopio rápido; señales visuales opcionales con advertencia de fotosensibilidad. Listas: plantillas y listas editables con persistencia local. Cuestionarios: preguntas revisadas, explicación y progreso; nunca certificación. Emergencias: no llamadas automáticas, no SMS automáticos, no seguimiento, no promesa de rescate. Acceso a herramientas sujeto a capacidades del dispositivo.

## 9. Arquitectura Android
Kotlin, Jetpack Compose Material 3, Gradle Wrapper, Kotlin DSL, JDK compatible con AGP, Room (fichas, favoritos, historial, listas, progreso), DataStore (preferencias), coroutines/Flow, Navigation Compose. Versiones estables y compatibles fijadas en catálogo; minSdk propuesto 26; compileSdk y targetSdk según requisitos vigentes de Play y SDK instalado, confirmar antes de release. Identificador provisional com.lusanstudios.survivalatlas, no cambiar después de publicar. Arquitectura UI/ViewModel/repositorio/DAO y servicios de hardware tras interfaces testables. Empezar con módulo app y paquetes feature/core/data; extraer módulos si existe necesidad real. Importación de contenido versionada y transaccional, persistencia de favoritos por id estable, migraciones Room verificadas, no borrar datos por defecto. Sin servidor, Firebase, publicidad, telemetría ni dependencias de pago. No permiso INTERNET en release si no existe necesidad justificada; abrir enlaces externos por intents del sistema. Sin ubicación de fondo ni acceso a contactos, almacenamiento general o identificadores publicitarios. No exponer claves ni credenciales.

## 10. Repositorio y CI
Raíz: AGENTS.md, MASTER_SURVIVAL_ATLAS.md, README.md, docs/ROADMAP.md, docs/STATUS.md, docs/DECISIONS.md, docs/TEST_REPORT.md, docs/CONTENT_POLICY.md, docs/ASSET_MANIFEST.md, content/, app/, gradle/, .github/workflows/. GitHub privado, main protegida cuando sea posible; ramas feature/* y PR pequeñas, revisión antes de merge. CI: instalar JDK y SDK requeridos, Gradle wrapper, caché dependencias, validar contenido, ejecutar ./gradlew lintDebug testDebugUnitTest assembleDebug y publicar APK debug como artifact con nombre/version/commit. Instrumentación en emulador si se dispone de aceleración; si no, workflow separado y documentar limitación. No simular salida de pruebas. Workflow manual para AAB de release solo tras configurar firma segura, claves fuera del repositorio. Reportar SHA-256, tamaño, logs y URL real de ejecución cuando disponible. Evitar runners persistentes innecesarios y verificar cuotas/costes de GitHub antes de activar ejecuciones frecuentes.

## 11. Pruebas y criterios de aceptación
M1: APK construida realmente e instalable; las 16 categorías accesibles, al menos 16 fichas demo claramente identificadas, búsqueda y favoritos funcionales, navegación sin pantallas muertas, arranque en modo avión, datos persistentes al reiniciar, permisos denegados gestionados, herramientas disponibles con estados de error honestos. Pruebas unitarias de búsqueda, importación, validación y repositorio; pruebas Compose de navegación y guardado. Capturas reales de pantallas si el emulador funciona. M2/M3: pruebas de migración, traducciones, rotación, fuente al 200 %, tema oscuro/claro, TalkBack, equipos sin sensores, GPS sin señal y sin red, reinstalación, consumo y almacenamiento. Medir arranque y fluidez en dispositivo de gama media; objetivo navegación sin bloqueos perceptibles, sin cifras inventadas. Prueba real en Samsung S25 Ultra y otros Android. Release: cero defectos críticos abiertos, cero fichas no aprobadas, recursos completos, licencias documentadas, declaraciones Play coherentes con binario. Clasificar fallos P0 seguridad/pérdida de datos, P1 función esencial rota, P2 problema relevante, P3 mejora.

## 12. Publicación y operaciones
Completar cuenta de desarrollador, verificación y perfil de pagos; no incluir documentos de identidad en GitHub. Revisar requisitos actuales de nivel API, firma, declaraciones de seguridad de datos, clasificación de contenido, declaraciones sanitarias aplicables y política de privacidad pública accesible. Preparar icono, capturas reales, descripción y ficha traducida conforme a especificaciones vigentes. Precio 4,95 EUR desde Play Console, no dentro de la app; verificar reglas antes de elegir distribución de pago. Para nuevas cuentas personales creadas después del 13/11/2023, Google exige prueba cerrada con al menos 12 testers inscritos continuamente 14 días antes de solicitar acceso a producción; comprobar requisitos concretos en consola. No publicar automáticamente. Mantener changelog, canal de soporte y correcciones de contenido. Fuentes: https://support.google.com/googleplay/android-developer/answer/14151465 y https://support.google.com/googleplay/android-developer/answer/9859348 .

## 13. Dirección y control de cambios
Cada tarea comienza leyendo AGENTS.md, este documento y STATUS. Cada PR indica objetivo, archivos, decisiones, comandos y resultados reales, limitaciones, capturas/artefactos disponibles y siguiente tarea. STATUS conserva versión, commit, progreso por entregable, defectos y bloqueos; nunca declarar un porcentaje arbitrario. No cambiar marca, ID, modelo de negocio o alcance sin aprobación. Prioridad: seguridad y exactitud, funcionamiento, experiencia, contenido, expansión. No crear cientos de fichas no verificadas en una sola tarea. Primera acción: ejecutar M0 y M1 incrementalmente; detener publicación, gastos, firma definitiva y cambios sensibles hasta autorización. 