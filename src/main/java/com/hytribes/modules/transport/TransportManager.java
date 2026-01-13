package com.hytribes.modules.transport;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.hytribes.modules.combat.CombatManager;

// Hypothetical Hytale API imports
import net.hytale.api.entities.Player;
import net.hytale.api.Server;
import net.hytale.api.world.Location;

public class TransportManager {

    private Map<UUID, Integer> activeTasks = new HashMap<>();
    private CombatManager combatManager;
    private final Server server; // Mock server instance

    public TransportManager(Server server) {
        this.server = server;
    }

    public void setCombatManager(CombatManager combatManager) {
        this.combatManager = combatManager;
    }

    public void requestTeleport(Player player, String destination) {
        // 1. Chequeo de Combate
        if (combatManager != null && combatManager.isInCombat(player)) {
            player.sendUIErrorMessage("⚔️ ¡En Combate! Espera " + combatManager.getTimeLeft(player) + "s.");
            return;
        }

        // Check if already teleporting
        if (activeTasks.containsKey(player.getUUID())) {
             player.sendNotification("⚠️ Ya estás canalizando un teletransporte.");
             return;
        }

        // 2. Iniciar Canalización (Riesgo/Recompensa)
        player.sendTitle("⏳ Canalizando...", "No te muevas por 5s");
        player.playEffect("magic_circle_vfx", player.getLocation()); // Efecto brillante visible para enemigos
        player.playSound("magic.charge");

        Location startLoc = player.getLocation();

        // Tarea asíncrona que espera 5 segundos (100 ticks)
        int taskId = server.getScheduler().scheduleSyncDelayedTask(() -> {
            
            // Verificación Final: ¿Se movió? ¿Murió? (Checking distance squared is faster)
            if (player.getLocation().distance(startLoc) > 0.5 || player.isDead()) {
                player.sendMessage("❌ Teletransporte cancelado por movimiento o daño.");
            } else {
                // teleportService.warp(player, destination); // Conceptual
                player.teleport(destination);
                player.playSound("magic.warp");
            }
            activeTasks.remove(player.getUUID());

        }, 5 * 20); // 5 segundos

        activeTasks.put(player.getUUID(), taskId);
    }

    public void cancelTeleport(Player p) {
        if (activeTasks.containsKey(p.getUUID())) {
            server.getScheduler().cancelTask(activeTasks.get(p.getUUID()));
            activeTasks.remove(p.getUUID());
            p.sendMessage("❌ Canalización interrumpida por daño.");
        }
    }
}
