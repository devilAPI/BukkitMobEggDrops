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

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

public final class EntityDeathListener implements Listener {

    private final MobEggDrops plugin;

    EntityDeathListener(MobEggDrops plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if (this.plugin.getConfig().getBoolean("check-permission")) {
            if (event.getEntity().getKiller() == null || !event.getEntity().getKiller().hasPermission("mobeggdrops.drops")) {
                return;
            }
        }

        EntityType type = event.getEntityType();
        String key = this.plugin.resolveConfigKey(type);

        if (key == null) {
            return;
        }

        double chance = this.plugin.getChance(key);

        if (chance <= 0) {
            return;
        }

        if (chance < ThreadLocalRandom.current().nextDouble(0.0, 100.0)) {
            return;
        }

        Material eggMaterial = resolveSpawnEggMaterial(type);
        if (eggMaterial == null) {
            return;
        }

        ItemStack egg = new ItemStack(eggMaterial, 1);
        event.getDrops().add(egg);
    }

    private Material resolveSpawnEggMaterial(EntityType type) {
        // Direct match for modern names (e.g. ZOMBIE -> ZOMBIE_SPAWN_EGG)
        Material material = Material.matchMaterial(type.name() + "_SPAWN_EGG");
        if (material != null) {
            return material;
        }

        // Handle common legacy/entity naming differences.
        String name = type.name().toUpperCase(Locale.ROOT);
        switch (name) {
            case "MUSHROOM_COW":
                return Material.matchMaterial("MOOSHROOM_SPAWN_EGG");
            case "PIG_ZOMBIE":
                return Material.matchMaterial("ZOMBIFIED_PIGLIN_SPAWN_EGG");
            case "SNOWMAN":
                return Material.matchMaterial("SNOW_GOLEM_SPAWN_EGG");
            default:
                return null;
        }
    }

}
