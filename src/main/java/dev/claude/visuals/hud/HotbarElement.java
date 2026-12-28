package dev.claude.visuals.hud;

import dev.claude.visuals.module.HudElement;
import dev.claude.visuals.module.Theme;
import dev.claude.visuals.render.Anim;
import dev.claude.visuals.render.Gfx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

/** Replaces the vanilla hotbar and status bars (see InGameHudMixin). */
public final class HotbarElement extends HudElement {
    private static final float SLOT = 40, PAD = 6, WIDTH = SLOT * 9 + PAD * 2;

    private final Anim cursor = new Anim();
    private final Anim health = new Anim(1);
    private final Anim food = new Anim(1);
    private final Anim xp = new Anim();
    private int lastSlot = -1;
    private long switched;

    public HotbarElement() {
        super("hotbar", "Custom Hotbar", "Свой хотбар и полоски", false, 0.5f, 0.995f);
    }

    /** Vanilla stays for spectators and while riding something that can jump. */
    public boolean replacesVanilla() {
        MinecraftClient mc = MinecraftClient.getInstance();
        return enabled && mc.player != null && !mc.player.isSpectator() && mc.player.getJumpingMount() == null;
    }

    @Override
    public float width(Gfx g, float k) {
        return WIDTH * k;
    }

    @Override
    public float height(Gfx g, float k) {
        return 92 * k;
    }

    @Override
    public void draw(Gfx g, float x, float y, float k) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (p == null || (!replacesVanilla() && enabled)) return;
        float w = width(g, k);
        float barY = y + 40 * k, slotsY = y + 46 * k;

        int selected = p.getInventory().getSelectedSlot();
        if (selected != lastSlot) {
            if (lastSlot >= 0) switched = System.currentTimeMillis();
            lastSlot = selected;
        }

        boolean survival = !p.isCreative();
        if (survival) {
            float half = (w - 6 * k) / 2;
            float max = Math.max(1, p.getMaxHealth());
            float hp = health.to(Math.min(1, p.getHealth() / max), Theme.speed());
            String hpText = String.valueOf((int) Math.ceil(p.getHealth()));
            if (p.getAbsorptionAmount() > 0) hpText += " +" + (int) Math.ceil(p.getAbsorptionAmount());
            bar(g, x, y + 18 * k, half, hp, 0xFFE0605A, "Здоровье", hpText, k);
            float hunger = food.to(p.getHungerManager().getFoodLevel() / 20f, Theme.speed());
            bar(g, x + half + 6 * k, y + 18 * k, half, hunger, 0xFFD99A57, "Еда",
                    String.valueOf(p.getHungerManager().getFoodLevel()), k);

            // Extra line: armour, air, mount.
            String extra = "";
            if (p.getArmor() > 0) extra += "Броня " + p.getArmor() + "   ";
            if (p.getAir() < p.getMaxAir()) extra += "Воздух " + Math.max(0, p.getAir() / 20) + "   ";
            if (p.getVehicle() instanceof LivingEntity mount) extra += "Скакун " + (int) Math.ceil(mount.getHealth());
            if (!extra.isEmpty()) g.text(extra.trim(), x + 2 * k, y + 7 * k, 12 * k, true, Theme.TEXT);

            float progress = xp.to(p.experienceProgress, Theme.speed());
            g.round(x, barY, w, 3 * k, k, Theme.hudBackground());
            if (progress > 0.005f) g.round(x, barY, w * progress, 3 * k, k, 0xFF9BD67A);
            if (p.experienceLevel > 0) {
                String level = "ур. " + p.experienceLevel;
                g.text(level, x + w - g.textWidth(level, 12 * k, true) - 2 * k, y + 7 * k, 12 * k, true, 0xFF9BD67A);
            }
        }

        panel(g, x, slotsY, w, 46 * k, k);
        float target = selected * SLOT;
        float pos = cursor.to(target, Theme.speed() * 1.5f);
        float r = Math.min(Theme.ROUNDING.value, 9) * k;
        g.round(x + (PAD + pos + 1) * k, slotsY + 4 * k, (SLOT - 2) * k, 38 * k, r, (Theme.accent() & 0xFFFFFF)
                | 0x66000000);
        g.round(x + (PAD + pos + 12) * k, slotsY + 41 * k, 16 * k, 3 * k, k, Theme.accent());
        for (int i = 0; i < 9; i++) {
            slot(g, p.getInventory().getStack(i), x + (PAD + i * SLOT + 8) * k, slotsY + 11 * k, 24 * k, k);
        }
        ItemStack off = p.getOffHandStack();
        if (!off.isEmpty()) {
            panel(g, x - 52 * k, slotsY, 46 * k, 46 * k, k);
            slot(g, off, x - 41 * k, slotsY + 11 * k, 24 * k, k);
        }

        ItemStack held = p.getMainHandStack();
        float shown = 1 - (System.currentTimeMillis() - switched - 1500) / 300f;
        if (!held.isEmpty() && shown > 0) {
            float base = g.alpha;
            g.alpha = base * Math.min(1, shown);
            g.textCentered(held.getName().getString(), x + w / 2, y - 12 * k, 16 * k, true, Theme.TEXT);
            g.alpha = base;
        }
    }

    private static void bar(Gfx g, float x, float y, float w, float value, int color, String label, String number,
            float k) {
        g.round(x, y, w, 18 * k, 6 * k, Theme.hudBackground());
        if (value > 0.01f) g.round(x, y, Math.max(12 * k, w * value), 18 * k, 6 * k, color);
        g.text(label, x + 8 * k, y + 9 * k, 12 * k, true, Theme.TEXT);
        g.text(number, x + w - 8 * k - g.textWidth(number, 12 * k, true), y + 9 * k, 12 * k, true, Theme.TEXT);
    }

    private static void slot(Gfx g, ItemStack stack, float x, float y, float size, float k) {
        if (stack.isEmpty()) return;
        g.item(stack, x, y, size);
        if (stack.getCount() > 1) {
            String count = String.valueOf(stack.getCount());
            g.text(count, x + size + 4 * k - g.textWidth(count, 14 * k, true), y + size, 14 * k, true, Theme.TEXT);
        }
        if (stack.isDamaged()) {
            float left = 1 - stack.getDamage() / (float) stack.getMaxDamage();
            g.round(x, y + size + k, size, 3 * k, k, 0xC0000000);
            g.round(x, y + size + k, size * left, 3 * k, k, Theme.mix(0xFFE05050, 0xFF7FB77E, left));
        }
    }
}
