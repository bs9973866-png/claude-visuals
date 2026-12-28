package dev.claude.visuals.module;

public final class ChatModule extends Module {
    private final Setting stack = add(Setting.toggle("stack", "Склеивать спам", true));
    private final Setting time = add(Setting.toggle("time", "Время сообщений", true));
    private final Setting mentions = add(Setting.toggle("mentions", "Упоминания", true));

    ChatModule() {
        super("chat", "Chat", "Спам, время, твой ник", Category.UTIL, false);
    }

    public boolean stack() {
        return stack.on();
    }

    public boolean time() {
        return time.on();
    }

    public boolean mentions() {
        return mentions.on();
    }
}
