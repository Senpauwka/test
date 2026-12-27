package dev.xraylab.core;

import java.util.ArrayList;
import java.util.List;

/** Shared, loader-independent settings model. */
public final class XrayConfig {
    public static final int CURRENT_SCHEMA = 1;

    private int schema = CURRENT_SCHEMA;
    private boolean enabled;
    private int renderDistance = 32;
    private float opacity = 0.82f;
    private List<BlockRule> rules = defaultRules();

    public int schema() { return schema; }
    public boolean enabled() { return enabled; }
    public int renderDistance() { return renderDistance; }
    public float opacity() { return opacity; }
    public List<BlockRule> rules() { return List.copyOf(rules); }

    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public void setRenderDistance(int value) {
        if (value < 4 || value > 128) throw new IllegalArgumentException("renderDistance must be 4..128");
        renderDistance = value;
    }
    public void setOpacity(float value) {
        if (!Float.isFinite(value) || value < 0.05f || value > 1.0f)
            throw new IllegalArgumentException("opacity must be 0.05..1.0");
        opacity = value;
    }
    public void setRules(List<BlockRule> value) {
        if (value == null || value.size() > 512) throw new IllegalArgumentException("rules must contain 0..512 entries");
        rules = new ArrayList<>(value);
    }

    void validate() {
        if (schema != CURRENT_SCHEMA) throw new IllegalArgumentException("Unsupported config schema: " + schema);
        if (renderDistance < 4 || renderDistance > 128) throw new IllegalArgumentException("Invalid renderDistance");
        if (!Float.isFinite(opacity) || opacity < 0.05f || opacity > 1.0f)
            throw new IllegalArgumentException("Invalid opacity");
        if (rules == null || rules.size() > 512 || rules.stream().anyMatch(java.util.Objects::isNull))
            throw new IllegalArgumentException("Invalid block rules");
    }

    public boolean shouldHighlight(String clientObservedBlockId) {
        if (!enabled || clientObservedBlockId == null) return false;
        return rules.stream().anyMatch(rule -> rule.matches(clientObservedBlockId));
    }

    private static List<BlockRule> defaultRules() {
        return new ArrayList<>(List.of(
            new BlockRule("minecraft:coal_ore", 0xFF555555, true),
            new BlockRule("minecraft:deepslate_coal_ore", 0xFF555555, true),
            new BlockRule("minecraft:iron_ore", 0xFFD8B18A, true),
            new BlockRule("minecraft:deepslate_iron_ore", 0xFFD8B18A, true),
            new BlockRule("minecraft:gold_ore", 0xFFFFD34E, true),
            new BlockRule("minecraft:deepslate_gold_ore", 0xFFFFD34E, true),
            new BlockRule("minecraft:diamond_ore", 0xFF40E8E8, true),
            new BlockRule("minecraft:deepslate_diamond_ore", 0xFF40E8E8, true),
            new BlockRule("minecraft:emerald_ore", 0xFF40D879, true),
            new BlockRule("minecraft:deepslate_emerald_ore", 0xFF40D879, true),
            new BlockRule("minecraft:ancient_debris", 0xFFB36B4D, true)
        ));
    }
}
