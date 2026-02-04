package com.aresrpg.mcworld.ui;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;

public class IndexedSelectionData {
    private static final String KEY_ACTION = "Action";
    private static final String KEY_INDEX = "Index";

    public static final BuilderCodec<IndexedSelectionData> CODEC = BuilderCodec.<IndexedSelectionData>builder(IndexedSelectionData.class, IndexedSelectionData::new)
        .addField(new KeyedCodec<>(KEY_ACTION, Codec.STRING), (data, s) -> data.action = s, data -> data.action)
        .addField(new KeyedCodec<>(KEY_INDEX, Codec.STRING), (data, s) -> data.indexStr = s, data -> data.indexStr)
        .build();

    private String action;
    private String indexStr;

    public String getAction() {
        return action;
    }

    public Integer getIndex() {
        if (indexStr == null || indexStr.isEmpty()) return null;
        try {
            return Integer.parseInt(indexStr);
        } catch (NumberFormatException _) {
            return null;
        }
    }
}
