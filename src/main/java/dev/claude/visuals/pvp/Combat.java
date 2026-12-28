package dev.claude.visuals.pvp;

import dev.claude.visuals.hud.Notifications;
import dev.claude.visuals.module.Modules;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Tracks our own hits: combo, reach, kills, deaths and popped totems. Only observes, never acts. */
public final class Combat {
    private Combat() {}

    public static final class Pops {
        public String name;
        public int count;
        public long last;
    }

    public static final Map<UUID, Pops> POPS = new LinkedHashMap<>();
    public static int combo, kills, deaths, streak, bestStreak;
    public static double reach;
    public static long lastAttack, lastHit;

    private static LivingEntity target;
    private static boolean pending, dead;
    private static int ownHurt;
    private static long ggAt, lastGg;

    /** Called just before the vanilla attack packet is sent. */
    public static void attack(PlayerEntity player, Entity entity) {
        if (!(entity instanceof LivingEntity living)) return;
        if (living != target) combo = 0;
        target = living;
        pending = true;
        lastAttack = System.currentTimeMillis();
        Vec3d eye = player.getEyePos();
        Box box = living.getBoundingBox();
        double x = Math.max(box.minX, Math.min(box.maxX, eye.x));
        double y = Math.max(box.minY, Math.min(box.maxY, eye.y));
        double z = Math.max(box.minZ, Math.min(box.maxZ, eye.z));
        reach = eye.distanceTo(new Vec3d(x, y, z));
    }

    public static void totem(Entity entity) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!(entity instanceof PlayerEntity player) || player == mc.player) return;
        Pops pops = POPS.computeIfAbsent(player.getUuid(), id -> new Pops());
        pops.name = player.getName().getString();
        pops.count++;
        pops.last = System.currentTimeMillis();
    }

    public static void reset() {
        target = null;
        pending = false;
        combo = 0;
        POPS.clear();
    }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) return;
        long now = System.currentTimeMillis();

        if (mc.player.hurtTime > ownHurt) combo = 0;
        ownHurt = mc.player.hurtTime;
        if (now - lastHit > 3000) combo = 0;

        boolean isDead = mc.player.isDead();
        if (isDead && !dead) {
            deaths++;
            streak = 0;
            Marks.died(mc);
        }
        dead = isDead;

        if (target != null) {
            // The server confirms a hit by starting the hurt animation.
            if (pending && target.hurtTime > 0 && now - lastAttack < 1000) {
                pending = false;
                combo++;
                lastHit = now;
                if (Modules.HIT_SOUND.enabled) Sounds.play(Modules.HIT_SOUND.hit(), Modules.HIT_SOUND.volume());
            }
            if (target.isDead() && now - lastAttack < 5000) {
                killed(target, now);
                target = null;
            } else if (target.isRemoved() || now - lastAttack > 8000) {
                target = null;
            }
        }

        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p.isDead()) POPS.remove(p.getUuid());
        }

        if (ggAt != 0 && now >= ggAt && mc.getNetworkHandler() != null) {
            ggAt = 0;
            lastGg = now;
            mc.getNetworkHandler().sendChatMessage("gg");
        }
    }

    private static void killed(LivingEntity victim, long now) {
        boolean player = victim instanceof PlayerEntity;
        if (player || Modules.STATS.countMobs()) {
            kills++;
            bestStreak = Math.max(bestStreak, ++streak);
        }
        if (Modules.HIT_SOUND.enabled && Modules.HIT_SOUND.onKill()) Sounds.play("kill", Modules.HIT_SOUND.volume());
        if (player && Modules.AUTO_GG.enabled && now - lastGg > 10_000) ggAt = now + 800;
        if (player && Modules.NOTIFICATIONS.enabled) Notifications.info("Убийство", victim.getName().getString());
    }
}
