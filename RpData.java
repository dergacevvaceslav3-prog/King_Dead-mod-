package ru.rpmrp.assistant;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.minecraft.client.Minecraft;
import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class RpData {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type LIST_TYPE = new TypeToken<List<RpEntry>>(){}.getType();
    private static final Path FILE = Minecraft.getInstance().gameDirectory.toPath().resolve("config/rpmrpassistant.json");
    private static final List<RpEntry> ENTRIES = new ArrayList<>();
    private static boolean loaded = false;

    public static List<RpEntry> all() { load(); return ENTRIES; }
    public static void load() {
        if (loaded) return;
        loaded = true;
        try {
            Files.createDirectories(FILE.getParent());
            if (Files.exists(FILE)) {
                List<RpEntry> data = GSON.fromJson(Files.readString(FILE), LIST_TYPE);
                if (data != null) ENTRIES.addAll(data);
            }
        } catch (Exception e) { e.printStackTrace(); }
        if (ENTRIES.isEmpty()) {
            ENTRIES.add(new RpEntry("Приветствие гражданина", "Общение", List.of("/me приветливо улыбается гражданину", "Здравствуйте! Чем могу помочь?")));
            save();
        }
    }
    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(ENTRIES), StandardCharsets.UTF_8);
        } catch (Exception e) { e.printStackTrace(); }
    }
    public static void add(RpEntry entry) { all().add(entry); save(); }
    public static void remove(RpEntry entry) { all().removeIf(e -> e.id.equals(entry.id)); save(); }
    public static void move(RpEntry entry, int delta) {
        List<RpEntry> list = all(); int i = list.indexOf(entry), j = i + delta;
        if (i >= 0 && j >= 0 && j < list.size()) { Collections.swap(list, i, j); save(); }
    }
    public static void exportTo(Path path) throws IOException { Files.writeString(path, GSON.toJson(all()), StandardCharsets.UTF_8); }
    public static void importFrom(Path path) throws IOException {
        List<RpEntry> data = GSON.fromJson(Files.readString(path), LIST_TYPE);
        if (data != null) { all().clear(); all().addAll(data); save(); }
    }
}
