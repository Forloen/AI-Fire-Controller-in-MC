package com.aifc.client;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Ballistics model with online learning for drag and gravity correction.
 */
public final class BallisticModel {
    private static final double GRAVITY = 9.81;

    private final Deque<BallisticShotRecord> shotHistory = new ArrayDeque<>();
    private final int maxHistory;

    private double dragCoefficient;
    private double gravityBias;
    private double learningRate;

    public BallisticModel(double dragCoefficient, double learningRate, int maxHistory) {
        this.dragCoefficient = dragCoefficient;
        this.learningRate = learningRate;
        this.maxHistory = maxHistory;
        this.gravityBias = 0.0;
    }

    public FireSolution solve(Vector3 shooterPos, Vector3 targetPos, double muzzleVelocity) {
        Vector3 delta = targetPos.subtract(shooterPos);
        double horizontalDistance = Math.sqrt(delta.x() * delta.x() + delta.z() * delta.z());
        double height = delta.y();

        double effectiveV = muzzleVelocity * Math.max(0.3, 1.0 - dragCoefficient);
        double angle = solveLaunchAngle(horizontalDistance, height, effectiveV, GRAVITY + gravityBias);
        double time = horizontalDistance / Math.max(1e-5, effectiveV * Math.cos(angle));
        Vector3 direction = new Vector3(delta.x(), 0, delta.z()).normalize();

        return new FireSolution(
                direction,
                angle,
                time,
                effectiveV,
                dragCoefficient,
                gravityBias
        );
    }

    public void learn(BallisticShotRecord shotRecord) {
        if (shotHistory.size() >= maxHistory) {
            shotHistory.removeFirst();
        }
        shotHistory.addLast(shotRecord);

        double dropError = shotRecord.measuredDrop() - shotRecord.expectedDrop();
        dragCoefficient = clamp(dragCoefficient + learningRate * dropError * 0.002, 0.0, 0.75);
        gravityBias = clamp(gravityBias + learningRate * dropError * 0.03, -4.0, 4.0);

        if (shotHistory.size() >= 10) {
            // mild annealing for stability over long battles
            learningRate = Math.max(0.005, learningRate * 0.999);
        }
    }

    public double dragCoefficient() {
        return dragCoefficient;
    }

    public double gravityBias() {
        return gravityBias;
    }

    private static double solveLaunchAngle(double distance, double height, double speed, double gravity) {
        double v2 = speed * speed;
        double under = v2 * v2 - gravity * (gravity * distance * distance + 2 * height * v2);
        if (under <= 0) {
            return Math.toRadians(45);
        }
        double sqrt = Math.sqrt(under);
        return Math.atan((v2 - sqrt) / (gravity * distance + 1e-9));
    }

    private static double clamp(double val, double min, double max) {
        return Math.max(min, Math.min(max, val));
    }
}
