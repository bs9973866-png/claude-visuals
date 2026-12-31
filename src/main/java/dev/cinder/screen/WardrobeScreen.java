package dev.cinder.screen;

import dev.cinder.cosmetic.Emotes;
import dev.cinder.module.CosmeticsModule;
import dev.cinder.module.Modules;
import dev.cinder.module.Setting;
import dev.cinder.module.Theme;
import dev.cinder.render.Gfx;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Choose hats, wings, pets, capes and emotes, with yourself on the left. */
public final class WardrobeScreen extends BaseScreen {
    private static final String[] TABS = {"Шляпы", "Крылья", "Питомцы", "Плащи", "Эмоции"};
    private static final int[][] DOTS = {
        {0x40FFFFFF, 0xFF2A2436, 0xFFFFC93C, 0xFFFFE066, 0xFF6B45B8},
        {0x40FFFFFF, 0xFFDFF4FF, 0xFFD8404E, 0xFFB48CFF, 0xFF6B3A9E},
        {0x40FFFFFF, 0xFFF28A33, 0xFFF4F7FF, 0xFF78D96C},
        {0x40FFFFFF, 0xFF8B7BFF, 0xFFE23B4E, 0xFF23264A, 0xFF5FE0A0},
        {0x40FFFFFF, 0xFFFF7AB6, 0xFF4FD8FF, 0xFFFFC93C, 0xFFB48CFF},
    };
    private static int tab = 1;

    private final Screen parent;
    private float spin = 150, lastMx;
    private boolean turning;

    public WardrobeScreen(Screen parent) {
        super("Гардероб");
        this.parent = parent;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        if (client.world == null) context.fillGradient(0, 0, width, height, 0xFF1D2A6B, 0xFFB4588F);
        else context.fillGradient(0, 0, width, height, 0x40080814, 0x70080814);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @Override
    protected void draw(Gfx g, float k) {
        k = Math.min(k, Math.min(g.width / 1140f, g.height / 560f));
        CosmeticsModule c = Modules.COSMETICS;
        float w = 1090 * k, h = 500 * k;
        float x = (g.width - w) / 2, y = (g.height - h) / 2;

        float pw = 360 * k;
        g.glass(x, y, pw, h, 34 * k, Theme.tint());
        preview(g, x, y, pw, h, k);

        float rx = x + pw + 20 * k, rw = w - pw - 20 * k;
        g.glass(rx, y, rw, 54 * k, 27 * k, Theme.tint());
        float each = (rw - 10 * k - 54 * k) / TABS.length;
        for (int i = 0; i < TABS.length; i++) {
            float tx = rx + 5 * k + i * each;
            if (i == tab) g.round(tx, y + 5 * k, each, 44 * k, 22 * k, Theme.accent());
            g.textCentered(TABS[i], tx + each / 2, y + 27 * k, 15 * k, true,
                    i == tab ? Theme.on(Theme.accent()) : Theme.TEXT);
            if (leftClicked && over(tx, y + 5 * k, each, 44 * k)) tab = i;
        }
        float cx = rx + rw - 49 * k;
        if (over(cx, y + 5 * k, 44 * k, 44 * k)) g.circle(cx + 22 * k, y + 27 * k, 22 * k, Theme.CARD_HOVER);
        g.textCentered("✕", cx + 22 * k, y + 27 * k, 16 * k, true, Theme.TEXT);
        boolean closing = leftClicked && over(cx, y + 5 * k, 44 * k, 44 * k);

        String[] names = switch (tab) {
            case 0 -> CosmeticsModule.HATS;
            case 1 -> CosmeticsModule.WINGS;
            case 2 -> CosmeticsModule.PETS;
            case 3 -> CosmeticsModule.CAPES;
            default -> CosmeticsModule.EMOTES;
        };
        Setting chosen = switch (tab) {
            case 0 -> c.hat;
            case 1 -> c.wings;
            case 2 -> c.pet;
            case 3 -> c.cape;
            default -> c.emote;
        };
        float card = (rw - 36 * k) / 4, ch = 170 * k;
        for (int i = 0; i < names.length; i++) {
            float bx = rx + (i % 4) * (card + 12 * k), by = y + 68 * k + (i / 4) * (ch + 12 * k);
            boolean selected = (int) chosen.value == i;
            boolean over = over(bx, by, card, ch);
            if (selected) g.round(bx - 2 * k, by - 2 * k, card + 4 * k, ch + 4 * k, 28 * k, Theme.accent());
            g.glass(bx, by, card, ch, 26 * k, Theme.tint());
            if (over) g.round(bx, by, card, ch, 26 * k, 0x1CFFFFFF);
            g.circle(bx + card / 2, by + 66 * k, (over ? 33 : 30) * k, DOTS[tab][i]);
            g.textCentered(names[i], bx + card / 2, by + 122 * k, 15 * k, true, Theme.TEXT);
            g.textCentered(selected ? "Выбрано" : "Выбрать", bx + card / 2, by + 146 * k, 12 * k, false, Theme.MUTED);
            if (over && leftClicked) {
                chosen.value = i;
                c.enabled = true;
                if (tab == 4 && i > 0 && client.player != null) {
                    client.setScreen(null);
                    Emotes.play(i);
                    return;
                }
            }
        }
        g.textCentered(tab == 4 ? "B: повторить эмоцию в игре" : "Видно только тебе",
                rx + rw / 2, y + h - 14 * k, 13 * k, false, Theme.MUTED);
        if (closing) close();
    }

    private void preview(Gfx g, float x, float y, float w, float h, float k) {
        ClientPlayerEntity player = client.player;
        if (player == null) {
            g.textCentered("Зайди в мир,", x + w / 2, y + h / 2 - 12 * k, 17 * k, true, Theme.TEXT);
            g.textCentered("чтобы увидеть себя", x + w / 2, y + h / 2 + 14 * k, 15 * k, false, Theme.MUTED);
            return;
        }
        g.textCentered("Потяни, чтобы повернуть", x + w / 2, y + h - 20 * k, 12 * k, false, Theme.MUTED);
        if (leftClicked && over(x, y, w, h)) {
            turning = true;
            lastMx = mx;
        }
        if (!leftDown) turning = false;
        if (turning) {
            spin += (mx - lastMx) * 0.6f;
            lastMx = mx;
        }

        EntityRenderer<? super ClientPlayerEntity, ?> renderer = client.getEntityRenderDispatcher().getRenderer(player);
        EntityRenderState state = renderer.getAndUpdateRenderState(player, 1f);
        state.light = 0xF000F0;
        state.shadowPieces.clear();
        state.outlineColor = 0;
        if (state instanceof LivingEntityRenderState living) {
            living.bodyYaw = spin;
            living.relativeHeadYaw = 0;
            living.pitch = 0;
        }
        float scale = (float) client.getWindow().getScaleFactor();
        Vector3f offset = new Vector3f(0, state.height / 2 + 0.15f, 0);
        ctx.addEntity(state, 150 * k / scale, offset, new Quaternionf().rotateZ((float) Math.PI), new Quaternionf(),
                Math.round(x / scale), Math.round(y / scale), Math.round((x + w) / scale),
                Math.round((y + h - 30 * k) / scale));
    }
}
