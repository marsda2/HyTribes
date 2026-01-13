package com.hytribes.modules.combat;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import com.hytribes.modules.transport.TransportManager;

// Hypothetical Hytale API imports
import net.hytale.api.entities.Player;

public class CombatManager {
    
    // Duration in milliseconds usually better for calculation
    private static final long COMBAT_TAG_DURATION_MS = 30 * 1000; 

    private final Map<UUID, Long> combatTags = new HashMap<>();
    private final TransportManager transportManager;

    public CombatManager(TransportManager transportManager) {
        this.transportManager = transportManager;
    }

    public void onDamage(Player victim, Player attacker) {
        long expireTime = System.currentTimeMillis() + COMBAT_TAG_DURATION_MS;
        
        tagPlayer(victim, expireTime);
        tagPlayer(attacker, expireTime);
        
        // Cancel TP for victim (and attacker if they were casting)
        transportManager.cancelTeleport(victim); 
        transportManager.cancelTeleport(attacker);
        
        // Update HUD for both
        updateHUD(attacker, victim);
    }

    private void tagPlayer(Player player, long expireTime) {
        combatTags.put(player.getUUID(), expireTime);
        player.sendNotification("⚔️ ¡Has entrado en combate! (30s)");
    }

    public boolean isInCombat(Player player) {
        if (!combatTags.containsKey(player.getUUID())) return false;
        
        if (System.currentTimeMillis() > combatTags.get(player.getUUID())) {
            combatTags.remove(player.getUUID());
            player.sendNotification("🛡️ Ya no estás en combate.");
            return false;
        }
        return true;
    }

    public int getTimeLeft(Player player) {
        if (!combatTags.containsKey(player.getUUID())) return 0;
        
        long diff = combatTags.get(player.getUUID()) - System.currentTimeMillis();
        if (diff <= 0) {
            combatTags.remove(player.getUUID());
            return 0;
        }
        return (int) (diff / 1000);
    }

    private void updateHUD(Player attacker, Player victim) {
        // Conceptual: Send packets/UI updates to show combat timer
        // attacker.sendUI("combat_timer", getTimeLeft(attacker));
        // victim.sendUI("combat_timer", getTimeLeft(victim));
    }
}
