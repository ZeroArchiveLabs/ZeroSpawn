package mino.dx.curseletcraft.zerospawn.manager;

import mino.dx.curseletcraft.zerospawn.ZeroSpawn;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;

public final class SpawnStore {
    private final ZeroSpawn plugin;
    private final File file;
    private String worldName;
    private double x;
    private double y;
    private double z;
    private float yaw;
    private float pitch;

    public SpawnStore(ZeroSpawn plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "spawn.yml");
    }

    public void load() {
        this.worldName = null;
        if (this.file.exists()) {
            YamlConfiguration data = YamlConfiguration.loadConfiguration(this.file);
            this.worldName = data.getString("world");
            this.x = data.getDouble("x");
            this.y = data.getDouble("y");
            this.z = data.getDouble("z");
            this.yaw = (float)data.getDouble("yaw");
            this.pitch = (float)data.getDouble("pitch");
        }
    }

    public void set(Location location) {
        World world = location.getWorld();
        this.worldName = world.getName();
        this.x = location.getX();
        this.y = location.getY();
        this.z = location.getZ();
        this.yaw = location.getYaw();
        this.pitch = location.getPitch();
        YamlConfiguration data = new YamlConfiguration();
        data.set("world", this.worldName);
        data.set("x", this.x);
        data.set("y", this.y);
        data.set("z", this.z);
        data.set("yaw", this.yaw);
        data.set("pitch", this.pitch);

        try {
            data.save(this.file);
        } catch (IOException e) {
            this.plugin.getLogger().severe("Could not save spawn.yml: " + e.getMessage());
        }

        if (this.plugin.getConfig().getBoolean("spawn.set-world-spawn", true)) {
            world.setSpawnLocation(location);
        }

    }

    public Location get() {
        if (this.worldName == null) {
            return null;
        } else {
            World world = Bukkit.getWorld(this.worldName);
            return world == null ? null : new Location(world, this.x, this.y, this.z, this.yaw, this.pitch);
        }
    }

    public Location getOrDefault() {
        Location spawn = this.get();
        if (spawn != null) {
            return spawn;
        } else {
            Location fallback = (Bukkit.getWorlds().getFirst()).getSpawnLocation();
            return new Location(fallback.getWorld(), fallback.getBlockX() + 0.5F, fallback.getBlockY(), fallback.getBlockZ() + 0.5F);
        }
    }
}
