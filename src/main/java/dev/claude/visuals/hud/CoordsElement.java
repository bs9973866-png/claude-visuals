package dev.claude.visuals.hud;

import dev.claude.visuals.module.Setting;
import net.minecraft.client.MinecraftClient;

public final class CoordsElement extends TextPanel {
    private static final String[] DIRECTIONS = {"Ю", "ЮЗ", "З", "СЗ", "С", "СВ", "В", "ЮВ"};
    private final Setting direction = add(Setting.toggle("direction", "Направление", true));

    public CoordsElement() {
        super("coords", "Coordinates", "Позиция и направление", true, 0.008f, 0.99f);
    }

    @Override
    String[][] parts() {
        MinecraftClient mc = MinecraftClient.getInstance();
        double x = 0, y = 0, z = 0;
        float yaw = 0;
        if (mc.player != null) {
            x = mc.player.getX();
            y = mc.player.getY();
            z = mc.player.getZ();
            yaw = mc.player.getYaw();
        }
        if (dev.claude.visuals.module.Modules.STREAMER.enabled) return new String[][] {{"XYZ", "скрыто"}};
        String[] px = {"X", String.valueOf((int) Math.floor(x))};
        String[] py = {"Y", String.valueOf((int) Math.floor(y))};
        String[] pz = {"Z", String.valueOf((int) Math.floor(z))};
        if (!direction.on()) return new String[][] {px, py, pz};
        int index = (int) Math.floor((((yaw % 360) + 360 + 22.5) % 360) / 45) % 8;
        return new String[][] {px, py, pz, {"Курс", DIRECTIONS[index]}};
    }
}
