package com.wispsmp.core.gui;

import com.wispsmp.core.WispSMPPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

/**
 * Menu for managing Restrictor targets. Hold a bound Restrictor (crafted from a
 * Comparator + target item) and run /restrictorgui, then click a player's head to
 * toggle that item's restriction for them.
 */
public class RestrictorGUI implements Listener {
    private static final String TITLE_PLAIN = "Restrictor Management";
    private final WispSMPPlugin plugin;
    private final NamespacedKey targetKey;

    public RestrictorGUI(WispSMPPlugin plugin) {
        this.plugin = plugin;
        this.targetKey = new NamespacedKey(plugin, "restriction_target");
    }

    private String getHeldTarget(Player player) {
        ItemStack held = player.getInventory().getItemInMainHand();
        if (held.getType() != Material.COMPARATOR || !held.hasItemMeta()) return null;
        return held.getItemMeta().getPersistentDataContainer().get(targetKey, PersistentDataType.STRING);
    }

    public void openRestrictorMenu(Player player) {
        String target = getHeldTarget(player);
        if (target == null) {
            player.sendMessage(MiniMessage.miniMessage().deserialize(
                "<red>Hold a bound Restrictor (Comparator + target item) in your main hand first.</red>"));
            return;
        }

        Inventory inv = Bukkit.createInventory(null, 54,
            MiniMessage.miniMessage().deserialize("<dark_red><bold>" + TITLE_PLAIN + "</bold></dark_red>"));

        int slot = 0;
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (slot >= 53) break;
            boolean restricted = plugin.getRestrictorManager().isRestricted(online, target);
            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) head.getItemMeta();
            meta.setOwningPlayer(online);
            meta.displayName(MiniMessage.miniMessage().deserialize("<white>" + online.getName() + "</white>"));
            meta.lore(List.of(
                MiniMessage.miniMessage().deserialize("<gray>Item: <yellow>" + target + "</yellow></gray>"),
                MiniMessage.miniMessage().deserialize(restricted
                    ? "<red>RESTRICTED</red> <gray>- click to lift</gray>"
                    : "<green>Allowed</green> <gray>- click to restrict</gray>")
            ));
            head.setItemMeta(meta);
            inv.setItem(slot++, head);
        }

        ItemStack close = new ItemStack(Material.BARRIER);
        ItemMeta closeMeta = close.getItemMeta();
        closeMeta.displayName(MiniMessage.miniMessage().deserialize("<yellow>Close</yellow>"));
        close.setItemMeta(closeMeta);
        inv.setItem(53, close);

        player.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        Component title = event.getView().title();
        String plain = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer.plainText().serialize(title);
        if (!plain.equals(TITLE_PLAIN)) return;
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) return;
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null) return;

        if (clicked.getType() == Material.BARRIER) {
            player.closeInventory();
            return;
        }
        if (clicked.getType() != Material.PLAYER_HEAD || !(clicked.getItemMeta() instanceof SkullMeta skull)) return;
        if (skull.getOwningPlayer() == null) return;

        String target = getHeldTarget(player);
        if (target == null) {
            player.closeInventory();
            return;
        }

        Player victim = Bukkit.getPlayer(skull.getOwningPlayer().getUniqueId());
        if (victim == null) return;

        if (plugin.getRestrictorManager().isRestricted(victim, target)) {
            plugin.getRestrictorManager().unrestrictPlayerItem(victim.getUniqueId(), target);
        } else {
            plugin.getRestrictorManager().restrictPlayerItem(victim.getUniqueId(), target);
        }
        openRestrictorMenu(player);
    }
}
