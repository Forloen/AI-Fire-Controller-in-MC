package com.aifc.client;

import java.util.ArrayList;
import java.util.List;

/**
 * Solves synchronized salvo timing for multiple batteries.
 */
public final class MultiBatterySynchronizer {

    public List<SalvoCommand> synchronize(List<BatteryState> batteries, double commonImpactTime) {
        List<SalvoCommand> commands = new ArrayList<>();
        for (BatteryState battery : batteries) {
            double fireAt = commonImpactTime - battery.projectileFlightTime();
            commands.add(new SalvoCommand(battery.id(), fireAt, battery.aimYaw(), battery.aimPitch()));
        }
        return commands;
    }
}
