package mino.dx.curseletcraft.zerospawn.commons;

import mino.dx.curseletcraft.zerospawn.ZeroSpawn;
import mino.dx.curseletcraft.zerospawn.utils.ComponentUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

// toàn bộ method là static — nạp bằng Messages.initialize(plugin) trong onEnable
public final class Messages {
    private static File file;
    private static YamlConfiguration config;

    private Messages() {
    }

    public static void initialize(ZeroSpawn plugin) {
        Messages.file = new File(plugin.getDataFolder(), "messages.yml");
        if (!Messages.file.exists()) {
            plugin.saveResource("messages.yml", false);
        }

        Messages.config = YamlConfiguration.loadConfiguration(Messages.file);
        InputStream defaults = plugin.getResource("messages.yml");
        if (defaults != null) {
            Messages.config.setDefaults(YamlConfiguration.loadConfiguration(new InputStreamReader(defaults, StandardCharsets.UTF_8)));
        }
    }

    public static Component getComponent(String key, String... replacements) {
        String text = config.getString(key, "");

        for(int i = 0; i + 1 < replacements.length; i += 2) {
            text = text.replace(replacements[i], replacements[i + 1]);
        }

        return ComponentUtils.deserialize(text);
    }

    public static void sendComponent(CommandSender to, String key, String... replacements) {
        Component c = getComponent(key, replacements);
        if (!c.equals(Component.empty())) {
            Component prefix = getComponent("prefix");
            to.sendMessage(ComponentUtils.concat(prefix, c));
        }
    }

    public static void sendActionBar(Player player, String text) {
        player.sendActionBar(ComponentUtils.deserialize(text));
    }

    public static String withTimeFormat(long seconds) {
        long m = seconds / 60L;
        long s = seconds % 60L;

        return m > 0L
                ? getString("time-minutes-seconds", "{m}", String.valueOf(m), "{s}", String.valueOf(s))
                : getString("time-seconds", "{s}", String.valueOf(s));
    }

    private static String getString(String key, String... replacements) {
        String text = config.getString(key, "");
        for(int i = 0; i + 1 < replacements.length; i += 2) {
            text = text.replace(replacements[i], replacements[i + 1]);
        }
        return text;
    }
}
