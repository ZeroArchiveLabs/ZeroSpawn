package mino.dx.curseletcraft.zerospawn.commons;

import mino.dx.curseletcraft.zerospawn.ZeroSpawn;
import mino.dx.curseletcraft.zerospawn.utils.ComponentUtils;
import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// todo đổi toàn bộ method sang static
public final class Messages {
    private static final Pattern HEX = Pattern.compile("&#([0-9a-fA-F]{6})");
    private final ZeroSpawn plugin;
    private YamlConfiguration messages = new YamlConfiguration();

    private static File file;
    private static YamlConfiguration config;

    // use Messages.initialize() instead
    @Deprecated
    public Messages(ZeroSpawn plugin) {
        this.plugin = plugin;
    }

    // use getComponent instead
    @Deprecated
    public String get(String key, String... replacements) {
        String text = this.messages.getString(key, "");

        for(int i = 0; i + 1 < replacements.length; i += 2) {
            text = text.replace(replacements[i], replacements[i + 1]);
        }

        return color(text);
    }

    // use sendComponent instead
    @Deprecated
    public void send(CommandSender to, String key, String... replacements) {
        String text = this.get(key, replacements);
        if (!text.isEmpty()) {
            String var10001 = this.get("prefix");
            to.sendMessage(var10001 + text);
        }
    }

    // use static sendActionBar instead
    @Deprecated
    public void actionBar(Player player, String text) {
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(text));
    }

    // use withTimeFormat instead
    @Deprecated
    public String formatTime(long seconds) {
        long m = seconds / 60L;
        long s = seconds % 60L;
        return m > 0L ? this.get("time-minutes-seconds", "{m}", String.valueOf(m), "{s}", String.valueOf(s)) : this.get("time-seconds", "{s}", String.valueOf(s));
    }

    // no longer use with old ChatColor by md5
    @Deprecated
    static String color(String text) {
        Matcher matcher = HEX.matcher(text);
        StringBuilder out = new StringBuilder();

        while(matcher.find()) {
            String hex = ChatColor.of("#" + matcher.group(1)).toString();
            matcher.appendReplacement(out, Matcher.quoteReplacement(hex));
        }

        matcher.appendTail(out);
        return org.bukkit.ChatColor.translateAlternateColorCodes('&', out.toString());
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