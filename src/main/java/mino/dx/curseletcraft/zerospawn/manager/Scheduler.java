package mino.dx.curseletcraft.zerospawn.manager;

import mino.dx.curseletcraft.zerospawn.ZeroSpawn;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.lang.reflect.Method;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public final class Scheduler {
    private final ZeroSpawn plugin;
    private final boolean folia;
    private Method getScheduler;
    private Method run;
    private Method runDelayed;
    private Method runAtFixedRate;
    private Method cancelTask;
    private Method teleportAsync;

    public Scheduler(ZeroSpawn plugin) {
        this.plugin = plugin;
        this.folia = plugin.isFolia();
        if (this.folia) {
            try {
                Class<?> entityScheduler = Class.forName("io.papermc.paper.threadedregions.scheduler.EntityScheduler");
                this.getScheduler = Entity.class.getMethod("getScheduler");
                this.run = entityScheduler.getMethod("run", Plugin.class, Consumer.class, Runnable.class);
                this.runDelayed = entityScheduler.getMethod("runDelayed", Plugin.class, Consumer.class, Runnable.class, Long.TYPE);
                this.runAtFixedRate = entityScheduler.getMethod("runAtFixedRate", Plugin.class, Consumer.class, Runnable.class, Long.TYPE, Long.TYPE);
                this.cancelTask = Class.forName("io.papermc.paper.threadedregions.scheduler.ScheduledTask").getMethod("cancel");
                this.teleportAsync = Entity.class.getMethod("teleportAsync", Location.class, PlayerTeleportEvent.TeleportCause.class);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Unsupported Folia version", e);
            }
        }
    }

    public boolean isFolia() {
        return this.folia;
    }

    public void run(Player player, Runnable task) {
        if (!this.folia) {
            if (Bukkit.isPrimaryThread()) {
                task.run();
            } else {
                Bukkit.getScheduler().runTask(this.plugin, task);
            }

        } else {
            invoke(this.run, invoke(this.getScheduler, player), this.plugin, consumer(task), null);
        }
    }

    public void runLater(Player player, Runnable task, long delayTicks) {
        if (!this.folia) {
            Bukkit.getScheduler().runTaskLater(this.plugin, task, delayTicks);
        } else {
            invoke(this.runDelayed, invoke(this.getScheduler, player), this.plugin, consumer(task), null, Math.max(1L, delayTicks));
        }
    }

    public Task runTimer(Player player, Runnable task, long delayTicks, long periodTicks) {
        if (!this.folia) {
            BukkitTask bukkitTask = Bukkit.getScheduler().runTaskTimer(this.plugin, task, delayTicks, periodTicks);
            Objects.requireNonNull(bukkitTask);
            return bukkitTask::cancel;
        } else {
            Object scheduled = invoke(this.runAtFixedRate, invoke(this.getScheduler, player), this.plugin, consumer(task), null, Math.max(1L, delayTicks), periodTicks);
            return () -> {
                if (scheduled != null) {
                    invoke(this.cancelTask, scheduled);
                }

            };
        }
    }

    public void teleport(Player player, Location to, PlayerTeleportEvent.TeleportCause cause, Runnable onSuccess) {
        if (!this.folia) {
            if (player.teleport(to, cause)) {
                onSuccess.run();
            }
        } else {
            this.run(player, () -> {
                CompletableFuture<Boolean> result = (CompletableFuture)invoke(this.teleportAsync, player, to, cause);
                result.thenAccept((success) -> {
                    if (Boolean.TRUE.equals(success)) {
                        this.run(player, onSuccess);
                    }

                });
            });
        }
    }

    private static Consumer<Object> consumer(Runnable task) {
        return (scheduledTask) -> task.run();
    }

    private static Object invoke(Method method, Object target, Object... args) {
        try {
            return method.invoke(target, args);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Folia call failed: " + method.getName(), e);
        }
    }

    private static boolean classExists(String name) {
        try {
            Class.forName(name);
            return true;
        } catch (ClassNotFoundException var2) {
            return false;
        }
    }

    public interface Task {
        void cancel();
    }
}
