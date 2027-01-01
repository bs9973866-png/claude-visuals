package dev.aurora.module;

import dev.aurora.hud.ClockElement;
import dev.aurora.hud.SessionElement;
import dev.aurora.hud.PotionElement;
import dev.aurora.hud.CompassElement;
import dev.aurora.hud.ArmorElement;
import dev.aurora.hud.CoordsElement;
import dev.aurora.hud.InfoElement;
import dev.aurora.hud.ScoreboardElement;
import dev.aurora.hud.HotbarElement;
import dev.aurora.hud.KeystrokesElement;
import dev.aurora.hud.ModuleListElement;
import dev.aurora.hud.SpeedElement;
import dev.aurora.hud.TargetHudElement;
import dev.aurora.hud.IslandElement;
import dev.aurora.hud.ComboElement;
import dev.aurora.hud.CooldownsElement;
import dev.aurora.hud.CountersElement;
import dev.aurora.hud.InventoryElement;
import dev.aurora.hud.StatsElement;
import dev.aurora.hud.TotemPopsElement;
import dev.aurora.hud.TpsElement;
import dev.aurora.hud.WarningsElement;
import java.util.List;

/** Register new modules here. */
public final class Modules {
    private Modules() {}

    public static final IslandElement WATERMARK = new IslandElement();
    public static final InfoElement INFO = new InfoElement();
    public static final CoordsElement COORDS = new CoordsElement();
    public static final KeystrokesElement KEYSTROKES = new KeystrokesElement();
    public static final SpeedElement SPEED = new SpeedElement();
    public static final ClockElement CLOCK = new ClockElement();
    public static final ModuleListElement LIST = new ModuleListElement();
    public static final TargetHudElement TARGET = new TargetHudElement();
    public static final CrosshairModule CROSSHAIR = new CrosshairModule();
    public static final SwingModule SWING = new SwingModule();
    public static final ViewModelModule VIEWMODEL = new ViewModelModule();
    public static final ZoomModule ZOOM = new ZoomModule();
    public static final AtmosphereModule ATMOSPHERE = new AtmosphereModule();
    public static final TargetEspModule TARGET_ESP = new TargetEspModule();
    public static final Module CHINA_HAT =
            new Module("chinahat", "China Hat", "Шляпа (вид от 3 лица)", Category.WORLD, false);
    public static final Module JUMP_CIRCLES =
            new Module("jumpcircles", "Jump Circles", "Круги при прыжке", Category.WORLD, false);
    public static final Module HIT_SPARKS =
            new Module("hitsparks", "Hit Sparks", "Искры при ударе", Category.WORLD, false);
    public static final SkyModule SKY = new SkyModule();
    public static final BlockOutlineModule BLOCK_OUTLINE = new BlockOutlineModule();
    public static final ArmorElement ARMOR = new ArmorElement();
    public static final PotionElement POTIONS = new PotionElement();
    public static final CompassElement COMPASS = new CompassElement();
    public static final SessionElement SESSION = new SessionElement();
    public static final Module TRAILS = new Module("trails", "Trails", "Светящийся след", Category.WORLD, false);
    public static final ParticleModule FIREFLIES =
            new ParticleModule("fireflies", "Fireflies", "Светлячки", 60, 10, 200, 10);
    public static final ParticleModule PETALS =
            new ParticleModule("petals", "Sakura", "Падающие лепестки", 150, 30, 500, 10);
    public static final Module HIT_MARKER =
            new Module("hitmarker", "Hit Marker", "Метка попадания", Category.VISUALS, false);
    public static final Module LOW_HP =
            new Module("lowhp", "Low HP", "Тревога при малом здоровье", Category.VISUALS, false);
    public static final HotbarElement HOTBAR = new HotbarElement();
    public static final ScoreboardElement SCOREBOARD = new ScoreboardElement();
    public static final FpsBoostModule FPS_BOOST = new FpsBoostModule();
    public static final NoRenderModule NO_RENDER = new NoRenderModule();
    public static final KillEffectModule KILL_EFFECT = new KillEffectModule();
    public static final HitColorModule HIT_COLOR = new HitColorModule();
    public static final TimeChangerModule TIME = new TimeChangerModule();
    public static final FullbrightModule FULLBRIGHT = new FullbrightModule();
    public static final Module DAMAGE_NUMBERS =
            new Module("damagenumbers", "Damage Numbers", "Цифры урона", Category.WORLD, false);
    public static final Module ITEM_PHYSICS =
            new Module("itemphysics", "Item Physics", "Предметы лежат на земле", Category.WORLD, false);
    public static final CosmeticsModule COSMETICS = new CosmeticsModule();
    public static final LyricsModule LYRICS = new LyricsModule();
    public static final Module MAIN_MENU =
            new Module("mainmenu", "Main Menu", "Своё главное меню", Category.MISC, true);
    public static final Module NOTIFICATIONS =
            new Module("notifications", "Notifications", "Всплывашки о модулях", Category.MISC, true);

