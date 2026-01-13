package net.hytribes.modules.combat;

import net.hytribes.HyTribesPlugin;
import com.hypixel.hytale.api.events.Subscribe;
import com.hypixel.hytale.api.events.player.PlayerCommandEvent;
import com.hypixel.hytale.api.entities.Player;
import com.hypixel.hytale.api.world.Location;

public class TransportManager {
    private final HyTribesPlugin plugin;
    private final CombatManager combat;

    public TransportManager(HyTribesPlugin plugin, CombatManager combat) {
        this.plugin = plugin;
        this.combat = combat;
    }

    @Subscribe
    public void onCommand(PlayerCommandEvent event) {
        if (!event.getCommand().equalsIgnoreCase("home")) return;
        event.setCancelled(true); // Manejamos el comando manualmente

        Player p = event.getPlayer();

        // 1. Check Combate
        if (combat.isInCombat(p)) {
            p.sendMessage("❌ ¡Estás en combate! No puedes huir.");
            return;
        }

        // 2. Iniciar Canalización
        p.sendMessage("⏳ Canalizando teletransporte... No te muevas.");
        Location startLoc = p.getLocation();
        int delay = plugin.getCombatConfig().TpChannelTime * 20; // a ticks

        plugin.getServer().getScheduler().runTaskLater(() -> {
            if (p.getLocation().distance(startLoc) > 0.5 || combat.isInCombat(p)) {
                p.sendMessage("❌ Teletransporte cancelado.");
            } else {
                // Aquí iría la lógica real de TP a la base
                p.sendMessage("✨ ¡Teletransportado!");
            }
        }, delay);
    }
}
