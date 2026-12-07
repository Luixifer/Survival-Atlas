package com.lusanstudios.survivalatlas.feature

import com.lusanstudios.survivalatlas.R

internal val Panorama = R.drawable.premium_panorama

private val covers = mapOf(
    "fire" to R.drawable.premium_fire,
    "water" to R.drawable.premium_water,
    "knots" to R.drawable.premium_knots,
    "shelter" to R.drawable.premium_shelter,
    "navigation" to R.drawable.premium_navigation,
    "plants" to R.drawable.premium_plants,
    "tracking" to R.drawable.premium_tracking,
    "fishing" to R.drawable.premium_fishing,
    "bushcraft" to R.drawable.premium_bushcraft,
    "rescue" to R.drawable.premium_rescue,
    "first_aid" to R.drawable.premium_first_aid,
    "weather" to R.drawable.premium_weather,
    "equipment" to R.drawable.premium_equipment,
    "mobility" to R.drawable.premium_mobility,
    "environments" to R.drawable.premium_environments,
    "home" to R.drawable.premium_home,
)

internal fun categoryArt(id: String): Int = covers.getValue(id)
