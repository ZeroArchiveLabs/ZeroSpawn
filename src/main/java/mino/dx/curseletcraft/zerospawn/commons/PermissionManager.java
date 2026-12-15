package mino.dx.curseletcraft.zerospawn.commons;

import org.bukkit.Bukkit;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.bukkit.plugin.PluginManager;

import java.util.LinkedHashMap;
import java.util.Map;

@SuppressWarnings("ExtractMethodRecommender")
public final class PermissionManager {

    private PermissionManager() {
    }

    public static void registerPermissions() {
        PluginManager pm = Bukkit.getPluginManager();

        addIfAbsent(pm, new Permission("setspawn.spawn", "Use /spawn.", PermissionDefault.TRUE));
        addIfAbsent(pm, new Permission("setspawn.spawn.others", "Use /spawn <player>.", PermissionDefault.OP));
        addIfAbsent(pm, new Permission("setspawn.set", "Use /setspawn.", PermissionDefault.OP));
        addIfAbsent(pm, new Permission("setspawn.reload", "Use /setspawn reload.", PermissionDefault.OP));
        addIfAbsent(pm, new Permission("setspawn.bypass.cooldown", "No cooldown on /spawn.", PermissionDefault.OP));
        addIfAbsent(pm, new Permission("setspawn.bypass.delay", "Instant /spawn (no delay and no effects).", PermissionDefault.OP));
        addIfAbsent(pm, new Permission("setspawn.update", "Get told when a new version is out.", PermissionDefault.OP));

        Map<String, Boolean> adminChildren = new LinkedHashMap<>();
        adminChildren.put("setspawn.update", true);
        adminChildren.put("setspawn.spawn", true);
        adminChildren.put("setspawn.spawn.others", true);
        adminChildren.put("setspawn.set", true);
        adminChildren.put("setspawn.reload", true);
        adminChildren.put("setspawn.bypass.cooldown", true);
        adminChildren.put("setspawn.bypass.delay", true);

        Permission adminPermission = new Permission(
                "setspawn.admin",
                "All SetSpawn permissions.",
                PermissionDefault.OP,
                adminChildren
        );
        adminPermission.recalculatePermissibles();
        addIfAbsent(pm, adminPermission);
    }

    private static void addIfAbsent(PluginManager pm, Permission permission) {
        if (pm.getPermission(permission.getName()) == null) {
            pm.addPermission(permission);
        }
    }
}