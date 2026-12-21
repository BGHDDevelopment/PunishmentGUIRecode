package net.bghddevelopment.punishmentgui.utils;

import com.cryptomorin.xseries.profiles.builder.XSkull;
import com.cryptomorin.xseries.profiles.objects.Profileable;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CompletableFuture;
import java.util.UUID;

public final class Heads {
    private Heads() {}

    public static ItemStack external(String provider, String id) throws ReflectiveOperationException {
        Plugin plugin = Bukkit.getPluginManager().getPlugin(provider);
        if (plugin == null || !plugin.isEnabled() || id.isEmpty()) return null;
        if ("HeadDatabase".equals(provider)) return Database.lookup(id);

        Method getter = plugin.getClass().getMethod("getAPI");
        Object api = getter.invoke(null);
        if (api == null) return null;
        return (ItemStack) getter.getReturnType().getMethod("getSkullItem", int.class).invoke(api, Integer.parseInt(id));
    }

    private static final class Database {
        static ItemStack lookup(String id) {
            return new me.arcaniax.hdb.api.HeadDatabaseAPI().getItemHead(id);
        }
    }

    public static CompletableFuture<Profileable> prepareOffline(String owner) {
        if (owner.matches("[A-Za-z0-9_]{1,16}") && Bukkit.getPlayerExact(owner) == null) {
            return Profileable.username(owner).prepare();
        }
        if (owner.length() == 36) {
            UUID id = UUID.fromString(owner);
            if (Bukkit.getPlayer(id) == null) return Profileable.of(id).prepare();
        }
        return null;
    }

    public static void finish(ItemStack icon, CompletableFuture<Profileable> future) {
        if (future.isCompletedExceptionally()) return;
        Profileable profile = future.getNow(null);
        if (profile != null && profile.isReady()) XSkull.of(icon).profile(profile).apply();
    }

    @SuppressWarnings("deprecation")
    public static SkullMeta apply(SkullMeta meta, String owner) throws ReflectiveOperationException {
        if (owner.isEmpty()) return meta;
        UUID uuid = null;
        if (owner.length() == 36) uuid = UUID.fromString(owner);
        else if (!owner.matches("[A-Za-z0-9_]{1,16}")) {
            return (SkullMeta) XSkull.of(meta).profile(Profileable.detect(owner)).apply();
        }

        OfflinePlayer player = uuid != null ? Bukkit.getPlayer(uuid) : Bukkit.getPlayerExact(owner);
        if (player == null && uuid != null) player = Bukkit.getOfflinePlayer(uuid);
        if (player != null) {
            try {
                if (meta.setOwningPlayer(player)) return meta;
            } catch (NoSuchMethodError legacy) {
            }
            if (player.getName() != null) owner = player.getName();
        }
        if (owner.length() <= 16) {
            meta.setOwner(owner);
        } else if (uuid != null) {
            Field profile = meta.getClass().getDeclaredField("profile");
            profile.setAccessible(true);
            profile.set(meta, profile.getType().getConstructor(UUID.class, String.class).newInstance(uuid, ""));
        }
        return meta;
    }
}
