package com.aifc.client;

public record BatteryState(
        String id,
        double projectileFlightTime,
        float aimYaw,
        float aimPitch
) {
}
