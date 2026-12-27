package dev.claude.visuals.module;

import net.minecraft.client.util.math.MatrixStack;
import org.joml.Quaternionf;

/** Replaces the vanilla first-person swing (see HeldItemRendererMixin). */
public final class SwingModule extends Module {
    public final Setting mode = add(Setting.mode("mode", "Стиль", 0,
            "Плавный", "Взмах", "Удар вниз", "Тычок", "Вращение", "Толчок"));
    public final Setting power = add(Setting.slider("power", "Сила, %", 100, 30, 200, 10));
    public final Setting noDip = add(Setting.toggle("noDip", "Не опускать руку", false));

    SwingModule() {
        super("swing", "Swing Animation", "Анимация удара", Category.VISUALS, false);
    }

    /** {@code side} is +1 for the right arm and -1 for the left one. */
    public void apply(MatrixStack m, float progress, int side) {
        float p = power.value / 100f;
        float arc = (float) Math.sin(Math.sqrt(progress) * Math.PI);
        float wave = (float) Math.sin(progress * Math.PI);
        switch ((int) mode.value) {
            case 0 -> {
                m.translate(-0.15f * side * arc * p, 0.05f * arc, -0.1f * wave);
                rotate(m, -45 * arc * p, side * 10 * arc * p, side * -12 * arc * p);
            }
            case 1 -> {
                m.translate(-0.45f * side * arc * p, 0.08f * arc, -0.2f * wave);
                rotate(m, -30 * arc * p, side * 55 * arc * p, side * 45 * arc * p);
            }
            case 2 -> {
                m.translate(0, 0.25f * wave * p, -0.25f * wave);
                rotate(m, -100 * arc * p, 0, 0);
            }
            case 3 -> {
                m.translate(-0.3f * side * wave * p, 0.12f * wave, -0.55f * wave * p);
                rotate(m, -70 * wave, side * 8 * wave, 0);
            }
            case 4 -> {
                m.translate(0, 0, -0.15f * wave * p);
                rotate(m, -360 * progress, 0, 0);
            }
            default -> {
                m.translate(0, -0.1f * wave, -0.4f * wave * p);
                rotate(m, -12 * arc * p, 0, side * 6 * arc);
            }
        }
    }

    private static void rotate(MatrixStack m, float x, float y, float z) {
        float rad = (float) (Math.PI / 180);
        m.multiply(new Quaternionf().rotationXYZ(x * rad, y * rad, z * rad));
    }
}
