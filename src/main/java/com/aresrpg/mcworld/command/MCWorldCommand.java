package com.aresrpg.mcworld.command;

import com.aresrpg.mcworld.ChunkStreamer;
import com.aresrpg.mcworld.LevelDatReader;
import com.aresrpg.mcworld.MCWorldPlugin;
import com.aresrpg.mcworld.MCWorldPlugin.MCWorld;
import com.aresrpg.mcworld.WorldImporter;
import com.aresrpg.mcworld.ui.WorldSelectorPage;
import com.aresrpg.mcworld.ui.WorldSelectorPage.WorldInfo;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.logger.HytaleLogger;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * /mcworld command - Opens the world selector GUI to import Minecraft worlds.
 */
public class MCWorldCommand extends AbstractPlayerCommand {

    private static final String GOLD = "#ffaa00";
    private static final String GRAY = "#aaaaaa";
    private static final String WHITE = "#ffffff";
    private static final String GREEN = "#55ff55";
    private static final String YELLOW = "#ffff55";
    private static final String CYAN = "#55ffff";
    private static final String RED = "#ff5555";

    private final HytaleLogger logger;
    private final Map<UUID, LoadedWorldSession> playerSessions = new ConcurrentHashMap<>();

    public record LoadedWorldSession(MCWorld world, ChunkStreamer streamer) {}

    public MCWorldCommand(HytaleLogger logger) {
        super("mcworld", "Open MC World selector GUI");
        setPermissionGroups("Adventure", "Creative");
        this.logger = logger;
    }

    @Override
    protected void execute(CommandContext ctx, Store<EntityStore> store, Ref<EntityStore> ref, PlayerRef playerRef, World world) {
        var worlds = MCWorldPlugin.getInstance().getDiscoveredWorlds();
        var playerComponent = store.getComponent(ref, Player.getComponentType());

        if (playerComponent == null) {
            sendError(playerRef, "Could not get player component");
            return;
        }

        var worldInfos = worlds.stream()
            .map(w -> new WorldInfo(w.name(), w.path().toString()))
            .toList();

        var page = new WorldSelectorPage(playerRef, worldInfos, selectedWorldInfo -> {
            var selectedWorld = worlds.stream()
                .filter(w -> w.name().equals(selectedWorldInfo.name()))
                .findFirst()
                .orElse(null);
            if (selectedWorld != null) {
                loadWorld(playerRef, ref, store, world, selectedWorld);
            }
        });
        playerComponent.getPageManager().openCustomPage(ref, store, page);
    }

    void loadWorld(PlayerRef playerRef, Ref<EntityStore> ref, Store<EntityStore> store, World hytaleWorld, MCWorld mcWorld) {
        var playerId = playerRef.getUuid();

        var existing = playerSessions.get(playerId);
        if (existing != null) {
            existing.streamer().shutdown();
        }

        var importer = new WorldImporter(logger);
        var streamer = new ChunkStreamer(logger);
        playerSessions.put(playerId, new LoadedWorldSession(mcWorld, streamer));

        var levelDat = mcWorld.path().resolve("level.dat");
        var spawn = LevelDatReader.readSpawn(levelDat);

        send(playerRef, Message.join(
            Message.raw("Importing world: ").color(GRAY),
            Message.raw(mcWorld.name()).color(WHITE)
        ));
        send(playerRef, Message.join(
            Message.raw("Spawn: ").color(GRAY),
            Message.raw("(" + spawn.x() + ", " + spawn.y() + ", " + spawn.z() + ")").color(WHITE)
        ));
        send(playerRef, Message.raw("Importing entire world...").color(GRAY));

        importer.importEntireWorld(
            hytaleWorld,
            mcWorld.path(),
            progress -> {
                int percent = (int) (progress * 100);
                if (percent == 25 || percent == 50 || percent == 75) {
                    send(playerRef, Message.join(
                        Message.raw("Import progress: ").color(GRAY),
                        Message.raw(percent + "%").color(WHITE)
                    ));
                }
            }
        ).thenAccept(result -> {
            send(playerRef, Message.raw("=== Import Complete ===").color(GREEN));
            send(playerRef, Message.join(
                Message.raw("Blocks placed: ").color(GRAY),
                Message.raw(String.valueOf(result.blocksPlaced())).color(WHITE)
            ));
            send(playerRef, Message.join(
                Message.raw("Chunks processed: ").color(GRAY),
                Message.raw(String.valueOf(result.chunksProcessed())).color(WHITE)
            ));
            send(playerRef, Message.join(
                Message.raw("Duration: ").color(GRAY),
                Message.raw(result.durationMs() + "ms").color(WHITE)
            ));

            if (!result.unmappedBlocks().isEmpty()) {
                send(playerRef, Message.join(
                    Message.raw("Unmapped block types: ").color(YELLOW),
                    Message.raw(String.valueOf(result.unmappedBlocks().size())).color(WHITE)
                ));
                var unmappedList = result.unmappedBlocks().stream().limit(5).toList();
                send(playerRef, Message.join(
                    Message.raw("Examples: ").color(GRAY),
                    Message.raw(String.join(", ", unmappedList)).color(WHITE)
                ));
            }

            send(playerRef, Message.join(
                Message.raw("Spawn chunk: ").color(CYAN),
                Message.raw("(" + spawn.chunkX() + ", " + spawn.chunkZ() + ")").color(WHITE)
            ));
        }).exceptionally(ex -> {
            sendError(playerRef, "Import failed: " + ex.getMessage());
            return null;
        });
    }

    private void send(PlayerRef player, Message message) {
        var prefixed = Message.join(
            Message.raw("[mcworld]").color(GOLD),
            Message.raw(":: ").color(GRAY),
            message
        );
        player.sendMessage(prefixed);
    }

    private void sendError(PlayerRef player, String text) {
        send(player, Message.raw(text).color(RED));
    }

    public Optional<LoadedWorldSession> getSession(UUID playerId) {
        return Optional.ofNullable(playerSessions.get(playerId));
    }

    public void shutdown() {
        for (var session : playerSessions.values()) {
            session.streamer().shutdown();
        }
        playerSessions.clear();
    }
}
