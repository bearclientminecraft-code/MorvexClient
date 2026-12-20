package dev.morvex.client.modules;

import dev.morvex.client.module.ModuleManager;

/**
 * Registry of built-in modules. Only GuiEditor and ThemesEditor (both Misc) exist; Combat, Movement, Visual and Player stay empty and show
 * "No modules in this category". Add real modules here: {@code mm.register(new MyModule());}
 */
public final class BuiltinModules {
    private BuiltinModules() {}

    public static void register(ModuleManager mm) {
        mm.register(new GuiEditorModule());
        mm.register(new ThemesEditorModule());
    }
}
