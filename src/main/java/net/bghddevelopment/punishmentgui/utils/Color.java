package net.bghddevelopment.punishmentgui.utils;

import org.bukkit.ChatColor;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class Color {
    private static final Pattern HEX = Pattern.compile("&#([0-9a-fA-F]{6})");

    private Color() {}

    public static String translate(String message) {
        if (message == null || message.isEmpty()) return "";
        if (message.contains("&#") && VersionCheck.current().atLeast(1, 16, 0)) {
            Matcher matcher = HEX.matcher(message);
            StringBuffer result = new StringBuffer();
            while (matcher.find()) {
                StringBuilder hex = new StringBuilder("§x");
                for (char c : matcher.group(1).toCharArray()) hex.append('§').append(c);
                matcher.appendReplacement(result, hex.toString());
            }
            matcher.appendTail(result);
            message = result.toString();
        }
        return ChatColor.translateAlternateColorCodes('&', message);
    }

    public static String title(String expanded, VersionCheck version) {
        String title = translate(expanded);
        if (version.atLeast(1, 13, 0) || title.length() <= 32) return title;
        int end = 32;
        if (title.charAt(end - 1) == '§' || Character.isHighSurrogate(title.charAt(end - 1))) end--;
        return title.substring(0, end);
    }

    public static List<String> translate(List<String> source) {
        return source.stream().map(Color::translate).collect(Collectors.toList());
    }
}
