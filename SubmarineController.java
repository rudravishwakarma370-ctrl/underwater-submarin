package com.example.submarinemod;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.joml.Vector3d;
import org.valkyrienskies.core.api.ships.ServerShip;
import java.util.HashMap;
import java.util.Map;

public class SubmarineController {
    // Har submarine ka target Y-level (depth) store karne ke liye
    private static final Map<Long, Boolean> isDivingMap = new HashMap<>();

    public static void registerSubmarine(ServerShip ship) {
        isDivingMap.put(ship.getId(), false);
        // Buoyancy factor adjust karna taaki submarine neutral float kare
        ship.setBuoyantFactor(1.0); 
    }

    public static void toggleDiveMode(ServerShip ship, PlayerEntity player) {
        boolean currentlyDiving = isDivingMap.getOrDefault(ship.getId(), false);
        boolean newState = !currentlyDiving;
        isDivingMap.put(ship.getId(), newState);

        if (newState) {
            // Ballast tanks mein paani bharna -> Submarine neeche jayegi
            ship.setBuoyantFactor(0.85);
            player.sendMessage(Text.literal("§9Ballast Tanks Filled: Diving Down..."), true);
        } else {
            // Ballast tanks khali karna -> Submarine upar aayegi
            ship.setBuoyantFactor(1.15);
            player.sendMessage(Text.literal("§eBallast Tanks Emptied: Surfacing..."), true);
        }
    }

    public static void applyThrust(ServerShip ship, Vector3d direction) {
        // Horizontal movement force lagana
        Vector3d force = new Vector3d(direction.x, 0, direction.z).normalize().mul(500000.0);
        ship.applyInvariantForce(force);
    }
}
