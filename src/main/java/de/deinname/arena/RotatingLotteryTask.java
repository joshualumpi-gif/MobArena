package de.deinname.arena;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class RotatingLotteryTask extends BukkitRunnable {

    private final Plugin plugin;
    private final List<Player> participants;
    private final Inventory gui;
    private final LotteryData data;
    private final ArenaManager arenaManager;

    private int currentRowIndex = 0;
    private int activePlayerIndex = 0;
    private int currentTick = 0, nextUpdateTick = 0, currentSpeed = 2, spinsDone = 0;
    private int targetSpins = 20;

    private final Map<UUID, Map<Integer, ItemStack>> allResults = new HashMap<>();
    private final Map<UUID, Integer> playerPageMap = new HashMap<>();
    private final int[] listIndices = new int[5];

    public RotatingLotteryTask(Plugin plugin, List<Player> participants, LotteryData data, ArenaManager arenaManager) {
        this.plugin = plugin;
        this.participants = new ArrayList<>(participants);
        this.data = data;
        this.arenaManager = arenaManager;

        this.participants.sort(Comparator.comparing(Player::getName));
        setNewTargetSpins();
        for(int i=0; i<5; i++) listIndices[i] = new Random().nextInt(100);

        this.gui = Bukkit.createInventory(null, 54, Component.text(" "));

        setupGUI();
        prefillRows();

        for (Player p : this.participants) {
            allResults.put(p.getUniqueId(), new HashMap<>());
            playerPageMap.put(p.getUniqueId(), 0);
        }

        for (Player p : this.participants) {
            p.openInventory(gui);
            updatePlayerInventoryView(p);
        }
    }

    private void setNewTargetSpins() {
        this.targetSpins = 20 + new Random().nextInt(11);
    }

    public void nextPage(Player p) {
        int currentPage = playerPageMap.getOrDefault(p.getUniqueId(), 0);
        playerPageMap.put(p.getUniqueId(), currentPage + 1);
        p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 1f, 2f);
        updatePlayerInventoryView(p);
    }

    private void updatePlayerInventoryView(Player viewer) {
        Inventory inv = viewer.getInventory();
        int playersPerPage = 3;
        int totalPages = (int) Math.ceil((double) participants.size() / playersPerPage);
        if (totalPages == 0) totalPages = 1;

        int page = playerPageMap.getOrDefault(viewer.getUniqueId(), 0);
        if (page >= totalPages) {
            page = 0;
            playerPageMap.put(viewer.getUniqueId(), 0);
        }

        int startIndex = page * playersPerPage;
        int endIndex = Math.min(startIndex + playersPerPage, participants.size());

        fillGray(inv, 9, 35);

        for (int i = startIndex; i < endIndex; i++) {
            Player target = participants.get(i);
            int rowOnPage = i - startIndex;
            int rowStartSlot = 9 + (rowOnPage * 9);

            inv.setItem(rowStartSlot, getPlayerHead(target));

            Map<Integer, ItemStack> loot = allResults.get(target.getUniqueId());
            if (loot != null) {
                for (int col = 0; col < 5; col++) {
                    inv.setItem(rowStartSlot + 1 + col, loot.getOrDefault(col, getPlaceholder()));
                }
            }
        }

        if (totalPages > 1) {
            ItemStack arrow = new ItemStack(Material.ARROW);
            ItemMeta meta = arrow.getItemMeta();
            meta.displayName(Component.text("§eNächste Seite (" + (page + 1) + "/" + totalPages + ")"));
            arrow.setItemMeta(meta);
            inv.setItem(35, arrow);
        } else {
            if (inv.getItem(35) == null || inv.getItem(35).getType() == Material.AIR) {
                ItemStack gray = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
                ItemMeta m = gray.getItemMeta();
                m.displayName(Component.text(" "));
                gray.setItemMeta(m);
                inv.setItem(35, gray);
            }
        }
    }

    private ItemStack getPlayerHead(Player p) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        meta.setOwningPlayer(p);
        meta.displayName(Component.text("§7" + p.getName()));
        head.setItemMeta(meta);
        return head;
    }

    private ItemStack getPlaceholder() {
        ItemStack barrier = new ItemStack(Material.BARRIER);
        ItemMeta bm = barrier.getItemMeta();
        bm.displayName(Component.text("§7..."));
        barrier.setItemMeta(bm);
        return barrier;
    }

    private void fillGray(Inventory inv, int start, int end) {
        ItemStack gray = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta m = gray.getItemMeta();
        m.displayName(Component.text(" "));
        gray.setItemMeta(m);
        for(int i=start; i<=end; i++) {
            inv.setItem(i, gray);
        }
    }

    private void setupGUI() {
        ItemStack black = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemStack lime = new ItemStack(Material.LIME_STAINED_GLASS_PANE);
        for (int i = 0; i < 9; i++) gui.setItem(i, black);
        gui.setItem(4, lime);
    }

    private void prefillRows() {
        for (int row = 0; row < 5; row++) {
            List<?> list = getListForRow(row);
            int start = (row + 1) * 9;
            for (int i = 0; i < 9; i++) {
                ItemStack item = getNextItemInSequence(row, list);
                gui.setItem(start + i, item);
            }
        }
    }

    @Override
    public void run() {
        if (participants.isEmpty()) { this.cancel(); return; }
        currentTick++;

        if (currentTick >= nextUpdateTick) {
            rotateRowLeft(currentRowIndex);
            for (Player p : participants) {
                if (p.isOnline()) p.playSound(p.getLocation(), Sound.UI_BUTTON_CLICK, 0.4f, 1.0f);
            }
            spinsDone++;
            if (spinsDone > targetSpins - 10) currentSpeed += 2;
            nextUpdateTick = currentTick + currentSpeed;
            if (spinsDone >= targetSpins) lockPrize();
        }
    }

    private void rotateRowLeft(int row) {
        int start = (row + 1) * 9;
        List<?> list = getListForRow(row);
        ItemStack newItem = getNextItemInSequence(row, list);
        for (int i = 0; i < 8; i++) {
            gui.setItem(start + i, gui.getItem(start + i + 1));
        }
        gui.setItem(start + 8, newItem);
    }

    private ItemStack getNextItemInSequence(int row, List<?> list) {
        if (list.isEmpty()) return new ItemStack(Material.BARRIER);
        int index = listIndices[row] % list.size();
        Object obj = list.get(index);
        listIndices[row]++;
        if (obj instanceof EntityType et) {
            Material mat = Material.getMaterial(et.name() + "_SPAWN_EGG");
            return new ItemStack(mat != null ? mat : Material.GHAST_SPAWN_EGG);
        }
        return (ItemStack) obj;
    }

    private void lockPrize() {
        if (participants.isEmpty()) return;
        Player currentPlayer = participants.get(activePlayerIndex);
        ItemStack winner = gui.getItem(((currentRowIndex + 1) * 9) + 4);
        allResults.get(currentPlayer.getUniqueId()).put(currentRowIndex, winner);
        currentPlayer.playSound(currentPlayer.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 2f);
        for (Player p : participants) updatePlayerInventoryView(p);

        spinsDone = 0;
        currentSpeed = 2;
        nextUpdateTick = currentTick + 15;
        setNewTargetSpins();

        activePlayerIndex++;
        if (activePlayerIndex >= participants.size()) {
            activePlayerIndex = 0;
            currentRowIndex++;
            if (currentRowIndex > 4) {
                this.cancel();
                for (Player p : participants) p.closeInventory();
                arenaManager.startMatch(participants, allResults);
            }
        }
    }

    private List<?> getListForRow(int r) {
        return switch (r) {
            case 0 -> data.amounts;
            case 1 -> data.mobs;
            case 2 -> data.armors;
            case 3 -> data.weapons;
            case 4 -> data.effects;
            default -> Collections.emptyList();
        };
    }
}