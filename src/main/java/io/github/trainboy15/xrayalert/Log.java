package io.github.trainboy15.xrayalert;

import org.bukkit.Bukkit;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Log {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final XrayAlert plugin;

    public Log(XrayAlert plugin) {
        this.plugin = plugin;
    }

    public void logToFile(String message) {
        if (message == null) return;

        // 1. Format the line with a timestamp and a newline character
        String timestamp = LocalDateTime.now().format(TIME_FORMAT);
        String line = "[" + timestamp + "] " + message + System.lineSeparator();

        // 2. Run asynchronously so disk writing never lags the Minecraft server
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            Path logPath = plugin.getDataFolder().toPath().resolve("violations.log");

            try {
                // Ensure plugins/XrayAlert/ exists
                Files.createDirectories(logPath.getParent());

                // Create the file if missing, and append the new line to the end
                Files.writeString(
                        logPath,
                        line,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.APPEND
                );
            } catch (IOException e) {
                plugin.getLogger().severe("Could not write to custom.log!");
                e.printStackTrace();
            }
        });
    }
}
