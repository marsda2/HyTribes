package net.hytribes;

import com.hypixel.hytale.api.plugin.JavaPlugin;
import com.hypixel.hytale.api.plugin.JavaPluginInit;
import com.hypixel.hytale.api.config.Config;
import net.hytribes.config.*;
import net.hytribes.modules.tribes.TribeDataManager;
import net.hytribes.modules.tribes.TribeSecurityManager;
import net.hytribes.modules.combat.CombatManager;
import net.hytribes.modules.combat.TransportManager;
import net.hytribes.modules.survival.WeightManager;
import net.hytribes.modules.survival.SleeperManager;
import net.hytribes.modules.mounts.MountPhysicsManager;
import javax.annotation.Nonnull;

public class HyTribesPlugin extends JavaPlugin {

    // Configs
    private Config<CombatConfig> combatConfig;
    private Config<WeightConfig> weightConfig;
    private Config<TribeConfig> tribeConfig;
    private Config<MountConfig> mountConfig;

    // Managers
    public TribeDataManager tribeData; // Público para acceso fácil
    public WeightManager weightManager;

    public HyTribesPlugin(@Nonnull JavaPluginInit init) {
        super(init);
        // 1. Cargar Configs (Codecs)
        this.combatConfig = this.withConfig("CombatConfig", CombatConfig.CODEC);
        this.weightConfig = this.withConfig("WeightConfig", WeightConfig.CODEC);
        this.tribeConfig = this.withConfig("TribeConfig", TribeConfig.CODEC);
        this.mountConfig = this.withConfig("MountConfig", MountConfig.CODEC);
    }

    @Override
    public void onEnable() {
        getLogger().info("Iniciando HyTribes Core Systems...");

        // 2. Inicializar Módulos (Orden de dependencia)
        this.tribeData = new TribeDataManager(this);
        this.weightManager = new WeightManager(this); // Necesario para MountPhysics

        var combatManager = new CombatManager(this);
        var transportManager = new TransportManager(this, combatManager);
        var securityManager = new TribeSecurityManager(this);
        var mountManager = new MountPhysicsManager(this);
        var sleeperManager = new SleeperManager(this);

        // 3. Registrar Listeners
        var eventBus = getEventManager();
        eventBus.registerListener(combatManager);
        eventBus.registerListener(transportManager);
        eventBus.registerListener(weightManager);
        eventBus.registerListener(securityManager);
        eventBus.registerListener(sleeperManager);
        
        getLogger().info("HyTribes: Warlords & Wardens listo.");
    }

    // Getters de Configuración
    public CombatConfig getCombatConfig() { return combatConfig.get(); }
    public WeightConfig getWeightConfig() { return weightConfig.get(); }
    public TribeConfig getTribeConfig() { return tribeConfig.get(); }
    public MountConfig getMountConfig() { return mountConfig.get(); }
}
