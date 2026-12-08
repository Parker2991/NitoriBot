package land.chipmunk.parker2991.nitoribot.nightofnights.util;

import com.google.gson.*;
import org.cloudburstmc.nbt.NbtList;
import org.cloudburstmc.nbt.NbtMap;

import java.util.Map;

public final class NbtUtil {
    public static JsonObject toJsonObject (NbtMap map) {
        JsonObject json = new JsonObject();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            // ifEmpty to fix cloudburstmc NbtMap having empty key for literal strings in text components (e.g. "text" -> {"":"text"})
            json.add(
                entry
                    .getKey()
                    .isEmpty() ?
                    "text" :
                    entry.getKey(),
                convertValue(entry.getValue())
            );
        }
        return json;
    }

    private static JsonElement convertValue (Object value) {
        switch (value) {
            case null -> {
                return JsonNull.INSTANCE;
            }
            case Number v -> {
                return new JsonPrimitive(v);
            }
            case String v -> {
                return new JsonPrimitive(v);
            }
            case Number[] v -> {
                JsonArray array = new JsonArray();
                for (Number b : v) {
                    array.add(b);
                }
                return array;
            }
            case NbtMap v -> {
                return toJsonObject(v);
            }
            case NbtList<?> v -> {
                JsonArray array = new JsonArray();
                for (Object o : v) {
                    array.add(convertValue(o));
                }
                return array;
            }
            default -> {
                return new JsonPrimitive(value.toString());
            }
        }
    }
}
