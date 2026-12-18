/*
 * This file is part of MobEggDrops, licensed under the MIT License.
 *
 * Copyright (c) 2017 Meronat <http://meronat.com>
 * Copyright (c) Contributors
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */

package com.meronat.mobeggdrops;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.plugin.java.JavaPlugin;

public final class MobEggDrops extends JavaPlugin {

    // Maps modern/legacy entity names to the config key that should be used.
    private final Map<String, String> keyLookup = new HashMap<String, String>();

    @Override
    public void onEnable() {
        this.saveDefaultLikeConfig();
        this.rebuildKeyLookup();

        this.getServer().getPluginManager().registerEvents(new EntityDeathListener(this), this);

        PluginCommand reload = this.getCommand("med");
        if (reload != null) {
            reload.setExecutor(new ReloadCommand(this));
        }

        PluginCommand chances = this.getCommand("medchances");
        if (chances != null) {
            chances.setExecutor(new ChancesCommand(this));
        }
    }

    void reloadPluginConfig() {
        this.reloadConfig();
        this.rebuildKeyLookup();
    }

    private void saveDefaultLikeConfig() {
        FileConfiguration config = this.getConfig();

        config.addDefault("check-permission", false);

        // Default chances for all currently known living spawn-egg-able entity types.
        // This keeps the plugin usable on modern versions without hardcoding a stale list.
        for (EntityType type : EntityType.values()) {
            if (type.isAlive() && type.isSpawnable() && type.getEntityClass() != null) {
                if (type.name().endsWith("_SPAWN_EGG")) {
                    // Should not happen, but guard anyway.
                    continue;
                }
                // Skip non-mob/player/misc types that have no spawn egg material equivalent
                // by only adding ones that follow the common naming pattern; unknowns are harmless
                // but we avoid obvious non-mobs.
                if (hasSpawnEgg(type)) {
                    config.addDefault(type.name(), 1.0);
                }
            }
        }

        // Legacy keys for backward compatibility with older configs.
        config.addDefault("MUSHROOM_COW", 1.0);
        config.addDefault("PIG_ZOMBIE", 1.0);
        config.addDefault("SNOWMAN", 1.0);

        config.options().copyDefaults(true);
        this.saveConfig();
    }

    private void rebuildKeyLookup() {
        this.keyLookup.clear();
        FileConfiguration config = this.getConfig();

        for (String key : config.getKeys(false)) {
            if ("check-permission".equalsIgnoreCase(key)) {
                continue;
            }
            this.keyLookup.put(normalize(key), key);
        }

        // Alias modern names to legacy config keys when only legacy keys exist.
        alias("MOOSHROOM", "MUSHROOM_COW");
        alias("ZOMBIFIED_PIGLIN", "PIG_ZOMBIE");
        alias("SNOW_GOLEM", "SNOWMAN");
        // And the reverse, in case config uses modern names.
        alias("MUSHROOM_COW", "MOOSHROOM");
        alias("PIG_ZOMBIE", "ZOMBIFIED_PIGLIN");
        alias("SNOWMAN", "SNOW_GOLEM");
    }

    private void alias(String from, String toExistingKeyName) {
        String fromNorm = normalize(from);
        if (this.keyLookup.containsKey(fromNorm)) {
            return;
        }
        String existing = this.keyLookup.get(normalize(toExistingKeyName));
        if (existing != null) {
            this.keyLookup.put(fromNorm, existing);
        }
    }

    private static String normalize(String name) {
        return name.toUpperCase(Locale.ROOT).trim();
    }

    /**
     * Resolves the config key for the given entity type, supporting legacy names.
     * Returns null if no configured chance exists for this type.
     */
    String resolveConfigKey(EntityType type) {
        String key = this.keyLookup.get(normalize(type.name()));
        if (key != null) {
            return key;
        }

        // Try common legacy aliases directly.
        String legacy = legacyName(type.name());
        if (legacy != null) {
            key = this.keyLookup.get(normalize(legacy));
        }
        return key;
    }

    boolean properEntity(String entity) {
        return this.keyLookup.containsKey(normalize(entity)) || this.getConfig().contains(entity);
    }

    double getChance(String entityKey) {
        return this.getConfig().getDouble(entityKey);
    }

    Map<String, String> getKeyLookup() {
        return this.keyLookup;
    }

    private static String legacyName(String modern) {
        String n = modern.toUpperCase(Locale.ROOT);
        if ("MOOSHROOM".equals(n)) return "MUSHROOM_COW";
        if ("ZOMBIFIED_PIGLIN".equals(n)) return "PIG_ZOMBIE";
        if ("SNOW_GOLEM".equals(n)) return "SNOWMAN";
        return null;
    }

    static boolean hasSpawnEgg(EntityType type) {
        if (type == null || type.name() == null) {
            return false;
        }
        org.bukkit.Material mat = org.bukkit.Material.matchMaterial(type.name() + "_SPAWN_EGG");
        if (mat != null) {
            return true;
        }
        String n = type.name().toUpperCase(Locale.ROOT);
        if ("MUSHROOM_COW".equals(n)) return org.bukkit.Material.matchMaterial("MOOSHROOM_SPAWN_EGG") != null;
        if ("MOOSHROOM".equals(n)) return org.bukkit.Material.matchMaterial("MOOSHROOM_SPAWN_EGG") != null;
        if ("PIG_ZOMBIE".equals(n)) return org.bukkit.Material.matchMaterial("ZOMBIFIED_PIGLIN_SPAWN_EGG") != null;
        if ("ZOMBIFIED_PIGLIN".equals(n)) return org.bukkit.Material.matchMaterial("ZOMBIFIED_PIGLIN_SPAWN_EGG") != null;
        if ("SNOWMAN".equals(n)) return org.bukkit.Material.matchMaterial("SNOW_GOLEM_SPAWN_EGG") != null;
        if ("SNOW_GOLEM".equals(n)) return org.bukkit.Material.matchMaterial("SNOW_GOLEM_SPAWN_EGG") != null;
        return false;
    }
}
