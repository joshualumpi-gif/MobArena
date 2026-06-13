package de.deinname.arena;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import org.example.events.TimerFinishEvent;
import org.example.events.TimerStartEvent;

public class Main extends JavaPlugin implements CommandExecutor, Listener {

    private ArenaManager arenaManager;
    private ArenaWorldManager worldManager;
    private LotteryData lotteryData;
    private RouletteListener rouletteListener;

    @Override
    public void onEnable() {
        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }
        getConfig().options().copyDefaults(true);
        saveConfig();

        this.worldManager = new ArenaWorldManager(this);
        this.lotteryData = new LotteryData();
        this.arenaManager = new ArenaManager(this, worldManager, lotteryData);
        this.rouletteListener = new RouletteListener(arenaManager);

        getServer().getPluginManager().registerEvents(new ArenaProtectionListener(worldManager.getActiveWorldName()), this);
        getServer().getPluginManager().registerEvents(arenaManager, this);
        getServer().getPluginManager().registerEvents(rouletteListener, this);
        getServer().getPluginManager().registerEvents(this, this);

        getCommand("arena").setExecutor(this);
    }

    @EventHandler
    public void onTimerStart(TimerStartEvent e) {
        arenaManager.scheduleNextArena();
    }

    @EventHandler
    public void onTimerFinish(TimerFinishEvent e) {
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) return true;

        if (label.equalsIgnoreCase("arena") || label.equalsIgnoreCase("monsterarena")) {

            if (args.length > 0 && args[0].equalsIgnoreCase("help")) {
                player.sendMessage("§8§m--------------------------------");
                player.sendMessage("§6§lMob Arena Challenge - Help");
                player.sendMessage("");
                player.sendMessage("§eGoal:");
                player.sendMessage("§7Play Survival normally. Every 5-10 minutes,");
                player.sendMessage("§7an Arena Event will spawn you in a cage.");
                player.sendMessage("§7Fight the waves to survive and get loot back.");
                player.sendMessage("");
                player.sendMessage("§eCommands:");
                player.sendMessage("§b/arena help §7- Show this help");
                player.sendMessage("§b/arena force §7- Force start an arena event");
                player.sendMessage("§b/timer start §7- Start the global timer");
                player.sendMessage("§8§m--------------------------------");
                return true;
            }

            if (args.length > 0 && args[0].equalsIgnoreCase("force")) {
                arenaManager.forceStartMatch();
                player.sendMessage("§aArena forced.");
                return true;
            }

            arenaManager.forceStartMatch();
            return true;
        }
        return false;
    }
}