package com.wispsmp.core.gui;

import com.wispsmp.core.WispSMPPlugin;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class KnowledgeBookGUI implements Listener {
    private final WispSMPPlugin plugin;
    private final Map<UUID, Location> originLocations = new HashMap<>();
    private final Map<UUID, Location> gatewayLocations = new HashMap<>();

    public KnowledgeBookGUI(WispSMPPlugin plugin) {
        this.plugin = plugin;
    }

    public void openGen1Book(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, MiniMessage.miniMessage().deserialize("<dark_aqua><bold>Book o' Knowledge (Page 1/2)</bold></dark_aqua>"));
        inv.setItem(10, makeIcon(Material.FEATHER, "<aqua>Page I: Mobs</aqua>", List.of()));
        inv.setItem(11, makeIcon(Material.DIAMOND_AXE, "<red>Page II: Tools</red>", List.of()));
        inv.setItem(12, makeIcon(Material.COMPASS, "<gold>Page III: Point of Origin</gold>", List.of()));
        inv.setItem(13, makeIcon(Material.ENDER_PEARL, "<light_purple>Page IV: Gateway</light_purple>", List.of()));
        inv.setItem(14, makeIcon(Material.GOLDEN_APPLE, "<dark_red>Page V: Siphon</dark_red>", List.of()));
        inv.setItem(15, makeIcon(Material.PAPER, "<dark_purple>Claim One-Way Ticket</dark_purple>", List.of()));
        player.openInventory(inv);
    }

    public void openMobsMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, MiniMessage.miniMessage().deserialize("<dark_aqua><bold>Book o' Knowledge - Mobs</bold></dark_aqua>"));
        inv.setItem(10, makeIcon(Material.PIGLIN_BRUTE_SPAWN_EGG, "<orange>Piglin Brute (10 XP)</orange>", List.of()));
        inv.setItem(11, makeIcon(Material.CREEPER_SPAWN_EGG, "<green>Creeper (20 XP)</green>", List.of()));
        inv.setItem(12, makeIcon(Material.ELDER_GUARDIAN_SPAWN_EGG, "<blue>Elder Guardian (30 XP)</blue>", List.of()));
        inv.setItem(13, makeIcon(Material.ENDERMAN_SPAWN_EGG, "<dark_purple>Enderman (40 XP)</dark_purple>", List.of()));
        inv.setItem(14, makeIcon(Material.WITHER_SKELETON_SKULL, "<dark_gray>Wither (50 XP)</dark_gray>", List.of()));
        inv.setItem(15, makeIcon(Material.SCULK_SHRIEKER, "<dark_blue>Warden (60 XP)</dark_blue>", List.of()));
        inv.setItem(18, makeIcon(Material.ARROW, "<yellow>Back</yellow>", List.of()));
        player.openInventory(inv);
    }

    public void openToolsMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, MiniMessage.miniMessage().deserialize("<dark_red><bold>Book o' Knowledge - Tools</bold></dark_red>"));
        inv.setItem(10, makeIcon(Material.NETHERITE_AXE, "<red>Lumber</red>", List.of()));
        inv.setItem(12, makeIcon(Material.NETHERITE_PICKAXE, "<red>Fractured</red>", List.of()));
        inv.setItem(14, makeIcon(Material.NETHERITE_SHOVEL, "<red>Burrow</red>", List.of()));
        inv.setItem(18, makeIcon(Material.ARROW, "<yellow>Back</yellow>", List.of()));
        player.openInventory(inv);
    }

    public void openGen2Book(Player player) {
        Inventory inv = Bukkit.createInventory(null, 36, MiniMessage.miniMessage().deserialize("<dark_purple><bold>2nd Gen Book of Knowledge</bold></dark_purple>"));
        inv.setItem(10, makeIcon(Material.NETHER_STAR, "<gold>Soul Overcharge</gold>", List.of()));
        inv.setItem(12, makeIcon(Material.ECHO_SHARD, "<dark_purple>Port Phase-Shift</dark_purple>", List.of()));
        inv.setItem(14, makeIcon(Material.REDSTONE_BLOCK, "<dark_red>Restrictor Pulse</dark_red>", List.of()));
        inv.setItem(16, makeIcon(Material.TOTEM_OF_UNDYING, "<green>Life Synthesis</green>", List.of()));
        inv.setItem(22, makeIcon(Material.AMETHYST_CLUSTER, "<light_purple>Chromatic Heart Shift</light_purple>", List.of()));
        player.openInventory(inv);
    }

    @EventHandler
    public void onBookClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player p)) return;
        String title = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(event.getView().title());
        if (!title.contains("Book o' Knowledge") && !title.contains("2nd Gen")) return;

        event.setCancelled(true);
        int slot = event.getRawSlot();

        if (title.contains("Page 1/2")) {
            if (slot == 10) openMobsMenu(p);
            else if (slot == 11) openToolsMenu(p);
            else if (slot == 12) {
                p.closeInventory();
                UUID id = p.getUniqueId();
                if (p.isSneaking()) originLocations.put(id, p.getLocation().clone());
                else p.teleport(originLocations.getOrDefault(id, p.getWorld().getSpawnLocation()));
            } else if (slot == 13) {
                p.closeInventory();
                UUID id = p.getUniqueId();
                if (p.isSneaking() || !gatewayLocations.containsKey(id)) gatewayLocations.put(id, p.getLocation().clone());
                else p.teleport(gatewayLocations.get(id));
            } else if (slot == 14 && consumeLevels(p, 50)) {
                p.closeInventory();
                p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 300, 2, true, false));
                p.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 1200, 2, true, false));
            } else if (slot == 15) {
                p.getInventory().addItem(plugin.getCustomItemManager().createRelic("one_way_ticket"));
                p.closeInventory();
            }
        } else if (title.contains("Mobs")) {
            if (slot == 18) openGen1Book(p);
            else {
                int cost = switch(slot) { case 10 -> 10; case 11 -> 20; case 12 -> 30; case 13 -> 40; case 14 -> 50; case 15 -> 60; default -> 999; };
                EntityType type = switch(slot) { case 10 -> EntityType.PIGLIN_BRUTE; case 11 -> EntityType.CREEPER; case 12 -> EntityType.ELDER_GUARDIAN; case 13 -> EntityType.ENDERMAN; case 14 -> EntityType.WITHER; case 15 -> EntityType.WARDEN; default -> null; };
                if (type != null && consumeLevels(p, cost)) {
                    p.getWorld().spawnEntity(p.getLocation().add(p.getLocation().getDirection().multiply(3)), type);
                    p.closeInventory();
                }
            }
        } else if (title.contains("Tools")) {
            if (slot == 18) openGen1Book(p);
            else if (slot == 10) { p.getInventory().addItem(plugin.getCustomItemManager().createRelic("tool_lumber")); p.closeInventory(); }
            else if (slot == 12) { p.getInventory().addItem(plugin.getCustomItemManager().createRelic("tool_fractured")); p.closeInventory(); }
            else if (slot == 14) { p.getInventory().addItem(plugin.getCustomItemManager().createRelic("tool_burrow")); p.closeInventory(); }
        } else if (title.contains("2nd Gen")) {
            if (slot == 10 && consumeLevels(p, 30)) p.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 3600, 3));
            else if (slot == 12 && consumeLevels(p, 25)) { p.closeInventory(); plugin.getPortDimensionManager().togglePortDimension(p); }
            else if (slot == 16 && consumeLevels(p, 50)) {
                int cur = plugin.getLivesManager().getLives(p.getUniqueId());
                int max = plugin.getConfig().getInt("lives.max-lives", 5);
                if (cur < max) plugin.getLivesManager().setLives(p.getUniqueId(), cur + 1);
            } else if (slot == 22) {
                String[] themes = {"cyan", "crimson", "gold", "emerald", "amethyst", "shadow", "auto"};
                plugin.getLivesManager().setHeartColorTheme(p.getUniqueId(), themes[(int) ((System.currentTimeMillis() / 500) % themes.length)]);
            }
        }
    }

    private boolean consumeLevels(Player p, int cost) {
        if (p.getLevel() < cost) return false;
        p.setLevel(p.getLevel() - cost);
        return true;
    }

    private ItemStack makeIcon(Material mat, String name, List<String> lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(MiniMessage.miniMessage().deserialize(name));
        item.setItemMeta(meta);
        return item;
    }
}
