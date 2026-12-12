package ru.rpmrp.assistant;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RpEntry {
    public String id = UUID.randomUUID().toString();
    public String title = "Новая отыгровка";
    public String category = "Общее";
    public List<String> lines = new ArrayList<>();
    public boolean favorite = false;

    public RpEntry() {}
    public RpEntry(String title, String category, List<String> lines) {
        this.title = title; this.category = category; this.lines = new ArrayList<>(lines);
    }
}
