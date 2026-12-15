package mino.dx.curseletcraft.zerospawn.manager;

import mino.dx.curseletcraft.zerospawn.ZeroSpawn;
import mino.dx.curseletcraft.zerospawn.commons.Messages;
import net.kyori.adventure.title.Title;
import java.time.Duration;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.io.File;
import java.io.IOException;

public final class TeleportManager {
    private static final String ARRIVAL_SOUND = "minecraft:entity.enderman.teleport";
    private static final PotionEffectType BLINDNESS = effect("blindness", "BLINDNESS");
    private static final PotionEffectType NAUSEA = effect("nausea", "CONFUSION");
    private final ZeroSpawn plugin;
    private final Map<UUID, Pending> pending = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastUse = new ConcurrentHashMap<>();
    private final File cooldownFile;

    public TeleportManager(ZeroSpawn plugin) {
        this.plugin = plugin;
        this.cooldownFile = new File(plugin.getDataFolder(), "cooldowns.yml");
        this.loadCooldowns();
    }

    // nạp cooldown từ lần chạy trước — cooldown sống qua restart/rejoin
    private void loadCooldowns() {
        this.lastUse.clear();
        if (!this.cooldownFile.exists()) {
            return;
        }
        YamlConfiguration data = YamlConfiguration.loadConfiguration(this.cooldownFile);
        for (String key : data.getKeys(false)) {
            try {
                this.lastUse.put(UUID.fromString(key), data.getLong(key));
            } catch (IllegalArgumentException ignored) {
                // key hỏng trong file, bỏ qua
            }
        }
    }

    // lưu cooldown xuống đĩa — gọi khi player quit và khi server tắt
    public void saveCooldowns() {
        YamlConfiguration data = new YamlConfiguration();
        this.lastUse.forEach((id, time) -> data.set(id.toString(), time));
        try {
            data.save(this.cooldownFile);
        } catch (IOException e) {
            this.plugin.getLogger().severe("Could not save cooldowns.yml: " + e.getMessage());
        }
    }

    public void start(Player player) {
        FileConfiguration config = this.plugin.getConfig();
        UUID id = player.getUniqueId();
        if (this.pending.containsKey(id)) {
            Messages.sendComponent(player, "already-teleporting");
        } else {
            if (!player.hasPermission("setspawn.bypass.cooldown")) {
                long cooldownMillis = config.getLong("teleport.cooldown", 300L) * 1000L;
                long left = (this.lastUse.getOrDefault(id, 0L) + cooldownMillis - System.currentTimeMillis() + 999L) / 1000L;
                if (left > 0L) {
                    Messages.sendComponent(player, "cooldown", "{time}", Messages.withTimeFormat(left));
                    return;
                }
            }

            int delay = config.getInt("teleport.delay", 5);
            if (delay > 0 && !player.hasPermission("setspawn.bypass.delay")) {
                this.addEffects(player, delay);
                Messages.sendComponent(player, "teleport-start", "{seconds}", String.valueOf(delay));
                this.showCountdown(player, delay);
                int[] secondsLeft = new int[]{delay - 1};
                Scheduler.Task task = this.plugin.scheduler().runTimer(player, () -> {
                    if (this.pending.containsKey(id)) {
                        if (secondsLeft[0] <= 0) {
                            Pending done = this.pending.remove(id);
                            if (done != null) {
                                done.task().cancel();
                            }

                            this.clearCountdown(player);
                            this.arrive(player, true);
                        } else {
                            this.showCountdown(player, secondsLeft[0]);
                            int var10002 = secondsLeft[0]--;
                        }
                    }
                }, 20L, 20L);
                this.pending.put(id, new Pending(task, player.getLocation()));
            } else {
                this.arrive(player, true);
            }
        }
    }

    public void teleportNow(Player player) {
        this.plugin.scheduler().run(player, () -> {
            this.cancel(player, null);
            this.arrive(player, false);
        });
    }

    public void cancel(Player player, String reasonKey) {
        Pending p = this.pending.remove(player.getUniqueId());
        if (p != null) {
            p.task().cancel();
            this.clearCountdown(player);
            if (reasonKey != null) {
                Messages.sendComponent(player, reasonKey);
            }

        }
    }

    public void cancelAll() {
        for(Pending p : new ArrayList<>(this.pending.values())) {
            p.task().cancel();
        }

        this.pending.clear();
    }

    public boolean isWaiting(Player player) {
        return this.pending.containsKey(player.getUniqueId());
    }

