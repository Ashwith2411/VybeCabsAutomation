package com.vybecabs;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Login values stay outside version control. Environment variables override local values. */
public final class TestSettings {
    private TestSettings() {}

    public static String get(String key) {
        String env = "VYBE_" + key.replace('.', '_').toUpperCase(java.util.Locale.ROOT);
        String value = System.getenv(env);
        Path file = Path.of("login.local.properties");
        if ((value == null || value.isBlank()) && Files.isRegularFile(file)) {
            Properties settings = new Properties();
            try (var reader = Files.newBufferedReader(file)) {
                settings.load(reader);
                value = settings.getProperty(key);
            } catch (IOException ex) {
                throw new IllegalStateException("Cannot read " + file, ex);
            }
        }
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Set " + key + " in " + file + " or provide " + env);
        }
        return value.strip();
    }
}
