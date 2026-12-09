package com.lusanstudios.survivalatlas

import com.lusanstudios.survivalatlas.data.*
import org.junit.Assert.*
import org.junit.Test

class ExpeditionPlanTest {
    @Test fun combinesTemplatesWithoutDuplicateMaterials() {
        val plan = expeditionPlan(ExpeditionTerrain.COAST, ExpeditionDuration.NIGHT,
            ExpeditionWeather.WET, ExpeditionActivity.OBSERVE)
        assertTrue(plan.equipment.containsAll(listOf("Tienda", "Chaqueta impermeable", "Prismáticos", "Protección solar")))
        assertEquals(plan.equipment.size, plan.equipment.distinct().size)
        assertTrue(plan.topics.containsAll(listOf("shelter", "tracking", "environments")))
        assertTrue(plan.checks.any { it.contains("mareas") })
    }

    @Test fun dayPlanDoesNotAutomaticallyAddCampingEquipment() {
        val plan = expeditionPlan(ExpeditionTerrain.MOUNTAIN, ExpeditionDuration.DAY,
            ExpeditionWeather.HOT, ExpeditionActivity.WALK)
        assertFalse("Tienda" in plan.equipment)
        assertTrue("Mapa de la ruta" in plan.equipment)
        assertTrue("Gorra" in plan.equipment)
        assertTrue("mobility" in plan.topics)
    }
}