    public static final Module TOGGLE_SPRINT =
            new Module("togglesprint", "Toggle Sprint", "Всегда бежать", Category.COMBAT, false);
    public static final Module TOGGLE_SNEAK =
            new Module("togglesneak", "Toggle Sneak", "Shift без удержания", Category.COMBAT, false);
    public static final CooldownsElement COOLDOWNS = new CooldownsElement();
    public static final CountersElement COUNTERS = new CountersElement();
    public static final WarningsElement WARNINGS = new WarningsElement();
    public static final TotemPopsElement TOTEM_POPS = new TotemPopsElement();
    public static final ComboElement COMBO = new ComboElement();
    public static final HitSoundModule HIT_SOUND = new HitSoundModule();
    public static final Module NAMETAGS =
            new Module("nametags", "Nametags", "Здоровье и броня игроков", Category.COMBAT, false);
    public static final Module TNT_TIMER =
            new Module("tnttimer", "TNT Timer", "Сколько до взрыва", Category.COMBAT, false);
    public static final StatsElement STATS = new StatsElement();
    public static final TpsElement TPS = new TpsElement();
    public static final InventoryElement INVENTORY = new InventoryElement();
    public static final Module WAYPOINTS =
            new Module("waypoints", "Waypoints", "/cv wp add имя", Category.UTIL, false);
    public static final Module DEATH_POINT =
            new Module("deathpoint", "Death Point", "Метка на месте смерти", Category.UTIL, false);
    public static final ChatModule CHAT = new ChatModule();
    public static final FriendsModule FRIENDS = new FriendsModule();
    public static final Module COMMAND_BINDS =
            new Module("commandbinds", "Command Binds", "/cv bind g spawn", Category.UTIL, false);
    public static final Module SHULKER =
            new Module("shulker", "Shulker Preview", "Что внутри шалкера", Category.UTIL, false);
    public static final Module AUTO_GG =
            new Module("autogg", "Auto GG", "Пишет gg после убийства", Category.UTIL, false);
    public static final Module RECONNECT =
            new Module("reconnect", "Reconnect", "Кнопка перезахода", Category.UTIL, false);
    public static final Module STREAMER =
            new Module("streamer", "Streamer Mode", "Прячет ник и координаты", Category.UTIL, false);
    public static final Module FREELOOK =
            new Module("freelook", "Freelook", "Left Alt, бывает запрещён", Category.UTIL, false);

    public static final List<Module> ALL =
            List.of(WATERMARK, INFO, COORDS, KEYSTROKES, SPEED, CLOCK, LIST, TARGET, CROSSHAIR, SWING,
                    VIEWMODEL, ZOOM, ATMOSPHERE, TARGET_ESP, CHINA_HAT, JUMP_CIRCLES, HIT_SPARKS, SKY,
                    BLOCK_OUTLINE, ARMOR, POTIONS,
                    COMPASS, SESSION, TRAILS, FIREFLIES, PETALS, HIT_MARKER, LOW_HP, HOTBAR, SCOREBOARD,
                    FPS_BOOST, NO_RENDER, KILL_EFFECT, HIT_COLOR, TIME, FULLBRIGHT, DAMAGE_NUMBERS, ITEM_PHYSICS,
                    MAIN_MENU, NOTIFICATIONS, COSMETICS, LYRICS,
                    TOGGLE_SPRINT, TOGGLE_SNEAK, COOLDOWNS, COUNTERS, WARNINGS, TOTEM_POPS, COMBO, HIT_SOUND,
                    NAMETAGS, TNT_TIMER, STATS, TPS, INVENTORY, WAYPOINTS, DEATH_POINT, CHAT, FRIENDS,
                    COMMAND_BINDS, SHULKER, AUTO_GG, RECONNECT, STREAMER, FREELOOK);
}
