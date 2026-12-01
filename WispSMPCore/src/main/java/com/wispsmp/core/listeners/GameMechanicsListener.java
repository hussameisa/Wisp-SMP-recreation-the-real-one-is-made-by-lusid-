package com.wispsmp.core.listeners;

import com.wispsmp.core.WispSMPPlugin;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class GameMechanicsListener implements Listener {
    private final WispSMPPlugin plugin;

    public GameMechanicsListener(WispSMPPlugin plugin) {
        this.plugin = plugin;
        startToolPassiveTask();
        startTotemCheckTask();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player p = event.getPlayer();
        plugin.getLivesManager().getLives(p.getUniqueId());
        plugin.getLivesManager().updatePlayerDisplay(p);
    }

    @EventHandler
    public void onLethalDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player p)) return;
        if (p.getHealth() - event.getFinalDamage() <= 0) {
            if (plugin.getTwinManager().handleTwinDeath(p)) {
                event.setCancelled(true);
                return;
            }
            event.setCancelled(true);
            p.setHealth(p.getMaxHealth());
            plugin.getMultiDimensionManager().sendToInfiniteSkyFall(p);
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        plugin.getLivesManager().removeLife(event.getEntity());
    }

    private void startTotemCheckTask() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getGameMode() == GameMode.SPECTATOR) continue;
                boolean hasTotem = p.getInventory().getItemInMainHand().getType() == Material.TOTEM_OF_UNDYING ||
                                   p.getInventory().getItemInOffHand().getType() == Material.TOTEM_OF_UNDYING;
                if (!hasTotem) {
                    for (Entity e : p.getNearbyEntities(20.0, 20.0, 20.0)) {
                        if (e instanceof Player other && !other.equals(p)) {
                            p.damage(1000.0);
                            p.sendMessage(MiniMessage.miniMessage().deserialize("<red><bold>[TOTEM REQUIRED]</bold></red>"));
                            break;
                        }
                    }
                }
            }
        }, 20L, 20L);
    }

    private void startToolPassiveTask() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) {
                ItemStack main = p.getInventory().getItemInMainHand();
                String id = plugin.getCustomItemManager().getRelicId(main);
                if ("tool_lumber".equals(id) || "tool_fractured".equals(id) || "tool_burrow".equals(id)) {
                    p.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 40, 4, true, false));
                }
            }
        }, 20L, 20L);
    }

    @EventHandler
    public void onRelicInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        Action act = event.getAction();
        boolean isRight = (act == Action.RIGHT_CLICK_AIR || act == Action.RIGHT_CLICK_BLOCK);

        Player p = event.getPlayer();
        ItemStack item = p.getInventory().getItemInMainHand();
        String id = plugin.getCustomItemManager().getRelicId(item);

        if (id == null) return;

        if ("book_gen1".equals(id) && isRight) {
            event.setCancelled(true);
            plugin.getKnowledgeBookGUI().openGen1Book(p);
        } else if ("book_gen2".equals(id) && isRight) {
            event.setCancelled(true);
            plugin.getKnowledgeBookGUI().openGen2Book(p);
        } else if ("one_way_ticket".equals(id) && isRight) {
            event.setCancelled(true);
            item.setAmount(item.getAmount() - 1);
            p.teleport(Bukkit.getWorlds().get(0).getSpawnLocation());
        }
    }
}
