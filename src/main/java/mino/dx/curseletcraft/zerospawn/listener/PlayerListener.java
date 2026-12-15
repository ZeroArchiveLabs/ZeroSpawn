package mino.dx.curseletcraft.zerospawn.listener;


import mino.dx.curseletcraft.zerospawn.ZeroSpawn;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.*;

public final class PlayerListener implements Listener {
    private final ZeroSpawn plugin;

    public PlayerListener(ZeroSpawn plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (this.plugin.isCancelOnMove() && this.plugin.teleports().movedTooFar(player, event.getTo())) {
            this.plugin.teleports().cancel(player, "teleport-cancelled-move");
        }

    }

    @EventHandler(
            priority = EventPriority.MONITOR,
            ignoreCancelled = true
    )
    public void onDamage(EntityDamageEvent event) {
        Entity var3 = event.getEntity();
        if (var3 instanceof Player player) {
            if (this.plugin.isCancelOnDamage() && this.plugin.teleports().isWaiting(player)) {
                this.plugin.teleports().cancel(player, "teleport-cancelled-damage");
            }
        }

    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        this.plugin.teleports().cancel(event.getPlayer(), (String)null);
        this.plugin.teleports().saveCooldowns(); // giữ cooldown sống qua rejoin
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        String mode = this.plugin.getConfig().getString("spawn.teleport-on-join", "first-join").toLowerCase();
        boolean teleport = mode.equals("always") || mode.equals("first-join") && !player.hasPlayedBefore();
        Location spawn = this.plugin.spawnStore().get();
        if (teleport && spawn != null) {
            this.plugin.scheduler().runLater(player, () -> {
                if (player.isOnline()) {
                    this.plugin.scheduler().teleport(player, spawn, PlayerTeleportEvent.TeleportCause.PLUGIN, () -> {
                    });
                }

            }, 1L);
        }

    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onRespawn(PlayerRespawnEvent event) {
        if (this.plugin.getConfig().getBoolean("spawn.teleport-on-respawn", false) && !event.isBedSpawn() && !event.isAnchorSpawn()) {
            Location spawn = this.plugin.spawnStore().get();
            if (spawn != null) {
                event.setRespawnLocation(spawn);
            }

        }
    }
}
