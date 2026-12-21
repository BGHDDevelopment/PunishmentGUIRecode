package net.bghddevelopment.punishmentgui.utils;

import com.google.gson.JsonParser;
import net.bghddevelopment.punishmentgui.PunishGUI;
import org.bukkit.Bukkit;

import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;

public final class UpdateChecker {
    private UpdateChecker() {}

    public static void check(PunishGUI plugin) {
        String installed = plugin.getDescription().getVersion();
        Logger logger = plugin.getLogger();
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                String available = latest();
                if (newer(available, installed)) logger.info("PunishmentGUI " + available + " is available (installed " + installed + ").");
            } catch (IOException | RuntimeException error) {
                logger.warning("Could not check for a PunishmentGUI update - " + error.getMessage());
            }
        });
    }

    private static String latest() throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL("https://updatecheck.bghddevelopment.com").openConnection();
        connection.setConnectTimeout(4000);
        connection.setReadTimeout(5000);
        connection.setRequestProperty("User-Agent", "PunishmentGUI");
        try {
            if (connection.getResponseCode() != 200) throw new IOException("HTTP " + connection.getResponseCode());
            try (InputStreamReader reader = new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)) {
                return new JsonParser().parse(reader).getAsJsonObject().getAsJsonObject("plugins")
                        .getAsJsonObject("PunishmentGUI").get("version").getAsString();
            }
        } finally {
            connection.disconnect();
        }
    }

    static boolean newer(String available, String installed) {
        int[] remote = parts(available);
        int[] local = parts(installed);
        for (int i = 0; i < Math.max(remote.length, local.length); i++) {
            int a = i < remote.length ? remote[i] : 0;
            int b = i < local.length ? local[i] : 0;
            if (a != b) return a > b;
        }
        return false;
    }

    private static int[] parts(String version) {
        if (!version.matches("[vV]?\\d+(\\.\\d+){0,3}")) throw new IllegalArgumentException("Invalid release version");
        return java.util.Arrays.stream(version.replaceFirst("^[vV]", "").split("\\.")).mapToInt(Integer::parseInt).toArray();
    }
}
