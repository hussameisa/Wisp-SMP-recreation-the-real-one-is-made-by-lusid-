package com.wispsmp.core.managers;

import com.wispsmp.core.WispSMPPlugin;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class RestrictorManager implements Listener {
    private final WispSMPPlugin plugin;
    private final List<Location> placedRestrictors = new ArrayList<>();
    private final Map<UUID, Set<String>> restrictedItemsMap = new HashMap<>();
    private final File file;

    public RestrictorManager(WispSMPPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "restrictors.yml");
        loadRestrictors();
        startSkyAuraTask();
    }

    public void restrictPlayerItem(UUID targetUuid, String itemKeyId) {
        restrictedItemsMap.computeIfAbsent(targetUuid, k -> new HashSet<>()).add(itemKeyId.toLowerCase());
        saveRestrictors();
    }

    public void unrestrictPlayerItem(UUID targetUuid, String itemKeyId) {
        Set<String> set = restrictedItemsMap.get(targetUuid);
        if (set != null) {
            set.remove(itemKeyId.toLowerCase());
            saveRestrictors();
        }
    }

    public boolean isRestricted(Player player, String itemKeyId) {
        if (player.hasPermission("wispsmp.bypass.restrictor")) return false;
        Set<String> set = restrictedItemsMap.get(player.getUniqueId());
        if (set != null && (set.contains(itemKeyId.toLowerCase()) || set.contains("global"))) {
            return true;
        }
        return false;
    }

    @EventHandler
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        CraftingInventory inv = event.getInventory();
        ItemStack[] matrix = inv.getMatrix();
        if (matrix.length < 4) return;

        ItemStack comparator = null;
        ItemStack targetItem = null;
        int countItems = 0;

        for (ItemStack item : matrix) {
            if (item != null && item.getType() != Material.AIR) {
                countItems++;
                if (item.getType() == Material.COMPARATOR) {
                    comparator = item;
                } else {
                    targetItem = item;
                }
            }
        }

        if (countItems == 2 && comparator != null && targetItem != null) {
            String relicId = plugin.getCustomItemManager().getRelicId(targetItem);
            String restrictionId = relicId != null ? relicId : targetItem.getType().name().toLowerCase();
            
            ItemStack result = new ItemStack(Material.COMPARATOR);
            ItemMeta meta = result.getItemMeta();
            meta.displayName(MiniMessage.miniMessage().deserialize("<dark_red><bold>Restrictor (Bound)</bold></dark_red>"));
            meta.lore(List.of(
                MiniMessage.miniMessage().deserialize("<gray>Bound to target item:</gray> <yellow>" + restrictionId + "</yellow>"),
                MiniMessage.miniMessage().deserialize("<gray>Use /restrictorgui to manage targets.</gray>")
            ));
            meta.getPersistentDataContainer().set(new NamespacedKey(plugin, "restriction_target"), PersistentDataType.STRING, restrictionId);
            result.setItemMeta(meta);
            inv.setResult(result);
        }
    }

    @EventHandler
    public void onPlaceRestrictor(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        String id = plugin.getCustomItemManager().getRelicId(item);
        if ("restrictor".equals(id)) {
            Location loc = event.getBlockPlaced().getLocation();
            placedRestrictors.add(loc);
            saveRestrictors();
            loc.getWorld().playSound(loc, Sound.BLOCK_RESPAWN_ANCHOR_SET_SPAWN, 1.2f, 0.6f);
            Bukkit.broadcast(MiniMessage.miniMessage().deserialize(
                "<dark_red><bold>[RESTRICTOR DEPLOYED]</bold></dark_red> <gray>A containment field has turned the sky crimson at</gray> <white>"
                + loc.getBlockX() + ", " + loc.getBlockY() + ", " + loc.getBlockZ() + "</white><gray>!</gray>"
            ));
        }
    }

    @EventHandler
    public void onBreakRestrictor(BlockBreakEvent event) {
        Block b = event.getBlock();
        Location loc = b.getLocation();
        if (placedRestrictors.remove(loc)) {
            saveRestrictors();
            event.setDropItems(false);
            b.getWorld().dropItemNaturally(loc, plugin.getCustomItemManager().createRelic("restrictor"));
            b.getWorld().playSound(loc, Sound.BLOCK_BEACON_DEACTIVATE, 1.2f, 0.6f);
            Bukkit.broadcast(MiniMessage.miniMessage().deserialize(
                "<gold>[RESTRICTOR BROKEN]</gold> <gray>The containment field has been dismantled and the sky restored!</gray>"
            ));
        }
    }

    private void startSkyAuraTask() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (placedRestrictors.isEmpty()) return;
            double radius = plugin.getConfig().getDouble("restrictor.placed-radius", 25.0);
            for (Location loc : placedRestrictors) {
                if (loc.getWorld() == null) continue;
                loc.getWorld().spawnParticle(Particle.DUST, loc.clone().add(0.5, 2.0, 0.5), 25, radius / 2, 5, radius / 2, 0.05,
                    new Particle.DustOptions(Color.fromRGB(200, 10, 20), 2.0f));
            }
        }, 20L, 20L);
    }

    public void saveRestrictors() {
        YamlConfiguration cfg = new YamlConfiguration();
        cfg.set("placed", placedRestrictors);
        for (Map.Entry<UUID, Set<String>> entry : restrictedItemsMap.entrySet()) {
            cfg.set("restrictions." + entry.getKey().toString(), new ArrayList<>(entry.getValue()));
        }
        try { cfg.save(file); } catch (IOException e) { e.printStackTrace(); }
    }

    @SuppressWarnings("unchecked")
    public void loadRestrictors() {
        if (!file.exists()) return;
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        List<Location> list = (List<Location>) cfg.getList("placed");
        if (list != null) placedRestrictors.addAll(list);

        if (cfg.isConfigurationSection("restrictions")) {
            for (String key : cfg.getConfigurationSection("restrictions").getKeys(false)) {
                UUID uuid = UUID.fromString(key);
                List<String> items = cfg.getStringList("restrictions." + key);
                restrictedItemsMap.put(uuid, new HashSet<>(items));
            }
        }
    }
}
