# Survival Atlas

Lee MASTER_SURVIVAL_ATLAS.md y docs/STATUS.md al comenzar. Registra cambios de alcance en docs/DECISIONS.md. Trabaja en feature/* y entrega para revisión.

Mantén el módulo app con Compose, ViewModel, repositorio, Room y DataStore. Conserva IDs y preferencias al actualizar. Evita permisos innecesarios y guarda la ubicación únicamente en memoria durante su consulta.

Usa textos y arte propios. Las demos llevan etiqueta visible y se empaquetan solo en debug. La revisión humana cualificada es obligatoria para contenido crítico. No inventes fuentes ni estados de hardware. Emergencias abre el marcador y deja la llamada bajo control de la persona.

Ejecuta `python3 tools/validate_content.py`, `./gradlew lintDebug testDebugUnitTest assembleDebug` y `./gradlew connectedDebugAndroidTest` si hay dispositivo. Registra resultados, commit y huella del APK. M1 requiere instalación, arranque offline, 16 categorías y fichas, búsqueda, favoritos persistentes y degradación clara ante permisos o hardware ausentes. Consulta la sección 11 del maestro para el resto de criterios.
