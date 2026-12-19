package com.example.spearswap;

import net.fabricmc.loader.api.FabricLoader;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class SwapConfig {
    public static boolean enabled = true;
    /** 0 = авто (первое копьё в хотбаре), 1..9 = конкретный слот хотбара */
    public static int slot = 0;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("spearswap.properties");
    }

    public static void load() {
        try {
            Path f = file();
            if (!Files.exists(f)) return;
            Properties p = new Properties();
            try (InputStream in = Files.newInputStream(f)) { p.load(in); }
            enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
            slot = Math.max(0, Math.min(9, Integer.parseInt(p.getProperty("slot", "0"))));
        } catch (Exception ignored) {}
    }

    public static void save() {
        try {
            Properties p = new Properties();
            p.setProperty("enabled", Boolean.toString(enabled));
            p.setProperty("slot", Integer.toString(slot));
            try (OutputStream out = Files.newOutputStream(file())) { p.store(out, "Spear Swap"); }
        } catch (Exception ignored) {}
    }
}
