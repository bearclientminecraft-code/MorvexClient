package dev.morvex.client.bind;

/** A keyboard key or mouse button (GLFW codes). {@link #NONE} means "not bound". */
public record Bind(Type type, int code) {
    public enum Type { NONE, KEY, MOUSE }

    public static final Bind NONE = new Bind(Type.NONE, -1);

    /** Cannot be used as a bind: ESC, left mouse button, right mouse button. They are always ignored (-> NONE). */
    public static final int KEY_ESCAPE = 256, MOUSE_LEFT = 0, MOUSE_RIGHT = 1;

    public static boolean keyAllowed(int glfwKey) { return glfwKey >= 0 && glfwKey != KEY_ESCAPE; }
    public static boolean mouseAllowed(int glfwButton) { return glfwButton >= 0 && glfwButton != MOUSE_LEFT && glfwButton != MOUSE_RIGHT; }

    public static Bind key(int glfwKey) { return keyAllowed(glfwKey) ? new Bind(Type.KEY, glfwKey) : NONE; }
    public static Bind mouse(int glfwButton) { return mouseAllowed(glfwButton) ? new Bind(Type.MOUSE, glfwButton) : NONE; }

    public boolean isBound() { return type != Type.NONE; }

    /** Short label for the menu: "-" when unbound, otherwise a neat key name ("R", "LSHIFT") or "MOUSE 4" / "MOUSE 5". */
    public String label() {
        return switch (type) {
            case NONE -> "-";
            case KEY -> KeyNames.key(code);
            case MOUSE -> KeyNames.mouse(code);
        };
    }

    /** Serialized form for config files: "none", "key:82", "mouse:3". */
    public String serialize() { return isBound() ? type.name().toLowerCase() + ":" + code : "none"; }

    public static Bind parse(String s) {
        if (s == null) return NONE;
        int i = s.indexOf(':');
        if (i < 0) return NONE;
        try {
            int c = Integer.parseInt(s.substring(i + 1).trim());
            return switch (s.substring(0, i).trim().toLowerCase()) {
                case "key" -> key(c);
                case "mouse" -> mouse(c);
                default -> NONE;
            };
        } catch (NumberFormatException e) {
            return NONE;
        }
    }
}
