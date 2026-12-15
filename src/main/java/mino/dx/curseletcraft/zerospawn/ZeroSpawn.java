package mino.dx.curseletcraft.zerospawn;

import mino.dx.curseletcraft.zerospawn.commands.SetSpawnCommand;
import mino.dx.curseletcraft.zerospawn.commands.SpawnCommand;
import mino.dx.curseletcraft.zerospawn.commons.Messages;
import mino.dx.curseletcraft.zerospawn.commons.PermissionManager;
import mino.dx.curseletcraft.zerospawn.listener.PlayerListener;
import mino.dx.curseletcraft.zerospawn.manager.Scheduler;
import mino.dx.curseletcraft.zerospawn.manager.SpawnStore;
import mino.dx.curseletcraft.zerospawn.manager.TeleportManager;
import mino.dx.curseletcraft.zerospawn.utils.ReflectionUtils;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public final class ZeroSpawn extends JavaPlugin {
    private Scheduler scheduler;
    private Messages messages;
    private SpawnStore spawnStore;
    private TeleportManager teleports;

    private boolean isFolia = false;

    // cache config để không đọc YAML mỗi tick (xem PlayerListener)
    private volatile boolean cancelOnMove = true;
    private volatile boolean cancelOnDamage = true;

    @Override
    public void onEnable() {
        this.isFolia = ReflectionUtils.hasClass("io.papermc.paper.threadedregions.RegionizedServer");
        if (isFolia) {
            getLogger().info("Folia detected - using region schedulers.");
        }

        Messages.initialize(this); // định thay thế cho method load trong class Messages
        PermissionManager.registerPermissions();

        this.saveDefaultConfig();
        this.scheduler = new Scheduler(this);
        this.messages = new Messages(this);
        this.spawnStore = new SpawnStore(this);
        this.teleports = new TeleportManager(this);
        this.reload();

        this.registerCommand(
                "spawn",
                "Teleport to the server spawn.",
                List.of("hub", "lobby"),
                new SpawnCommand(this)
        );
        this.registerCommand(
                "setspawn",
                "Set the server spawn at your location, or reload the config.",
                new SetSpawnCommand(this)
        );

        this.getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        if (this.scheduler.isFolia()) {
            this.getLogger().info("Folia detected - using region schedulers.");
        }
    }

    @Override
    public void onDisable() {
        if (this.teleports != null) {
            this.teleports.cancelAll();
            this.teleports.saveCooldowns();
        }
    }

    public void reload() {
        this.reloadConfig();
        this.cancelOnMove = this.getConfig().getBoolean("teleport.cancel-on-move", true);
        this.cancelOnDamage = this.getConfig().getBoolean("teleport.cancel-on-damage", true);
        this.spawnStore.load();
    }

    public Scheduler scheduler() {
        return this.scheduler;
    }

    public Messages messages() {
        return this.messages;
    }

    public SpawnStore spawnStore() {
        return this.spawnStore;
    }

    public TeleportManager teleports() {
        return this.teleports;
    }

    public boolean isFolia() {
        return isFolia;
    }

    public boolean isCancelOnMove() {
        return this.cancelOnMove;
    }

    public boolean isCancelOnDamage() {
        return this.cancelOnDamage;
    }
}
