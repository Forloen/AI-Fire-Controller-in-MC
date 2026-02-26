package com.aifc.client;

/**
 * Shot telemetry used for self-learning correction.
 */
public record BallisticShotRecord(
        double flightTimeSeconds,
        double muzzleVelocity,
        double estimatedDrag,
        double measuredDrop,
        double expectedDrop
) {
}
