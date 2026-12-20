package dev.morvex.client.config;

import dev.morvex.client.bind.Bind;
import dev.morvex.client.module.Module;
import dev.morvex.client.module.ModuleManager;
import dev.morvex.client.setting.Setting;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Plain-text config, one value per line:
 * <pre>
 *   Blur.enabled = true
 *   Blur.bind = key:82
 *   Blur.Radius = 16.0
 * </pre>
 * Spaces in names become '_'. Unknown or malformed lines are skipped.
 */
public final class ConfigManager {
    private final ModuleManager modules;

    public ConfigManager(ModuleManager modules) { this.modules = modules; }

    public String dump() {
        StringBuilder sb = new StringBuilder();
        for (Module m : modules.all()) {
            String p = id(m.name());
            sb.append(p).append(".enabled = ").append(m.enabled()).append('\n');
            sb.append(p).append(".bind = ").append(m.bind().serialize()).append('\n');
            for (Setting<?> s : m.settings())
                sb.append(p).append('.').append(id(s.name())).append(" = ").append(s.serialize()).append('\n');
        }
        return sb.toString();
    }

    public void apply(String text) {
        Map<String, String> kv = new LinkedHashMap<>();
        for (String line : text.split("\\R")) {
            int eq = line.indexOf('=');
            if (eq > 0) kv.put(line.substring(0, eq).trim(), line.substring(eq + 1).trim());
        }
        for (Module m : modules.all()) {
            String p = id(m.name());
            for (Setting<?> s : m.settings()) {       // settings first so onChange hooks run before enabling
                String v = kv.get(p + "." + id(s.name()));
                if (v != null) s.deserialize(v);
            }
            String b = kv.get(p + ".bind");
            if (b != null) m.bind(Bind.parse(b));
            String e = kv.get(p + ".enabled");
            if (e != null) m.setEnabled(Boolean.parseBoolean(e));
        }
    }

    public void save(Path file) throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, dump(), StandardCharsets.UTF_8);
    }

    public void load(Path file) throws IOException {
        if (Files.exists(file)) apply(Files.readString(file, StandardCharsets.UTF_8));
    }

    private static String id(String s) { return s.replace(' ', '_'); }
}
