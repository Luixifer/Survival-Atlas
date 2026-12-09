package com.lusanstudios.survivalatlas

import com.lusanstudios.survivalatlas.core.*
import org.junit.Assert.*
import org.junit.Test

class ExpeditionMathTest {
    @Test fun acceptsDecimalCommaAndRejectsMalformedNumbers() {
        assertEquals(2.5, expeditionNumber("2,5")!!, 0.00001)
        assertEquals(2.5, expeditionNumber(" 2.5 ")!!, 0.00001)
        listOf("", "NaN", "1e3", "-1", "2,3.4", "1 000").forEach { assertNull(expeditionNumber(it)) }
    }

    @Test fun routeIncludesBreaksAndRejectsZeroSpeed() {
        assertEquals(150L, expeditionDurationMinutes(10.0, 5.0, 30.0)!!)
        assertNull(expeditionDurationMinutes(10.0, 0.0, 30.0))
        assertNull(expeditionDurationMinutes(Double.NaN, 5.0, 0.0))
        assertEquals(4.0, expeditionAverageSpeed(10.0, 150.0)!!, 0.00001)
        assertNull(expeditionAverageSpeed(10.0, 0.0))
    }

    @Test fun suppliesMultiplyQuantityAndExplicitMargin() {
        assertEquals(15.0, expeditionSupplies(2, 3.0, 2.0, 25.0)!!, 0.00001)
        assertEquals(12.0, expeditionSupplies(2, 3.0, 2.0, 0.0)!!, 0.00001)
        assertNull(expeditionSupplies(0, 3.0, 2.0, 25.0))
        assertNull(expeditionSupplies(2, 3.0, 2.0, 101.0))
    }
}
