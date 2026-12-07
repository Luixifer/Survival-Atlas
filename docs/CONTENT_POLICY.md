# Política editorial

Los JSON UTF-8 de content/draft y content/approved son la fuente del catálogo. El número de esquema acompaña a cada ficha. Conserva id entre revisiones y traducciones, con una sola ficha por par id/locale. Actualiza el validador y el importador al cambiar el esquema.

Cada ficha incluye categoría, idioma, título, resumen, objetivo, etiquetas, alias, dificultad, entornos, tipo, duración o null, materiales, precauciones, pasos, límites, referencias, relacionadas y metadatos de revisión. Un paso visual pide assetId y alt. El registro de recursos se encuentra en content/assets.json y docs/ASSET_MANIFEST.md.

Una ficha aprobada exige fuente verificable, fecha de consulta, fecha de revisión y rol de quien revisó. La validación comprueba formato, datos mínimos, enlaces internos y referencias locales. La comprobación de la exactitud y vigencia de las fuentes requiere revisión humana. Prioriza organismos oficiales aplicables al lugar y al tema.

Las demos se pueden incluir en debug y llevan la etiqueta «Demo sin revisar». Release carga únicamente las fichas aprobadas. Para cualquier tema crítico, exige revisión humana cualificada y registra los límites y contraindicaciones regionales. Evita procedimientos invasivos, consejos de comestibilidad y usos de cuerdas para asegurar vidas. Respeta las licencias y derechos de las fuentes.
