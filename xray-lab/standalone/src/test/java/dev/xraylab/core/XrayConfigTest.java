package dev.xraylab.core;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.*;

class XrayConfigTest {
    @Test void disabledByDefault() {
        XrayConfig config = new XrayConfig();
        assertFalse(config.enabled());
        assertFalse(config.shouldHighlight("minecraft:diamond_ore"));
    }

    @Test void highlightsOnlyEnabledExactRules() {
        XrayConfig config = new XrayConfig();
        config.setEnabled(true);
        assertTrue(config.shouldHighlight("minecraft:diamond_ore"));
        assertFalse(config.shouldHighlight("minecraft:stone"));
        config.setRules(java.util.List.of(new BlockRule("minecraft:diamond_ore", 0xFFFFFFFF, false)));
        assertFalse(config.shouldHighlight("minecraft:diamond_ore"));
    }

    @Test void validatesSettings() {
        XrayConfig config = new XrayConfig();
        assertThrows(IllegalArgumentException.class, () -> config.setRenderDistance(0));
        assertThrows(IllegalArgumentException.class, () -> config.setOpacity(2f));
    }

    @Test void rejectsInvalidPersistedConfig() throws Exception {
        var path = Files.createTempDirectory("xraylab-invalid").resolve("config.json");
        Files.writeString(path, """
            {"schema":1,"enabled":true,"renderDistance":999,"opacity":0.5,"rules":[]}
            """);
        assertThrows(java.io.IOException.class, () -> ConfigStore.load(path));
    }

    @Test void rejectsNullRuleListOnSave() {
        XrayConfig config = new XrayConfig();
        config.setRules(null);
        assertThrows(IllegalArgumentException.class,
            () -> ConfigStore.save(java.nio.file.Path.of("unused.json"), config));
    }

    @Test void savesAndLoadsConfig() throws Exception {
        var path = Files.createTempDirectory("xraylab").resolve("config.json");
        XrayConfig original = new XrayConfig();
        original.setEnabled(true);
        original.setOpacity(0.65f);
        ConfigStore.save(path, original);
        XrayConfig loaded = ConfigStore.load(path);
        assertTrue(loaded.enabled());
        assertEquals(0.65f, loaded.opacity(), 0.001f);
    }
}
