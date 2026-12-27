package dev.claude.visuals.module;

import dev.claude.visuals.hud.ClockElement;
import dev.claude.visuals.hud.CoordsElement;
import dev.claude.visuals.hud.InfoElement;
import dev.claude.visuals.hud.KeystrokesElement;
import dev.claude.visuals.hud.ModuleListElement;
import dev.claude.visuals.hud.SpeedElement;
import dev.claude.visuals.hud.TargetHudElement;
import dev.claude.visuals.hud.WatermarkElement;
import java.util.List;

/** Register new modules here. */
public final class Modules {
    private Modules() {}

    public static final WatermarkElement WATERMARK = new WatermarkElement();
    public static final InfoElement INFO = new InfoElement();
    public static final CoordsElement COORDS = new CoordsElement();
    public static final KeystrokesElement KEYSTROKES = new KeystrokesElement();
    public static final SpeedElement SPEED = new SpeedElement();
    public static final ClockElement CLOCK = new ClockElement();
    public static final ModuleListElement LIST = new ModuleListElement();
    public static final TargetHudElement TARGET = new TargetHudElement();
    public static final CrosshairModule CROSSHAIR = new CrosshairModule();
    public static final Module NOTIFICATIONS =
            new Module("notifications", "Notifications", "Всплывашки о модулях", Category.MISC, true);

    public static final List<Module> ALL =
            List.of(WATERMARK, INFO, COORDS, KEYSTROKES, SPEED, CLOCK, LIST, TARGET, CROSSHAIR, NOTIFICATIONS);
}
