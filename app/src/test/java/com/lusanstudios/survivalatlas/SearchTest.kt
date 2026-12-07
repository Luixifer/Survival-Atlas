package com.lusanstudios.survivalatlas

import org.junit.Assert.*
import org.junit.Test

class SearchTest {
    @Test fun ignoresCaseAccentsAndWordOrder() {
        assertTrue(matches("  ORIENTACION brujula ", "Brújula para orientación"))
        assertTrue(matches("botiquín", "Inventario del BOTIQUIN"))
        assertFalse(matches("lluvia brújula", "Norte con brújula"))
        assertTrue(matches("", "Todo"))
    }
}
