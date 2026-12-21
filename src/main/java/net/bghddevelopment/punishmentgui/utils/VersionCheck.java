package net.bghddevelopment.punishmentgui.utils;

import org.bukkit.Bukkit;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class VersionCheck {
    private static final String NUMBER = "(\\d+)\\.(\\d+)(?:\\.(\\d+))?(-(?:rc|pre|snapshot)-?\\d+)?(?=$|[-+\\s)])";
    private static final Pattern TAG = Pattern.compile("\\bMC:\\s*" + NUMBER, Pattern.CASE_INSENSITIVE);
    private static final Pattern API = Pattern.compile("^" + NUMBER, Pattern.CASE_INSENSITIVE);
    private static final VersionCheck UNKNOWN = new VersionCheck(0, 0, 0, "");
    private final int major, minor, patch;
    private final String suffix;

    private VersionCheck(int major, int minor, int patch, String suffix) {
        this.major = major;
        this.minor = minor;
        this.patch = patch;
        this.suffix = suffix;
    }

    private static class Server {
        static final VersionCheck CURRENT = parse(Bukkit.getVersion(), Bukkit.getBukkitVersion());
    }

    public static VersionCheck current() {
        return Server.CURRENT;
    }

    public static VersionCheck parse(String banner, String api) {
        VersionCheck tagged = read(TAG, banner);
        return tagged != UNKNOWN ? tagged : read(API, api);
    }

    private static VersionCheck read(Pattern pattern, String input) {
        if (input == null) return UNKNOWN;
        Matcher match = pattern.matcher(input.trim());
        if (!match.find()) return UNKNOWN;
        try {
            return new VersionCheck(Integer.parseInt(match.group(1)), Integer.parseInt(match.group(2)),
                    match.group(3) == null ? 0 : Integer.parseInt(match.group(3)),
                    match.group(4) == null ? "" : match.group(4));
        } catch (NumberFormatException invalid) {
            return UNKNOWN;
        }
    }

    public boolean atLeast(int major, int minor, int patch) {
        if (this.major != major) return this.major > major;
        if (this.minor != minor) return this.minor > minor;
        return this.patch >= patch;
    }

    public boolean supported() {
        return suffix.isEmpty() && (major == 1 && minor >= 8 && minor <= 21
                || major == 26 && minor >= 1 && !atLeast(26, 4, 2));
    }

    @Override
    public String toString() {
        return this == UNKNOWN ? "unknown" : major + "." + minor + "." + patch + suffix;
    }
}
