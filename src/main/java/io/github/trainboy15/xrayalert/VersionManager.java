package io.github.trainboy15.xrayalert;

import org.bukkit.Bukkit;
import org.bukkit.Material;

import java.util.EnumSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Manages Minecraft version detection and provides version-specific ore lists.
 * Supports Minecraft versions 1.8 through 1.21+.
 */
public class VersionManager {

    private final String serverVersion;
    private final MinecraftVersion detectedVersion;

    public VersionManager() {
        this.serverVersion = Bukkit.getServer().getVersion();
        this.detectedVersion = parseVersion(Bukkit.getBukkitVersion(), serverVersion);
    }

    private MinecraftVersion parseVersion(String bukkitVersion, String fullVersion) {
        // Bukkit.getBukkitVersion() reliably starts with "1.20.4-R0.1-SNAPSHOT"
        Pattern bukkitPattern = Pattern.compile("^(\\d+)\\.(\\d+)(?:\\.(\\d+))?");
        Matcher bukkitMatcher = bukkitPattern.matcher(bukkitVersion);
        if (bukkitMatcher.find()) {
            return extractVersion(bukkitMatcher);
        }

        // Fallback to "(MC: 1.20.4)" inside getServer().getVersion()
        Pattern mcPattern = Pattern.compile("\\(MC:\\s*(\\d+)\\.(\\d+)(?:\\.(\\d+))?\\)");
        Matcher mcMatcher = mcPattern.matcher(fullVersion);
        if (mcMatcher.find()) {
            return extractVersion(mcMatcher);
        }

        return new MinecraftVersion(1, 18, 2);
    }

    private MinecraftVersion extractVersion(Matcher matcher) {
        int major = Integer.parseInt(matcher.group(1));
        int minor = Integer.parseInt(matcher.group(2));
        int patch = matcher.group(3) != null ? Integer.parseInt(matcher.group(3)) : 0;
        return new MinecraftVersion(major, minor, patch);
    }

    public Set<Material> getMonitoredOres() {
        int major = detectedVersion.major;
        int minor = detectedVersion.minor;

        if (major < 1 || (major == 1 && minor < 8)) {
            return EnumSet.noneOf(Material.class);
        }

        Set<Material> ores = EnumSet.noneOf(Material.class);

        // Base ores present in all versions (1.8+)
        addAllIfPresent(ores,
                "COAL_ORE",
                "IRON_ORE",
                "GOLD_ORE",
                "DIAMOND_ORE",
                "EMERALD_ORE",
                "LAPIS_ORE",
                "REDSTONE_ORE"
        );

        if (major == 1 && minor < 13) {
            // 1.8 - 1.12 legacy material names
            addAllIfPresent(ores, "QUARTZ_ORE", "GLOWING_REDSTONE_ORE");
            return ores;
        }

        // 1.13+ Flattening name for Nether Quartz Ore
        addAllIfPresent(ores, "NETHER_QUARTZ_ORE");

        if (major > 1 || minor >= 16) {
            // 1.16+ Nether Update ores
            addAllIfPresent(ores, "NETHER_GOLD_ORE", "ANCIENT_DEBRIS");
        }

        if (major > 1 || minor >= 17) {
            // 1.17+ Caves & Cliffs ores (Copper + Deepslate variants)
            addAllIfPresent(ores,
                    "COPPER_ORE",
                    "DEEPSLATE_COAL_ORE",
                    "DEEPSLATE_IRON_ORE",
                    "DEEPSLATE_COPPER_ORE",
                    "DEEPSLATE_GOLD_ORE",
                    "DEEPSLATE_REDSTONE_ORE",
                    "DEEPSLATE_EMERALD_ORE",
                    "DEEPSLATE_LAPIS_ORE",
                    "DEEPSLATE_DIAMOND_ORE"
            );
        }

        return ores;
    }

    private void addAllIfPresent(Set<Material> target, String... names) {
        for (String name : names) {
            Material material = Material.getMaterial(name);
            if (material != null) {
                target.add(material);
            }
        }
    }

    public MinecraftVersion getDetectedVersion() {
        return detectedVersion;
    }

    public String getServerVersion() {
        return serverVersion;
    }

    public boolean isVersionAtLeast(int major, int minor) {
        if (detectedVersion.major > major) {
            return true;
        }
        if (detectedVersion.major == major) {
            return detectedVersion.minor >= minor;
        }
        return false;
    }

    public static class MinecraftVersion {
        public final int major;
        public final int minor;
        public final int patch;

        public MinecraftVersion(int major, int minor, int patch) {
            this.major = major;
            this.minor = minor;
            this.patch = patch;
        }

        @Override
        public String toString() {
            if (patch == 0) {
                return String.format("%d.%d", major, minor);
            }
            return String.format("%d.%d.%d", major, minor, patch);
        }
    }
}
