package de.deinname.arena;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.example.TimerPlugin;

import java.util.*;

public class ArenaManager implements Listener {

    private final Plugin plugin;
    private final ArenaWorldManager worldManager;
    private final LotteryData data;

    private BukkitTask aggroTask;
    private RotatingLotteryTask currentLotteryTask;

    private final Set<UUID> playersInRoulette = new HashSet<>();
    private final Set<UUID> activePlayers = new HashSet<>();
    private final Map<World, Boolean> gameruleCache = new HashMap<>();

    private final Map<UUID, ItemStack[]> savedInventories = new HashMap<>();
    private final Map<UUID, Location> savedLocations = new HashMap<>();
    private final Map<UUID, Double> savedHealth = new HashMap<>();
    private final Map<UUID, Integer> savedFood = new HashMap<>();
    private final Map<UUID, Float> savedExp = new HashMap<>();
    private final Map<UUID, Integer> savedLevel = new HashMap<>();

    private final List<Entity> activeMobs = new ArrayList<>();
    private final Map<Entity, UUID> mobOwners = new HashMap<>();

    private World currentArenaWorld;

    private final int MIN_INTERVAL = 5 * 60; // 5 Minuten
    private final int MAX_INTERVAL = 10 * 60; // 10 Minuten

    private int nextArenaTriggerTime = -1;
    private boolean isArenaActive = false;

    private boolean isCleaningUp = false;

    public ArenaManager(Plugin plugin, ArenaWorldManager wm, LotteryData data) {
        this.plugin = plugin;
        this.worldManager = wm;
        this.data = data;

        loadSchedule();
        startSchedulerCheck();
    }

    public boolean isRouletteActive(Player p) { return playersInRoulette.contains(p.getUniqueId()); }
    public RotatingLotteryTask getCurrentLotteryTask() { return currentLotteryTask; }


    private void loadSchedule() {
        // -1 bedeutet: Noch nichts geplant
        this.nextArenaTriggerTime = plugin.getConfig().getInt("saved_arena_time", -1);
    }

    private void saveSchedule() {
        plugin.getConfig().set("saved_arena_time", this.nextArenaTriggerTime);
        plugin.saveConfig();
    }


    private void startSchedulerCheck() {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (isArenaActive) return;
                if (!TimerPlugin.getApi().isRunning()) return;

                int currentTime = TimerPlugin.getApi().getTime();

                if (nextArenaTriggerTime == -1) {
                    scheduleNextArena();
                    return;
                }

                if (currentTime >= nextArenaTriggerTime) {
                    List<Player> on = new ArrayList<>(Bukkit.getOnlinePlayers());
                    if (!on.isEmpty()) {
                        startPreMatchRoulette(on);
                    } else {
                        nextArenaTriggerTime = currentTime + 60;
                        saveSchedule();
                    }
                }
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }

    public void scheduleNextArena() {
        int currentTime = TimerPlugin.getApi().getTime();

        if (nextArenaTriggerTime != -1 && nextArenaTriggerTime > currentTime) {
            return;
        }

        int randomSeconds = MIN_INTERVAL + new Random().nextInt(MAX_INTERVAL - MIN_INTERVAL);
        this.nextArenaTriggerTime = currentTime + randomSeconds;
        this.isArenaActive = false;

        saveSchedule();

        plugin.getLogger().info("Nächste Arena geplant bei Timer: " + nextArenaTriggerTime + " (in " + randomSeconds + "s)");
    }

    public void forceStartMatch() {
        List<Player> on = new ArrayList<>(Bukkit.getOnlinePlayers());
        if (!on.isEmpty()) {
            startPreMatchRoulette(on);
        }
    }

