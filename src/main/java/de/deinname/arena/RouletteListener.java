package de.deinname.arena;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public class RouletteListener implements Listener {

    private final ArenaManager arenaManager;

    public RouletteListener(ArenaManager arenaManager) {
        this.arenaManager = arenaManager;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return;

        if (arenaManager.isRouletteActive(p)) {
            e.setCancelled(true);

            if (e.getCurrentItem() != null && e.getCurrentItem().getType() == Material.ARROW) {
                RotatingLotteryTask task = arenaManager.getCurrentLotteryTask();
                if (task != null) {
                    task.nextPage(p);
                }
            }
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getWhoClicked() instanceof Player p) {
            if (arenaManager.isRouletteActive(p)) {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (e.getPlayer() instanceof Player player) {
            if (arenaManager.isRouletteActive(player)) {
                player.getServer().getScheduler().runTaskLater(
                        org.bukkit.plugin.java.JavaPlugin.getProvidingPlugin(Main.class),
                        () -> {
                            if (arenaManager.isRouletteActive(player)) {
                                player.openInventory(e.getInventory());
                            }
                        },
                        1L
                );
            }
        }
    }
}