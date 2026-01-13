package com.hytribes.modules.sleepers;

import java.util.UUID;
import java.util.Map;
import java.util.HashMap;

// Hypothetical Hytale API imports
import net.hytale.api.events.Subscribe;
import net.hytale.api.events.player.PlayerQuitEvent;
import net.hytale.api.events.player.PlayerJoinEvent;
import net.hytale.api.events.player.PlayerInteractEntityEvent;
import net.hytale.api.entities.Player;
import net.hytale.api.entities.Entity;

public class SleeperManager {

    private final Map<UUID, SleeperEntity> activeSleepers = new HashMap<>();

    // Mock Database or Storage service
    private final DatabaseService database;

    public SleeperManager(DatabaseService database) {
        this.database = database;
    }

    @Subscribe
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player p = event.getPlayer();
        
        // Crear NPC con la skin y el inventario del jugador
        SleeperEntity npc = new SleeperEntity(p);
        npc.setPose(Pose.SLEEPING);
        
        // Si muere el NPC, guardamos que el jugador debe morir al reconectarse
        npc.setOnDeathCallback((killer) -> {
            database.markPlayerAsDead(p.getUUID());
            dropLoot(npc.getInventory());
            activeSleepers.remove(p.getUUID());
        });
        
        // Spawn and track
        // world.spawnEntity(npc, p.getLocation());
        activeSleepers.put(p.getUUID(), npc);
    }
    
    @Subscribe
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player p = event.getPlayer();
        UUID uuid = p.getUUID();

        // 1. Check if they died while offline
        if (database.isMarkedDead(uuid)) {
            p.kill(); // Kill them to reset spawn/inventory
            p.sendMessage("💀 Moriste mientras dormías.");
            database.unmarkDead(uuid);
            return;
        }

        // 2. If they are alive, remove the Sleeper NPC and sync state if needed
        if (activeSleepers.containsKey(uuid)) {
            SleeperEntity sleeper = activeSleepers.get(uuid);
            
            // Sync inventory back from sleeper to player (in case it was modified/robbed but not killed)
            p.setInventory(sleeper.getInventory());
            
            sleeper.despawn();
            activeSleepers.remove(uuid);
        }
    }

    @Subscribe
    public void onPlayerInteractSleeper(PlayerInteractEntityEvent event) {
        if (event.getTarget() instanceof SleeperEntity) {
            SleeperEntity sleeper = (SleeperEntity) event.getTarget();
            // Permitir robar sin matar
            event.getPlayer().openInventory(sleeper.getInventory());
        }
    }
    
    // Stub methods
    private void dropLoot(Object inventory) {}
    
    // Internal Mock Classes
    public interface DatabaseService {
        void markPlayerAsDead(UUID uuid);
        boolean isMarkedDead(UUID uuid);
        void unmarkDead(UUID uuid);
    }
    
    public static class SleeperEntity implements Entity { // extends Entity stub
        private Object inventory;
        public SleeperEntity(Player p) { this.inventory = p.getInventory(); }
        public void setPose(Pose p) {}
        public void setOnDeathCallback(java.util.function.Consumer<Object> callback) {}
        public Object getInventory() { return inventory; }
        public void despawn() {}
    }
    
    public enum Pose { SLEEPING }
}
