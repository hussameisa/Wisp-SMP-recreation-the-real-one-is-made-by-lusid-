package com.wispsmp.core.world;

import com.wispsmp.core.WispSMPPlugin;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class PortDimensionManager {
    private final WispSMPPlugin plugin;
    private World portWorld;
    private final Map<UUID, Location> returnLocations = new HashMap<>();

    public PortDimensionManager(WispSMPPlugin plugin) {
        this.plugin = plugin;
    }

    public void initPortDimension() {
        String worldName = plugin.getConfig().getString("dimension.port-world-name", "wisp_port");
        portWorld = Bukkit.getWorld(worldName);
        if (portWorld == null) {
            WorldCreator creator = new WorldCreator(worldName);
            creator.environment(World.Environment.THE_END);
            creator.generator(new PortChunkGenerator());
            creator.generateStructures(false);
            portWorld = creator.createWorld();
        }
        if (portWorld != null) {
            portWorld.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
            portWorld.setTime(18000);
            portWorld.setGameRule(GameRule.DO_MOB_SPAWNING, false);
            buildCentralPortSanctuary();
        }

        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (portWorld == null) return;
            for (Player p : portWorld.getPlayers()) {
                p.spawnParticle(Particle.END_ROD, p.getLocation().add(0, 2, 0), 12, 8, 4, 8, 0.02);
                p.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 40, 0, true, false));
                p.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 240, 0, true, false));
            }
        }, 20L, 15L);
    }

    private void buildCentralPortSanctuary() {
        Location center = new Location(portWorld, 0, 64, 0);
        if (center.getBlock().getType() == Material.CRYING_OBSIDIAN) return;

        for (int x = -8; x <= 8; x++) {
            for (int z = -8; z <= 8; z++) {
                double dist = Math.sqrt(x * x + z * z);
                if (dist <= 8.0) {
                    Material mat = (dist > 6.5) ? Material.AMETHYST_BLOCK :
                                   ((x + z) % 2 == 0 ? Material.CRYING_OBSIDIAN : Material.BLACKSTONE);
                    portWorld.getBlockAt(x, 64, z).setType(mat);
                    if (dist <= 5.0) portWorld.getBlockAt(x, 63, z).setType(Material.SCULK);
                }
            }
        }
    }

    public void togglePortDimension(Player player) {
        if (portWorld == null) return;
        if (player.getWorld().equals(portWorld)) {
            Location back = returnLocations.getOrDefault(player.getUniqueId(), Bukkit.getWorlds().get(0).getSpawnLocation());
            player.teleport(back);
            player.sendMessage(MiniMessage.miniMessage().deserialize("<light_purple>[Port]</light_purple> <gray>Returned to Overworld.</gray>"));
        } else {
            returnLocations.put(player.getUniqueId(), player.getLocation());
            Location spawn = new Location(portWorld, 0.5, 65.5, 0.5);
            player.teleport(spawn);
            player.sendMessage(MiniMessage.miniMessage().deserialize("<dark_purple><bold>[THE PORT]</bold></dark_purple>"));
        }
    }

    public static class PortChunkGenerator extends ChunkGenerator {
        @Override
        public void generateNoise(WorldInfo worldInfo, Random random, int chunkX, int chunkZ, ChunkData chunkData) {
            if (Math.abs(chunkX) > 1 && Math.abs(chunkZ) > 1 && random.nextInt(14) == 0) {
                int cx = 4 + random.nextInt(8);
                int cz = 4 + random.nextInt(8);
                int cy = 58 + random.nextInt(25);
                int radius = 2 + random.nextInt(3);
                for (int x = -radius; x <= radius; x++) {
                    for (int y = -radius; y <= 0; y++) {
                        for (int z = -radius; z <= radius; z++) {
                            if (x * x + y * y + z * z <= radius * radius) {
                                Material m = (y == 0) ? Material.SCULK : Material.BLACKSTONE;
                                chunkData.setBlock(cx + x, cy + y, cz + z, m);
                            }
                        }
                    }
                }
            }
        }
    }
}
