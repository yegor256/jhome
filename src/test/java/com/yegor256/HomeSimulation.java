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

    /**
     * Home directory to simulate.
     */
    private final Path folder;

    /**
     * Operating system to simulate.
     */
    private final String system;

    /**
     * Ctor.
     *
     * @param folder Home directory to simulate
     * @param system Operating system to simulate
     */
    public HomeSimulation(final Path folder, final String system) {
        this.folder = folder;
        this.system = system;
    }

    /**
     * Resolve a default home with temporary system properties.
     *
     * @return Wrapper for the resolved home
     * @throws Exception If the simulated class cannot be loaded or invoked
     */
    public Jhome home() throws Exception {
        final Properties previous = System.getProperties();
        final Properties modified = new Properties();
        modified.putAll(previous);
        modified.setProperty("java.home", this.folder.toString());
        modified.setProperty("os.name", this.system);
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
