package land.chipmunk.parker2991.nitoribot.nightofnights.boot;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import land.chipmunk.parker2991.nitoribot.nightofnights.data.blocks.BlockRegistries;

import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class LoadRegistries {
    private static final Gson GSON = new Gson();

    public List<BlockRegistries> load () {
        final List<BlockRegistries> registries = new ArrayList<>();
        final List<BlockRegistries> blockRegistries = new ArrayList<>();
        final List<BlockRegistries> blocks = new ArrayList<>();
        final Reader blockRegistryReader = new InputStreamReader(LoadRegistries.class.getResourceAsStream("/blocks" + ".json"));
        final Reader registriesReader = new InputStreamReader(LoadRegistries.class.getResourceAsStream("/registries" + ".json"));
        final Map<?, ?> map = GSON.fromJson(
            blockRegistryReader,
            Map.class
        );

        for (Map.Entry<?, ?> entry : map.entrySet()) {
            String json = GSON.toJson(entry.getValue());
            final BlockRegistries parsed = GSON.fromJson(
                json,
                BlockRegistries.class
            );
            parsed.block = entry
                .getKey()
                .toString();
            registries.add(parsed);
        }
        final JsonElement parseRegistries = JsonParser.parseReader(registriesReader);
        final JsonElement itemArray = parseRegistries
            .getAsJsonObject()
            .get("minecraft:item")
            .getAsJsonObject()
            .get("entries");
        final JsonElement blockArray = parseRegistries
            .getAsJsonObject()
            .get("minecraft:block")
            .getAsJsonObject()
            .get("entries");
        final Map<?, ?> blockEntrySet = GSON.fromJson(
            blockArray,
            Map.class
        );
        final Map<?, ?> itemEntrySet = GSON.fromJson(
            itemArray,
            Map.class
        );

        for (Map.Entry<?, ?> entry : blockEntrySet.entrySet()) {
            String key = entry
                .getKey()
                .toString();
            for (BlockRegistries block : registries) {
                if (block.block.equals(key)) {
                    final JsonObject json = JsonParser
                        .parseString(entry
                            .getValue()
                            .toString())
                        .getAsJsonObject();
                    block.blockId = (int) Float.parseFloat(json
                        .get("protocol_id")
                        .getAsString());
                    blockRegistries.add(block);
                }
            }
        }

        for (Map.Entry<?, ?> entry : itemEntrySet.entrySet()) {
            final String key = entry
                .getKey()
                .toString();
            for (BlockRegistries block : blockRegistries) {
                final JsonObject json = JsonParser
                    .parseString(entry
                        .getValue()
                        .toString())
                    .getAsJsonObject();

                if (block.block.equals(key)) {
                    block.itemId = (int) Float.parseFloat(json
                        .get("protocol_id")
                        .getAsString());
                    blocks.add(block);
                }
            }
        }

        return blocks;
    }
}
