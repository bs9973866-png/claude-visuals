package dev.claude.visuals.module;

public final class FriendsModule extends Module {
    private final Setting noHit = add(Setting.toggle("noHit", "Не бить друзей", true));
    private final Setting ring = add(Setting.toggle("ring", "Круг под другом", true));

    FriendsModule() {
        super("friends", "Friends", "/cv friend add ник", Category.UTIL, false);
    }

    public boolean noHit() {
        return noHit.on();
    }

    public boolean ring() {
        return ring.on();
    }
}
