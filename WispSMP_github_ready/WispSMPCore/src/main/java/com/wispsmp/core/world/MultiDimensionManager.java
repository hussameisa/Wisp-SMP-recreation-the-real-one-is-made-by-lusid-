package com.wispsmp.core.world;

import com.wispsmp.core.WispSMPPlugin;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;

import java.util.Random;

public class MultiDimensionManager implements Listener {
    private final WispSMPPlugin plugin;
    private World infiniteWorld;
    private World deathFlowerWorld;
    private World whiteFlowerWorld;

    public MultiDimensionManager(WispSMPPlugin plugin) {
        this.plugin = plugin;
    }

    public void initDimensions() {
        infiniteWorld = createFlatWorld("infinite");
        deathFlowerWorld = createFlatWorld("death_flower");
        whiteFlowerWorld = createFlatWorld("white_flower");

        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (deathFlowerWorld == null) return;
            long time = deathFlowerWorld.getTime();
            boolean isNight = time >= 13000 && time <= 23000;
            if (isNight) {
                for (Player p : deathFlowerWorld.getPlayers()) {
                    p.damage(4.0);
                    p.sendMessage(MiniMessage.miniMessage().deserialize("<dark_red><bold>[DEATH FLOWER]</bold></dark_red> <red>The darkness deals true damage to your soul!</red>"));
                }
            }
        }, 0L, 60L);
    }

    private World createFlatWorld(String name) {
        World w = Bukkit.getWorld(name);
        if (w == null) {
            WorldCreator creator = new WorldCreator(name);
            creator.environment(World.Environment.NORMAL);
            creator.generator(new FlatFlowerGenerator());
            creator.generateStructures(false);
            w = creator.createWorld();
        }
        if (w != null) {
            w.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, true);
        }
        return w;
    }

    public void sendToInfiniteSkyFall(Player player) {
        if (infiniteWorld == null) return;
        Location loc = new Location(infiniteWorld, 0.5, 350.0, 0.5);
        player.teleport(loc);
        player.playSound(loc, Sound.ENTITY_ENDER_DRAGON_FLAP, 1.0f, 0.5f);
        player.sendMessage(MiniMessage.miniMessage().deserialize("<dark_purple><bold>[THE INFINITE]</bold></dark_purple> <light_purple>You have been cast into the sky above the Infinite!</light_purple>"));
    }

    public void transportThroughHole(Player player, String currentWorld) {
        if (currentWorld.equalsIgnoreCase("infinite")) {
            Location loc = new Location(deathFlowerWorld, player.getLocation().getX(), 70.0, player.getLocation().getZ());
            player.teleport(loc);
            player.sendMessage(MiniMessage.miniMessage().deserialize("<dark_red><bold>[TRANSITION]</bold></dark_red> <red>You fell through a void hole into the Death Flower dimension!</red>"));
        } else if (currentWorld.equalsIgnoreCase("death_flower")) {
            Location loc = new Location(whiteFlowerWorld, player.getLocation().getX(), 70.0, player.getLocation().getZ());
            player.teleport(loc);
            player.sendMessage(MiniMessage.miniMessage().deserialize("<gold><bold>[TRANSITION]</bold></gold> <yellow>You fell through a void hole into the White Flower dimension!</yellow>"));
        } else if (currentWorld.equalsIgnoreCase("white_flower")) {
            Location loc = Bukkit.getWorlds().get(0).getSpawnLocation();
            player.teleport(loc);
            player.sendMessage(MiniMessage.miniMessage().deserialize("<green><bold>[TRANSITION]</bold></green> <green>You escaped the flowers back to the Overworld!</green>"));
        }
    }

    @EventHandler
    public void onPlayerFallThroughHole(PlayerMoveEvent event) {
        Player p = event.getPlayer();
        String wName = p.getWorld().getName();
        if (wName.equals("infinite") || wName.equals("death_flower") || wName.equals("white_flower")) {
            if (p.getLocation().getY() < -10) {
                transportThroughHole(p, wName);
            }
        }
    }

    public static class FlatFlowerGenerator extends ChunkGenerator {
        @Override
        public void generateNoise(WorldInfo worldInfo, Random random, int chunkX, int chunkZ, ChunkData chunkData) {
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    chunkData.setBlock(x, 60, z, Material.GRASS_BLOCK);
                    for (int y = 0; y < 60; y++) {
                        chunkData.setBlock(x, y, z, Material.DIRT);
                    }
                }
            }
        }
    }
}
