package me.xginko.villageroptimizer.modules.gameplay;

import me.xginko.villageroptimizer.events.VillagerOptimizeEvent;
import me.xginko.villageroptimizer.events.VillagerUnoptimizeEvent;
import me.xginko.villageroptimizer.modules.VillagerOptimizerModule;
import me.xginko.villageroptimizer.VillagerOptimizer;
import me.xginko.villageroptimizer.wrapper.WrappedVillager;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.world.EntitiesLoadEvent;

public class VisuallyHighlightOptimized extends VillagerOptimizerModule implements Listener {

    public VisuallyHighlightOptimized() {
        super("gameplay.outline-optimized-villagers");
    }

    @Override
    public void enable() {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);

        // Apply glow to already-optimized villagers in currently loaded chunks.
        for (World world : plugin.getServer().getWorlds()) {
            for (Chunk chunk : world.getLoadedChunks()) {
                scheduling.regionSpecificScheduler(world, chunk.getX(), chunk.getZ()).run(() -> {
                    for (Entity entity : chunk.getEntities()) glowIfOptimized(entity);
                });
            }
        }
    }

    @Override
    public void disable() {
        HandlerList.unregisterAll(this);
    }

    @Override
    public boolean shouldEnable() {
        return config.getBoolean("gameplay.outline-optimized-villagers.enable", false);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    private void onOptimize(VillagerOptimizeEvent event) {
        Villager villager = event.getWrappedVillager().villager;
        scheduling.entitySpecificScheduler(villager).run(glow -> {
            if (!villager.isGlowing()) villager.setGlowing(true);
        }, null);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    private void onUnOptimize(VillagerUnoptimizeEvent event) {
        Villager villager = event.getWrappedVillager().villager;
        scheduling.entitySpecificScheduler(villager).run(unGlow -> {
            if (villager.isGlowing()) villager.setGlowing(false);
        }, null);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    private void onEntitiesLoad(EntitiesLoadEvent event) {
        event.getEntities().forEach(this::glowIfOptimized);
    }

    private void glowIfOptimized(Entity entity) {
        if (!(entity instanceof Villager villager) || villager.isGlowing()) return;
        if (!VillagerOptimizer.wrappers().get(villager, WrappedVillager::new).isOptimized()) return;

        scheduling.entitySpecificScheduler(villager).run(glow -> {
            if (!villager.isGlowing()) villager.setGlowing(true);
        }, null);
    }
}
