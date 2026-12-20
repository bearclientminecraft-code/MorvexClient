package dev.morvex.client.bind;

/** GLFW code -> short label, without touching GLFW (so it works in tests). */
final class KeyNames {
    private KeyNames() {}

    static String key(int c) {
        if (c >= 65 && c <= 90) return String.valueOf((char) c);          // A-Z
        if (c >= 48 && c <= 57) return String.valueOf((char) c);          // 0-9
        if (c >= 290 && c <= 301) return "F" + (c - 289);                 // F1-F12
        if (c >= 320 && c <= 329) return "NUM " + (c - 320);              // keypad 0-9
        return switch (c) {
            case 32 -> "SPACE";
            case 39 -> "'";   case 44 -> ",";  case 45 -> "-";  case 46 -> ".";  case 47 -> "/";
            case 59 -> ";";   case 61 -> "=";  case 91 -> "[";  case 92 -> "\\"; case 93 -> "]";  case 96 -> "`";
            case 256 -> "ESC";   case 257 -> "ENTER"; case 258 -> "TAB";   case 259 -> "BACKSPACE";
            case 260 -> "INSERT"; case 261 -> "DELETE";
            case 262 -> "RIGHT"; case 263 -> "LEFT"; case 264 -> "DOWN"; case 265 -> "UP";
            case 266 -> "PGUP";  case 267 -> "PGDN"; case 268 -> "HOME"; case 269 -> "END";
            case 280 -> "CAPS";
            case 340 -> "LSHIFT"; case 341 -> "LCTRL"; case 342 -> "LALT";
            case 344 -> "RSHIFT"; case 345 -> "RCTRL"; case 346 -> "RALT";
            default -> "KEY " + c;
        };
    }

    static String mouse(int b) { return b == 2 ? "WHEEL" : "MOUSE " + (b + 1); }   // 2 = wheel click, 3/4 = side buttons "MOUSE 4"/"MOUSE 5"
}
