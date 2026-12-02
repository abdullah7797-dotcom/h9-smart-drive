package com.h9smartdrive.app.data.vehicle

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GwmCompassResolverTest {
    @Test
    fun ignoresPlaceholderZeroWhenARealFixedHeadingExists() {
        val result = GwmCompassResolver().resolve(
            listOf(candidate("unsupported", "0"), candidate("offroad", "322")),
        )
        assertEquals(322f, result.degrees)
        assertEquals("offroad", result.signal)
    }

    @Test
    fun keepsTrustedHeadingWhenAdapterFallsBackToZeros() {
        val resolver = GwmCompassResolver()
        resolver.resolve(listOf(candidate("offroad", "322")))
        val result = resolver.resolve(listOf(candidate("offroad", "0"), candidate("basic", "0")))
        assertEquals(322f, result.degrees)
        assertEquals("ignored-placeholder-zero", result.reason)
    }

    @Test
    fun acceptsExplicitNorthAndNaturalNorthTransition() {
        val resolver = GwmCompassResolver()
        assertEquals(0f, resolver.resolve(listOf(candidate("offroad", "NORTH"))).degrees)
        resolver.resolve(listOf(candidate("offroad", "359")))
        assertEquals(0f, resolver.resolve(listOf(candidate("offroad", "0"))).degrees)
    }

    @Test
    fun reportsUnavailableWhenOnlyUntrustedNumericZerosExist() {
        val result = GwmCompassResolver().resolve(listOf(candidate("unsupported", "0")))
        assertNull(result.degrees)
    }

    private fun candidate(signal: String, raw: String) = GwmCompassCandidate(signal, raw)
}
