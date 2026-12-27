package dev.claude.visuals;

import org.lwjgl.glfw.GLFW;

/** Raw GLFW polling: independent of Minecraft's input classes. */
public final class Input {
    private Input() {}

    private static long window() {
        return GLFW.glfwGetCurrentContext();
    }

    public static boolean key(int key) {
        long w = window();
        return w != 0 && GLFW.glfwGetKey(w, key) == GLFW.GLFW_PRESS;
    }

    public static boolean mouse(int button) {
        long w = window();
        return w != 0 && GLFW.glfwGetMouseButton(w, button) == GLFW.GLFW_PRESS;
    }

    /** Cursor position in framebuffer pixels. */
    public static double[] cursor() {
        long w = window();
        double[] x = new double[1], y = new double[1];
        int[] ww = new int[1], wh = new int[1], fw = new int[1], fh = new int[1];
        GLFW.glfwGetCursorPos(w, x, y);
        GLFW.glfwGetWindowSize(w, ww, wh);
        GLFW.glfwGetFramebufferSize(w, fw, fh);
        return new double[] {x[0] * fw[0] / Math.max(1, ww[0]), y[0] * fh[0] / Math.max(1, wh[0])};
    }
}
