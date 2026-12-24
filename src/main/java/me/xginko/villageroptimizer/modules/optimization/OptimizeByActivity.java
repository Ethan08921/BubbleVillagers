package me.xginko.villageroptimizer.modules.optimization;

import com.destroystokyo.paper.event.entity.EntityPathfindEvent;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import me.xginko.villageroptimizer.VillagerOptimizer;
import me.xginko.villageroptimizer.modules.VillagerOptimizerModule;
import me.xginko.villageroptimizer.struct.enums.OptimizationType;
import me.xginko.villageroptimizer.struct.models.BlockRegion2D;
import me.xginko.villageroptimizer.utils.KyoriUtil;
import me.xginko.villageroptimizer.wrapper.WrappedVillager;
import net.kyori.adventure.text.TextReplacementConfig;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityInteractEvent;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class OptimizeByActivity extends VillagerOptimizerModule implements Listener {

    protected static class RegionData {

        public final BlockRegion2D region;
        public final AtomicInteger pathfindCount, entityInteractCount;
        public final AtomicBoolean regionBusy;

        public RegionData(BlockRegion2D region) {
            this.region = region;
            this.pathfindCount = new AtomicInteger();
            this.entityInteractCount = new AtomicInteger();
            this.regionBusy = new AtomicBoolean(false);
        }
    }

    private final Cache<BlockRegion2D, RegionData> regionDataCache;
    private final double checkRadius;
    private final int pathfindLimit, entityInteractLimit;
    private final boolean notifyPlayers, doLogging;

    public OptimizeByActivity() {
        super("optimization-methods.regional-activity");
        this.checkRadius = config.getDouble(configPath + ".check-radius-blocks", 500.0,
                "The radius in blocks in which activity will be grouped together and measured.");
        this.regionDataCache = Caffeine.newBuilder().expireAfterWrite(Duration.ofMillis(
                config.getInt(configPath + ".data-keep-time-millis", 10000,
                        "The time in milliseconds before a region and its data will be expired\n" +
                                "if no activity has been detected.\n" +
                                "For proper functionality, needs to be at least as long as your pause time."))).build();

        this.pathfindLimit = config.getInt(configPath + ".limits.pathfind-event", 150);
        this.entityInteractLimit = config.getInt(configPath + ".limits.interact-event", 50);

        this.notifyPlayers = config.getBoolean(configPath + ".notify-players", true,
                "Sends players a message to any player near an auto-optimized villager.");
        this.doLogging = config.getBoolean(configPath + ".log", false);
    }

    @Override
    public void enable() {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    @Override
    public void disable() {
        HandlerList.unregisterAll(this);
    }

    @Override
    public boolean shouldEnable() {
        return config.getBoolean(configPath + ".enable", false);
    }

    private @NotNull RegionData getRegionData(Location location) {
        // Find and return region containing this location
        for (RegionData regionData : regionDataCache.asMap().values()) {
            if (regionData.region.contains(location)) {
                return regionData;
            }
        }

        // Create and cache region if none exists
        BlockRegion2D region = BlockRegion2D.of(location.getWorld(), location.getX(), location.getZ(), checkRadius);
        return regionDataCache.get(region, RegionData::new);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    private void onEntityPathfind(EntityPathfindEvent event) {
        if (event.getEntityType() != EntityType.VILLAGER) return;

        Location location = event.getEntity().getLocation();
        RegionData regionData = getRegionData(location);

        if (regionData.regionBusy.get() || regionData.pathfindCount.incrementAndGet() <= pathfindLimit) {
            return;
        }

        optimizeRegion(regionData, location.getWorld(), "too high pathfinding activity", regionData.pathfindCount, pathfindLimit);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    private void onEntityInteract(EntityInteractEvent event) {
        if (event.getEntityType() != EntityType.VILLAGER) return;

        Location location = event.getEntity().getLocation();
        RegionData regionData = getRegionData(location);

        if (regionData.regionBusy.get() || regionData.entityInteractCount.incrementAndGet() <= entityInteractLimit) {
            return;
        }

        optimizeRegion(regionData, location.getWorld(), "too many villagers interacting with objects",
                regionData.entityInteractCount, entityInteractLimit);
    }

    private void optimizeRegion(RegionData regionData, World world, String reason, AtomicInteger activityCount, int limit) {
        if (!regionData.regionBusy.compareAndSet(false, true)) return;

        final BlockRegion2D region = regionData.region;
        final AtomicInteger optimizeCount = new AtomicInteger();
        final Set<Player> playersWithinArea = ConcurrentHashMap.newKeySet();
        final List<CompletableFuture<Void>> chunkTasks = new ArrayList<>();

        // Work chunk by chunk, since a region this large can span multiple region threads on Folia
        for (Chunk chunk : world.getLoadedChunks()) {
            if (!region.intersectsChunk(chunk.getX(), chunk.getZ())) continue;

            final CompletableFuture<Void> chunkTask = new CompletableFuture<>();
            chunkTasks.add(chunkTask);

            scheduling.regionSpecificScheduler(world, chunk.getX(), chunk.getZ()).run(() -> {
                try {
                    for (Entity entity : chunk.getEntities()) {
                        if (!region.contains(entity.getLocation())) continue;

                        if (entity instanceof Villager villager) {
                            if (autoOptimize(wrapperCache.get(villager, WrappedVillager::new), OptimizationType.REGIONAL_ACTIVITY)) {
                                optimizeCount.incrementAndGet();
                            }
                        } else if (notifyPlayers && entity instanceof Player player) {
                            playersWithinArea.add(player);
                        }
                    }
                } finally {
                    chunkTask.complete(null);
                }
            });
        }

        CompletableFuture.allOf(chunkTasks.toArray(new CompletableFuture<?>[0])).thenRun(() -> {
            if (optimizeCount.get() > 0) {
                final TextReplacementConfig amount = TextReplacementConfig.builder()
                        .matchLiteral("%amount%")
                        .replacement(optimizeCount.toString())
                        .build();

                for (Player player : playersWithinArea) {
                    scheduling.entitySpecificScheduler(player).run(() ->
                            VillagerOptimizer.getLang(player.locale()).activity_optimize_success
                                    .forEach(line -> KyoriUtil.sendMessage(player, line.replaceText(amount))), null);
                }
            }

            if (doLogging) {
                info("Optimized " + optimizeCount.get() + " villagers in a radius of " + checkRadius +
                        " blocks from center at x=" + region.getCenterX() + ", z=" + region.getCenterZ() +
                        " in world " + world.getName() + " because of " + reason +
                        " within the configured timeframe: " + activityCount.get() + " (limit: " + limit + ")");
            }

            regionDataCache.invalidate(region);
        });
    }
}
