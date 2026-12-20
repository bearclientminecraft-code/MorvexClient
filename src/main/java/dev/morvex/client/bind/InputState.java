package dev.morvex.client.bind;

/** Polled input. The Minecraft side implements it with GLFW; tests implement it with a map. */
public interface InputState {
    boolean keyDown(int glfwKey);
    boolean mouseDown(int glfwButton);
}
