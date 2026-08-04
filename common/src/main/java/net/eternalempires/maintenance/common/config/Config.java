/*
 * ETERNAL EMPIRES SOURCE-AVAILABLE LICENSE v1.0
 *
 * Copyright (c) 2026 Jonas Schnell, holder of the "Eternal Empires" trademark.
 * All rights reserved.
 *
 * "Software" means the code, assets, and documentation in this repository.
 * "Contribution" means anything You submit to this or a related Eternal
 * Empires repository. "Official Project" means the Eternal Empires
 * Minecraft server and anything it or its trademark holder officially
 * operates or authorizes in writing.
 *
 * You may view, use, copy, and modify the Software only for private,
 * non-commercial purposes on closed test/development systems not accessible
 * to the public. Any other use, including public servers, commercial use,
 * paid or ad-monetized services, or running a Minecraft server other than
 * the Official Project, is not permitted. Commercial use is reserved
 * exclusively for the Official Project.
 *
 * By submitting a Contribution, You grant the trademark holder an exclusive,
 * worldwide, perpetual, irrevocable, transferable, and sub-licensable right
 * to use, modify, distribute, and commercially exploit the Contribution, to
 * the fullest extent permitted by law, and confirm You hold the rights to
 * grant this. The Contribution becomes part of the Software and is governed
 * by these same terms; no part of the Software may be used, extracted, or
 * licensed on different terms merely because it originates from a
 * Contribution rather than from the trademark holder.
 *
 * "Eternal Empires" and its branding remain the trademark holder's property;
 * this license grants no right to use them beyond describing the Software's
 * origin.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND. TO THE
 * MAXIMUM EXTENT PERMITTED BY LAW, THE TRADEMARK HOLDER AND CONTRIBUTORS
 * ARE NOT LIABLE FOR DAMAGES ARISING FROM THE SOFTWARE, EXCEPT WHERE CAUSED
 * BY INTENT, GROSS NEGLIGENCE, OR RESULTING IN PERSONAL INJURY.
 *
 * This license terminates automatically upon breach; You must then stop
 * using the Software and destroy all copies. Governed by German law,
 * excluding conflict-of-law rules.
 */

package net.eternalempires.maintenance.common.config;

import net.eternalempires.maintenance.common.exception.ConfigException;
import net.eternalempires.maintenance.common.utils.ResourceUtil;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.simpleyaml.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

@Slf4j
@Getter
public class Config {

    private final String name;

    private final File configFile;

    private final YamlConfiguration config;

    public Config(@Nullable File parent, @NotNull String name) {
        if (!name.endsWith(".yml")) {
            throw new ConfigException("Config name must be an yml file! (e.g. config.yml) can't be " + name);
        }

        this.name = name;
        this.configFile = (parent == null ? new File("") : parent).toPath().resolve(name).toFile();
        this.config = new YamlConfiguration();

        if (configFile.exists()) {
            loadFromFile();

            config.getKeys(true).forEach(key -> {
                String envKey = (name.replace(".yml", "") + key).toUpperCase()
                        .replace("-", "_")
                        .replace(".", "_");

                final String envValue = System.getenv(envKey);

                if (envValue != null) {
                    log.debug("Overriding config value {} with environment variable {}", key, envKey);

                    config.set(key, envValue);
                }
            });

            try {
                config.save(configFile);
            } catch (Exception e) {
                throw new ConfigException(String.format("Failed to save config %s!", name), e);
            }

            return;
        }

        //noinspection ResultOfMethodCallIgnored
        configFile.getParentFile().mkdirs();

        if (ResourceUtil.existsResource(getClass().getClassLoader(), name)) {
            try {
                Files.createFile(configFile.toPath());

                final String content = ResourceUtil.readResource(getClass().getClassLoader(), name);

                if (content != null && !content.isBlank()) {
                    Files.writeString(configFile.toPath(), content);
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            log.warn("Config {} does not exist, creating new empty file...", name);

            try {
                //noinspection ResultOfMethodCallIgnored
                configFile.createNewFile();
            } catch (Exception e) {
                throw new ConfigException(
                        String.format("Failed to create new empty file for not existing config %s", name),
                        e
                );
            }
        }

        loadFromFile();
    }

    public final void loadFromFile() {
        try {
            config.load(configFile);
        } catch (Exception e) {
            throw new ConfigException(String.format("Failed to load config %s!", name), e);
        }
    }
}
