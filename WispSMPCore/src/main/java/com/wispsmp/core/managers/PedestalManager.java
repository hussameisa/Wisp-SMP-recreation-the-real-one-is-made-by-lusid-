package com.wispsmp.core.managers;

import com.wispsmp.core.WispSMPPlugin;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.*;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class PedestalManager implements Listener {
    private final WispSMPPlugin plugin;
    private final List<Location> pedestals = new ArrayList<>();
    private final File file;

    public PedestalManager(WispSMPPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "pedestals.yml");
        loadPedestals();
        startParticleLoop();
    }

    public void createPedestal(Location loc) {
        Location base = loc.getBlock().getLocation();
        base.getBlock().setType(Material.LODESTONE);
        base.clone().add(0, 1, 0).getBlock().setType(Material.ENCHANTING_TABLE);
        pedestals.add(base);
        savePedestals();
    }

    public boolean isNearPedestal(Location loc, double radius) {
        for (Location p : pedestals) {
            if (p.getWorld().equals(loc.getWorld()) && p.distance(loc) <= radius) {
                return true;
            }
        }
        return false;
    }

    @EventHandler
    public void onPrepareTargetedEyeCraft(PrepareItemCraftEvent event) {
        CraftingInventory inv = event.getInventory();
        ItemStack[] matrix = inv.getMatrix();
        if (matrix.length < 9) return;

        boolean hasEye = false;
        boolean hasSpecialItem = false;

        for (ItemStack item : matrix) {
            if (item != null && item.getType() != Material.AIR) {
                String id = plugin.getCustomItemManager().getRelicId(item);
                if ("eye_of_revival".equals(id) || item.getType() == Material.ENDER_EYE) {
                    hasEye = true;
                } else {
                    hasSpecialItem = true;
                }
            }
        }

        if (hasEye && hasSpecialItem) {
            inv.setResult(plugin.getCustomItemManager().createRelic("eye_of_revival"));
        }
    }

    @EventHandler
    public void onThrowTargetedEye(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        Action act = event.getAction();
        if (act != Action.RIGHT_CLICK_AIR && act != Action.RIGHT_CLICK_BLOCK) return;

        Player p = event.getPlayer();
        ItemStack item = p.getInventory().getItemInMainHand();
        String id = plugin.getCustomItemManager().getRelicId(item);

        if ("eye_of_revival".equals(id)) {
            event.setCancelled(true);

            List<OfflinePlayer> deadPlayers = new ArrayList<>();
            for (OfflinePlayer op : Bukkit.getOfflinePlayers()) {
                if (plugin.getLivesManager().getLives(op.getUniqueId()) <= 0 || op.isBanned()) {
                    deadPlayers.add(op);
                }
            }

            if (deadPlayers.isEmpty()) {
                p.sendMessage(MiniMessage.miniMessage().deserialize("<red>No eliminated players available to revive!</red>"));
                return;
            }

            OfflinePlayer target = deadPlayers.get(new Random().nextInt(deadPlayers.size()));
            item.setAmount(item.getAmount() - 1);
            performRandomRevivalRitual(p, target);
        }
    }

    public void performRandomRevivalRitual(Player reviver, OfflinePlayer target) {
        int[] possibleLives = {1, 2, 3};
        int randomLives = possibleLives[new Random().nextInt(possibleLives.length)];

        if (target.isBanned()) {
            Bukkit.getBanList(BanList.Type.NAME).pardon(target.getName());
        }
        plugin.getLivesManager().setLives(target.getUniqueId(), randomLives);

        if (target.isOnline() && target.getPlayer() != null) {
            Player tp = target.getPlayer();
            tp.setGameMode(GameMode.SURVIVAL);
            tp.teleport(reviver.getLocation().add(0, 1, 0));
            tp.playSound(tp.getLocation(), Sound.ITEM_TOTEM_USE, 1.0f, 1.0f);
        }

        reviver.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, reviver.getLocation().add(0, 1.5, 0), 80, 1, 1, 1, 0.2);
        reviver.getWorld().playSound(reviver.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        Bukkit.broadcast(MiniMessage.miniMessage().deserialize(
            "<gold><bold>✦ THROWN REVIVAL:</bold></gold> <yellow>" + reviver.getName() + "</yellow> <gray>thrown eye revived</gray> <green>" + target.getName() + "</green> <gray>with <yellow>" + randomLives + "</yellow> random lives!</gray>"
        ));
    }

    private void startParticleLoop() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Location loc : pedestals) {
                if (loc.getWorld() != null) {
                    loc.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, loc.clone().add(0.5, 1.8, 0.5), 4, 0.25, 0.25, 0.25, 0.01);
                }
            }
        }, 20L, 10L);
    }

    public void savePedestals() {
        YamlConfiguration cfg = new YamlConfiguration();
        cfg.set("locations", pedestals);
        try { cfg.save(file); } catch (IOException e) { e.printStackTrace(); }
    }

    @SuppressWarnings("unchecked")
    public void loadPedestals() {
        if (!file.exists()) return;
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        List<Location> list = (List<Location>) cfg.getList("locations");
        if (list != null) pedestals.addAll(list);
    }
}
