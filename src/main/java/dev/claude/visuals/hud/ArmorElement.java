package dev.claude.visuals.hud;

import dev.claude.visuals.module.HudElement;
import dev.claude.visuals.module.Theme;
import dev.claude.visuals.render.Gfx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public final class ArmorElement extends HudElement {
    private static final EquipmentSlot[] SLOTS =
            {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
    private static final String[] NAMES = {"Шлем", "Нагрудник", "Поножи", "Ботинки", "В руке"};

    public ArmorElement() {
        super("armor", "Armor HUD", "Прочность брони", false, 0.17f, 0.52f);
    }

    @Override
    public float width(Gfx g, float k) {
        return 160 * k;
    }

    @Override
    public float height(Gfx g, float k) {
        return (SLOTS.length * 24 + 10) * k;
    }

    @Override
    public void draw(Gfx g, float x, float y, float k) {
        MinecraftClient mc = MinecraftClient.getInstance();
        panel(g, x, y, width(g, k), height(g, k), k);
        for (int i = 0; i < SLOTS.length; i++) {
            float rowY = y + (5 + i * 24) * k;
            ItemStack stack = mc.player == null ? ItemStack.EMPTY : mc.player.getEquippedStack(SLOTS[i]);
            float ratio = 0;
            String value = "-";
            if (!stack.isEmpty() && stack.isDamageable()) {
                int left = stack.getMaxDamage() - stack.getDamage();
                ratio = left / (float) stack.getMaxDamage();
                value = String.valueOf(left);
            }
            g.text(NAMES[i], x + 12 * k, rowY + 9 * k, 12 * k, false, Theme.MUTED);
            g.text(value, x + width(g, k) - 12 * k - g.textWidth(value, 12 * k, true), rowY + 9 * k, 12 * k, true,
                    Theme.TEXT);
            g.round(x + 12 * k, rowY + 17 * k, 136 * k, 4 * k, 2 * k, Theme.CARD_HOVER);
            if (ratio > 0) {
                int color = Theme.mix(0xFFE05050, 0xFF7FB77E, ratio);
                g.round(x + 12 * k, rowY + 17 * k, 136 * k * ratio, 4 * k, 2 * k, color);
            }
        }
    }
}
