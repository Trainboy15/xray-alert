package io.github.trainboy15.xrayalert;

import io.github.trainboy15.xrayalert.commands.XrayAlertCommand;
import io.github.trainboy15.xrayalert.listeners.BlockBreakListener;
import org.bukkit.plugin.java.JavaPlugin;

public class XrayAlert extends JavaPlugin {

    private OreTracker oreTracker;
    private VersionManager versionManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResource("violations.log", false);

        versionManager = new VersionManager();
        oreTracker = new OreTracker(this);

        getServer().getPluginManager().registerEvents(new BlockBreakListener(this), this);

        XrayAlertCommand commandExecutor = new XrayAlertCommand(this);
        getCommand("xrayalert").setExecutor(commandExecutor);
        getCommand("xrayalert").setTabCompleter(commandExecutor);
        XrayAlertCommand xrayCommand = new XrayAlertCommand(this);
        if (getCommand("xrayalert") != null) {
            getCommand("xrayalert").setExecutor(xrayCommand);
            getCommand("xrayalert").setTabCompleter(xrayCommand);
        }

        getLogger().info("XrayAlert v" + getDescription().getVersion() + " enabled.");
        getLogger().info("Running on Minecraft " + versionManager.getDetectedVersion());
    }

    @Override
    public void onDisable() {
        getLogger().info("XrayAlert disabled.");
    }

    public OreTracker getOreTracker() {
        return oreTracker;
    }

    public VersionManager getVersionManager() {
        return versionManager;
    }
}
