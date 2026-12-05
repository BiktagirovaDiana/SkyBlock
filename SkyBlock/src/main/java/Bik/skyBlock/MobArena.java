package Bik.skyBlock;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.*;

public class MobArena
{
    World _world;
    JavaPlugin _plugin;

    List<Location> spawnPoints = new ArrayList<>();
    Map<EntityType, Integer> Mobs = new HashMap<>();

    private final Random random = new Random();

    MobArena(String worldName, String regionName, JavaPlugin plugin, int Number)
    {
        _plugin = plugin;
        _world = Bukkit.getWorld(worldName);
        Mobs = GetMobs(Number);
    }

    public void StartMobArena(CommandSender sender)
    {
        if (sender instanceof Player player)
        {
            if (spawnPoints.isEmpty())
            {
                player.sendMessage("Нет точек спавна для мобов");
                return;
            }

            for (int i = 0; i < 10; i++)
            {
                SpawnRandomMob();
            }
        }
    }
    public void SetSpawnMob(CommandSender sender)
    {
        if (sender instanceof Player player)
        {
            spawnPoints.add(player.getLocation());
        }
    }
    public void DeleteSpawnMob(CommandSender sender,int NumberSpawn)
    {
        if (sender instanceof Player player)
        {
            if(spawnPoints.isEmpty())
            {
                player.sendMessage("Никаких точек спавна нет");
                return;
            }
            if (NumberSpawn < 1 || NumberSpawn > spawnPoints.size())
            {
                player.sendMessage("Такой точки спавна не существует");
                return;
            }

            spawnPoints.remove(NumberSpawn - 1);
            player.sendMessage("Точка спавна №" + NumberSpawn + " удалена");
        }
    }
    public void ListSpawnsMob(CommandSender sender)
    {
        if (sender instanceof Player player)
        {
            if(spawnPoints.isEmpty())
            {
                player.sendMessage("Точек спавна еще нет");
                return;
            }
            for (int i = 0; i <  spawnPoints.size(); i++)
            {
                Location point = spawnPoints.get(i);

                player.sendMessage((i + 1) + ". X: " + point.getBlockX() + " Y: " + point.getBlockY() + " Z: " + point.getBlockZ());
            }
        }
    }

    public Map<EntityType, Integer> GetMobs(int Number)
    {
        File file = new File(_plugin.getDataFolder(), "mobarena.yml");
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);

        ConfigurationSection section = config.getConfigurationSection("Level" + Number);

        Map<EntityType, Integer> mobs = new HashMap<>();

        if (section != null)
        {
            for (String key : section.getKeys(false))
            {
                try
                {
                    EntityType type = EntityType.valueOf(key.toUpperCase(Locale.ROOT));

                    int weight = section.getInt(key);

                    if (type.isAlive() && type.isSpawnable() && weight > 0)
                    {
                        mobs.put(type, weight);
                    }
                }
                catch (IllegalArgumentException e)
                {
                    _plugin.getLogger().warning("Неизвестный моб: " + key);
                }
            }
        }
        return mobs;
    }

    public EntityType GetRandomMob()
    {
        int totalWeight = 0;
        for (int weight : Mobs.values())
        {
            totalWeight += weight;
        }
        if (totalWeight <= 0)  return null;
        int chance = random.nextInt(totalWeight);

        for (Map.Entry<EntityType, Integer> entry : Mobs.entrySet())
        {
            chance -= entry.getValue();
            if (chance < 0)
            {
                return entry.getKey();
            }
        }
        return null;
    }

    public void SpawnRandomMob()
    {
        if (spawnPoints.isEmpty() || Mobs.isEmpty() || _world == null)  return;

        Location point = spawnPoints.get(random.nextInt(spawnPoints.size()));
        EntityType type = GetRandomMob();
        if (type != null && _world.equals(point.getWorld()))
        {
            _world.spawnEntity(point, type);
            //_world.spawnEntity(point, EntityType.);
        }
    }
}

