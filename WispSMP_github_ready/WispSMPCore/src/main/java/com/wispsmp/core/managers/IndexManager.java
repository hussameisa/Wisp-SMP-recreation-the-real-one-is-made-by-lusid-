package com.wispsmp.core.managers;

import com.wispsmp.core.WispSMPPlugin;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class IndexManager implements Listener {
    private final WispSMPPlugin plugin;
    private final Map<UUID, Map<Integer, ItemStack>> activeStolenItems = new HashMap<>();

    public IndexManager(WispSMPPlugin plugin) {
        this.plugin = plugin;
    }

    public void stealItem(Player thief, Player target) {
        if (target.getInventory().isEmpty()) return;
        int randomSlot = new Random().nextInt(36);
        ItemStack stolen = target.getInventory().getItem(randomSlot);
        if (stolen == null || stolen.getType().isAir()) return;

        target.getInventory().setItem(randomSlot, null);
        thief.getInventory().addItem(stolen);

        activeStolenItems.computeIfAbsent(target.getUniqueId(), k -> new HashMap<>()).put(randomSlot, stolen);
        thief.playSound(thief.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.5f);
        thief.sendMessage(MiniMessage.miniMessage().deserialize("<dark_purple>[Index Bundle]</dark_purple> <gray>Stole an item for 5 minutes!</gray>"));

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            Map<Integer, ItemStack> map = activeStolenItems.get(target.getUniqueId());
            if (map != null && map.containsKey(randomSlot)) {
                ItemStack item = map.remove(randomSlot);
                if (target.isOnline()) {
                    target.getInventory().addItem(item);
                    target.sendMessage(MiniMessage.miniMessage().deserialize("<dark_purple>[Index Bundle]</dark_purple> <green>Your stolen item has been returned!</green>"));
                }
            }
        }, 20L * 60L * 5L);
    }

    @EventHandler
    public void onPunchScramble(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player thief && event.getEntity() instanceof Player target) {
            ItemStack item = thief.getInventory().getItemInMainHand();
            if ("blackbundle".equals(plugin.getCustomItemManager().getRelicId(item))) {
                event.setCancelled(true);
                List<ItemStack> contents = new ArrayList<>();
                for (int i = 0; i < 36; i++) {
                    ItemStack slotItem = target.getInventory().getItem(i);
                    if (slotItem != null) contents.add(slotItem);
                }
                Collections.shuffle(contents);
                for (int i = 0; i < 36; i++) {
                    target.getInventory().setItem(i, i < contents.size() ? contents.get(i) : null);
                }
                target.playSound(target.getLocation(), Sound.ENTITY_WARDEN_HEARTBEAT, 1.0f, 0.8f);
                target.sendMessage(MiniMessage.miniMessage().deserialize("<dark_purple><bold>[INDEX BUNDLE]</bold></dark_purple> <red>Inventory scrambled!</red>"));
            }
        }
    }

    public void restoreAllStolenItems() {
        for (Map.Entry<UUID, Map<Integer, ItemStack>> entry : activeStolenItems.entrySet()) {
            Player p = Bukkit.getPlayer(entry.getKey());
            if (p != null) {
                for (ItemStack item : entry.getValue().values()) p.getInventory().addItem(item);
            }
        }
        activeStolenItems.clear();
    }
}
