package net.bghddevelopment.punishmentgui.utils;

import com.cryptomorin.xseries.XEnchantment;
import com.cryptomorin.xseries.XMaterial;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class MenuItems {
    private static final Set<String> NON_ITEMS = new HashSet<>(Arrays.asList(
            "AIR", "CAVE_AIR", "VOID_AIR", "WATER", "STATIONARY_WATER", "LAVA", "STATIONARY_LAVA",
            "PORTAL", "ENDER_PORTAL", "FIRE", "REDSTONE_WIRE", "SIGN_POST", "WALL_SIGN", "SKULL",
            "CROPS", "BED_BLOCK", "PISTON_EXTENSION", "PISTON_MOVING_PIECE", "BURNING_FURNACE",
            "SUGAR_CANE_BLOCK", "WALL_BANNER", "STANDING_BANNER", "WOODEN_DOOR", "IRON_DOOR_BLOCK",
            "DIODE_BLOCK_OFF", "DIODE_BLOCK_ON", "CAKE_BLOCK", "TRIPWIRE", "POTATO", "CARROT",
            "REDSTONE_COMPARATOR_OFF", "REDSTONE_COMPARATOR_ON", "DOUBLE_STEP", "WOOD_DOUBLE_STEP"));

    private MenuItems() {}

    @SuppressWarnings("deprecation")
    public static ItemStack resolve(String source, int data) {
        if (source == null || source.trim().isEmpty()) return null;
        String name = source.trim().toUpperCase(Locale.ROOT);
        if (name.startsWith("MINECRAFT:")) name = name.substring(10);
        if (name.startsWith("LEGACY_")) name = name.substring(7);
        if (name.contains(":") && !name.matches("[^:]+:\\s*\\d{1,3}")) return null;
        try {
            XMaterial mapped = XMaterial.matchXMaterial(name).orElse(null);
            ItemStack result;
            if (mapped == null) {
                if (name.contains(":")) return null;
                Material nativeType = Material.matchMaterial(name);
                if (!usable(nativeType)) return null;
                result = new ItemStack(nativeType);
            } else {
                if (!name.contains(":") && !mapped.name().equals(name) && data <= 127) {
                    mapped = XMaterial.matchXMaterial(name + ":" + data).orElse(mapped);
                }
                result = mapped.parseItem();
                if (result == null || !usable(result.getType())) return null;
            }
            if (data > 0 && result.getType().getMaxDurability() > 0) result.setDurability((short) data);
            return result;
        } catch (IllegalArgumentException | LinkageError ex) {
            return null;
        }
    }

    public static boolean usable(Material material) {
        if (material == null || material.name().startsWith("LEGACY_") || material.name().equals("AIR")
                || material.name().endsWith("_AIR")) return false;
        try {
            return material.isItem();
        } catch (NoSuchMethodError legacy) {
            return !NON_ITEMS.contains(material.name());
        }
    }

    @SuppressWarnings("deprecation")
    public static void model(ItemMeta meta, int number) {
        if (!VersionCheck.current().atLeast(1, 14, 0)) return;
        if (VersionCheck.current().atLeast(1, 21, 5)) {
            try {
                Method getter = ItemMeta.class.getMethod("getCustomModelDataComponent");
                Class<?> type = getter.getReturnType();
                Object component = getter.invoke(meta);
                type.getMethod("setFloats", List.class).invoke(component, Collections.singletonList((float) number));
                ItemMeta.class.getMethod("setCustomModelDataComponent", type).invoke(meta, component);
                return;
            } catch (ReflectiveOperationException ignored) {
            }
        }
        meta.setCustomModelData(number);
    }

    public static void glow(ItemMeta meta) {
        try {
            meta.setEnchantmentGlintOverride(true);
        } catch (NoSuchMethodError | AbstractMethodError legacy) {
            Enchantment enchantment = XEnchantment.POWER.get();
            if (enchantment != null) meta.addEnchant(enchantment, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ATTRIBUTES);
        }
    }
}
