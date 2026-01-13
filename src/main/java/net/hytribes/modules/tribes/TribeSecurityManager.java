package net.hytribes.modules.tribes;

import net.hytribes.HyTribesPlugin;
import com.hypixel.hytale.api.events.Subscribe;
import com.hypixel.hytale.api.events.player.PlayerInteractEvent;

public class TribeSecurityManager {
    private final HyTribesPlugin plugin;

    public TribeSecurityManager(HyTribesPlugin plugin) { this.plugin = plugin; }

    @Subscribe
    public void onInteract(PlayerInteractEvent event) {
        if (event.getTargetBlock() == null) return;
        String blockName = event.getTargetBlock().getType().getName();

        // Filtro simple: solo bloquear cofres y puertas
        if (!blockName.contains("chest") && !blockName.contains("door")) return;

        // Aquí iría la lógica de verificar si el bloque pertenece a una tribu
        // Como ejemplo, bloqueamos todo si no tiene tribu
        var pData = plugin.tribeData.getPlayer(event.getPlayer().getUniqueId());
        
        if (pData == null) {
            event.getPlayer().sendMessage("🔒 No perteneces a ninguna tribu.");
            event.setCancelled(true);
        }
    }
}
