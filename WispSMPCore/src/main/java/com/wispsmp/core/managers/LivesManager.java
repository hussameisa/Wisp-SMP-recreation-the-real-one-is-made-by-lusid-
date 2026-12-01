package com.wispsmp.core.managers;

import com.wispsmp.core.WispSMPPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class LivesManager {
    private final WispSMPPlugin plugin;
    private final Map<UUID, Integer> playerLives = new HashMap<>();
    private final Map<UUID, String> customHeartTheme = new HashMap<>();
    private final File dataFile;
    private YamlConfiguration dataConfig;

    public LivesManager(WispSMPPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "lives.yml");
        loadAll();
    }

    public void loadAll() {
        if (!dataFile.exists()) {
            try {
                dataFile.getParentFile().mkdirs();
                dataFile.createNewFile();
            } catch (IOException e) { e.printStackTrace(); }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
        for (String key : dataConfig.getKeys(false)) {
            if (dataConfig.isConfigurationSection(key)) {
                UUID id = UUID.fromString(key);
                playerLives.put(id, dataConfig.getInt(key + ".lives", 3));
                String theme = dataConfig.getString(key + ".theme", "AUTO");
                if (!"AUTO".equalsIgnoreCase(theme)) customHeartTheme.put(id, theme.toLowerCase());
            } else {
                playerLives.put(UUID.fromString(key), dataConfig.getInt(key));
            }
        }
    }

    public void saveAll() {
        for (Map.Entry<UUID, Integer> entry : playerLives.entrySet()) {
            String k = entry.getKey().toString();
            dataConfig.set(k + ".lives", entry.getValue());
            dataConfig.set(k + ".theme", customHeartTheme.getOrDefault(entry.getKey(), "AUTO"));
        }
        try { dataConfig.save(dataFile); } catch (IOException e) { e.printStackTrace(); }
    }

    public int getLives(UUID uuid) {
        return playerLives.computeIfAbsent(uuid, k -> plugin.getConfig().getInt("lives.starting-lives", 3));
    }

    public void setHeartColorTheme(UUID uuid, String theme) {
        if ("auto".equalsIgnoreCase(theme)) {
            customHeartTheme.remove(uuid);
        } else {
            customHeartTheme.put(uuid, theme.toLowerCase());
        }
        saveAll();
        Player p = Bukkit.getPlayer(uuid);
        if (p != null) updatePlayerDisplay(p);
    }

    public void setLives(UUID uuid, int amount) {
        int max = plugin.getConfig().getInt("lives.max-lives", 5);
        int clamped = Math.max(0, Math.min(max, amount));
        playerLives.put(uuid, clamped);
        saveAll();

        Player p = Bukkit.getPlayer(uuid);
        if (p != null && p.isOnline()) {
            updatePlayerDisplay(p);
            if (clamped == 0) eliminatePlayer(p);
        }
    }

    public void removeLife(Player player) {
        int current = getLives(player.getUniqueId());
        if (current > 0) {
            setLives(player.getUniqueId(), current - 1);
            player.playSound(player.getLocation(), Sound.ENTITY_WITHER_HURT, 1.0f, 0.8f);
            int rem = getLives(player.getUniqueId());
            if (rem > 0) {
                Bukkit.broadcast(MiniMessage.miniMessage().deserialize(
                    "<red>" + player.getName() + " has lost a life.</red>"
                ));
            } else {
                Bukkit.broadcast(MiniMessage.miniMessage().deserialize(
                    "<red><bold>" + player.getName() + " Has Died</bold></red>"
                ));
            }
        }
    }

    public void eliminatePlayer(Player player) {
        String mode = plugin.getConfig().getString("lives.elimination-mode", "SPECTATOR");
        player.getWorld().strikeLightningEffect(player.getLocation());
        if ("BAN".equalsIgnoreCase(mode)) {
            Bukkit.getBanList(BanList.Type.NAME).addBan(player.getName(), "0 Wisp Lives", null, "WispSMPCore");
            player.kick(MiniMessage.miniMessage().deserialize("<red><bold>" + player.getName() + " Has Died</bold></red>"));
        } else {
            player.setGameMode(GameMode.SPECTATOR);
            player.sendMessage(MiniMessage.miniMessage().deserialize("<red>You have 0 lives left. Await revival via a thrown Targeted Eye of Revival!</red>"));
        }
    }

    public String resolveHeartGlyph(UUID uuid) {
        int lives = getLives(uuid);
        String theme = customHeartTheme.get(uuid);
        if (theme != null) {
            return switch (theme) {
                case "crimson", "red" -> plugin.getConfig().getString("lives.glyphs.crimson", "\uE002");
                case "gold", "yellow" -> plugin.getConfig().getString("lives.glyphs.gold", "\uE003");
                case "emerald", "green" -> plugin.getConfig().getString("lives.glyphs.emerald", "\uE004");
                case "amethyst", "purple" -> plugin.getConfig().getString("lives.glyphs.amethyst", "\uE005");
                case "shadow", "black" -> plugin.getConfig().getString("lives.glyphs.shadow", "\uE006");
                default -> plugin.getConfig().getString("lives.glyphs.cyan", "\uE001");
            };
        }
        if (lives >= 4) return plugin.getConfig().getString("lives.glyphs.emerald", "\uE004");
        if (lives == 3) return plugin.getConfig().getString("lives.glyphs.cyan", "\uE001");
        if (lives == 2) return plugin.getConfig().getString("lives.glyphs.gold", "\uE003");
        if (lives == 1) return plugin.getConfig().getString("lives.glyphs.crimson", "\uE002");
        return plugin.getConfig().getString("lives.glyphs.shadow", "\uE006");
    }

    public String buildHeartBar(UUID uuid) {
        int lives = getLives(uuid);
        int max = plugin.getConfig().getInt("lives.max-lives", 5);
        String full = resolveHeartGlyph(uuid);
        String empty = plugin.getConfig().getString("lives.glyphs.empty", "\uE007");
        StringBuilder sb = new StringBuilder("<white>");
        for (int i = 0; i < max; i++) {
            sb.append(i < lives ? full : empty);
        }
        sb.append("</white>");
        return sb.toString();
    }

    public void updatePlayerDisplay(Player player) {
        int lives = getLives(player.getUniqueId());
        String bar = buildHeartBar(player.getUniqueId());
        Component suffix = MiniMessage.miniMessage().deserialize(" <white>" + bar + "</white>");

        NamedTextColor nameColor = getLifeColor(player.getUniqueId(), lives);
        player.playerListName(Component.text(player.getName(), nameColor).append(suffix));

        Scoreboard sb = Bukkit.getScoreboardManager().getMainScoreboard();
        String teamName = "wisp_" + player.getUniqueId().toString().substring(0, 8);
        Team team = sb.getTeam(teamName);
        if (team == null) team = sb.registerNewTeam(teamName);
        team.color(nameColor);
        team.suffix(suffix);
        if (!team.hasEntry(player.getName())) {
            team.addEntry(player.getName());
        }
    }

    private NamedTextColor getLifeColor(UUID uuid, int lives) {
        String theme = customHeartTheme.get(uuid);
        if (theme != null) {
            return switch (theme) {
                case "crimson", "red" -> NamedTextColor.RED;
                case "gold", "yellow" -> NamedTextColor.GOLD;
                case "emerald", "green" -> NamedTextColor.GREEN;
                case "amethyst", "purple" -> NamedTextColor.LIGHT_PURPLE;
                case "shadow", "black" -> NamedTextColor.DARK_GRAY;
                default -> NamedTextColor.AQUA;
            };
        }
        if (lives >= 4) return NamedTextColor.GREEN;
        if (lives == 3) return NamedTextColor.AQUA;
        if (lives == 2) return NamedTextColor.GOLD;
        if (lives == 1) return NamedTextColor.RED;
        return NamedTextColor.DARK_GRAY;
    }

    public void startHudSyncTask() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) {
                updatePlayerDisplay(p);
                boolean locked = plugin.getRestrictorManager().isRestricted(p, "global");
                String status = locked ? " <dark_red><bold>[RESTRICTED]</bold></dark_red>" : "";
                p.sendActionBar(MiniMessage.miniMessage().deserialize(
                    "<gray>Lives:</gray> " + buildHeartBar(p.getUniqueId()) + status
                ));
            }
        }, 20L, 15L);
    }
}
