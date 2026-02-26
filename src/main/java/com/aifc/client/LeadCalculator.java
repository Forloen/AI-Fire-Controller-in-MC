package com.aifc.client;

/**
 * Computes lead point for moving targets.
 */
public final class LeadCalculator {

    public Vector3 predictIntercept(
            Vector3 shooterPos,
            Vector3 targetPos,
            Vector3 targetVelocity,
            double projectileSpeed,
            double maxTimeSeconds
    ) {
        double t = 0.0;
        for (int i = 0; i < 20; i++) {
            Vector3 predicted = targetPos.add(targetVelocity.multiply(t));
            double distance = predicted.subtract(shooterPos).length();
            double newT = distance / Math.max(1e-5, projectileSpeed);
            if (Math.abs(newT - t) < 1e-3) {
                t = newT;
                break;
            }
            t = Math.min(newT, maxTimeSeconds);
        }
        return targetPos.add(targetVelocity.multiply(t));
    }
}
