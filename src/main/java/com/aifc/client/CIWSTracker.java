package com.aifc.client;

/**
 * Lightweight PID tracker for CIWS auto-track.
 */
public final class CIWSTracker {
    private final PidController yawPid;
    private final PidController pitchPid;

    public CIWSTracker(double kp, double ki, double kd) {
        this.yawPid = new PidController(kp, ki, kd);
        this.pitchPid = new PidController(kp, ki, kd);
    }

    public TurretCommand update(float currentYaw, float currentPitch, float desiredYaw, float desiredPitch, double dt) {
        double yawRate = yawPid.update(desiredYaw - currentYaw, dt);
        double pitchRate = pitchPid.update(desiredPitch - currentPitch, dt);
        return new TurretCommand((float) (currentYaw + yawRate * dt), (float) (currentPitch + pitchRate * dt));
    }

    private static final class PidController {
        private final double kp;
        private final double ki;
        private final double kd;
        private double integral;
        private double previousError;

        private PidController(double kp, double ki, double kd) {
            this.kp = kp;
            this.ki = ki;
            this.kd = kd;
        }

        private double update(double error, double dt) {
            integral += error * dt;
            double derivative = (error - previousError) / Math.max(1e-5, dt);
            previousError = error;
            return kp * error + ki * integral + kd * derivative;
        }
    }
}
