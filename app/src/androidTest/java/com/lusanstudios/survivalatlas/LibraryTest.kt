package com.lusanstudios.survivalatlas

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.lusanstudios.survivalatlas.data.AtlasDatabase
import com.lusanstudios.survivalatlas.data.Library
import com.lusanstudios.survivalatlas.data.categories
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryTest {
    @Test fun importIsIdempotentAndPreservesSavedIds() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, AtlasDatabase::class.java).build()
        try {
            val library = Library(context, db)
            library.importCatalog(allowDemo = true)
            val entries = library.entries.first()
            assertTrue(entries.size >= 213)
            listOf("fire_carbon_monoxide_prevention", "fire_no_cook_backup", "fire_wildfire_alert_preparation").forEach { id ->
                val entry = entries.single { it.id == id }
                assertTrue(entry.category == "fire" && entry.demo && entry.sources.size >= 2)
                assertEquals(3, entry.steps.size)
            }
            listOf("knots_sheet_bend_practice", "knots_double_overhand_practice").forEach { id ->
                val entry = entries.single { it.id == id }
                assertTrue(entry.category == "knots" && entry.demo && entry.sources.isNotEmpty())
                assertEquals(3, entry.steps.size)
                assertTrue(entry.steps.any { it.asset?.startsWith("diagram_") == true && !it.alt.isNullOrBlank() })
            }
            val shelterIds = listOf("shelter_camp_permission_and_facilities", "shelter_sleep_system_inventory",
                "shelter_severe_weather_exit_plan")
            shelterIds.forEach { id ->
                val entry = entries.single { it.id == id }
                assertTrue(entry.category == "shelter" && entry.demo && entry.sources.isNotEmpty())
                assertEquals(3, entry.steps.size)
                val expectedAsset = when (id) {
                    "shelter_camp_permission_and_facilities" -> "diagram_camp_service_inventory"
                    "shelter_sleep_system_inventory" -> "diagram_sleep_compatibility"
                    else -> "diagram_camp_alternative_plan"
                }
                val visual = entry.steps[1]
                assertEquals(expectedAsset, visual.asset)
                assertTrue(!visual.alt.isNullOrBlank())
                assertTrue(context.resources.getIdentifier(expectedAsset, "drawable", context.packageName) != 0)
            }
            assertTrue(entries.any { it.id == "fishing_bank_habitat" && it.demo && it.steps.any { step -> step.asset == "diagram_fishing_bank_profile" } })
            assertTrue(entries.any { it.id == "fishing_float_basics" && it.demo && it.steps.any { step -> step.asset == "diagram_fishing_float_basics" } })
            assertTrue(entries.any { it.id == "fishing_artificial_lures" && it.demo })
            assertTrue(entries.any { it.id == "fishing_water_pollution" && it.demo })
            assertTrue(entries.any { it.id == "fishing_ice_safety" && it.demo })
            assertTrue(entries.any { it.id == "fishing_catch_food_handling" && it.demo })
            assertTrue(entries.any { it.id == "tracking_sick_dead_birds" && it.category == "tracking" && it.demo && it.sources.isNotEmpty() })
            assertTrue(entries.any { it.id == "equipment_field_food_separation" && it.demo })
            assertTrue(entries.any { it.id == "equipment_offal_food_safety" && it.demo })
            assertTrue(entries.any { it.id == "equipment_field_cold_chain_loss" && it.demo })
            assertTrue(entries.any { it.id == "shelter_camp_food_wildlife" && it.category == "shelter" && it.demo })
            assertTrue(entries.any { it.id == "weather_cloud_shapes" && it.demo && it.steps.mapNotNull { step -> step.asset }.containsAll(listOf("photo_weather_cirrus", "photo_weather_layer_uncertain", "photo_weather_cumulus", "photo_weather_cumulonimbus")) })
            assertTrue(entries.any { it.id == "weather_thunderstorm_development" && it.demo && it.steps.any { step -> step.asset == "diagram_weather_storm_cycle" } })
            assertTrue(entries.any { it.id == "weather_wind_gusts" && it.demo && it.steps.any { step -> step.asset == "diagram_weather_wind_gust" } })
            assertTrue(entries.any { it.id == "weather_pressure_interpretation" && it.demo && it.steps.any { step -> step.asset == "diagram_weather_pressure_altitude" } })
            assertTrue(entries.any { it.id == "navigation_legend_practice" && it.demo && it.steps.any { step -> step.asset == "diagram_navigation_legend" } })
            assertTrue(entries.any { it.id == "navigation_bearing_practice" && it.demo && it.steps.any { step -> step.asset == "diagram_navigation_bearings" } })
            assertTrue(entries.any { it.id == "navigation_north_reference" && it.demo && it.steps.any { step -> step.asset == "diagram_navigation_north" } })
            assertTrue(entries.any { it.id == "navigation_offline_route_sheet" && it.demo && it.sources.isNotEmpty() })
            assertTrue(entries.any { it.id == "fishing_gear_biosecurity" && it.demo && it.steps.any { step -> step.asset == "diagram_fishing_clean_gear" } })
            assertTrue(entries.any { it.id == "fishing_bait_disposal" && it.demo && it.sources.isNotEmpty() })
            assertTrue(entries.any { it.id == "fishing_license_permit" && it.demo && it.steps.any { step -> step.asset == "diagram_fishing_documents" } })
            assertTrue(entries.any { it.id == "fire_extinguish_authorized" && it.demo && it.steps.any { step -> step.asset == "diagram_ember_check" } })
            assertTrue(entries.any { it.id == "fire_stove_precheck" && it.demo })
            assertTrue(entries.any { it.id == "bushcraft_fabric_patch" && it.demo && it.steps.any { step -> step.asset == "diagram_fabric_patch" } })
            assertTrue(entries.any { it.id == "bushcraft_pad_leak" && it.demo && it.steps.any { step -> step.asset == "diagram_pad_bubbles" } })
            assertTrue(entries.any { it.id == "bushcraft_pack_out" && it.demo })
            assertTrue(entries.any { it.id == "shelter_site_observation" && it.demo && it.steps.any { step -> step.asset == "diagram_campsite_terrain" } })
            assertTrue(entries.any { it.id == "shelter_condensation" && it.demo && it.steps.any { step -> step.asset == "diagram_tent_condensation" } })
            assertTrue(entries.any { it.id == "shelter_ground_insulation" && it.demo && it.steps.any { step -> step.asset == "diagram_sleep_insulation" } })
            assertTrue(entries.any { it.id == "shelter_drying_storage" && it.demo })
            assertTrue(entries.any { it.id == "knots_square_decorative" && it.demo && it.steps.mapNotNull { step -> step.asset } == listOf("diagram_square_cross_a", "diagram_square_cross_b", "diagram_square_alternation") })
            assertTrue(entries.any { it.id == "knots_figure_eight_stop" && it.demo })
            assertTrue(entries.any { it.id == "knots_figure_eight_layout" && it.demo && it.steps.mapNotNull { step -> step.asset } == listOf("diagram_rope_parts", "diagram_eight_layout_a", "diagram_eight_layout_b") })
            assertTrue(entries.any { it.id == "knots_overhand_practice" && it.demo && it.steps.any { step -> step.asset == "diagram_rope_open_loop" } })
            assertTrue(entries.any { it.id == "navigation_contours_practice" && it.demo && it.steps.any { step -> step.asset == "diagram_contour_spacing" } })
            assertTrue(entries.any { it.id == "home_kit_inventory" && it.demo && it.steps.any { step -> step.asset == "diagram_home_inventory" } })
            assertTrue(entries.any { it.id == "tracking_mechanical_hazards" && it.category == "tracking" && it.demo && it.sources.isNotEmpty() })
            assertTrue(entries.any { it.id == "tracking_bird_capture_protection" && it.demo })
            assertTrue(entries.any { it.id == "fishing_line_waste_prevention" && it.category == "fishing" && it.demo })
            assertTrue(entries.any { it.id == "tracking_capture_restrictions" && it.category == "tracking" && it.demo && it.sources.isNotEmpty() })
            assertTrue(entries.any { it.id == "tracking_found_trap" && it.demo })
            assertTrue(entries.any { it.id == "plants_mango_profile" && it.category == "plants" && it.demo })
            assertTrue(entries.any { it.id == "plants_cassava_processing_risk" && it.demo && it.sources.isNotEmpty() })
            assertTrue(entries.any { it.id == "plants_seaweed_food_risk" && it.demo })
            assertTrue(entries.any { it.id == "water_cyanobacteria_bloom" && it.category == "water" && it.demo })
            assertTrue(entries.any { it.id == "plants_mushroom_profiles" && it.category == "plants" && it.demo })
            assertTrue(entries.any { it.id == "plants_cactus_water_myth" && it.demo && it.sources.isNotEmpty() })
            assertTrue(entries.any { it.id == "plants_carob" && it.demo })
            assertTrue(entries.any { it.id == "plants_fungi_amatoxin_alert" && it.demo })
            assertTrue(entries.any { it.id == "plants_foxglove_warning" && it.category == "plants" && it.demo })
            assertTrue(entries.any { it.id == "plants_yew_warning" && it.demo && it.sources.isNotEmpty() })
            assertTrue(entries.any { it.id == "plants_amanita_confusion" && it.demo })
            assertTrue(entries.any { it.id == "first_aid_mushroom_delay" && it.category == "first_aid" && it.demo })
            assertTrue(entries.any { it.id == "plants_chicory" && it.category == "plants" && it.demo })
            assertTrue(entries.any { it.id == "plants_comfrey_warning" && it.demo && it.sources.isNotEmpty() })
            assertTrue(entries.any { it.id == "plants_garlic_confusion" && it.demo })
            assertTrue(entries.any { it.id == "equipment_fruit_preservation" && it.demo })
            assertTrue(entries.any { it.id == "tracking_record_prints" && it.category == "tracking" && it.demo })
            assertTrue(entries.any { it.id == "tracking_mammal_patterns" && it.steps.any { step -> step.asset == "diagram_track_families" } })
            assertTrue(entries.any { it.id == "equipment_wild_game_safety" && it.demo && it.sources.isNotEmpty() })
            assertTrue(entries.any { it.id == "equipment_food_energy" && it.demo })
            assertTrue(entries.any { it.id == "plants_identification_record" && it.steps.any { step -> step.asset == "diagram_leaf_arrangement" } })
            assertTrue(entries.any { it.id == "first_aid_plant_poisoning" && it.demo && it.sources.isNotEmpty() })
            assertTrue(entries.any { it.id == "equipment_mosquito_protection" && it.demo && it.sources.isNotEmpty() })
            assertTrue(entries.any { it.id == "mobility_snow_stranded" && it.demo })
            assertTrue(entries.any { it.id == "water_tropical_exposure" && it.demo })
            assertTrue(entries.any { it.id == "weather_avalanche_planning" && it.demo })
            assertTrue(entries.any { it.id == "mobility_rip_current" && it.steps.any { step -> step.asset == "diagram_rip_current" } })
            assertTrue(entries.any { it.id == "first_aid_heat_warning" && it.demo && it.sources.isNotEmpty() })
            assertTrue(entries.any { it.id == "weather_climate_terrain" && it.demo })
            assertTrue(entries.any { it.id == "equipment_cold_layers" && it.steps.any { step -> step.asset == "diagram_cold_layers" } })
            assertTrue(entries.any { it.id == "first_aid_cold_warning" && it.demo && it.sources.isNotEmpty() })
            assertTrue(entries.any { it.id == "mobility_vehicle_submersion" && it.demo && it.sources.isNotEmpty() })
            assertTrue(entries.any { it.id == "mobility_flood_vehicle" && it.demo })
            assertTrue(entries.any { it.id == "rescue_group_support" && it.demo })
            assertTrue(entries.any { it.id == "water_treatment_basics" && it.demo && it.sources.isNotEmpty() })
            assertTrue(entries.any { it.id == "navigation_field_log" && it.demo })
            assertTrue(entries.any { it.id == "equipment_pocket_backup" && it.sources.isNotEmpty() })
            assertTrue(entries.any { it.id == "first_aid_pack_review" && it.demo })
            assertTrue(entries.any { it.id == "bushcraft_repair_kit" && it.demo })
            assertEquals(categories.map { it.id }.toSet(), entries.map { it.category }.toSet())
            assertTrue(entries.all { it.demo })
            val id = entries.first().id
            library.toggleFavorite(id)
            library.importCatalog(allowDemo = true)
            assertEquals(entries, library.entries.first())
            assertEquals(setOf(id), library.favorites.first())
            library.toggleFavorite(id)
            assertTrue(library.favorites.first().isEmpty())
        } finally {
            db.close()
        }
    }
}
