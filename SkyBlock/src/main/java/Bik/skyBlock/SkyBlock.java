package Bik.skyBlock;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import com.sk89q.worldguard.WorldGuard;

import java.util.Locale;

import java.util.List;


public final class SkyBlock extends JavaPlugin
{

    private IslandManager islandManager;

    Mine mine1;
    Mine mine2;
    Mine mine3;
    private Trader trader;

    @Override
    public void onEnable()
    {
        //spawn = new Spawn();
        WorldGuard worldGuard = WorldGuard.getInstance();
        getLogger().info("WorldGuard подключён!");
        mine1 = new Mine("skyblocklobby", "skyblockmine1", this, 1);
        mine2 = new Mine("skyblocklobby", "skyblockmine2", this, 2);
        mine3 = new Mine("skyblocklobby", "skyblockmine3", this, 3);

        mine1.CreateText(this,1);
        mine2.CreateText(this,2);
        mine3.CreateText(this,3);

        getServer().getPluginManager().registerEvents(new PortalNether(this, mine3.GetLocationSpawn()), this);

        islandManager = new IslandManager(this);
        getCommand("iscreate").setExecutor((sender, command, label, args) ->
                {
                    if (sender instanceof Player player)
                    {
                        islandManager.CreateIsland(player);
                    }
                    return true;
                }
        );
        trader = new Trader(this);

        getCommand("spawnTrader").setExecutor((sender, command, label, args) ->
        {
            String type = args[0].toLowerCase(Locale.ROOT);

            if (sender instanceof Player player)
            {
                if (!trader.HasTrader(type))
                {
                    player.sendMessage("Торговец не найден: " + type);
                    return true;
                }
                trader.CreateTrader(player.getLocation(), type);

                return true;
            }
            return true;
        });
        getCommand("spawnTrader").setTabCompleter((sender, command, alias, args) ->
                {
                    if (!sender.hasPermission("skyblock.spawntrader")) return List.of();

                    if (args.length == 1)
                    {
                        return trader.GetTraderTypes()
                                .stream()
                                .filter(type -> type.toLowerCase(Locale.ROOT)
                                        .startsWith(args[0].toLowerCase(Locale.ROOT)))
                                .toList();
                    }

                    return List.of();
                }
        );
    }

    @Override
    public void onDisable()
    {
        if (mine1 != null) mine1.MineDisable();
        if (mine2 != null) mine2.MineDisable();
        if (mine3 != null) mine3.MineDisable();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args)
    {
        if (command.getName().equalsIgnoreCase("fillmine1"))
        {
            mine1.FillMine(1);
            sender.sendMessage("Шахта 1 заполнена!");

            return true;
        }
        if (command.getName().equalsIgnoreCase("fillmine2"))
        {
            mine2.FillMine(2);
            sender.sendMessage("Шахта 2 заполнена!");

            return true;
        }
        if (command.getName().equalsIgnoreCase("fillmine3"))
        {
            mine3.FillMine(3);
            sender.sendMessage("Шахта 3 заполнена!");

            return true;
        }
        if (command.getName().equalsIgnoreCase("startmine"))
        {
            mine1.StartTimer(this, 1);
            mine2.StartTimer(this, 2);
            mine3.StartTimer(this, 3);
            sender.sendMessage("Шахты запущены");
            return true;
        }
        if (command.getName().equalsIgnoreCase("stopmine"))
        {
            mine1.StopTimer();
            mine2.StopTimer();
            mine3.StopTimer();
            sender.sendMessage("Шахты остановлены");
            return true;
        }
        if(command.getName().equalsIgnoreCase("spawnmason"))
        {
            if (sender instanceof Player player)
            {
                Trader trader = new Trader(this);
                trader.CreateTrader(player.getLocation(), "mason");
                return true;
            }
        }
        if(command.getName().equalsIgnoreCase("spawnfarmer"))
        {
            if (sender instanceof Player player)
            {
                Trader trader = new Trader(this);
                trader.CreateTrader(player.getLocation(), "farmer");
                return true;
            }
        }
        if(command.getName().equalsIgnoreCase("istp"))
        {
            if (sender instanceof Player player)
            {
                islandManager.TeleportIsland(player);
            }
        }
        if(command.getName().equalsIgnoreCase("isdelete"))
        {
            if (sender instanceof Player player)
            {
                //spawn.TeleportSpawn(player);
                islandManager.DeleteIsland(player);
            }
        }
        if (command.getName().equalsIgnoreCase("spawn"))
        {
            if (sender instanceof Player player)
            {
                World world = Bukkit.getWorld("skyblocklobby");

                if (world == null)
                {
                    player.sendMessage("Мир лобби не найден!");
                    return true;
                }

                player.teleport(world.getSpawnLocation());
            }

            return true;
        }
        if (command.getName().equalsIgnoreCase("setspawn"))
        {
            if (sender instanceof Player player)
            {
                World world = Bukkit.getWorld("skyblocklobby");

                if (world == null || !player.getWorld().equals(world))
                {
                    player.sendMessage("Вы должны находиться в лобби!");
                    return true;
                }

                if (world.setSpawnLocation(player.getLocation()))
                {
                    player.sendMessage("Точка спавна установлена!");
                }
                else
                {
                    player.sendMessage("Не удалось установить спавн!");
                }
            }

            return true;
        }

        return false;
    }
}
