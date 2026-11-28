package com.meteordevelopments.duels.command.commands.duels.subcommands;

import com.meteordevelopments.duels.DuelsPlugin;
import com.meteordevelopments.duels.command.BaseCommand;
import com.meteordevelopments.duels.core.kit.KitImpl;
import com.meteordevelopments.duels.core.queue.Queue;
import com.meteordevelopments.duels.util.NumberUtil;
import com.meteordevelopments.duels.util.StringUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class DeletequeueCommand extends BaseCommand {

    public DeletequeueCommand(final DuelsPlugin plugin) {
        super(plugin, "deletequeue", "deletequeue [name] or [bet] [-:kit]", "Deletes a queue by its name, or by bet and kit.", 2, false, "delqueue", "delq");
    }

    @Override
    protected void execute(final CommandSender sender, final String label, final String[] args) {
        // just a name given, so delete that exact queue, it's the only way to reach a queue
        // that shares its kit and bet with another one, like a 1v1 and a 2v2 on the same kit
        if (args.length == 2) {
            final Queue queue = queueManager.getByName(args[1]);

            if (queue == null) {
                lang.sendMessage(sender, "ERROR.queue.not-found-name", "name", args[1]);
                return;
            }

            queueManager.remove(sender, queue);
            final String kitName = queue.getKit() != null ? queue.getKit().getName() : lang.getMessage("GENERAL.none");
            lang.sendMessage(sender, "COMMAND.duels.delete-queue", "kit", kitName, "bet_amount", queue.getBet());
            return;
        }

        final int bet = NumberUtil.parseInt(args[1]).orElse(0);
        KitImpl kit = null;

        if (!args[2].equals("-")) {
            String name = StringUtil.join(args, " ", 2, args.length).replace("-", " ");
            kit = kitManager.get(name);

            if (kit == null) {
                lang.sendMessage(sender, "ERROR.kit.not-found", "name", name);
                return;
            }
        }

        final String kitName = kit != null ? kit.getName() : lang.getMessage("GENERAL.none");

        final List<Queue> matches = queueManager.getAll(kit, bet);

        if (matches.isEmpty()) {
            lang.sendMessage(sender, "ERROR.queue.not-found", "bet_amount", bet, "kit", kitName);
            return;
        }

        // more than one queue fits, so don't guess which one they meant, point them to the names instead
        if (matches.size() > 1) {
            final String names = matches.stream().map(Queue::getName).collect(Collectors.joining(", "));
            lang.sendMessage(sender, "ERROR.queue.multiple-found", "kit", kitName, "bet_amount", bet, "names", names);
            return;
        }

        queueManager.remove(sender, matches.get(0));

        lang.sendMessage(sender, "COMMAND.duels.delete-queue", "kit", kitName, "bet_amount", bet);
    }

    @Override
    public List<String> onTabComplete(final CommandSender sender, final Command command, final String alias, final String[] args) {
        if (args.length == 2) {
            final List<String> suggestions = new ArrayList<>(queueManager.getQueueNames());
            suggestions.addAll(Arrays.asList("0", "10", "50", "100", "500", "1000"));
            return handleTabCompletion(args[1], suggestions);
        }

        if (args.length > 2) {
            return handleTabCompletion(args[2], kitManager.getNames(true));
        }

        return null;
    }
}
