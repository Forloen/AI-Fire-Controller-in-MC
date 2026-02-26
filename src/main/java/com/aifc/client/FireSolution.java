package com.aifc.client;

/**
 * Generic solution consumed by cannons/CIWS aiming logic.
 */
public record FireSolution(
        Vector3 horizontalDirection,
        double elevationRad,
        double timeToHitSeconds,
        double effectiveVelocity,
        double dragCoefficient,
        double gravityBias
) {
}
