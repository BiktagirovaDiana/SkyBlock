package Bik.skyBlock;


import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.Bukkit;
import com.sk89q.worldedit.bukkit.BukkitAdapter;

import java.io.File;
import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Display;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Transformation;

public class Mine
{

    private World world;
    private RegionManager manager;
    private ProtectedRegion mine;

    private BlockVector3 min;
    private BlockVector3 max;

    private final Random random = new Random();
    private TextDisplay textDisplay;

    private int UpdateTimer = 180;
    private int CurrentTime = UpdateTimer;

    private BukkitTask timer;

    private Location LocationSpawn;

    private JavaPlugin _plugin;

    public Mine(String worldName, String regionName, JavaPlugin plugin, int Number)
    {
        _plugin = plugin;
        world = Bukkit.getWorld(worldName);


        if (world == null)
        {
            throw new IllegalStateException("Мир не найден: " + worldName);
        }

        manager = WorldGuard.getInstance().getPlatform().getRegionContainer().get(BukkitAdapter.adapt(world));

        if (manager == null)
        {
            throw new IllegalStateException("Менеджер регионов не найден");
        }

        mine = manager.getRegion(regionName);

        if (mine == null)
        {
            throw new IllegalStateException("Регион не найден: " + regionName);
        }
        min = mine.getMinimumPoint();
        max = mine.getMaximumPoint();
        double x = (min.x() + max.x() + 1) / 2.0;
        double y = max.y() + 3.0;
        double z = (min.z() + max.z() + 1) / 2.0;

        LocationSpawn = new Location(world, x, y, z);


        CreateText(Number);
    }
    public void MineDisable()
    {
        if (textDisplay != null)
        {
            textDisplay.remove();
            textDisplay = null;
        }
    }
    public void CreateText(int Number)
    {
        //Остановка предыдущего таймера
        if (timer != null) timer.cancel();

        //Удаление предыдущего текста
        if (textDisplay != null)
            textDisplay.remove();

        LocationSpawn.getChunk().addPluginChunkTicket(_plugin);
        textDisplay = world.spawn(LocationSpawn, TextDisplay.class);

        textDisplay.text(Component.text("Автошахта\nДо обновления: " + CurrentTime));

        textDisplay.setBillboard(Display.Billboard.CENTER);
        textDisplay.setShadowed(true);
        textDisplay.setPersistent(false);
        textDisplay.setSeeThrough(true);
        textDisplay.setViewRange(2.0f);

        //Масштаб текста
        Transformation transform = textDisplay.getTransformation();
        transform.getScale().set(3.0f, 3.0f, 3.0f);
        textDisplay.setTransformation(transform);

        CurrentTime = UpdateTimer;
        UpdateText();
        StartTimer(Number);

    }
    public void StartTimer(int Number)
    {
        StopTimer();
        if (timer != null)
            return;

        timer = Bukkit.getScheduler().runTaskTimer(_plugin, () ->
        {
            CurrentTime--;

            if (CurrentTime <= 0)
            {
                FillMine(Number);
                CurrentTime = UpdateTimer;
            }

            UpdateText();

        }, 20L, 20L);
    }
    public void UpdateText()
    {
        if (textDisplay == null || !textDisplay.isValid())
        {
            Bukkit.getLogger().warning("TextDisplay нету!");
            return;
        }
        textDisplay.text(Component.text("Автошахта\nДо обновления: " + CurrentTime));
    }

    public Map<Material, Integer> GetBlocks(int mineNumber)
    {
        File file = new File(_plugin.getDataFolder(), "mines.yml");
        Map<Material, Integer> blocks = new EnumMap<>(Material.class);
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = config.getConfigurationSection("Level" + mineNumber);

        if (section != null)
        {
            for (String key : section.getKeys(false))
            {
                Material material = Material.matchMaterial(key);

                if (material != null)
                {
                    blocks.put(material, section.getInt(key));
                }
            }
        }

        return blocks;
    }
    public void FillMine(int Number)
    {
        Map<Material, Integer> blocks = GetBlocks(Number);
        TeleportPlayers();
        for (int x = min.x(); x <= max.x(); x++) {
            for (int y = min.y(); y <= max.y(); y++) {
                for (int z = min.z(); z <= max.z(); z++)
                {
                    world.getBlockAt(x, y, z).setType(GetRandomBlock(blocks), false);
                }
            }
        }
    }

    public Material GetRandomBlock(Map<Material, Integer> blocks)
    {
        int totalWeight = 0;

        for (int weight : blocks.values())
            totalWeight += weight;

        if (totalWeight <= 0)
            throw new IllegalArgumentException("Invalid weights");

        int value = random.nextInt(totalWeight);

        for (var entry : blocks.entrySet())
        {
            value -= entry.getValue();

            if (value < 0)
                return entry.getKey();
        }

        return Material.STONE;
    }
    public void StopTimer()
    {
        if (timer != null)
        {
            timer.cancel();
            timer = null;
        }
    }

    public void TeleportPlayers()
    {
        for (Player player : world.getPlayers())
        {
            Location loc = player.getLocation();

            BlockVector3 position = BlockVector3.at(
                    loc.getBlockX(),
                    loc.getBlockY(),
                    loc.getBlockZ()
            );

            if (mine.contains(position))
            {
                player.teleport(LocationSpawn);
            }
        }
    }
    public Location GetLocationSpawn()
    {
        return LocationSpawn;
    }

}
