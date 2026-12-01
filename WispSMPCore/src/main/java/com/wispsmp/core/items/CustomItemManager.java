package com.wispsmp.core.items;

import com.wispsmp.core.WispSMPPlugin;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public class CustomItemManager {
    private final WispSMPPlugin plugin;
    public final NamespacedKey itemKey;

    public CustomItemManager(WispSMPPlugin plugin) {
        this.plugin = plugin;
        this.itemKey = new NamespacedKey(plugin, "wisp_relic_id");
    }

    public ItemStack createRelic(String id) {
        return switch (id.toLowerCase()) {
            case "eye_of_revival" -> build(Material.ENDER_EYE, 1001, "eye_of_revival",
                "<gold><bold>Targeted Eye of Revival</bold></gold>",
                List.of("<gray>Crafted with a gifted/looted/stolen item.</gray>", "<gray>Throw/Right-Click to revive a random eliminated player with 1, 2, or 3 lives!</gray>"));
            case "port_key" -> build(Material.ECHO_SHARD, 1002, "port_key", "<dark_purple><bold>Port Dimension Key</bold></dark_purple>", List.of());
            case "time_clock" -> build(Material.CLOCK, 1003, "time_clock", "<aqua><bold>Chronos Time Clock</bold></aqua>", List.of());
            case "division_rod" -> build(Material.FISHING_ROD, 1004, "division_rod", "<light_purple><bold>Division Rod</bold></light_purple>", List.of());
            case "snorlax" -> build(Material.SNOWBALL, 1005, "snorlax", "<aqua><bold>Snorlax Snowball</bold></aqua>", List.of());
            case "thing_1" -> build(Material.BLAZE_ROD, 1006, "thing_1", "<red><bold>Thing 1</bold></red>", List.of());
            case "thing_2" -> build(Material.AMETHYST_SHARD, 1007, "thing_2", "<aqua><bold>Thing 2</bold></aqua>", List.of());
            case "restrictor" -> build(Material.COMPARATOR, 1008, "restrictor", "<dark_red><bold>The Restrictor</bold></dark_red>", List.of());
            case "book_gen1" -> build(Material.BOOK, 1009, "book_gen1", "<dark_aqua><bold>Book o' Knowledge (1st Gen)</bold></dark_aqua>", List.of());
            case "book_gen2" -> build(Material.WRITTEN_BOOK, 1010, "book_gen2", "<dark_purple><bold>Book o' Knowledge (2nd Gen)</bold></dark_purple>", List.of());
            case "blackbundle" -> build(Material.BLACK_BUNDLE, 1011, "blackbundle", "<dark_purple><bold>Index</bold></dark_purple>", List.of());
            case "one_way_ticket" -> build(Material.PAPER, 1015, "one_way_ticket", "<dark_purple><bold>One-Way Ticket</bold></dark_purple>", List.of());
            case "tool_lumber" -> buildTool(Material.NETHERITE_AXE, 1012, "tool_lumber", "<red>Lumber</red>", List.of(), List.of(Pair.of(Enchantment.EFFICIENCY, 5), Pair.of(Enchantment.SHARPNESS, 5), Pair.of(Enchantment.UNBREAKING, 3), Pair.of(Enchantment.MENDING, 1)));
            case "tool_fractured" -> buildTool(Material.NETHERITE_PICKAXE, 1013, "tool_fractured", "<red>Fractured</red>", List.of(), List.of(Pair.of(Enchantment.EFFICIENCY, 5), Pair.of(Enchantment.SILK_TOUCH, 1), Pair.of(Enchantment.UNBREAKING, 3), Pair.of(Enchantment.MENDING, 1)));
            case "tool_burrow" -> buildTool(Material.NETHERITE_SHOVEL, 1014, "tool_burrow", "<red>Burrow</red>", List.of(), List.of(Pair.of(Enchantment.EFFICIENCY, 5), Pair.of(Enchantment.UNBREAKING, 3), Pair.of(Enchantment.MENDING, 1)));
            default -> null;
        };
    }

    private ItemStack build(Material mat, int cmd, String id, String name, List<String> loreLines) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(MiniMessage.miniMessage().deserialize(name));
        meta.lore(loreLines.stream().map(l -> MiniMessage.miniMessage().deserialize(l)).toList());
        meta.setCustomModelData(cmd);
        meta.addEnchant(Enchantment.UNBREAKING, 3, true);
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        meta.getPersistentDataContainer().set(itemKey, PersistentDataType.STRING, id);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack buildTool(Material mat, int cmd, String id, String name, List<String> loreLines, List<Pair<Enchantment, Integer>> enchants) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(MiniMessage.miniMessage().deserialize(name));
        for (Pair<Enchantment, Integer> en : enchants) meta.addEnchant(en.getKey(), en.getValue(), true);
        meta.setCustomModelData(cmd);
        meta.getPersistentDataContainer().set(itemKey, PersistentDataType.STRING, id);
        item.setItemMeta(meta);
        return item;
    }

    public static class Pair<K, V> {
        private final K key;
        private final V value;
        public Pair(K key, V value) { this.key = key; this.value = value; }
        public static <K, V> Pair<K, V> of(K key, V value) { return new Pair<>(key, value); }
        public K getKey() { return key; }
        public V getValue() { return value; }
    }

    public String getRelicId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(itemKey, PersistentDataType.STRING);
    }
}
