package mino.dx.curseletcraft.zerospawn.commons;

import mino.dx.curseletcraft.zerospawn.ZeroSpawn;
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

public final class Messages {
    private static final String FILE_NAME = "messages.yml";
    private static final Pattern HEX = Pattern.compile("&#([0-9a-fA-F]{6})");
    private final ZeroSpawn plugin;
    private YamlConfiguration messages = new YamlConfiguration();

    public Messages(ZeroSpawn plugin) {
        this.plugin = plugin;
    }

    public void load() {
        File file = new File(this.plugin.getDataFolder(), "messages.yml");
        if (!file.exists()) {
            this.plugin.saveResource("messages.yml", false);
        }

        this.messages = YamlConfiguration.loadConfiguration(file);
        InputStream defaults = this.plugin.getResource("messages.yml");
        if (defaults != null) {
            this.messages.setDefaults(YamlConfiguration.loadConfiguration(new InputStreamReader(defaults, StandardCharsets.UTF_8)));
        }

    }

    public String get(String key, String... replacements) {
        String text = this.messages.getString(key, "");

        for(int i = 0; i + 1 < replacements.length; i += 2) {
            text = text.replace(replacements[i], replacements[i + 1]);
        }

        return color(text);
    }

    public void send(CommandSender to, String key, String... replacements) {
        String text = this.get(key, replacements);
        if (!text.isEmpty()) {
            String var10001 = this.get("prefix");
            to.sendMessage(var10001 + text);
        }

    }

    public void actionBar(Player player, String text) {
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(text));
    }

    public String formatTime(long seconds) {
        long m = seconds / 60L;
        long s = seconds % 60L;
        return m > 0L ? this.get("time-minutes-seconds", "{m}", String.valueOf(m), "{s}", String.valueOf(s)) : this.get("time-seconds", "{s}", String.valueOf(s));
    }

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
}