    private void startPreMatchRoulette(List<Player> players) {
        this.isArenaActive = true;
        Collections.shuffle(data.amounts);
        worldManager.prepareWorldAsync();

        for(Player p : players) {
            playersInRoulette.add(p.getUniqueId());
            World w = p.getWorld();
            if (!gameruleCache.containsKey(w)) {
                Boolean original = w.getGameRuleValue(GameRule.ANNOUNCE_ADVANCEMENTS);
                gameruleCache.put(w, original != null ? original : true);
                w.setGameRule(GameRule.ANNOUNCE_ADVANCEMENTS, false);
            }
            p.getLocation().getChunk().addPluginChunkTicket(plugin);
            savedInventories.put(p.getUniqueId(), p.getInventory().getContents());
            savedLocations.put(p.getUniqueId(), p.getLocation());
            savedHealth.put(p.getUniqueId(), p.getHealth());
            savedFood.put(p.getUniqueId(), p.getFoodLevel());
            savedExp.put(p.getUniqueId(), p.getExp());
            savedLevel.put(p.getUniqueId(), p.getLevel());
            p.getInventory().clear();
            p.playSound(p.getLocation(), Sound.BLOCK_END_PORTAL_SPAWN, 0.5f, 0.5f);
            p.setInvulnerable(true);
        }

        this.currentLotteryTask = new RotatingLotteryTask(plugin, players, data, this);
        this.currentLotteryTask.runTaskTimer(plugin, 0L, 1L);
    }

    public void startMatch(List<Player> players, Map<UUID, Map<Integer, ItemStack>> allResults) {
        this.currentLotteryTask = null;
        World activeArena = worldManager.loadArena();
        this.currentArenaWorld = activeArena;

        activeArena.setGameRule(GameRule.ANNOUNCE_ADVANCEMENTS, false);
        for (Map.Entry<World, Boolean> entry : gameruleCache.entrySet()) {
            entry.getKey().setGameRule(GameRule.ANNOUNCE_ADVANCEMENTS, entry.getValue());
        }
        gameruleCache.clear();

        Location playerSpawn = new Location(activeArena, 430.5, -51.0, 556.5, 90f, 0f);
        Location mobSpawn = new Location(activeArena, 378.5, -54.0, 590.5);

        preLoadChunks(playerSpawn);
        preLoadChunks(mobSpawn);

        activePlayers.clear();
        mobOwners.clear();

        for (Player p : players) {
            playersInRoulette.remove(p.getUniqueId());
            activePlayers.add(p.getUniqueId());
            p.getInventory().clear();
            p.setHealth(20);
            p.setFoodLevel(20);
            p.setExp(0);
            p.setLevel(0);
            p.setInvulnerable(false);
            for(PotionEffect pe : p.getActivePotionEffects()) p.removePotionEffect(pe.getType());
            p.getInventory().addItem(new ItemStack(Material.COOKED_BEEF, 64));
            giveKit(p, allResults.get(p.getUniqueId()));
            p.teleportAsync(playerSpawn);
        }

        activeMobs.clear();
        for (Player p : players) {
            spawnMobsForPlayer(mobSpawn, allResults.get(p.getUniqueId()), p.getUniqueId());
        }
        startAggroTask(players);
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent e) {
        if (currentArenaWorld == null) return;
        if (e.getFrom().getBlockX() == e.getTo().getBlockX() && e.getFrom().getBlockZ() == e.getTo().getBlockZ()) return;
        Player p = e.getPlayer();
        if (p.getWorld().equals(currentArenaWorld) && p.getGameMode() != GameMode.CREATIVE) {
            int targetX = e.getTo().getBlockX();
            boolean hitBarrier = false;
            for (int y = -64; y <= -40; y++) {
                if (currentArenaWorld.getBlockAt(targetX, y, e.getTo().getBlockZ()).getType() == Material.BARRIER) {
                    hitBarrier = true; break;
                }
            }
            if (hitBarrier) { e.setTo(e.getFrom()); p.playSound(p.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1f, 0.5f); }
        }
    }

