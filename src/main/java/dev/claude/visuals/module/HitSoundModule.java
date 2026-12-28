package dev.claude.visuals.module;

public final class HitSoundModule extends Module {
    private static final String[] FILES = {"click", "bell", "pop"};
    private final Setting sound = add(Setting.mode("sound", "Звук удара", 0, "Щелчок", "Колокольчик", "Поп"));
    private final Setting volume = add(Setting.slider("volume", "Громкость, %", 70, 10, 100, 5));
    private final Setting kill = add(Setting.toggle("kill", "Звук убийства", true));

    HitSoundModule() {
        super("hitsound", "Hit Sounds", "Свои звуки удара", Category.COMBAT, false);
    }

    public String hit() {
        return FILES[(int) sound.value];
    }

    public float volume() {
        return volume.value / 100f;
    }

    public boolean onKill() {
        return kill.on();
    }
}
