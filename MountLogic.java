package com.hytribes.modules.mounts;

import com.hytribes.modules.weights.WeightManager;

// Hypothetical Hytale API imports
import net.hytale.api.entities.Entity;
import net.hytale.api.entities.Player;

public class MountLogic {

    private final WeightManager weightManager;

    public MountLogic(WeightManager weightManager) {
        this.weightManager = weightManager;
    }

    public void updatePhysics(MountEntity mount) {
        double cargoWeight = calculateInventoryWeight(mount.getInventory());
        double riderWeight = 0.0;

        if (mount.hasRider()) {
            Player rider = mount.getRider();
            // Sumamos: Peso del Jugador (80kg base) + Peso de SU armadura/inventario
            riderWeight = 80.0 + weightManager.getPlayerCurrentWeight(rider);
        }

        double totalLoad = cargoWeight + riderWeight;

        // Lógica Aérea Crítica
        if (mount.isFlyingType()) {
            if (totalLoad > mount.getMaxLoad()) {
                mount.setCanFly(false); // Demasiado pesado para despegar
                mount.playAnimation("struggle_flap");
                
                // If already flying, force land/glide down
                if (!mount.isOnGround()) {
                    mount.applyForce(0, -1.0, 0); // Gravity assist
                }
            } else {
                mount.setCanFly(true);
            }
        }
        
        // Ground movement penalty?
        if (totalLoad > mount.getMaxLoad() * 1.5) {
             mount.setMovementSpeed(0.2); // Very slow
        }
    }

    private double calculateInventoryWeight(Object inventory) {
        // Iterate mount inventory and sum weights
        return 0.0; // Placeholder
    }

    // Mock Mount Entity
    public interface MountEntity extends Entity {
        Object getInventory();
        boolean hasRider();
        Player getRider();
        boolean isFlyingType();
        double getMaxLoad();
        void setCanFly(boolean canFly);
        void playAnimation(String name);
        void setMovementSpeed(double speed);
        boolean isOnGround();
        void applyForce(double x, double y, double z);
    }
}
