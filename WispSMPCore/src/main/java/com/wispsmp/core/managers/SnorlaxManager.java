package com.wispsmp.core.managers;

import com.wispsmp.core.WispSMPPlugin;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SnorlaxManager implements Listener {
    private final WispSMPPlugin plugin;
    private final Map<UUID, Location> frozenPlayers = new HashMap<>();

    public SnorlaxManager(WispSMPPlugin plugin) {
        this.plugin = plugin;
        startFreezeTask();
    }

    public void freezePlayer(Player target) {
        frozenPlayers.put(target.getUniqueId(), target.getLocation().clone());
        target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 999999, 255, true, false));
        target.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 999999, 128, true, false));
        target.sendMessage(MiniMessage.miniMessage().deserialize("<aqua><bold>[SNORLAX]</bold></aqua> <red>Infinitely frozen by a Snorlax Snowball!</red>"));
    }

    public void unfreezePlayer(Player target) {
        if (frozenPlayers.remove(target.getUniqueId()) != null) {
            target.removePotionEffect(PotionEffectType.SLOWNESS);
            target.removePotionEffect(PotionEffectType.JUMP_BOOST);
            target.sendMessage(MiniMessage.miniMessage().deserialize("<aqua><bold>[SNORLAX]</bold></aqua> <green>You have broken free!</green>"));
            target.playSound(target.getLocation(), Sound.BLOCK_GLASS_BREAK, 1.0f, 1.0f);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player victim) {
            if (frozenPlayers.containsKey(victim.getUniqueId())) unfreezePlayer(victim);
        }
    }

    @EventHandler
    public void onPearl(PlayerTeleportEvent event) {
        if (event.getCause() == PlayerTeleportEvent.TeleportCause.ENDER_PEARL) {
            if (frozenPlayers.containsKey(event.getPlayer().getUniqueId())) unfreezePlayer(event.getPlayer());
        }
    }

    private void startFreezeTask() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Map.Entry<UUID, Location> entry : frozenPlayers.entrySet()) {
                Player p = Bukkit.getPlayer(entry.getKey());
                if (p != null && p.isOnline()) {
                    Location loc = entry.getValue();
                    if (p.getLocation().distanceSquared(loc) > 0.05) p.teleport(loc);
                }
            }
        }, 5L, 2L);
    }
}
