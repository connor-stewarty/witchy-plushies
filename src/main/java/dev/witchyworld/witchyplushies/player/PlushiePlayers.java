package dev.witchyworld.witchyplushies.player;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import dev.witchyworld.witchyplushies.WitchyPlushies;

/**
 * Data-driven crew list. Add a friend by appending one object to
 * {@code src/main/resources/witchyplushies/players.json} and running
 * {@code python3 scripts/download_skins.py --force}.
 *
 * TODO: Starfish still needs a confirmed Minecraft username.
 * Do not guess that name.
 */
public final class PlushiePlayers {
    private static final List<PlushiePlayer> PLAYERS = new ArrayList<>();
    private static final Map<String, PlushiePlayer> BY_ID = new LinkedHashMap<>();
    private static boolean loaded;

    private PlushiePlayers() {
    }

    public static synchronized void bootstrap() {
        if (loaded) {
            return;
        }
        JsonObject root = readJson("/witchyplushies/players.json");
        JsonObject skins = readJson("/witchyplushies/skins.json");

        JsonArray array = root.getAsJsonArray("players");
        for (JsonElement element : array) {
            JsonObject obj = element.getAsJsonObject();
            String id = obj.get("id").getAsString();
            boolean slim = skins.has(id) && skins.getAsJsonObject(id).has("slim")
                    && skins.getAsJsonObject(id).get("slim").getAsBoolean();
            String displayName = obj.get("display_name").getAsString();
            PlushiePlayer player = new PlushiePlayer(
                    id,
                    displayName,
                    obj.has("discord_name") ? obj.get("discord_name").getAsString() : displayName,
                    obj.get("username").getAsString(),
                    obj.has("wool") ? obj.get("wool").getAsString() : "minecraft:white_wool",
                    obj.has("dye") ? obj.get("dye").getAsString() : "minecraft:white_dye",
                    slim
            );
            PLAYERS.add(player);
            BY_ID.put(id, player);
        }

        if (root.has("todo")) {
            for (JsonElement element : root.getAsJsonArray("todo")) {
                JsonObject todo = element.getAsJsonObject();
                WitchyPlushies.LOGGER.info(
                        "Plushie TODO: {} still needs a confirmed Minecraft username",
                        todo.get("display_name").getAsString()
                );
            }
        }

        loaded = true;
        WitchyPlushies.LOGGER.info("Registered plushie players: {}", BY_ID.keySet());
    }

    public static List<PlushiePlayer> all() {
        bootstrap();
        return Collections.unmodifiableList(PLAYERS);
    }

    public static PlushiePlayer byId(String id) {
        bootstrap();
        return BY_ID.get(id);
    }

    private static JsonObject readJson(String classpath) {
        InputStream stream = PlushiePlayers.class.getResourceAsStream(classpath);
        if (stream == null) {
            if (classpath.endsWith("skins.json")) {
                return new JsonObject();
            }
            throw new IllegalStateException("Missing classpath resource " + classpath);
        }
        try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to read " + classpath, e);
        }
    }
}
