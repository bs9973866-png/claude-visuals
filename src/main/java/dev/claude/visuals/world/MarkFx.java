package dev.claude.visuals.world;

import dev.claude.visuals.module.Modules;
import dev.claude.visuals.module.Theme;
import dev.claude.visuals.pvp.Data;
import dev.claude.visuals.pvp.Marks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

/** Waypoint beams and the ring under friends. */
final class MarkFx {
    private MarkFx() {}

    static void render(Shapes s, MinecraftClient mc, float tickProgress) {
        int accent = Theme.accent();
        for (Data.Point p : Marks.visible(mc)) {
            double x = p.x + 0.5, z = p.z + 0.5;
            s.streak(x, p.y, z, x, p.y + 30, z, 0.3f, Shapes.alpha(accent, 0.75f), Shapes.alpha(accent, 0));
            s.ring(x, p.y + 0.05, z, 0.8f, 0.25f, Shapes.alpha(accent, 0.8f));
        }
        if (!Modules.FRIENDS.enabled || !Modules.FRIENDS.ring()) return;
        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player || player.isInvisible() || !Data.isFriend(player.getName().getString())
                    || !mc.player.canSee(player)) continue;
            Vec3d at = player.getLerpedPos(tickProgress);
            s.ring(at.x, at.y + 0.03, at.z, 0.7f, 0.2f, 0xE07FB77E);
        }
    }
}
