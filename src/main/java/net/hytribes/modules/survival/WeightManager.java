package net.hytribes.modules.survival;

import net.hytribes.HyTribesPlugin;
import com.hypixel.hytale.api.events.Subscribe;
import com.hypixel.hytale.api.events.inventory.InventoryClickEvent;
import com.hypixel.hytale.api.entities.Player;
import com.hypixel.hytale.api.inventory.Inventory;
import com.hypixel.hytale.api.inventory.ItemStack;

public class WeightManager {
    private final HyTribesPlugin plugin;

    public WeightManager(HyTribesPlugin plugin) { this.plugin = plugin; }

    @Subscribe
    public void onInvClick(InventoryClickEvent event) {
        plugin.getServer().getScheduler().runTaskLater(() -> recalculate(event.getPlayer()), 1);
    }

    public void recalculate(Player p) {
        double weight = calculateWeight(p.getInventory());
        double max = plugin.getWeightConfig().MaxCarryWeight;

        p.sendActionBar("⚖ Peso: " + String.format("%.1f", weight) + "/" + max);

        if (weight > max) {
            p.setAttribute("movement_speed", 0.3); // Lento
        } else {
            p.setAttribute("movement_speed", 1.0); // Normal
        }
    }
    
    // Método público para usar en Monturas
    public double calculateWeight(Inventory inv) {
        double total = 0;
        var weights = plugin.getWeightConfig().ItemWeights;
        for (ItemStack item : inv.getContents()) {
            if (item == null) continue;
            total += weights.getOrDefault(item.getType().getName(), 0.1) * item.getAmount();
        }
        return total;
    }
    
    public double getPlayerCurrentWeight(Player p) {
        return calculateWeight(p.getInventory());
    }
}
