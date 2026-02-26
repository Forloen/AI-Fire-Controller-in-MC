package com.aifc.client;

public record SalvoCommand(
        String batteryId,
        double fireAtWorldSeconds,
        float yaw,
        float pitch
) {
}
