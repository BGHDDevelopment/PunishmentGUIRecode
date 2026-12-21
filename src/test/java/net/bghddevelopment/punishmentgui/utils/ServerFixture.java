package net.bghddevelopment.punishmentgui.utils;

import org.bukkit.*;
import org.bukkit.inventory.ItemType;
import org.mockito.MockedStatic;

import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.Iterator;
import java.util.stream.Stream;

import static org.mockito.Mockito.*;

public final class ServerFixture {
    public static MockedStatic<Bukkit> start() {
        String version = System.getProperty("spigot.version").split("-")[0];
        Server server = mock(Server.class);
        MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class);
        bukkit.when(Bukkit::getServer).thenReturn(server);
        bukkit.when(Bukkit::getVersion).thenReturn("git-Spigot (MC: " + version + ")");
        bukkit.when(Bukkit::getBukkitVersion).thenReturn(version + "-R0.1-SNAPSHOT");
        bukkit.when(() -> Bukkit.getRegistry(any())).thenAnswer(call -> new Types(call.getArgument(0)));
        return bukkit;
    }

    private static final class Types implements Registry<Keyed> {
        private final Class<?> type;
        Types(Class<?> type) { this.type = type; }

        public Keyed get(NamespacedKey key) {
            if (type != ItemType.class || "water".equals(key.getKey())) return null;
            return (Keyed) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{ItemType.Typed.class},
                    (proxy, method, args) -> {
                        switch (method.getName()) {
                            case "getKey": return key;
                            case "getMaxDurability": return (short) 0;
                            case "typed": return proxy;
                            case "toString": return key.toString();
                            default: return null;
                        }
                    });
        }
        public Keyed getOrThrow(NamespacedKey key) { return get(key); }
        public Stream<Keyed> stream() { return Stream.empty(); }
        public Iterator<Keyed> iterator() { return Collections.emptyIterator(); }
    }
}
