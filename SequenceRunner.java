package ru.rpmrp.assistant;

import net.minecraft.client.Minecraft;

public class SequenceRunner {
    private static RpEntry current;
    private static int index, ticksLeft, delay = 30;
    public static boolean running() { return current != null; }
    public static void start(RpEntry entry, int delayTicks) {
        current = entry; index = 0; delay = Math.max(1, delayTicks); ticksLeft = 0;
    }
    public static void stop() { current = null; }
    public static void tick() {
        if (current == null) return;
        if (ticksLeft-- > 0) return;
        if (index >= current.lines.size()) { stop(); return; }
        send(current.lines.get(index++));
        ticksLeft = delay;
        if (index >= current.lines.size()) current = null;
    }
    public static void send(String line) {
        if (line == null || line.isBlank()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        String value = line.trim();
        if (value.startsWith("/")) mc.player.connection.sendCommand(value.substring(1));
        else mc.player.connection.sendChat(value);
    }
}
