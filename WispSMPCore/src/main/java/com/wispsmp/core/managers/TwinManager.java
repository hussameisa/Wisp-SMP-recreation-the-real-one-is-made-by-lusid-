package com.wispsmp.core.managers;

import com.wispsmp.core.WispSMPPlugin;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.*;

public class TwinManager {
    private final WispSMPPlugin plugin;
    private final Map<UUID, UUID> twinLinks = new HashMap<>();
    private final Set<UUID> pendingDeathTick = new HashSet<>();
    private boolean tickTaskRunning = false;

    public TwinManager(WispSMPPlugin plugin) {
        this.plugin = plugin;
    }

    public void linkTwins(Player p1, Player p2) {
        twinLinks.put(p1.getUniqueId(), p2.getUniqueId());
        twinLinks.put(p2.getUniqueId(), p1.getUniqueId());
        p1.sendMessage(MiniMessage.miniMessage().deserialize("<gold>[Conjoined Twins]</gold> <gray>Soul-bound with</gray> <aqua>" + p2.getName() + "</aqua><gray>!</gray>"));
        p2.sendMessage(MiniMessage.miniMessage().deserialize("<gold>[Conjoined Twins]</gold> <gray>Soul-bound with</gray> <red>" + p1.getName() + "</red><gray>!</gray>"));
    }

    public void unlinkTwins(Player p) {
        UUID partner = twinLinks.remove(p.getUniqueId());
        if (partner != null) {
            twinLinks.remove(partner);
            Player p2 = Bukkit.getPlayer(partner);
            if (p2 != null) p2.sendMessage(MiniMessage.miniMessage().deserialize("<gray>[Conjoined Twins] Soul bond severed.</gray>"));
        }
        p.sendMessage(MiniMessage.miniMessage().deserialize("<gray>[Conjoined Twins] Soul bond severed.</gray>"));
    }

    public boolean handleTwinDeath(Player dying) {
        UUID partnerId = twinLinks.get(dying.getUniqueId());
        if (partnerId == null) return false;

        Player partner = Bukkit.getPlayer(partnerId);
        if (partner == null || !partner.isOnline() || partner.isDead()) {
            return false;
        }

        if (pendingDeathTick.contains(partnerId)) {
            pendingDeathTick.remove(dying.getUniqueId());
            pendingDeathTick.remove(partnerId);
            return false;
        }

        pendingDeathTick.add(dying.getUniqueId());
        dying.setHealth(4.0);
        dying.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, dying.getLocation().add(0, 1, 0), 30, 0.3, 0.3, 0.3, 0.1);
        dying.getWorld().playSound(dying.getLocation(), Sound.ITEM_TOTEM_USE, 1.0f, 1.2f);
        dying.sendMessage(MiniMessage.miniMessage().deserialize("<gold><bold>[TWIN BOND]</bold></gold> <yellow>You survived because your twin is still alive!</yellow>"));

        if (!tickTaskRunning) {
            tickTaskRunning = true;
            Bukkit.getScheduler().runTask(plugin, () -> {
                pendingDeathTick.clear();
                tickTaskRunning = false;
            });
        }

        return true;
    }
}
