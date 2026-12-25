package de.ouwe0;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class Configs {
    private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("0uwe0");

    private static Path file(String name) {
        return DIR.resolve(name.replaceAll("[^a-zA-Z0-9_-]", "_") + ".json");
    }

    public static String export() {
        JsonObject o = new JsonObject();
        for (Module m : Module.values()) o.addProperty(m.name(), m.enabled);
        return new Gson().toJson(o);
    }

    public static boolean apply(String json) {
        try {
            JsonObject o = new Gson().fromJson(json, JsonObject.class);
            for (Module m : Module.values())
                if (o.has(m.name())) m.enabled = o.get(m.name()).getAsBoolean();
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    public static boolean save(String name) {
        try {
            Files.createDirectories(DIR);
            Files.writeString(file(name), export());
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public static String read(String name) {
        try {
            return Files.readString(file(name));
        } catch (IOException e) {
            return "";
        }
    }

    public static boolean load(String name) {
        return apply(read(name));
    }

    public static void delete(String name) {
        try {
            Files.deleteIfExists(file(name));
        } catch (IOException ignored) {
        }
    }

    public static List<String> list() {
        List<String> names = new ArrayList<>();
        try (var files = Files.list(DIR)) {
            files.map(p -> p.getFileName().toString())
                 .filter(n -> n.endsWith(".json"))
                 .sorted()
                 .forEach(n -> names.add(n.substring(0, n.length() - 5)));
        } catch (IOException ignored) {
        }
        return names;
    }
}
