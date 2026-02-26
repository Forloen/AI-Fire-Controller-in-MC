package com.aifc.client;

/**
 * Adapter used to integrate with CBC radar data (if present).
 */
public interface CBCRadarClient {
    RadarLockResult requestLock(String targetId);

    record RadarLockResult(boolean locked, Vector3 position, Vector3 velocity, long timestampMillis) {
    }
}
