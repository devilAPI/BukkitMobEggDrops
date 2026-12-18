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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;

public class ChancesCommand implements CommandExecutor {

    private final MobEggDrops plugin;

    ChancesCommand(MobEggDrops plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Bukkit.getScheduler().runTaskAsynchronously(this.plugin, () -> {
            sender.sendMessage(ChatColor.DARK_GREEN + "Chances of mobs dropping their egg equivalent:");

            List<String> lines = new ArrayList<String>();
            for (EntityType type : EntityType.values()) {
                if (type == null || type.name() == null) {
                    continue;
                }
                String key = this.plugin.resolveConfigKey(type);
                if (key != null && MobEggDrops.hasSpawnEgg(type)) {
                    lines.add(ChatColor.GRAY + type.name() + ": " + ChatColor.GREEN + this.plugin.getChance(key) + "%");
                }
            }

            double defaultChance = this.plugin.getConfig().getDouble("default-chance", 1.0);
            lines.add(ChatColor.DARK_GRAY + "default-chance (future/new mobs): " + ChatColor.GREEN + defaultChance + "%");

            Collections.sort(lines);
            for (String line : lines) {
                sender.sendMessage(line);
            }
        });

        return true;
    }

}
