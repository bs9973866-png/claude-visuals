package dev.claude.visuals.hud;

import dev.claude.visuals.module.HudElement;
import dev.claude.visuals.module.Setting;
import dev.claude.visuals.module.Theme;
import dev.claude.visuals.render.Gfx;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** Item cooldowns as bars, plus an attack charge bar under the crosshair. */
public final class CooldownsElement extends HudElement {
    private static final Item[] ITEMS = {Items.ENDER_PEARL, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE,
            Items.SHIELD, Items.CHORUS_FRUIT, Items.WIND_CHARGE, Items.MACE};
    private static final String[] NAMES = {"Перл", "Гэпл", "Зач. гэпл", "Щит", "Хорус", "Заряд ветра", "Булава"};
    private final Setting attack = add(Setting.toggle("attack", "Заряд удара", true));

    public CooldownsElement() {
        super("cooldowns", "Cooldowns", "Перл, щит, удар", false, 0.5f, 0.68f, dev.claude.visuals.module.Category.COMBAT);
    }

    private record Row(ItemStack stack, String name, float left) {}

    private List<Row> rows() {
        MinecraftClient mc = MinecraftClient.getInstance();
        List<Row> out = new ArrayList<>();
        if (mc.player != null) {
            for (int i = 0; i < ITEMS.length; i++) {
                ItemStack stack = new ItemStack(ITEMS[i]);
                float left = mc.player.getItemCooldownManager().getCooldownProgress(stack, 0);
                if (left > 0) out.add(new Row(stack, NAMES[i], left));
            }
        }
        if (out.isEmpty() && editing()) out.add(new Row(new ItemStack(Items.ENDER_PEARL), "Перл", 0.6f));
        return out;
    }

    @Override
    public float width(Gfx g, float k) {
        return 170 * k;
    }

    @Override
    public float height(Gfx g, float k) {
        return (Math.max(1, rows().size()) * 28 + 8) * k;
    }

    @Override
    public void draw(Gfx g, float x, float y, float k) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (attack.on() && mc.player != null) {
            float charge = mc.player.getAttackCooldownProgress(0);
            if (charge < 0.99f) {
                float cx = g.width / 2f, cy = g.height / 2f + 22 * k;
                g.round(cx - 20 * k, cy, 40 * k, 4 * k, 2 * k, 0x80000000);
                g.round(cx - 20 * k, cy, 40 * k * charge, 4 * k, 2 * k, Theme.accent());
            }
        }
        List<Row> rows = rows();
        if (rows.isEmpty()) return;
        panel(g, x, y, width(g, k), height(g, k), k);
        float rowY = y + 4 * k;
        for (Row row : rows) {
            g.item(row.stack(), x + 8 * k, rowY + 4 * k, 20 * k);
            g.text(row.name(), x + 36 * k, rowY + 10 * k, 12 * k, true, Theme.TEXT);
            g.round(x + 36 * k, rowY + 19 * k, 124 * k, 4 * k, 2 * k, Theme.CARD_HOVER);
            g.round(x + 36 * k, rowY + 19 * k, 124 * k * row.left(), 4 * k, 2 * k, Theme.accent());
            rowY += 28 * k;
        }
    }
}
