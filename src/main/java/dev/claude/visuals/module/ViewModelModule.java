package dev.claude.visuals.module;

import net.minecraft.client.util.math.MatrixStack;
import org.joml.Quaternionf;

/** Moves, scales and rotates the first-person hands. */
public final class ViewModelModule extends Module {
    public static final class Hand {
        public final Setting x, y, z, scale, pitch, yaw, roll;

        private Hand(ViewModelModule m, String id, String name) {
            x = m.add(Setting.slider(id + "X", name + ": X", 0, -1.5f, 1.5f, 0.01f));
            y = m.add(Setting.slider(id + "Y", name + ": Y", 0, -1.2f, 1.2f, 0.01f));
            z = m.add(Setting.slider(id + "Z", name + ": Z", 0, -1.5f, 0.5f, 0.01f));
            scale = m.add(Setting.slider(id + "Scale", name + ": размер, %", 100, 20, 200, 5));
            pitch = m.add(Setting.slider(id + "Pitch", name + ": наклон", 0, -180, 180, 5));
            yaw = m.add(Setting.slider(id + "Yaw", name + ": поворот", 0, -180, 180, 5));
            roll = m.add(Setting.slider(id + "Roll", name + ": крен", 0, -180, 180, 5));
        }

        public void reset() {
            for (Setting s : new Setting[] {x, y, z, pitch, yaw, roll}) s.value = 0;
            scale.value = 100;
        }
    }

    public final Hand main, off;

    ViewModelModule() {
        super("viewmodel", "View Model", "Положение и размер рук", Category.VISUALS, false);
        main = new Hand(this, "main", "Основная");
        off = new Hand(this, "off", "Вторая");
    }

    public void apply(MatrixStack m, Hand hand, int side) {
        m.translate(hand.x.value, hand.y.value, hand.z.value);
        // Scale and rotate around the item itself, not around the camera.
        float px = 0.56f * side, py = -0.52f, pz = -0.72f;
        float rad = (float) (Math.PI / 180);
        float s = hand.scale.value / 100f;
        m.translate(px, py, pz);
        m.multiply(new Quaternionf().rotationXYZ(hand.pitch.value * rad, hand.yaw.value * rad, hand.roll.value * rad));
        m.scale(s, s, s);
        m.translate(-px, -py, -pz);
    }
}
