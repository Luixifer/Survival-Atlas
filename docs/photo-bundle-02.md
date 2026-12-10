# Bloque fotográfico acumulativo 02

Estado en 0.1.8: incorporado y compilado en la APK debug. Validación del catálogo, auditoría fotográfica estricta y comprobación de las nueve fichas y de las doce imágenes en el emulador superadas. Sigue pendiente la revisión especializada.

Paquete: `Survival_Atlas_bloque_fotografico_02.zip` (942743 bytes). SHA-256: `f8ea388db5b53561c0f4c4385a686a8bfb414887ac1f42a224f3f540e3de0afc`. Incluye los ocho recursos del bloque 01 y cuatro recursos nuevos. Los nueve registros objetivo son compatibles con la revisión editorial comprobada antes de preparar este documento.

Nuevas fotografías (768 × 512):
- `photo_equipment_pocket_kit.webp` — `equipment_pocket_backup`
- `photo_equipment_daypack.webp` — `equipment_daypack`
- `photo_equipment_headlamp.webp` — `equipment_light_check`
- `photo_first_aid_kit.webp` — `first_aid_pack_review`

Las fotografías son recreaciones generadas, no certificaciones técnicas. Las cuatro nuevas representan inventarios parciales: no garantizan compatibilidad de pilas, esterilidad ni equipo completo. No se altera la dirección artística del lector.

## Procedimiento de incorporación

Extraer el paquete suministrado por Luis fuera del proyecto; utilizar su instalador acumulativo, no el instalador del piloto de nubes por separado.

1. `python aplicar_bloque.py --repo RUTA_AL_REPOSITORIO --check`
2. `python aplicar_bloque.py --repo RUTA_AL_REPOSITORIO`
3. Desde el repositorio, `python tools/validate_content.py` y `python tools/audit_photo_coverage.py --strict`.
4. Revisar cambios, recursos y textos. Conservar el estado demo y comprobar la APK debug en Android.

Se han comprobado las doce imágenes mediante decodificación WebP y hashes. Ocho comprobaciones del instalador en un proyecto simulado han pasado (preflight sin escrituras, instalación, idempotencia, integridad, estados de revisión, rollback, conflicto y duplicado main). No equivalen a validar el catálogo completo ni a una prueba en Android.
