package net.hytribes.modules.survival;

import net.hytribes.HyTribesPlugin;
import com.hypixel.hytale.api.events.Subscribe;
import com.hypixel.hytale.api.events.player.PlayerJoinEvent;
import com.hypixel.hytale.api.events.player.PlayerQuitEvent;
import com.hypixel.hytale.api.entities.Npc;
import com.hypixel.hytale.api.entities.Player;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SleeperManager {
    private final HyTribesPlugin plugin;
    // Mapa temporal Runtime de UUID Jugador -> UUID Entity NPC
    private final Map<UUID, Npc> activeSleepers = new ConcurrentHashMap<>();

    public SleeperManager(HyTribesPlugin plugin) { this.plugin = plugin; }

    @Subscribe
    public void onQuit(PlayerQuitEvent event) {
        Player p = event.getPlayer();
        
        // Crear NPC
        // Nota: API hipotética, usar NpcFactory real cuando salga
        /* Npc sleeper = Npc.create(p.getLocation());
        sleeper.setModel(p.getModel());
        sleeper.setInventory(p.getInventory()); // Copia items
        sleeper.spawn();
        
        activeSleepers.put(p.getUniqueId(), sleeper);
        */
        plugin.getLogger().info("Sleeper generado para: " + p.getName());
    }

    @Subscribe
    public void onJoin(PlayerJoinEvent event) {
        UUID pid = event.getPlayer().getUniqueId();
        
        if (activeSleepers.containsKey(pid)) {
            Npc sleeper = activeSleepers.remove(pid);
            if (sleeper != null && !sleeper.isDead()) {
                // Sincronizar posición y vida
                event.getPlayer().teleport(sleeper.getLocation());
                // sleeper.remove();
                event.getPlayer().sendMessage("ℹ️ Has despertado.");
            } else {
                // Si el NPC murió...
                event.getPlayer().setHealth(0);
                event.getPlayer().sendMessage("☠️ Te mataron mientras dormías.");
            }
        }
    }
}
