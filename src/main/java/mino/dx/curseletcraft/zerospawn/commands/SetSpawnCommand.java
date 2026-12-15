package mino.dx.curseletcraft.zerospawn.commands;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import mino.dx.curseletcraft.zerospawn.commons.Messages;
import mino.dx.curseletcraft.zerospawn.ZeroSpawn;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class SetSpawnCommand implements BasicCommand {
    private final ZeroSpawn plugin;

    public SetSpawnCommand(ZeroSpawn plugin) {
        this.plugin = plugin;
    }

    @Override
    public void execute(@NonNull CommandSourceStack commandSourceStack, String @NonNull [] args) {
        CommandSender sender = commandSourceStack.getSender();

        Messages msg = this.plugin.messages();
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("setspawn.reload")) {
                msg.send(sender, "no-permission");
            } else {
                this.plugin.reload();
                this.plugin.messages().send(sender, "reloaded");
            }
        } else if (sender instanceof Player player) {
            this.plugin.spawnStore().set(player.getLocation());
            msg.send(player, "spawn-set");
        } else {
            msg.send(sender, "players-only");
        }
    }

    @Override
    public @NonNull Collection<String> suggest(@NonNull CommandSourceStack commandSourceStack, String @NonNull [] args) {
        List<String> result = new ArrayList<>();
        if (args.length == 1 && commandSourceStack.getSender().hasPermission("setspawn.reload") && "reload".startsWith(args[0].toLowerCase())) {
            result.add("reload");
        }

        return result;
    }

    @Override
    public String permission() {
        return "setspawn.set";
    }
}
