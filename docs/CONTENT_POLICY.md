# Política editorial

La fuente canónica es `content/`. Cada archivo JSON UTF-8 contiene una lista de fichas del esquema 1 (catalog.schema.json). Identifica cada ficha mediante `id` y `locale`. Conserva el ID cuando revises el contenido. Usa referencias de la misma lengua y recursos de `res/drawable` o `res/drawable-nodpi` de la variante correspondiente con texto alternativo.

`draft/` contiene las demos visibles en debug. `approved/` requiere fuentes oficiales comprobadas, fecha de consulta, fecha de revisión y rol de revisor. Solo ese directorio se incluye en release. Verifica los enlaces externos y la aplicabilidad regional durante la revisión humana. Ejecuta `python3 tools/validate_content.py` para comprobar los requisitos estructurales.

Escribe texto propio. Evita instrucciones peligrosas, identificación de comestibilidad y tratamientos improvisados. Publica contenido crítico únicamente tras revisión cualificada. La documentación de licencia de cada recurso se registra en ASSET_MANIFEST.md.

Las demos pueden incluir fuentes consultadas sin declarar revisión humana. Deben seguir marcadas como no revisadas. Se permiten múltiples demos por categoría, conservando al menos una en español por cada categoría. Los nuevos borradores se mantienen fuera del catálogo comercial.
