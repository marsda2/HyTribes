package com.hytribes.modules.weights;

import java.util.Map;
import com.google.gson.JsonObject; // Assuming GSON usage

// Hypothetical Hytale API imports
import net.hytale.api.entities.Player;
import net.hytale.api.inventory.ItemStack;
import net.hytale.api.inventory.Inventory;

public class WeightManager {

    private static final double MAX_WEIGHT = 100.0; // Base max weight
    private Map<String, Double> itemWeights; // Loaded from config/weights/items.json

    public WeightManager() {
        loadConfig();
    }

    private void loadConfig() {
        // Conceptual: Load JSON config
        // itemWeights = ConfigLoader.load("config/weights/items.json");
    }

    /**
     * Should be called on InventoryChangeEvent or EquipmentChangeEvent, not on every tick.
     */
    public void recalculateWeight(Player player) {
        double totalWeight = 0.0;
        
        // Calcular reducción por mochila
        double backpackMod = getBackpackModifier(player); // 0.2 o 0.5

        for (ItemStack item : player.getInventory()) {
            if (item == null) continue;

            double w = getItemWeight(item.getType());
            
            // La mochila solo reduce peso de recursos, no de armaduras
            if (isResource(item)) {
                w = w * (1.0 - backpackMod);
            }
            totalWeight += (w * item.getAmount());
        }

        updatePlayerMovement(player, totalWeight);
    }
    
    public double getPlayerCurrentWeight(Player player) {
        // In a real implementation, we might cache this value and only update when inventory changes
        // For now, we recalculate or return a stored attribute
        return 0.0; // Placeholder
    }

    private double getBackpackModifier(Player player) {
        // Logic to check if player has a backpack equipped
        // return player.getEquipment().getBackpack() != null ? 0.2 : 0.0;
        return 0.0; 
    }

    private double getItemWeight(String itemType) {
        return itemWeights.getOrDefault(itemType, 0.1); // Default light weight
    }

    private boolean isResource(ItemStack item) {
        // Logic to determine if item is a raw resource (ore, stone, wood)
        return !item.getType().contains("sword") && !item.getType().contains("armor");
    }

    private void updatePlayerMovement(Player player, double totalWeight) {
        // Penalización de movimiento
        if (totalWeight > MAX_WEIGHT) {
            player.setAttribute("movement_speed", 0.3); // Casi inmóvil
            player.sendActionBar("⚠️ SOBRECARGADO");
        } else {
             player.setAttribute("movement_speed", 1.0); // Normal
        }
    }
}
