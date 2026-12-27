package dev.xraylab.core;

import java.util.Locale;
import java.util.Objects;

/** A client-side display rule. It only classifies block identifiers already known to the client. */
public record BlockRule(String blockId, int argb, boolean enabled) {
    public BlockRule {
        Objects.requireNonNull(blockId, "blockId");
        blockId = blockId.trim().toLowerCase(Locale.ROOT);
        if (!blockId.matches("[a-z0-9_.-]+:[a-z0-9_./-]+")) {
            throw new IllegalArgumentException("Expected namespaced block id, got: " + blockId);
        }
    }

    public boolean matches(String observedBlockId) {
        return enabled && blockId.equalsIgnoreCase(observedBlockId);
    }
}
