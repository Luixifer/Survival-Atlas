# Bloque fotográfico 03 — preparación y mantenimiento

Estado: lotes 03-A y 03-B integrados en debug (ocho recursos); compilación, ejecución y revisión visual en dispositivo pendientes. Las fichas siguen siendo demo. La escena de residuos es una variante provisional, no la escena del banco originalmente prevista.

Objetivo: ocho fichas actualmente sin fotografía, con una escena propia por ficha. Mantener los diagramas existentes cuando aportan una explicación que una fotografía no puede transmitir. Las imágenes serán recreaciones de IA, no fotografías documentales de una técnica realmente ejecutada ni prueba de seguridad. Todas las fichas permanecen como demo sin revisión cualificada.

## Criterios de aceptación

- Escena que corresponda al paso indicado, anatomía y objetos físicamente coherentes, luz y proporciones naturales.
- Revisar la imagen a tamaño completo y en el dispositivo antes de integrarla. Rechazar escenas engañosas o que contradigan las advertencias de la ficha.
- WebP sin texto ni marcas; máximo 512 KiB, preferencia 3:2. Descripción alternativa factual en español.
- No sobrescribir diagramas ni cambiar una ficha a estado approved. Añadir declaración de origen sintético en resumen o limitaciones antes de asociar el recurso.
- Ejecutar validador del catálogo, auditoría fotográfica y pruebas de la nueva APK. Revisar la captura de cada nueva ficha individualmente.

## Escenas

### 1. rescue_visibility_kit

- Paso 1 de `content/draft/field_preparation_es.json`.
- Recurso: `photo_rescue_visibility_kit.webp`.
- Escena: Fotografía cenital de un silbato, un chaleco reflectante plegado, una linterna apagada y un móvil con pantalla apagada sobre una mochila de senderismo. Luz natural suave, colores naturales, sin texto ni marcas.
- ALT propuesto: Silbato, chaleco reflectante plegado, linterna apagada y teléfono sobre una mochila.
- Rechazar: Destellos, fuego, señales dirigidas a vehículos, pantalla con datos personales o garantía de detección.

### 2. shelter_cold_backup

- Paso 3 de `content/draft/field_preparation_es.json`.
- Recurso: `photo_shelter_thermal_backup.webp`.
- Escena: Ropa seca de abrigo, manta térmica plegada y bolsa protectora abierta, sobre banco de madera seco; una chaqueta impermeable junto al conjunto. Luz natural.
- ALT propuesto: Ropa de abrigo seca, manta térmica plegada, chaqueta y bolsa protectora.
- Rechazar: Persona envuelta, cara cubierta, fuentes de calor, tratamiento médico. Mantener el diagrama existente del paso 2.

### 3. bushcraft_repair_kit

- Paso 3 de `content/draft/field_preparation_es.json`.
- Recurso: `photo_bushcraft_repair_kit.webp`.
- Escena: Estuche pequeño abierto con parches de tela, cinta reparadora, bridas y estuche de agujas cerrado; equipo organizado en superficie neutra.
- ALT propuesto: Estuche con cinta, parches, bridas y recipiente cerrado para las agujas.
- Rechazar: Cuchillas expuestas, armas, materiales de seguridad reparados, agujas sueltas.

### 4. bushcraft_fabric_patch

- Paso 3 de `content/draft/fire_bushcraft_field_es.json`.
- Recurso: `photo_bushcraft_fabric_patch.webp`.
- Escena: Primer plano de un retal de tejido azul mate extendido con parche adhesivo de esquinas redondeadas ya colocado, una regla al margen sin cifras legibles. Entorno doméstico.
- ALT propuesto: Retal de tejido extendido con un pequeño parche de esquinas redondeadas.
- Rechazar: Arnés, cuerda, material de protección personal, demostración de resistencia. Mantener el esquema del paso 2.

### 5. bushcraft_pad_leak

- Paso 1 de `content/draft/fire_bushcraft_field_es.json`.
- Recurso: `photo_bushcraft_pad_inspection.webp`.
- Escena: Esterilla hinchable de camping extendida en el suelo de una habitación iluminada, detalle de la zona de válvula y tejido intacto. Sin herramientas ni líquido.
- ALT propuesto: Detalle de la válvula y el tejido de una esterilla hinchable extendida.
- Rechazar: Perforaciones artificiales, presión indicada, burbujas exageradas, uso en clima extremo. Mantener el esquema del paso 2.

### 6. bushcraft_pack_out

- Paso 2 de `content/draft/fire_bushcraft_field_es.json`.
- Recurso: `photo_bushcraft_pack_out.webp`.
- Escena: Mochila junto a bolsa reutilizable para residuos propios, un envoltorio vacío y recipiente cerrado; suelo limpio junto a un banco de área de descanso. Imagen sobria.
- ALT propuesto: Bolsa para residuos propios junto a un envoltorio y un recipiente cerrado.
- Rechazar: Agujas, residuos peligrosos, basura abandonada, animales comiendo residuos.

### 7. shelter_condensation

- Paso 1 de `content/draft/shelter_field_practice_es.json`.
- Recurso: `photo_shelter_tent_vent.webp`.
- Escena: Detalle de una abertura de ventilación de una tienda moderna de doble pared, vista desde fuera, malla y pequeño faldón visibles, en condiciones secas y tranquilas.
- ALT propuesto: Abertura de ventilación con malla y cubierta exterior en una tienda de campaña.
- Rechazar: Aberturas inventadas imposibles, ventilación bloqueada, fuego, condensación atribuida a una causa cierta. Mantener el esquema del paso 2.

### 8. shelter_drying_storage

- Paso 3 de `content/draft/shelter_field_practice_es.json`.
- Recurso: `photo_shelter_dry_storage.webp`.
- Escena: Cubierta y componentes de una tienda ya secos, ordenados sobre una mesa en un espacio ventilado y sombreado, bolsa de almacenamiento abierta al lado.
- ALT propuesto: Componentes secos de una tienda ordenados junto a su bolsa de almacenamiento.
- Rechazar: Calefactores, sol intenso, piezas húmedas guardadas, promesa de impermeabilidad. Mantener el esquema del paso 2.

