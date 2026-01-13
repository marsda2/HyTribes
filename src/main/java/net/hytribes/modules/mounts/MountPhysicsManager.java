package net.hytribes.modules.mounts;

import net.hytribes.HyTribesPlugin;
import com.hypixel.hytale.api.entities.MountEntity; // Placeholder API
import com.hypixel.hytale.api.entities.Player;

public class MountPhysicsManager {
    private final HyTribesPlugin plugin;

    public MountPhysicsManager(HyTribesPlugin plugin) {
        this.plugin = plugin;
        // Check de físicas cada 5 ticks
        plugin.getServer().getScheduler().scheduleSyncRepeatingTask(this::tickPhysics, 0, 5);
    }

    private void tickPhysics() {
        for (Player p : plugin.getServer().getOnlinePlayers()) {
            if (p.getVehicle() instanceof MountEntity mount) {
                applyPhysics(mount, p);
            }
        }
    }

    private void applyPhysics(MountEntity mount, Player rider) {
        double maxLoad = plugin.getMountConfig().MountCapacities.getOrDefault(mount.getType().getName(), 100.0);
        
        // Peso Jinete (80kg base + su inventario)
        double riderLoad = 80.0 + plugin.weightManager.getPlayerCurrentWeight(rider);
        
        // Peso Carga Montura (Si tiene inventario)
        double cargoLoad = 0.0;
        if (mount.getInventory() != null) {
            cargoLoad = plugin.weightManager.calculateWeight(mount.getInventory());
        }

        if ((riderLoad + cargoLoad) > maxLoad) {
            // Lógica de "Planeo Forzoso"
            if (!mount.isOnGround()) {
                 // Gravedad extra hacia abajo
                 var velocity = mount.getVelocity();
                 mount.setVelocity(velocity.add(0, -0.2, 0));
            }
            mount.setCanFly(false);
        } else {
            // Restaurar vuelo si es voladora
            if (mount.getType().getName().contains("pteranodon")) {
                mount.setCanFly(true);
            }
        }
    }
}
