package com.h9smartdrive.app.data.vehicle

import kotlin.math.abs

internal data class GwmCompassCandidate(
    val signal: String,
    val raw: String?,
)

internal data class GwmCompassResult(
    val degrees: Float?,
    val signal: String?,
    val reason: String,
)

/**
 * Selects the vehicle-fixed GWM heading and ignores the placeholder zero returned by unsupported
 * adapter keys. GPS/navigation bearing is deliberately not used because it stops with the car.
 */
internal class GwmCompassResolver {
    private var trustedSignal: String? = null
    private var trustedDegrees: Float? = null

    fun resolve(candidates: List<GwmCompassCandidate>): GwmCompassResult {
        val decoded = candidates.mapNotNull { candidate ->
            GwmValueDecoder.compassDegrees(candidate.raw)?.let { candidate to normalize(it) }
        }
        val explicitNorth = decoded.firstOrNull { (candidate, degrees) ->
            degrees == 0f && candidate.raw.isExplicitNorth()
        }
        if (explicitNorth != null) return trust(explicitNorth.first, 0f, "explicit-north")

        val previousSignal = trustedSignal
        val previousDegrees = trustedDegrees
        val previousCandidate = decoded.firstOrNull { it.first.signal == previousSignal }
        if (previousCandidate != null) {
            val current = previousCandidate.second
            if (current != 0f || previousDegrees == null || circularDistance(previousDegrees, current) <= NORTH_TRANSITION_DEGREES) {
                return trust(previousCandidate.first, current, "trusted-signal")
            }
        }

        val nonZero = decoded.firstOrNull { it.second != 0f }
        if (nonZero != null) return trust(nonZero.first, nonZero.second, "fixed-signal")

        return if (previousDegrees != null) {
            GwmCompassResult(previousDegrees, previousSignal, "ignored-placeholder-zero")
        } else {
            GwmCompassResult(null, null, "no-trusted-heading")
        }
    }

    private fun trust(candidate: GwmCompassCandidate, degrees: Float, reason: String): GwmCompassResult {
        trustedSignal = candidate.signal
        trustedDegrees = degrees
        return GwmCompassResult(degrees, candidate.signal, reason)
    }

    private fun String?.isExplicitNorth(): Boolean {
        val normalized = this?.trim()?.uppercase().orEmpty()
        return normalized == "N" || normalized.contains("NORTH") || normalized.contains("شمال")
    }

    private fun normalize(value: Float): Float = ((value % 360f) + 360f) % 360f

    private fun circularDistance(left: Float, right: Float): Float =
        abs(((right - left + 540f) % 360f) - 180f)

    private companion object {
        const val NORTH_TRANSITION_DEGREES = 15f
    }
}
