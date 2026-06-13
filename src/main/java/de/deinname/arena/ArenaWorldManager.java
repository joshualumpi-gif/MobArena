package de.deinname.arena;

import org.bukkit.Bukkit;
import org.bukkit.Difficulty;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;

public class ArenaWorldManager {
    private final String templateName = "arena_template";
    private final String activeName = "arena_active_round";
    private final Plugin plugin;

    public ArenaWorldManager(Plugin plugin) { this.plugin = plugin; }
    public String getActiveWorldName() { return activeName; }

    public void prepareWorldAsync() {
        unloadAndReset();
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            File source = new File(Bukkit.getWorldContainer(), templateName);
            File target = new File(Bukkit.getWorldContainer(), activeName);
            copyFileStructure(source, target);
        });
    }

    public World loadArena() {
        World w = Bukkit.createWorld(new WorldCreator(activeName));
        if (w != null) {
            w.setGameRule(org.bukkit.GameRule.DO_MOB_LOOT, false);
            w.setGameRule(org.bukkit.GameRule.DO_DAYLIGHT_CYCLE, false); // Zeit stoppen
            w.setGameRule(org.bukkit.GameRule.KEEP_INVENTORY, true);
            w.setGameRule(org.bukkit.GameRule.DO_MOB_SPAWNING, false);

            w.setTime(18000);

            w.setDifficulty(Difficulty.HARD);
            w.setAutoSave(false);
        }
        return w;
    }

    public void unloadAndReset() {
        World world = Bukkit.getWorld(activeName);
        if (world != null) {
            for (Player p : world.getPlayers()) {
                p.teleport(Bukkit.getWorlds().get(0).getSpawnLocation());
            }
            Bukkit.unloadWorld(world, false);
        }
        deleteDirectory(new File(Bukkit.getWorldContainer(), activeName));
    }

    private void copyFileStructure(File source, File target) {
        try {
            if (source.isDirectory()) {
                if (!target.exists()) target.mkdirs();
                for (String file : source.list()) {
                    if(file.equals("uid.dat")) continue;
                    copyFileStructure(new File(source, file), new File(target, file));
                }
            } else {
                Files.copy(source.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void deleteDirectory(File file) {
        if (!file.exists()) return;
        try (var stream = Files.walk(file.toPath())) {
            stream.sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
        } catch (IOException e) { e.printStackTrace(); }
    }
}