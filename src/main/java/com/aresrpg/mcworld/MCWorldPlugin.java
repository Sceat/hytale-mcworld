package com.aresrpg.mcworld;

import com.aresrpg.mcworld.command.MCWorldCommand;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.logging.Level;

public class MCWorldPlugin extends JavaPlugin {

    // Record for discovered MC worlds
    public record MCWorld(String name, Path path, Path regionPath) {}

    private final List<MCWorld> discoveredWorlds = new ArrayList<>();
    private static final Path MCWORLDS_DIR = Path.of("mcworlds");

    private static MCWorldPlugin instance;
    private MCWorldCommand mcWorldCommand;

    public MCWorldPlugin(JavaPluginInit init) {
        super(init);
    }

    public static MCWorldPlugin getInstance() {
        return instance;
    }

    @Override
    protected void setup() {
        super.setup();
        instance = this;
        log("MC World Importer setting up...");
        scanForWorlds();
        mcWorldCommand = new MCWorldCommand(getLogger());
        getCommandRegistry().registerCommand(mcWorldCommand);
    }

    @Override
    protected void start() {
        log("MC World Importer started! Found " + discoveredWorlds.size() + " worlds.");
    }

    @Override
    protected void shutdown() {
        log("MC World Importer shutting down...");
        if (mcWorldCommand != null) mcWorldCommand.shutdown();
        discoveredWorlds.clear();
        instance = null;
    }

    private void scanForWorlds() {
        if (!Files.exists(MCWORLDS_DIR)) {
            try {
                Files.createDirectories(MCWORLDS_DIR);
                log("Created mcworlds/ directory");
            } catch (IOException e) {
                log("Failed to create mcworlds/ directory: " + e.getMessage());
            }
            return;
        }

        try (var stream = Files.newDirectoryStream(MCWORLDS_DIR, Files::isDirectory)) {
            for (var worldDir : stream) {
                var levelDat = worldDir.resolve("level.dat");
                var regionDir = worldDir.resolve("region");

                if (Files.exists(levelDat) && Files.isDirectory(regionDir)) {
                    var world = new MCWorld(
                        worldDir.getFileName().toString(),
                        worldDir,
                        regionDir
                    );
                    discoveredWorlds.add(world);
                    log("Found MC world: " + world.name());
                }
            }
        } catch (IOException e) {
            log("Error scanning for MC worlds: " + e.getMessage());
        }
    }

    public List<MCWorld> getDiscoveredWorlds() {
        return Collections.unmodifiableList(discoveredWorlds);
    }

    private void log(String message) {
        getLogger().at(Level.INFO).log("%s", message);
    }
}
