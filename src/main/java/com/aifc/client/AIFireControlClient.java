package com.aifc.client;

import java.util.List;

/**
 * Client-side orchestrator intended to be called each tick.
 */
public final class AIFireControlClient {
    private final BallisticModel ballisticModel;
    private final LeadCalculator leadCalculator;
    private final MultiBatterySynchronizer synchronizer;
    private final CIWSTracker ciwsTracker;
    private final CBCRadarClient radarClient;

    public AIFireControlClient(CBCRadarClient radarClient) {
        this.ballisticModel = new BallisticModel(0.08, 0.03, 200);
        this.leadCalculator = new LeadCalculator();
        this.synchronizer = new MultiBatterySynchronizer();
        this.ciwsTracker = new CIWSTracker(2.5, 0.2, 0.8);
        this.radarClient = radarClient;
    }

    public FireSolution lockAndSolve(String targetId, Vector3 shooterPos, double muzzleVelocity) {
        CBCRadarClient.RadarLockResult lockResult = radarClient.requestLock(targetId);
        if (!lockResult.locked()) {
            throw new IllegalStateException("Radar lock failed for target " + targetId);
        }

        Vector3 leadPoint = leadCalculator.predictIntercept(
                shooterPos,
                lockResult.position(),
                lockResult.velocity(),
                muzzleVelocity,
                30.0
        );
        return ballisticModel.solve(shooterPos, leadPoint, muzzleVelocity);
    }

    public List<SalvoCommand> planSynchronizedSalvo(List<BatteryState> batteries, double impactWorldTime) {
        return synchronizer.synchronize(batteries, impactWorldTime);
    }

    public TurretCommand trackCiws(float yaw, float pitch, float desiredYaw, float desiredPitch, double dt) {
        return ciwsTracker.update(yaw, pitch, desiredYaw, desiredPitch, dt);
    }

    public void learnFromShot(BallisticShotRecord shotRecord) {
        ballisticModel.learn(shotRecord);
    }
}
