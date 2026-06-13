package de.deinname.arena;

import org.bukkit.GameMode;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;

public class ArenaProtectionListener implements Listener {
    private final String worldName;
    public ArenaProtectionListener(String name) { this.worldName = name; }
    private boolean isArena(World w) { return w != null && w.getName().equals(worldName); }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        if (isArena(e.getBlock().getWorld()) && e.getPlayer().getGameMode() != GameMode.CREATIVE) e.setCancelled(true);
    }
    @EventHandler
    public void onExplode(EntityExplodeEvent e) {
        if (isArena(e.getLocation().getWorld())) e.blockList().clear();
    }
    @EventHandler
    public void onBlockExplode(BlockExplodeEvent e) {
        if (isArena(e.getBlock().getWorld())) e.blockList().clear();
    }
    @EventHandler
    public void onChange(EntityChangeBlockEvent e) {
        if (isArena(e.getBlock().getWorld())) e.setCancelled(true);
    }
    @EventHandler
    public void onBurn(BlockBurnEvent e) {
        if (isArena(e.getBlock().getWorld())) e.setCancelled(true);
    }
    @EventHandler
    public void onIgnite(BlockIgniteEvent e) {
        if (isArena(e.getBlock().getWorld()) && e.getCause() != BlockIgniteEvent.IgniteCause.FLINT_AND_STEEL) e.setCancelled(true);
    }
}