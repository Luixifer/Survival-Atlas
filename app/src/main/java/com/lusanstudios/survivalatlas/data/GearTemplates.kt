package com.lusanstudios.survivalatlas.data

/** Original example templates, not exhaustive or professionally reviewed. */
internal data class GearTemplate(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val materials: List<String>,
)

private val common = listOf(
    "Agua y recipientes", "Comida para la salida", "Mapa de la ruta",
    "Teléfono cargado", "Botiquín personal", "Ropa según el pronóstico",
    "Calzado adecuado", "Linterna y energía de reserva",
)

internal val gearTemplates = listOf(
    GearTemplate("day", "Senderismo de día", "Organiza una salida sin pernoctación.", "mobility",
        common + listOf("Mochila", "Protección solar")),
    GearTemplate("overnight", "Acampada", "Material personal para una noche de acampada autorizada.", "shelter",
        common + listOf("Mochila", "Tienda", "Saco de dormir", "Aislante", "Ropa de recambio")),
    GearTemplate("wet", "Frío y lluvia", "Revisa las prendas y la protección del material.", "weather",
        common + listOf("Prendas de abrigo", "Chaqueta impermeable", "Guantes", "Gorro", "Bolsa impermeable para equipo")),
    GearTemplate("coast", "Paseo por la costa", "Organiza una ruta terrestre junto al litoral.", "environments",
        common + listOf("Protección solar", "Gorra", "Gafas de sol", "Bolsa para residuos")),
    GearTemplate("observe", "Observación de naturaleza", "Prepara el equipo para documentar tus observaciones.", "tracking",
        common + listOf("Cuaderno", "Lápiz", "Prismáticos", "Cámara o teléfono para fotografías")),
)

internal fun GearLists.fromTemplate(templateId: String, text: String, newId: () -> String): GearLists {
    val template = gearTemplates.firstOrNull { it.id == templateId } ?: return this
    val name = gearName(text)
    if (name.length !in 1..maxGearNameLength) return this
    val list = GearList(newId(), name, emptyList()).withMaterials(template.materials, newId)
    return copy(lists = lists + list, activeId = list.id)
}
