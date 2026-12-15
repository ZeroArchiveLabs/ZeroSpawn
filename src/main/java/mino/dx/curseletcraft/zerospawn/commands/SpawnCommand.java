package mino.dx.curseletcraft.zerospawn.commands;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import mino.dx.curseletcraft.zerospawn.commons.Messages;
import mino.dx.curseletcraft.zerospawn.ZeroSpawn;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class SpawnCommand implements BasicCommand {
    private final ZeroSpawn plugin;

    public SpawnCommand(ZeroSpawn plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(@NonNull CommandSourceStack commandSourceStack, String @NonNull [] args) {
        CommandSender sender = commandSourceStack.getSender();
        Messages msg = this.plugin.messages();
        if (args.length > 0) {
            if (!sender.hasPermission("setspawn.spawn.others")) {
                msg.send(sender, "no-permission");
            } else {
                Player target = Bukkit.getPlayerExact(args[0]);
                if (target == null) {
                    msg.send(sender, "player-not-found", "{player}", args[0]);
                } else {
                    this.plugin.teleports().teleportNow(target);
                    if (target != sender) {
                        msg.send(sender, "teleported-other", "{player}", target.getName());
                    }
                }
            }
        } else if (sender instanceof Player player) {
            this.plugin.teleports().start(player);
        } else {
            msg.send(sender, "players-only");
        }
    }

    @Override
    public Collection<String> suggest(CommandSourceStack commandSourceStack, String[] args) {
        CommandSender sender = commandSourceStack.getSender();

        List<String> result = new ArrayList<>();
        if (args.length == 1 && sender.hasPermission("setspawn.spawn.others")) {
            String typed = args[0].toLowerCase();

            for(Player online : Bukkit.getOnlinePlayers()) {
                if (online.getName().toLowerCase().startsWith(typed)) {
                    result.add(online.getName());
                }
            }
        }

        return result;
    }

    @Override
    public @Nullable String permission() {
        return BasicCommand.super.permission();
    }
}
