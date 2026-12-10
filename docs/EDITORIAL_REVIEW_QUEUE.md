# Cola de revisión editorial — 10 de diciembre de 2026

Inventario de la revisión `4ef444fd9b55541327b6695dd1997bceab274211`: 205 borradores ES, 17 fichas con foto, 20 imágenes y 10 fichas sin fuentes. No se ha revisado ni aprobado ninguna ficha de forma cualificada. Tener fuentes declaradas no demuestra que sean correctas, vigentes o suficientes.

| Categoría | Demos | Con foto | Sin fuentes | Objetivo maestro | Prioridad de revisión |
|---|---:|---:|---:|---:|---|
| fire | 4 | 1 | 0 | 18 | 1 |
| water | 10 | 2 | 0 | 24 | 1 |
| knots | 5 | 0 | 0 | 26 | 2 |
| shelter | 9 | 4 | 0 | 24 | 1 |
| navigation | 10 | 0 | 0 | 24 | 1 |
| plants | 56 | 0 | 1 | 18 | 1 |
| tracking | 12 | 0 | 1 | 16 | 2 |
| fishing | 12 | 0 | 1 | 12 | 2 |
| bushcraft | 5 | 4 | 1 | 20 | 2 |
| rescue | 10 | 1 | 1 | 18 | 1 |
| first_aid | 10 | 1 | 1 | 24 | 1 |
| weather | 11 | 1 | 0 | 16 | 1 |
| equipment | 20 | 3 | 1 | 18 | 2 |
| mobility | 17 | 0 | 1 | 12 | 1 |
| environments | 11 | 0 | 1 | 18 | 1 |
| home | 3 | 0 | 1 | 12 | 1 |

La prioridad 1 agrupa contenido potencialmente sensible para la seguridad. Todas las fichas requieren revisión, incluidas las de prioridad 2. La distribución por categorías es orientativa; no eliminar fichas ni añadir duplicados para alcanzar una cifra. Las categorías pueden superar sus objetivos individuales.

## Fichas sin fuentes
- `plants_intro`
- `tracking_intro`
- `fishing_intro`
- `bushcraft_intro`
- `rescue_intro`
- `first_aid_intro`
- `equipment_intro`
- `mobility_intro`
- `environments_intro`
- `home_intro`

## Flujo de revisión
1. Generar el inventario: `python3 tools/editorial_review_queue.py --csv > review-queue.csv`.
2. Consultar fuentes oficiales, comprobar fecha y alcance, y revisar el texto, imágenes y limitaciones.
3. Obtener una revisión humana cualificada y documentar su alcance. No inventar metadatos de aprobación.
4. Resolver incidencias antes de trasladar una ficha al catálogo aprobado. Verificar relaciones, traducción e imágenes en su variante release.

El inventario no cambia el catálogo ni la condición demo. La prioridad es un criterio de gestión, no una valoración clínica ni certificación.
