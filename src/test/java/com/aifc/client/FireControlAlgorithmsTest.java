package com.aifc.client;

import java.util.List;

public final class FireControlAlgorithmsTest {
    public static void main(String[] args) {
        testLeadPrediction();
        testBallisticLearning();
        testSalvoSync();
        testCiwsTracker();
        System.out.println("All fire-control checks passed.");
    }

    private static void testLeadPrediction() {
        LeadCalculator calculator = new LeadCalculator();
        Vector3 intercept = calculator.predictIntercept(
                new Vector3(0, 0, 0),
                new Vector3(100, 0, 0),
                new Vector3(5, 0, 0),
                50,
                20
        );
        assert intercept.x() > 100 : "intercept point should lead target";
    }

    private static void testBallisticLearning() {
        BallisticModel model = new BallisticModel(0.1, 0.05, 50);
        double before = model.dragCoefficient();
        model.learn(new BallisticShotRecord(2.0, 120, before, 6.5, 4.0));
        assert model.dragCoefficient() > before : "drag coefficient should increase when drop exceeds expected";
    }

    private static void testSalvoSync() {
        MultiBatterySynchronizer synchronizer = new MultiBatterySynchronizer();
        List<SalvoCommand> commands = synchronizer.synchronize(List.of(
                new BatteryState("A", 8.0, 10f, 20f),
                new BatteryState("B", 12.0, 12f, 18f)
        ), 100.0);
        assert Math.abs(commands.get(0).fireAtWorldSeconds() - 92.0) < 1e-6;
        assert Math.abs(commands.get(1).fireAtWorldSeconds() - 88.0) < 1e-6;
    }

    private static void testCiwsTracker() {
        CIWSTracker tracker = new CIWSTracker(2.0, 0.1, 0.3);
        TurretCommand next = tracker.update(0f, 0f, 15f, -5f, 0.05);
        assert next.yaw() > 0f;
        assert next.pitch() < 0f;
    }
}
