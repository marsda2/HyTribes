package net.hytribes.modules.combat;

import net.hytribes.HyTribesPlugin;
import com.hypixel.hytale.api.events.Subscribe;
import com.hypixel.hytale.api.events.entity.EntityDamageByEntityEvent;
import com.hypixel.hytale.api.entities.Player;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CombatManager {
    private final HyTribesPlugin plugin;
    private final Map<UUID, Long> tags = new ConcurrentHashMap<>();

    public CombatManager(HyTribesPlugin plugin) { this.plugin = plugin; }

    @Subscribe
    public void onDamage(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player p1 && event.getDamager() instanceof Player p2) {
            int duration = plugin.getCombatConfig().CombatTagDuration;
            tag(p1, duration);
            tag(p2, duration);
        }
    }

    public void tag(Player p, int seconds) {
        tags.put(p.getUniqueId(), System.currentTimeMillis() + (seconds * 1000L));
        p.sendActionBar("⚔️ COMBATE (" + seconds + "s)");
    }

    public boolean isInCombat(Player p) {
        return tags.getOrDefault(p.getUniqueId(), 0L) > System.currentTimeMillis();
    }
}
