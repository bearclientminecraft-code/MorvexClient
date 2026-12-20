package dev.morvex.client.module;

/** The five menu columns, in display order. */
public enum Category {
    COMBAT("Combat"),
    MOVEMENT("Movement"),
    VISUAL("Visual"),
    PLAYER("Player"),
    MISC("Misc");

    /** Shown when a category has no modules. */
    public static final String EMPTY_TEXT = "No modules in this category yet";
    /** Shown when the search matches nothing at all. */
    public static final String NOTHING_FOUND = "Nothing found";

    private final String title;

    Category(String title) { this.title = title; }

    public String title() { return title; }
}
