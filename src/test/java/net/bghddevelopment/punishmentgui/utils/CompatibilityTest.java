package net.bghddevelopment.punishmentgui.utils;

import com.cryptomorin.xseries.XMaterial;
import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.*;

class CompatibilityTest {
    @ParameterizedTest
    @ValueSource(strings = {"1.8", "1.8.8", "1.12.2", "1.13", "1.14", "1.16.5", "1.20.6", "1.21.11",
            "26.1.2", "26.2", "26.3", "26.4", "26.4.1"})
    void stableVersions(String version) {
        VersionCheck mc = VersionCheck.parse("build 2026.12.21 (MC: " + version + ")", "1.7.10-R0.1-SNAPSHOT");
        assertTrue(mc.supported());
        assertEquals(mc.toString(), VersionCheck.parse("unknown fork", version + "-R0.1-SNAPSHOT").toString());
        if (version.startsWith("26.")) assertTrue(mc.atLeast(1, 21, 11));
    }

    @ParameterizedTest
    @ValueSource(strings = {"26.4.1-rc1", "26.4-pre-2", "26.4-snapshot-1", "26.4.2", "27.1"})
    void previewAndFutureFeatures(String version) {
        VersionCheck mc = VersionCheck.parse(null, version + "-R0.1-SNAPSHOT");
        assertFalse(mc.supported());
        assertTrue(mc.atLeast(1, 16, 0));
    }

    @Test void malformedAndLegacyVersions() {
        assertFalse(VersionCheck.parse(null, "bad").supported());
        assertFalse(VersionCheck.parse("server (MC: 1.7.10)", "").supported());
        assertFalse(VersionCheck.parse("bad", "1.8.8").atLeast(1, 13, 0));
        assertFalse(VersionCheck.parse("bad", "1.20.4").atLeast(1, 20, 5));
        assertTrue(VersionCheck.parse("bad", "26.4.1").atLeast(26, 4, 1));
    }

    @Test void releaseComparisonIsNumeric() {
        assertTrue(UpdateChecker.newer("v1.1.14", "1.1.9"));
        assertFalse(UpdateChecker.newer("1.1.13", "1.1.14"));
        assertFalse(UpdateChecker.newer("1.1.14.0", "1.1.14"));
        assertThrows(IllegalArgumentException.class, () -> UpdateChecker.newer("garbage", "1.1.14"));
    }

    @Test void titlesKeepModernTextAndTruncateExpandedLegacyText() {
        VersionCheck legacy = VersionCheck.parse(null, "1.8.8");
        String title = "This menu title is very long - DummyPlayer";
        assertEquals(title.substring(0, 32), Color.title(title, legacy));
        assertEquals(title, Color.title(title, VersionCheck.parse(null, "26.4.1")));
        assertEquals("1234567890123456789012345678901", Color.title("1234567890123456789012345678901&aabc", legacy));
    }

    @Test void legacyAliasesAndCurrentItems() {
        String version = System.getProperty("spigot.version").split("-")[0];
        try (MockedStatic<Bukkit> bukkit = ServerFixture.start()) {
            assertEquals("§x§a§b§c§1§2§3Test", Color.translate("&#abc123Test"));
            assertEquals("WHITE_STAINED_GLASS_PANE", MenuItems.resolve("STAINED_GLASS_PANE", 0).getType().name());
            assertEquals("RED_STAINED_GLASS_PANE", MenuItems.resolve("STAINED_GLASS_PANE", 14).getType().name());
            assertEquals("WRITABLE_BOOK", MenuItems.resolve("BOOK_AND_QUILL", 0).getType().name());
            assertEquals("RED_DYE", MenuItems.resolve("INK_SACK", 1).getType().name());
            assertEquals("PLAYER_HEAD", MenuItems.resolve("SKULL_ITEM:3", 0).getType().name());
            assertEquals("RED_WOOL", MenuItems.resolve("minecraft:WOOL:14", 0).getType().name());
            for (String invalid : new String[]{"", " ", null, "WATER", "AIR", "NOT_A_REAL_ITEM", "WOOL:bad"}) {
                assertNull(MenuItems.resolve(invalid, 0), invalid);
            }
            String[] additions = {
                "BRITTLE_ICE", "CALCITE_PILLAR", "CALCITE_SLAB", "CALCITE_STAIRS",
                "CALCITE_WALL", "CHISELED_PACKED_ICE", "CHISELED_SOULSHALE", "FROSTBITE_SPAWN_EGG",
                "ICE_BALL", "ICE_CRYSTAL", "ICICLE", "MUSIC_DISC_FLURRY",
                "PACKED_ICE_BRICKS", "PACKED_ICE_BRICK_SLAB", "PACKED_ICE_BRICK_STAIRS", "PACKED_ICE_BRICK_WALL",
                "POLISHED_CALCITE", "POLISHED_CALCITE_BRICKS", "POLISHED_CALCITE_BRICK_SLAB", "POLISHED_CALCITE_BRICK_STAIRS",
                "POLISHED_CALCITE_BRICK_WALL", "POLISHED_CALCITE_SLAB", "POLISHED_CALCITE_STAIRS", "POLISHED_CALCITE_WALL",
                "SNOW_BRICKS", "SNOW_BRICK_SLAB", "SNOW_BRICK_STAIRS", "SNOW_BRICK_WALL"
            };
            for (String name : additions) {
                assertTrue(XMaterial.matchXMaterial(name).isPresent(), name);
                ItemStack result = MenuItems.resolve(name, 0);
                if (version.equals("26.4.1")) assertEquals(name, result.getType().name());
                else assertNull(result, name);
            }
        }
    }
}
