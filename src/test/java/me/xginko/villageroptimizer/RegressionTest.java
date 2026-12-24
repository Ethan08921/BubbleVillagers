package me.xginko.villageroptimizer;

import me.xginko.villageroptimizer.struct.enums.Keyring;
import me.xginko.villageroptimizer.utils.Util;
import me.xginko.villageroptimizer.wrapper.WrappedVillager;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Villager;
import org.bukkit.persistence.PersistentDataType;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

class RegressionTest extends MockBukkitTestBase {

    private Villager spawnVillager() {
        World world = server.addSimpleWorld("world");
        return world.spawn(world.getSpawnLocation(), Villager.class);
    }

    @Test
    void cooldownsReportTheRemainingTime() {
        WrappedVillager wrapped = new WrappedVillager(spawnVillager());

        assertEquals(0L, wrapped.getOptimizeCooldownMillis(60_000L));
        assertEquals(0L, wrapped.getLevelCooldownMillis(60_000L));

        wrapped.villager.getPersistentDataContainer().set(
                Keyring.VillagerOptimizer.LAST_LEVELUP_SYSTIME_MILLIS.getKey(),
                PersistentDataType.LONG, System.currentTimeMillis() - 45_000L);

        long remaining = wrapped.getLevelCooldownMillis(60_000L);
        assertTrue(remaining > 0L && remaining <= 15_000L, "Remaining was " + remaining);
    }

    @Test
    void cooldownsOfAntiVillagerLagVillagersUseTheSameUnit() {
        VillagerOptimizer.config().master().set("general.support-avl-villagers", true);
        VillagerOptimizer.config().saveConfig();
        plugin.reloadPlugin();

        Villager villager = spawnVillager();
        villager.getPersistentDataContainer().set(
                Keyring.AntiVillagerLag.NEXT_OPTIMIZATION_SYSTIME_SECONDS.getKey(),
                PersistentDataType.LONG, System.currentTimeMillis() / 1000L + 30L);

        long remaining = new WrappedVillager(villager).getOptimizeCooldownMillis(600_000L);
        assertTrue(remaining > 25_000L && remaining <= 30_000L, "Remaining was " + remaining);
    }

    @Test
    void professionsAreParsedAndPrintedByName() {
        assertEquals(Villager.Profession.LIBRARIAN, Util.parseProfession("LIBRARIAN"));
        assertNull(Util.parseProfession("not a profession"));
        assertEquals("Librarian", Util.toNiceString(Villager.Profession.LIBRARIAN));
    }

    @Test
    void brokenConfigIsKeptInsteadOfBeingOverwritten() throws IOException {
        File configFile = new File(plugin.getDataFolder(), "config.yml");
        String broken = "general:\n  auto-language: [unclosed\n";
        Files.writeString(configFile.toPath(), broken);

        assertFalse(plugin.reloadPlugin());
        assertEquals(broken, Files.readString(configFile.toPath()));
        assertNotNull(VillagerOptimizer.config());
    }

    @Test
    void legacyBooleanNoLongerBlocksTheUnoptimizeRadiusOption() {
        String path = "optimization-methods.commands.unoptimizevillagers";
        VillagerOptimizer.config().master().set(path, true);
        VillagerOptimizer.config().saveConfig();
        assertTrue(plugin.reloadPlugin());

        YamlConfiguration saved = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "config.yml"));
        assertEquals(100, saved.getInt(path + ".max-block-radius", -1));
    }

    @Test
    void unknownDefaultLanguageFallsBackToEnglish() {
        VillagerOptimizer.config().master().set("general.default-language", "xx_xx");
        VillagerOptimizer.config().master().set("general.auto-language", false);
        VillagerOptimizer.config().saveConfig();
        plugin.reloadPlugin();

        assertNotNull(VillagerOptimizer.getLang("de_de"));
    }

    @Test
    void unoptimizeCommandIncludesVillagersWithoutProfession() {
        Villager villager = spawnVillager();
        villager.setProfession(Villager.Profession.NONE);
        villager.getPersistentDataContainer().set(
                Keyring.VillagerOptimizer.OPTIMIZATION_TYPE.getKey(), PersistentDataType.STRING, "NAMETAG");

        PlayerMock admin = server.addPlayer();
        admin.setOp(true);
        admin.teleport(villager.getLocation());

        assertTrue(server.dispatchCommand(admin, "unoptimizevillagers 5"));
        server.getScheduler().performTicks(5);

        assertFalse(villager.getPersistentDataContainer().has(
                Keyring.VillagerOptimizer.OPTIMIZATION_TYPE.getKey(), PersistentDataType.STRING));
    }

    @Test
    void legacyAndAdminPermissionsGrantAccess() {
        PlayerMock legacy = server.addPlayer();
        legacy.addAttachment(plugin, "villageroptimizer.optimize", true);
        assertTrue(plugin.getCommand("optimizevillagers").testPermissionSilent(legacy));

        PlayerMock admin = server.addPlayer();
        admin.addAttachment(plugin, "bubblevillagers.admin", true);
        assertTrue(admin.hasPermission("villageroptimizer.cmd.reload"));
        assertTrue(admin.hasPermission("villageroptimizer.cmd.glow"));
    }
}