    public boolean movedTooFar(Player player, Location to) {
        Pending p = this.pending.get(player.getUniqueId());
        if (p != null && to != null) {
            return to.getWorld() != p.origin().getWorld() || to.distanceSquared(p.origin()) > (double)1.0F;
        } else {
            return false;
        }
    }

    private void arrive(Player player, boolean applyCooldown) {
        if (player.isOnline()) {
            Location spawn = this.plugin.spawnStore().getOrDefault();
            if (player.isInsideVehicle()) {
                player.leaveVehicle();
            }

            player.setFallDistance(0.0F);
            this.plugin.scheduler().teleport(player, spawn, PlayerTeleportEvent.TeleportCause.COMMAND, () -> {
                if (applyCooldown && !player.hasPermission("setspawn.bypass.cooldown")) {
                    this.lastUse.put(player.getUniqueId(), System.currentTimeMillis());
                }

                this.arrivalEffects(player);
                Messages.sendComponent(player, "teleport-done");
                if (this.plugin.spawnStore().get() == null && player.hasPermission("setspawn.set")) {
                    Messages.sendComponent(player, "spawn-not-set");
                }

            });
        }
    }

    private void arrivalEffects(Player player) {
        FileConfiguration config = this.plugin.getConfig();
        Location at = player.getLocation();

        try {
            if (config.getBoolean("arrival.sound", true)) {
                player.playSound(at, "minecraft:entity.enderman.teleport", 1.0F, 1.0F);
            }

            if (config.getBoolean("arrival.particles", true)) {
                at.getWorld().spawnParticle(Particle.PORTAL, at.add(0.0F, 1.0F, 0.0F), 80, 0.4, 0.8, 0.4, 0.2);
            }
        } catch (Throwable _) {
        }

    }

    private void addEffects(Player player, int delaySeconds) {
        FileConfiguration config = this.plugin.getConfig();
        int ticks = (delaySeconds + 1) * 20;
        if (config.getBoolean("effects.blindness", true) && BLINDNESS != null) {
            player.addPotionEffect(new PotionEffect(BLINDNESS, ticks, 0, false, false, false));
        }

        if (config.getBoolean("effects.nausea", true) && NAUSEA != null) {
            player.addPotionEffect(new PotionEffect(NAUSEA, ticks, 0, false, false, false));
        }

    }

    private void showCountdown(Player player, int secondsLeft) {
        FileConfiguration config = this.plugin.getConfig();
        String seconds = String.valueOf(secondsLeft);
        if (config.getBoolean("countdown.title", true)) {
            player.showTitle(Title.title(
                    Messages.getComponent("countdown-title"),
                    Messages.getComponent("countdown-subtitle", "{seconds}", seconds),
                    Title.Times.times(Duration.ZERO, Duration.ofMillis(1250), Duration.ofMillis(250))
            ));
        }

        if (config.getBoolean("countdown.action-bar", true)) {
            player.sendActionBar(Messages.getComponent("countdown-action-bar", "{seconds}", seconds));
        }

    }

    private void clearCountdown(Player player) {
        if (player.isOnline()) {
            FileConfiguration config = this.plugin.getConfig();
            // chỉ xóa effect mà plugin tự add (thời lượng ngắn đúng bằng delay),
            // tránh đè lên effect mà player đã có sẵn từ nguồn khác
            int ourTicks = (config.getInt("teleport.delay", 5) + 1) * 20 + 40;
            if (config.getBoolean("effects.blindness", true) && BLINDNESS != null) {
                PotionEffect current = player.getPotionEffect(BLINDNESS);
                if (current != null && current.getDuration() <= ourTicks) {
                    player.removePotionEffect(BLINDNESS);
                }
            }

            if (config.getBoolean("effects.nausea", true) && NAUSEA != null) {
                PotionEffect current = player.getPotionEffect(NAUSEA);
                if (current != null && current.getDuration() <= ourTicks) {
                    player.removePotionEffect(NAUSEA);
                }
            }

            if (config.getBoolean("countdown.title", true)) {
                player.clearTitle();
            }

            if (config.getBoolean("countdown.action-bar", true)) {
                player.sendActionBar(net.kyori.adventure.text.Component.empty());
            }

        }
    }

    private static PotionEffectType effect(String key, String legacyName) {
        try {
            PotionEffectType type = PotionEffectType.getByKey(NamespacedKey.minecraft(key));
            if (type != null) {
                return type;
            }
        } catch (Throwable var4) {
        }

        try {
            return PotionEffectType.getByName(legacyName);
        } catch (Throwable var3) {
            return null;
        }
    }

    private record Pending(Scheduler.Task task, Location origin) { }
}