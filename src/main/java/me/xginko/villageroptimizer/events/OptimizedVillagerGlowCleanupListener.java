package me.xginko.villageroptimizer.events;

import me.xginko.villageroptimizer.VillagerOptimizer;
import me.xginko.villageroptimizer.wrapper.WrappedVillager;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.EntitiesLoadEvent;
import org.bukkit.plugin.Plugin;

public class OptimizedVillagerGlowCleanupListener implements Listener {

    private final Plugin plugin;

    public OptimizedVillagerGlowCleanupListener(Plugin plugin) {
        this.plugin = plugin;
    }

    public void cleanupLoadedChunks() {
        for (World world : plugin.getServer().getWorlds()) {
            for (Chunk chunk : world.getLoadedChunks()) {
                cleanupChunk(chunk);
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    private void onEntitiesLoad(EntitiesLoadEvent event) {
        event.getEntities().forEach(this::removeGlow);
    }

    private void cleanupChunk(Chunk chunk) {
        VillagerOptimizer.scheduling().regionSpecificScheduler(chunk.getWorld(), chunk.getX(), chunk.getZ()).run(() -> {
            for (Entity entity : chunk.getEntities()) removeGlow(entity);
        });
    }

    private void removeGlow(Entity entity) {
        if (!(entity instanceof Villager villager) || !villager.isGlowing()) return;
        if (!VillagerOptimizer.wrappers().get(villager, WrappedVillager::new).isOptimized()) return;

        VillagerOptimizer.scheduling().entitySpecificScheduler(villager).run(() -> villager.setGlowing(false), null);
    }
}
