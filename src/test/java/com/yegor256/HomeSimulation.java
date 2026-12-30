/*
 * SPDX-FileCopyrightText: Copyright (c) 2023-2026 Yegor Bugayenko
 * SPDX-License-Identifier: MIT
 */
package com.yegor256;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Isolated simulation of Java home and operating system properties in tests.
 *
 * @since 0.1.0
 */
public final class HomeSimulation {

    private HomeSimulation() {
    }

    /**
     * Resolve a default home with temporary system properties.
     * @param home Home directory to simulate
     * @param system Operating system to simulate
     * @return Wrapper for the resolved home
     * @throws Exception If the simulated class cannot be loaded or invoked
     */
    public static Jhome home(final Path home, final String system) throws Exception {
        final Properties previous = System.getProperties();
        final Properties modified = new Properties();
        modified.putAll(previous);
        modified.setProperty("java.home", home.toString());
        modified.setProperty("os.name", system);
        final Path resolved;
        try (
            URLClassLoader loader = new URLClassLoader(
                new URL[]{Jhome.class.getProtectionDomain().getCodeSource().getLocation()}, null
            )
        ) {
            System.setProperties(modified);
            final Class<?> type = loader.loadClass(Jhome.class.getName());
            resolved = (Path) type.getMethod("path", String[].class)
                .invoke(type.getConstructor().newInstance(), (Object) new String[0]);
        } finally {
            System.setProperties(previous);
        }
        return new Jhome(resolved);
    }
}
