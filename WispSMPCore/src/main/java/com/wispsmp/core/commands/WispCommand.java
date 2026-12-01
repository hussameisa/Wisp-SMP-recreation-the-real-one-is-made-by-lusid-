package com.wispsmp.core.commands;

import com.wispsmp.core.WispSMPPlugin;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class WispCommand implements CommandExecutor, TabCompleter {
    private final WispSMPPlugin plugin;

    public WispCommand(WispSMPPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("twins")) {
            if (!(sender instanceof Player p)) return true;
            if (args.length >= 2 && args[0].equalsIgnoreCase("link")) {
                Player target = Bukkit.getPlayer(args[1]);
                if (target != null && !target.equals(p)) plugin.getTwinManager().linkTwins(p, target);
            } else if (args.length >= 1 && args[0].equalsIgnoreCase("unlink")) {
                plugin.getTwinManager().unlinkTwins(p);
            }
            return true;
        }

        if (command.getName().equalsIgnoreCase("restrictorgui")) {
            if (sender instanceof Player p) plugin.getRestrictorGUI().openRestrictorMenu(p);
            return true;
        }

        if (args.length == 0) return true;

        switch (args[0].toLowerCase()) {
            case "give" -> {
                if (sender instanceof Player p && args.length >= 2) {
                    ItemStack relic = plugin.getCustomItemManager().createRelic(args[1]);
                    if (relic != null) p.getInventory().addItem(relic);
                }
            }
            case "lives" -> {
                if (args.length >= 3) {
                    Player target = Bukkit.getPlayer(args[1]);
                    if (target != null) plugin.getLivesManager().setLives(target.getUniqueId(), Integer.parseInt(args[2]));
                }
            }
            case "color" -> {
                if (args.length >= 3) {
                    Player target = Bukkit.getPlayer(args[1]);
                    if (target != null) plugin.getLivesManager().setHeartColorTheme(target.getUniqueId(), args[2]);
                }
            }
            case "pedestal" -> {
                if (sender instanceof Player p) plugin.getPedestalManager().createPedestal(p.getLocation());
            }
            case "port" -> {
                if (sender instanceof Player p) plugin.getPortDimensionManager().togglePortDimension(p);
            }
            case "book" -> {
                if (sender instanceof Player p) {
                    if (args.length >= 2 && args[1].equalsIgnoreCase("2")) plugin.getKnowledgeBookGUI().openGen2Book(p);
                    else plugin.getKnowledgeBookGUI().openGen1Book(p);
                }
            }
            case "reload" -> plugin.reloadConfig();
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (command.getName().equalsIgnoreCase("wisp")) {
            if (args.length == 1) return List.of("give", "lives", "color", "pedestal", "port", "book", "reload");
            if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
                return List.of("eye_of_revival", "port_key", "time_clock", "division_rod", "snorlax", "thing_1", "thing_2", "restrictor", "book_gen1", "book_gen2", "blackbundle", "one_way_ticket", "tool_lumber", "tool_fractured", "tool_burrow");
            }
        }
        return List.of();
    }
}
