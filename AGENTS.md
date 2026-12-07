# Continuidad de Survival Atlas

Lee MASTER_SURVIVAL_ATLAS.md, PROMPT_CODEX_CLOUD.txt y docs/STATUS.md antes de modificar el proyecto. El documento maestro rige el alcance. Registra decisiones materiales en docs/DECISIONS.md y pide aprobación antes de cambiar marca, identificador, precio o alcance.

Trabaja en una rama feature/* y entrega un PR revisable. Mantén Kotlin y Compose en app, preferencias en DataStore, contenido y datos de usuario en Room y hardware detrás de FieldHardware. Conserva IDs y favoritos al actualizar el catálogo. Añade migraciones verificadas para los cambios de esquema.

Usa fuentes aplicables y verificadas. Requiere revisión humana cualificada para fichas críticas antes de aprobarlas. Evita instrucciones peligrosas, fuentes inventadas y material de terceros sin derechos. El código de release solo empaqueta content/approved. Consulta docs/CONTENT_POLICY.md.

Valida con python3 scripts/validate_content.py y ./gradlew lintDebug testDebugUnitTest assembleDebug assembleDebugAndroidTest. Ejecuta ./gradlew connectedDebugAndroidTest cuando haya dispositivo o emulador. Registra resultados reales en docs/TEST_REPORT.md. M1 se acepta con APK instalable, biblioteca accesible en modo avión, 16 categorías y demos identificadas, búsqueda, favoritos persistentes, navegación, herramientas con estados honestos y permisos denegados gestionados. Registra limitaciones y próxima tarea.

Mantén permisos mínimos. La app carece de cuentas, anuncios y telemetría. Usa el marcador del sistema para emergencias. Cualquier gasto, firma de producción o publicación requiere autorización.