    private void endMatch(List<Player> players) {
        if (aggroTask != null && !aggroTask.isCancelled()) {
            aggroTask.cancel();
            aggroTask = null;
        }

        for (Location loc : savedLocations.values()) {
            try { loc.getChunk().removePluginChunkTicket(plugin); } catch (Exception ignored) {}
        }

        for (Player p : players) {
            if (p.isDead()) p.spigot().respawn();
            p.getInventory().clear();
            if(savedLocations.containsKey(p.getUniqueId())) p.teleport(savedLocations.get(p.getUniqueId()));
            if(savedInventories.containsKey(p.getUniqueId())) p.getInventory().setContents(savedInventories.get(p.getUniqueId()));
            if(savedHealth.containsKey(p.getUniqueId())) p.setHealth(savedHealth.get(p.getUniqueId()));
            if(savedFood.containsKey(p.getUniqueId())) p.setFoodLevel(savedFood.get(p.getUniqueId()));
            if(savedExp.containsKey(p.getUniqueId())) p.setExp(savedExp.get(p.getUniqueId()));
            if(savedLevel.containsKey(p.getUniqueId())) p.setLevel(savedLevel.get(p.getUniqueId()));
            for(PotionEffect pe : p.getActivePotionEffects()) p.removePotionEffect(pe.getType());
        }

        for (Entity e : activeMobs) { if (e != null && e.isValid()) e.remove(); }
        activeMobs.clear();
        activePlayers.clear();
        mobOwners.clear();

        this.currentArenaWorld = null;
        worldManager.unloadAndReset();

        this.nextArenaTriggerTime = -1;
        scheduleNextArena();
    }

    private void spawnMobsForPlayer(Location loc, Map<Integer, ItemStack> res, UUID ownerId) {
        if(res == null) return;
        int amount = 1;
        ItemStack amountItem = res.get(0);

        if (amountItem != null && amountItem.hasItemMeta() && amountItem.getItemMeta().hasDisplayName()) {
            String displayName = org.bukkit.ChatColor.stripColor(amountItem.getItemMeta().getDisplayName());
            try {
                amount = Integer.parseInt(displayName.replaceAll("[^0-9]", ""));
            } catch (Exception e) {
                amount = 1;
            }
        }

        String mobName = res.get(1).getType().name().replace("_SPAWN_EGG", "");
        EntityType type;
        try { type = EntityType.valueOf(mobName); } catch (Exception e) { type = EntityType.ZOMBIE; }

        for (int i = 0; i < amount; i++) {
            Entity entity = loc.getWorld().spawnEntity(loc, type);
            entity.setGlowing(true);
            activeMobs.add(entity);
            mobOwners.put(entity, ownerId);
        }
    }

    private void preLoadChunks(Location loc) {
        World world = loc.getWorld();
        int cx = loc.getBlockX() >> 4; int cz = loc.getBlockZ() >> 4;
        for (int x = -2; x <= 2; x++) { for (int z = -2; z <= 2; z++) { world.getChunkAt(cx + x, cz + z).load(true); } }
    }

