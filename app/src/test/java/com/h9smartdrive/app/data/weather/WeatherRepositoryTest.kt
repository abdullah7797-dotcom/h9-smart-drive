package com.h9smartdrive.app.data.weather

import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherRepositoryTest {
    @Test
    fun `maps WMO codes to the correct visual condition`() {
        assertEquals(WeatherKind.CLEAR, weatherKindForCode(0))
        assertEquals(WeatherKind.PARTLY_CLOUDY, weatherKindForCode(2))
        assertEquals(WeatherKind.FOG, weatherKindForCode(45))
        assertEquals(WeatherKind.RAIN, weatherKindForCode(82))
        assertEquals(WeatherKind.SNOW, weatherKindForCode(86))
        assertEquals(WeatherKind.THUNDERSTORM, weatherKindForCode(99))
        assertEquals(WeatherKind.UNKNOWN, weatherKindForCode(999))
    }
}
