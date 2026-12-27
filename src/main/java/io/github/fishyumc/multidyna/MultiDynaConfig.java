package io.github.fishyumc.multidyna;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class MultiDynaConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static MultiDynaConfig instance = new MultiDynaConfig();

    /** Master switch. When false, Dynamax behaves exactly like Mega Showdown on its own. */
    public boolean enabled = true;
    /** How many times one side may Dynamax in a single battle. 0 or less means no limit. */
    public int maxDynamaxPerBattle = 6;
    /** Allow both of your Pokemon to Dynamax in the same turn of a double battle. */
    public boolean allowSameTurn = true;
    /** Each Pokemon can Dynamax only once per battle. */
    public boolean oncePerPokemon = true;
    /** Only players get the extra Dynamaxes; NPC trainers and wild Pokemon keep the one-per-battle rule. */
    public boolean playersOnly = true;

    public static MultiDynaConfig get() {
        return instance;
    }

    public static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("multidyna.json");
    }

    /** Reads the config file. A broken file is left as it is so it can be fixed, and the current settings stay active. */
    public static boolean load() {
        Path file = path();
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                MultiDynaConfig loaded = GSON.fromJson(reader, MultiDynaConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            } catch (Exception e) {
                MultiDyna.LOGGER.error("Could not read {}: {}", file, e.getMessage());
                return false;
            }
        }
        save();
        return true;
    }

    private static void save() {
        try {
            Files.createDirectories(path().getParent());
            try (Writer writer = Files.newBufferedWriter(path(), StandardCharsets.UTF_8)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            MultiDyna.LOGGER.error("Could not write {}", path(), e);
        }
    }

    /** The part of the config the battle simulator needs. */
    public String toShowdownJson() {
        JsonObject json = new JsonObject();
        json.addProperty("enabled", enabled);
        json.addProperty("maxPerBattle", maxDynamaxPerBattle);
        json.addProperty("sameTurn", allowSameTurn);
        json.addProperty("oncePerPokemon", oncePerPokemon);
        json.addProperty("playersOnly", playersOnly);
        return GSON.toJson(json);
    }

    public String describeLimit() {
        return maxDynamaxPerBattle <= 0 ? "unlimited" : Integer.toString(maxDynamaxPerBattle);
    }
}
