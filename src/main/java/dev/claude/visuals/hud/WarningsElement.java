package dev.claude.visuals.hud;

import dev.claude.visuals.module.Category;
import dev.claude.visuals.module.HudElement;
import dev.claude.visuals.module.Setting;
import dev.claude.visuals.module.Theme;
import dev.claude.visuals.render.Gfx;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public final class WarningsElement extends HudElement {
    private final Setting armor = add(Setting.slider("armor", "Броня ниже, %", 15, 0, 50, 5));
    private final Setting totems = add(Setting.slider("totems", "Тотемов меньше", 2, 0, 10, 1));
    private final Setting arrows = add(Setting.slider("arrows", "Стрел меньше", 8, 0, 64, 4));
    private final Setting effects = add(Setting.slider("effects", "Эффект кончается, с", 10, 0, 30, 5));
    private boolean hadTotem;

    public WarningsElement() {
        super("warnings", "Warnings", "Броня, тотемы, эффекты", false, 0.5f, 0.2f, Category.COMBAT);
    }

    private List<String> lines() {
        MinecraftClient mc = MinecraftClient.getInstance();
        List<String> out = new ArrayList<>();
        if (mc.player != null) {
            String[] names = {"Шлем", "Нагрудник", "Поножи", "Ботинки"};
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (int i = 0; i < 4; i++) {
                ItemStack stack = mc.player.getEquippedStack(slots[i]);
                if (!stack.isDamageable()) continue;
                int percent = (stack.getMaxDamage() - stack.getDamage()) * 100 / stack.getMaxDamage();
                if (percent < armor.value) out.add(names[i] + " ломается: " + percent + "%");
            }
            // Only warn about totems after you have carried one, so it stays quiet elsewhere.
            int count = CountersElement.count(Items.TOTEM_OF_UNDYING);
            if (count > 0) hadTotem = true;
            if (mc.player.isDead()) hadTotem = false;
            if (hadTotem && count < totems.value) out.add("Мало тотемов: " + count);
            if (mc.player.getMainHandStack().isOf(Items.BOW) || mc.player.getMainHandStack().isOf(Items.CROSSBOW)) {
                int a = CountersElement.count(Items.ARROW, Items.SPECTRAL_ARROW, Items.TIPPED_ARROW);
                if (a < arrows.value) out.add("Мало стрел: " + a);
            }
            for (StatusEffectInstance e : mc.player.getStatusEffects()) {
                if (!e.isInfinite() && !e.isAmbient() && e.getDuration() < effects.value * 20) {
                    out.add(e.getEffectType().value().getName().getString() + ": " + e.getDuration() / 20 + " с");
                }
            }
        }
        if (out.isEmpty() && editing()) out.add("Мало тотемов: 1");
        return out;
    }

    @Override
    public float width(Gfx g, float k) {
        return 230 * k;
    }

    @Override
    public float height(Gfx g, float k) {
        return Math.max(1, lines().size()) * 30 * k;
    }

    @Override
    public void draw(Gfx g, float x, float y, float k) {
        float rowY = y;
        boolean blink = System.currentTimeMillis() % 1000 < 700;
        for (String line : lines()) {
            panel(g, x, rowY, width(g, k), 26 * k, k);
            g.circle(x + 14 * k, rowY + 13 * k, 4 * k, blink ? 0xFFE05050 : Theme.accent());
            g.text(line, x + 26 * k, rowY + 13 * k, 14 * k, true, Theme.TEXT);
            rowY += 30 * k;
        }
    }
}
