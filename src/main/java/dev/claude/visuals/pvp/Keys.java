package dev.claude.visuals.pvp;

import org.lwjgl.glfw.GLFW;

final class Keys {
    private Keys() {}

    /** GLFW code for a letter, digit or f1-f12; 0 if unknown. */
    static int code(String name) {
        if (name.length() == 1) {
            char c = Character.toUpperCase(name.charAt(0));
            if ((c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9')) return c;
        }
        if (name.matches("f([1-9]|1[0-2])")) return GLFW.GLFW_KEY_F1 + Integer.parseInt(name.substring(1)) - 1;
        return 0;
    }
}
