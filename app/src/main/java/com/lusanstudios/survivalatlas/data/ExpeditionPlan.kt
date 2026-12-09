package com.lusanstudios.survivalatlas.data

internal enum class ExpeditionTerrain(val label: String) {
    MOUNTAIN("Montaña"), FOREST("Bosque"), COAST("Costa"), COUNTRYSIDE("Campo")
}
internal enum class ExpeditionDuration(val label: String) {
    DAY("De día"), NIGHT("Con pernoctación")
}
internal enum class ExpeditionWeather(val label: String) {
    MILD("Templado"), WET("Frío o lluvia"), HOT("Calor")
}
internal enum class ExpeditionActivity(val label: String) {
    WALK("Senderismo"), OBSERVE("Observación de naturaleza")
}
internal data class ExpeditionPlan(val name: String, val equipment: List<String>, val topics: Set<String>, val checks: List<String>)

internal fun expeditionPlan(
    terrain: ExpeditionTerrain, duration: ExpeditionDuration, weather: ExpeditionWeather, activity: ExpeditionActivity
): ExpeditionPlan {
    val templates = buildList {
        add("day")
        if (duration == ExpeditionDuration.NIGHT) add("overnight")
        if (weather == ExpeditionWeather.WET) add("wet")
        if (terrain == ExpeditionTerrain.COAST) add("coast")
        if (activity == ExpeditionActivity.OBSERVE) add("observe")
    }
    val equipment = gearTemplates.filter { it.id in templates }.flatMap { it.materials } +
        if (weather == ExpeditionWeather.HOT) listOf("Gorra", "Gafas de sol", "Protección solar") else emptyList()
    val topics = buildSet {
        addAll(listOf("equipment", "navigation", "weather", "water"))
        if (duration == ExpeditionDuration.NIGHT || weather == ExpeditionWeather.WET) add("shelter")
        if (terrain == ExpeditionTerrain.COAST) add("environments")
        if (terrain == ExpeditionTerrain.MOUNTAIN) add("mobility")
        if (activity == ExpeditionActivity.OBSERVE) addAll(listOf("plants", "tracking"))
    }
    val checks = buildList {
        add("Consulta el pronóstico, los avisos oficiales, los accesos y las restricciones antes de salir.")
        add("Comparte el itinerario y la hora prevista de regreso con una persona de confianza.")
        add("Ajusta agua, comida, ropa y material a tu ruta, salud, experiencia y condiciones reales.")
        if (duration == ExpeditionDuration.NIGHT) add("Confirma dónde está permitida la pernoctación y prepara una alternativa.")
        if (terrain == ExpeditionTerrain.COAST) add("Consulta mareas y oleaje; evita zonas expuestas o con salidas bloqueadas.")
        if (terrain == ExpeditionTerrain.MOUNTAIN) add("Revisa desnivel, horario de luz y alternativas de regreso.")
        if (weather == ExpeditionWeather.HOT) add("Reconsidera el horario y la salida si hay avisos por calor.")
        if (weather == ExpeditionWeather.WET) add("Revisa el riesgo de tormenta, frío y crecidas antes de decidir salir.")
    }
    return ExpeditionPlan("${terrain.label} · ${duration.label}", missingGearNames(emptyList(), equipment), topics, checks)
}