    private void giveKit(Player p, Map<Integer, ItemStack> res) {
        if (res == null) return;

        ItemStack armor = res.get(2);
        if (armor != null && armor.getType() != Material.BARRIER) {
            if (armor.getType() == Material.TURTLE_HELMET) {
                p.getInventory().setHelmet(armor);
            } else {
                String mat = armor.getType().name().split("_")[0];
                boolean isNetherite = mat.equals("NETHERITE");
                try {
                    ItemStack helmet = new ItemStack(Material.getMaterial(mat + "_HELMET"));
                    ItemStack chest = armor;
                    ItemStack legs = new ItemStack(Material.getMaterial(mat + "_LEGGINGS"));
                    ItemStack boots = new ItemStack(Material.getMaterial(mat + "_BOOTS"));

                    if (isNetherite) {
                        helmet.addEnchantment(Enchantment.PROTECTION, 4);
                        chest.addEnchantment(Enchantment.PROTECTION, 4);
                        legs.addEnchantment(Enchantment.PROTECTION, 4);
                        boots.addEnchantment(Enchantment.PROTECTION, 4);
                    }

                    p.getInventory().setHelmet(helmet);
                    p.getInventory().setChestplate(chest);
                    p.getInventory().setLeggings(legs);
                    p.getInventory().setBoots(boots);
                } catch (Exception ignored) {
                }
            }
        }

        ItemStack weapon = res.get(3);
        if (weapon != null && weapon.getType() != Material.BARRIER) {
            p.getInventory().addItem(weapon);

            if (weapon.getType() == Material.BOW) {
                p.getInventory().addItem(new ItemStack(Material.ARROW, 64));
            }
            else if (weapon.getType() == Material.CROSSBOW) {
                ItemStack rocket = new ItemStack(Material.FIREWORK_ROCKET, 64);
                org.bukkit.inventory.meta.FireworkMeta fm = (org.bukkit.inventory.meta.FireworkMeta) rocket.getItemMeta();
                fm.setPower(1);
                fm.addEffect(org.bukkit.FireworkEffect.builder().withColor(org.bukkit.Color.RED).with(org.bukkit.FireworkEffect.Type.BALL).build());
                rocket.setItemMeta(fm);
                p.getInventory().addItem(rocket);
            }
            else if (weapon.getType() == Material.TNT) {
                p.getInventory().addItem(new ItemStack(Material.REDSTONE_TORCH, 64));
            }
            else if (weapon.getType().name().equals("MACE")) {
                Material windChargeMat = Material.getMaterial("WIND_CHARGE");
                if (windChargeMat != null) {
                    p.getInventory().addItem(new ItemStack(windChargeMat, 64));
                }
            }
        }

        ItemStack eff = res.get(4);
        if (eff != null && eff.getType() != Material.BARRIER) {
            if (eff.hasItemMeta() && eff.getItemMeta() instanceof org.bukkit.inventory.meta.PotionMeta) {
                org.bukkit.inventory.meta.PotionMeta pm = (org.bukkit.inventory.meta.PotionMeta) eff.getItemMeta();
                org.bukkit.potion.PotionType pt = pm.getBasePotionType();

                if (pt != null && !pt.getPotionEffects().isEmpty()) {
                    org.bukkit.potion.PotionEffectType pet = pt.getPotionEffects().get(0).getType();
                    if (pet != null) {
                        p.addPotionEffect(new org.bukkit.potion.PotionEffect(pet, 99999, 0));
                    }
                }
            }
        }
    }

    private void startAggroTask(List<Player> targets) {
        this.aggroTask = new BukkitRunnable() { public void run() {
            activeMobs.removeIf(e -> e == null || !e.isValid() || e.isDead());
            if (activeMobs.isEmpty()) { endMatch(targets); this.cancel(); return; }

            for (Entity e : activeMobs) {
                if (e instanceof Mob m) {
                    if (m.getType() == EntityType.ENDERMAN || m.getType() == EntityType.WARDEN) {
                        continue;
                    }

                    UUID ownerId = mobOwners.get(e);
                    if (ownerId != null) {
                        Player owner = Bukkit.getPlayer(ownerId);
                        if (owner != null && !owner.isDead() && activePlayers.contains(ownerId)) {
                            m.setTarget(owner);
                        } else {
                            if (m.getTarget() != null && m.getTarget().getUniqueId().equals(ownerId)) m.setTarget(null);
                        }
                    }
                }
            }
        }}.runTaskTimer(plugin, 20L, 20L);
    }

    @EventHandler
    public void onDeath(EntityDeathEvent e) {
        if (activeMobs.contains(e.getEntity())) {
            activeMobs.remove(e.getEntity());
            mobOwners.remove(e.getEntity());
            e.getDrops().clear();
            return;
        }
        if (e.getEntity() instanceof Player victim && activePlayers.contains(victim.getUniqueId())) {
            if (isCleaningUp) return;
            isCleaningUp = true;
            for (UUID uuid : activePlayers) {
                Player other = Bukkit.getPlayer(uuid);
                if (other != null && !other.equals(victim) && !other.isDead()) other.setHealth(0);
            }
            new BukkitRunnable() { @Override public void run() {
                List<Player> participants = new ArrayList<>();
                for(UUID uuid : activePlayers) { Player p = Bukkit.getPlayer(uuid); if(p != null) participants.add(p); }
                endMatch(participants);
                isCleaningUp = false;
            }}.runTaskLater(plugin, 60L);
        }
    }
}