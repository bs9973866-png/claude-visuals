package dev.claude.visuals.hud;

import dev.claude.visuals.module.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;

public final class InfoElement extends TextPanel {
    private final Setting ping = add(Setting.toggle("ping", "Показывать пинг", true));

    public InfoElement() {
        super("info", "FPS / Ping", "Кадры и задержка", true, 0.008f, 0.075f);
    }

    @Override
    String[][] parts() {
        MinecraftClient mc = MinecraftClient.getInstance();
        String[] fps = {"FPS", String.valueOf(mc.getCurrentFps())};
        if (!ping.on()) return new String[][] {fps};
        int ms = 0;
        if (mc.getNetworkHandler() != null && mc.player != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) ms = entry.getLatency();
        }
        return new String[][] {fps, {"Ping", ms + " ms"}};
    }
}
