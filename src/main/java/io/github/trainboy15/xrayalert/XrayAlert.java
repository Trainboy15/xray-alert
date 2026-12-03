package io.github.trainboy15.xrayalert;

import io.github.trainboy15.xrayalert.commands.XrayAlertCommand;
import io.github.trainboy15.xrayalert.listeners.BlockBreakListener;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public class XrayAlert extends JavaPlugin {

    private OreTracker oreTracker;
    private VersionManager versionManager;
    private Log log;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        versionManager = new VersionManager();
        oreTracker = new OreTracker(this);
        log = new Log(this);

        getServer().getPluginManager().registerEvents(new BlockBreakListener(this), this);

        PluginCommand xrayCommand = getCommand("xrayalert");
        if (xrayCommand != null) {
            XrayAlertCommand executor = new XrayAlertCommand(this);
            xrayCommand.setExecutor(executor);
            xrayCommand.setTabCompleter(executor);
        }

        getLogger().info("XrayAlert v" + getDescription().getVersion() + " enabled.");
        getLogger().info("Running on Minecraft " + versionManager.getDetectedVersion());
    }

    @Override
    public void onDisable() {
        if (oreTracker != null) {
            oreTracker.reset();
        }
        getLogger().info("XrayAlert disabled.");
    }

    public OreTracker getOreTracker() {
        return oreTracker;
    }

    public VersionManager getVersionManager() {
        return versionManager;
    }

    public Log getLog() {
        return log;
    }
}
