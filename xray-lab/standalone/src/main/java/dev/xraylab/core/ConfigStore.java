package dev.xraylab.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Atomic-ish JSON persistence for the shared settings model. */
public final class ConfigStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private ConfigStore() {}

    public static void save(Path path, XrayConfig config) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        Path temp = path.resolveSibling(path.getFileName() + ".tmp");
        Files.writeString(temp, GSON.toJson(config), StandardCharsets.UTF_8);
        try {
            Files.move(temp, path, java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                java.nio.file.StandardCopyOption.ATOMIC_MOVE);
        } catch (java.nio.file.AtomicMoveNotSupportedException ignored) {
            Files.move(temp, path, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static XrayConfig load(Path path) throws IOException {
        if (!Files.exists(path)) return new XrayConfig();
        XrayConfig config = GSON.fromJson(Files.readString(path, StandardCharsets.UTF_8), XrayConfig.class);
        if (config == null || config.schema() != XrayConfig.CURRENT_SCHEMA)
            throw new IOException("Unsupported or invalid Xray Lab config schema");
        return config;
    }
}
