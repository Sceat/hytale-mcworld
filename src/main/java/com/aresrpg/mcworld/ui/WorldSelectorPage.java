package com.aresrpg.mcworld.ui;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.List;
import java.util.function.Consumer;

/**
 * World selector page - shows list of MC worlds with clickable buttons.
 */
public class WorldSelectorPage extends InteractiveCustomUIPage<IndexedSelectionData> {

    private static final int MAX_WORLDS = 10;

    public record WorldInfo(String name, String path) {}

    private final List<WorldInfo> worlds;
    private final Consumer<WorldInfo> onWorldSelected;

    public WorldSelectorPage(
        PlayerRef playerRef,
        List<WorldInfo> worlds,
        Consumer<WorldInfo> onWorldSelected
    ) {
        super(playerRef, CustomPageLifetime.CantClose, IndexedSelectionData.CODEC);
        this.worlds = List.copyOf(worlds);
        this.onWorldSelected = onWorldSelected;
    }

    @Override
    public void build(
        Ref<EntityStore> ref,
        UICommandBuilder commands,
        UIEventBuilder events,
        Store<EntityStore> store
    ) {
        commands.append("Pages/WorldSelector.ui");

        if (worlds.isEmpty()) {
            return;
        }

        commands.set("#NoWorldsLabel.Text", "");

        int count = Math.min(worlds.size(), MAX_WORLDS);
        for (int i = 0; i < count; i++) {
            var world = worlds.get(i);
            var slotSelector = "#World" + i;

            commands.append(slotSelector, "Pages/WorldButton.ui");
            commands.set(slotSelector + " #SelectButton.Text", world.name());

            events.addEventBinding(
                CustomUIEventBindingType.Activating,
                slotSelector + " #SelectButton",
                EventData.of("Index", String.valueOf(i)),
                false
            );
        }

        events.addEventBinding(
            CustomUIEventBindingType.Activating,
            "#CloseButton",
            EventData.of("Action", "close"),
            false
        );
    }

    @Override
    public void handleDataEvent(
        Ref<EntityStore> ref,
        Store<EntityStore> store,
        IndexedSelectionData data
    ) {
        super.handleDataEvent(ref, store, data);

        var index = data.getIndex();
        if (index != null && index >= 0 && index < worlds.size()) {
            var selectedWorld = worlds.get(index);
            close();
            onWorldSelected.accept(selectedWorld);
            return;
        }

        if ("close".equals(data.getAction())) {
            close();
            return;
        }

        sendUpdate();
    }

    public List<WorldInfo> worlds() {
        return worlds;
    }
}
