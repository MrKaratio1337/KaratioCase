package pl.karatiodev.cases.commands;

import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import pl.karatiodev.cases.CasePlugin;
import pl.karatiodev.cases.cases.CaseData;
import pl.karatiodev.cases.inventories.CaseEditorInventory;
import pl.karatiodev.cases.utilities.MessageUtility;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;

@RequiredArgsConstructor
public class CaseCommand implements CommandExecutor, TabCompleter {

    private final CasePlugin plugin;

    private static final List<String> COMMANDS = List.of("create", "delete", "setpos", "list", "info", "givekey", "edit", "reload");

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("karatiocase.admin")) {
            sender.sendMessage(MessageUtility.deserialize("<red>No permission."));
            return true;
        }
        if (args.length == 0) {
            help(sender);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        boolean valid = switch (sub) {
            case "create" -> args.length == 3;
            case "delete", "info", "edit", "setpos" -> args.length == 2;
            case "list", "reload" -> args.length == 1;
            case "givekey" -> args.length >= 2 && args.length <= 4;
            default -> false;
        };

        if (!valid) {
            help(sender);
            return true;
        }

        switch (sub) {
            case "create", "edit", "setpos" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(MessageUtility.deserialize("<red>Only players can use this command."));
                    return true;
                }
                switch (sub) {
                    case "create" -> create(player, args[1], args[2]);
                    case "edit" -> edit(player, args[1]);
                    case "setpos" -> setPosition(player, args[1]);
                }
            }
            case "delete" -> delete(sender, args[1]);
            case "info" -> info(sender, args[1]);
            case "list" -> list(sender);
            case "reload" -> reload(sender);
            case "givekey" -> handleGiveKey(sender, args);
        }
        return true;
    }

    private void handleGiveKey(CommandSender sender, String[] args) {
        String id = args[1];
        boolean self = args.length == 2 || (args.length == 3 && args[2].matches("[+-]?[0-9]+"));
        int amount = 1;
        if (args.length == 4 || (self && args.length == 3)) {
            try {
                amount = Integer.parseInt(args[args.length - 1]);
            } catch (NumberFormatException ex) {
                sender.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getOutOfBound()));
                return;
            }
        }
        if (self) {
            if (sender instanceof Player player) {
                giveKeyToTarget(sender, player, id, amount);
            } else {
                sender.sendMessage("Usage: /case givekey <id> <player|all> [amount]");
            }
            return;
        }
        if (!plugin.getCaseManager().exists(id)) {
            sender.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getCaseNotFound().replace("%id%", id)));
            return;
        }
        giveKeyTarget(sender, id, args[2], amount);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("karatiocase.admin") || args.length == 0) {
            return List.of();
        }

        List<String> options = new ArrayList<>();
        String sub = args[0].toLowerCase(Locale.ROOT);

        if (args.length == 1) {
            options.addAll(COMMANDS);
        } else if (args.length == 2) {
            switch (sub) {
                case "delete",
                     "setpos",
                     "info",
                     "givekey",
                     "edit" -> plugin.getCaseManager().getCases().forEach(data -> options.add(data.getId()));
            }
        } else if (sub.equals("givekey") && args.length == 3) {
            options.add("all");
            for (Player online : Bukkit.getOnlinePlayers()) {
                if (!(sender instanceof Player viewer) || viewer.canSee(online)) {
                    options.add(online.getName());
                }
            }
        } else if (sub.equals("givekey") && args.length == 4) {
            options.addAll(List.of("1", "5", "10", "32", "64"));
        }

        String prefix = args[args.length - 1].toLowerCase(Locale.ROOT);

        return options.stream().filter(s -> s.toLowerCase(Locale.ROOT).startsWith(prefix)).toList();
    }

    private void help(CommandSender sender){
        sender.sendMessage(MessageUtility.deserialize("<gold>KaratioCase <gray>- admin commands"));
        sender.sendMessage(MessageUtility.deserialize("<yellow>/case create <id> <name>"));
        sender.sendMessage(MessageUtility.deserialize("<yellow>/case delete <id>"));
        sender.sendMessage(MessageUtility.deserialize("<yellow>/case setpos <id>"));
        sender.sendMessage(MessageUtility.deserialize("<yellow>/case givekey <id> [player|all] [amount]"));
        sender.sendMessage(MessageUtility.deserialize("<yellow>/case list"));
        sender.sendMessage(MessageUtility.deserialize("<yellow>/case info <id>"));
        sender.sendMessage(MessageUtility.deserialize("<yellow>/case edit <id>"));
        sender.sendMessage(MessageUtility.deserialize("<yellow>/case reload"));
    }

    private void create(Player player, String id, String name){
        if (!plugin.getCaseManager().isValidId(id)) {
            player.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getInvalidPattern()));
            return;
        }

        if(plugin.getCaseManager().exists(id)){
            player.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getCaseExist().replace("%id%", id)));
            return;
        }

        ItemStack heldItem = player.getInventory().getItemInMainHand();
        if(heldItem.getType().isAir()){
            player.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getHandEmpty()));
            return;
        }

        Material blockType = heldItem.getType();

        if (!blockType.isBlock() || blockType.isAir()) {
            player.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getBlockMustBePlaceable()));
            return;
        }

        if (plugin.getCaseManager().findByLocation(player.getLocation()) != null) {
            player.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getCaseAlreadyInLocation()));
            return;
        }

        CaseData caseData = plugin.getCaseManager().create(id, name, blockType, player.getLocation());

        if(caseData == null){
            player.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getErrorCreate()));
            return;
        }

        player.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getCaseCreated().replace("%id%", caseData.getId()).replace("%type%", blockType.name())));
    }

    private void delete(CommandSender sender, String id){
        if (plugin.getCaseEditorManager().isCaseBeingEdited(id)) {
            sender.sendMessage(MessageUtility.deserialize("<red>You cannot delete a case while it is being edited!"));
            return;
        }

        if(!plugin.getCaseManager().delete(id)){
            sender.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getCaseNotFound().replace("%id%", id)));
            return;
        }

        sender.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getCaseDeleted().replace("%id%", id)));
    }

    private void setPosition(Player player, String id){
        CaseData caseData = plugin.getCaseManager().get(id);

        if(caseData == null){
            player.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getCaseNotFound().replace("%id%", id)));
            return;
        }

        if(!plugin.getCaseManager().move(id, player.getLocation())){
            player.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getPositionCantChanged()));
            return;
        }

        player.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getPositionChanged().replace("%id%", caseData.getId())));
    }

    private void list(CommandSender sender){
        if(plugin.getCaseManager().getCases().isEmpty()){
            sender.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getNoChests()));
            return;
        }

        sender.sendMessage(MessageUtility.deserialize("<gold>Configured cases:"));
        plugin.getCaseManager().getCases().forEach(caseData -> {
            sender.sendMessage(MessageUtility.deserialize("<gray>- <yellow>" + caseData.getId() + " <dark_gray>(" + caseData.getRewards().size() + " rewards)"));
        });
    }

    private void info(CommandSender sender, String id){
        CaseData caseData = plugin.getCaseManager().get(id);

        if(caseData == null){
            sender.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getCaseNotFound().replace("%id%", id)));
            return;
        }

        sender.sendMessage(MessageUtility.deserialize("<gold>Case information:"));
        sender.sendMessage(MessageUtility.deserialize("<gray>ID <yellow>" + caseData.getId()));
        sender.sendMessage(MessageUtility.deserialize("<gray>Name <yellow>" + caseData.getDisplayName()));
        sender.sendMessage(MessageUtility.deserialize("<gray>Block <yellow>" + caseData.getBlockType()));
        sender.sendMessage(MessageUtility.deserialize("<gray>World <yellow>" + caseData.getLocation().getWorld()));
        sender.sendMessage(MessageUtility.deserialize("<gray>Rewards size <yellow>" + caseData.getRewards().size()));
    }

    private void edit(Player player, String id){
        CaseData caseData = plugin.getCaseManager().get(id);
        if(caseData == null){
            player.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getCaseNotFound().replace("%id%", id)));
            return;
        }

        if(plugin.getAnimationManager().isRunning(player)){
            player.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getAnimationRunning()));
            return;
        }

        if(plugin.getCaseEditorManager().isEditing(player)){
            player.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getEditing()));
            return;
        }

        if (plugin.getCaseEditorManager().isCaseBeingEdited(caseData.getId())) {
            player.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getCaseIsEditingNow()));
            return;
        }

        CaseEditorInventory.open(player, caseData);
    }

    private void reload(CommandSender sender){
        if (plugin.getCaseEditorManager().hasActiveSessions()) {
            sender.sendMessage(MessageUtility.deserialize("<red>Close all case editors before reloading!"));
            return;
        }

        plugin.getCaseManager().invalidateLoadState();

        try{
            plugin.getConfigs().reload(plugin);
            plugin.getCaseManager().load();
        } catch (RuntimeException e){
            plugin.getLogger().log(Level.SEVERE, "Failed to reload configuration files.", e);
            sender.sendMessage(MessageUtility.deserialize("<red>Configuration reload failed! Check the console."));
            return;
        }

        if (!plugin.getCaseManager().isLoadedSuccessfully()) {
            sender.sendMessage(MessageUtility.deserialize("<red>Could not reload cases.yml! Check the console."));
            return;
        }

        sender.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getConfigReload()));
    }

    private void giveKeyTarget(CommandSender sender, String id, String targetName, int amount){
        if(amount < 1 || amount > 2304){
            sender.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getOutOfBound()));
            return;
        }

        if(targetName.equalsIgnoreCase("all")){
            if(Bukkit.getOnlinePlayers().isEmpty()){
                sender.sendMessage(MessageUtility.deserialize("<red>No players at server :("));
                return;
            }

            for(Player target : Bukkit.getOnlinePlayers()){
                giveKeyToTarget(sender, target, id, amount);
            }

            sender.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getKeyAllGived().replace("%id%", id).replace("%amount%", String.valueOf(amount))));
            return;
        }

        Player target = Bukkit.getPlayerExact(targetName);
        if(target == null){
            sender.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getPlayerOffline().replace("%player%", targetName)));
            return;
        }

        giveKeyToTarget(sender, target, id, amount);
    }

    private void giveKeyToTarget(CommandSender sender, Player target, String id, int amount){
        CaseData caseData = plugin.getCaseManager().get(id);
        if(caseData == null){
            sender.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getCaseNotFound().replace("%id%", id)));
            return;
        }

        if(amount < 1 || amount > 2304){
            sender.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getOutOfBound()));
            return;
        }

        ItemStack key = plugin.getCaseManager().createKey(id);
        if(key == null){
            sender.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getCantCreateKey()));
            return;
        }

        giveItems(target, key, amount);

        sender.sendMessage(MessageUtility.deserialize(plugin.getConfigs().getMessagesConfig().getKeyGived()
                .replace("%amount%", String.valueOf(amount))
                .replace("%id%", id)
                .replace("%player%", target.getName())));
    }

    private void giveItems(Player player, ItemStack item, int amount){
        int maxStack = item.getMaxStackSize();
        int remaining = amount;

        while(remaining > 0){
            int currentAmount = Math.min(remaining, maxStack);

            ItemStack clone = item.clone();
            clone.setAmount(currentAmount);

            Map<Integer, ItemStack> leftovers = player.getInventory().addItem(clone);
            leftovers.values().forEach(leftover -> player.getWorld().dropItemNaturally(player.getLocation(), leftover));

            remaining -= currentAmount;
        }
    }
}

