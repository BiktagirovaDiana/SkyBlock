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

import java.util.Random;

import org.bukkit.Location;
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

    public Mine(String worldName, String regionName, JavaPlugin plugin, int Number)
    {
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



        CreateText(plugin, Number);
    }
    public void MineDisable()
    {
        if (textDisplay != null)
        {
            textDisplay.remove();
            textDisplay = null;
        }
    }
    public void CreateText(JavaPlugin plugin, int Number)
    {
        //Остановка предыдущего таймера
        if (timer != null) timer.cancel();

        //Удаление предыдущего текста
        if (textDisplay != null)
            textDisplay.remove();



        LocationSpawn.getChunk().addPluginChunkTicket(plugin);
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
        StartTimer(plugin, Number);

    }
    public void StartTimer(JavaPlugin plugin, int Number)
    {
        StopTimer();
        if (timer != null)
            return;

        timer = Bukkit.getScheduler().runTaskTimer(plugin, () ->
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
    public void FillMine(int Number)
    {
        TeleportPlayers();
        for (int x = min.x(); x <= max.x(); x++) {
            for (int y = min.y(); y <= max.y(); y++) {
                for (int z = min.z(); z <= max.z(); z++)
                {
                    world.getBlockAt(x, y, z).setType(getRandomBlock(Number), false);
                }
            }
        }
    }

    public Material getRandomBlock(int Number)
    {
        if(Number == 1)
        {

            int chance = random.nextInt(100);

            if (chance < 15)
                return Material.STONE;
            if (chance < 30)
                return Material.DIRT;
            if (chance < 40)
                return Material.GRANITE;
            if (chance < 50)
                return Material.ANDESITE;
            if (chance < 60)
                return Material.DIORITE;
            if (chance < 70)
                return Material.SAND;
            if (chance < 80)
                return Material.OAK_LOG;
            if (chance < 90)
                return Material.GRAVEL;
            if (chance < 100)
                return Material.COAL_ORE;
            if (chance < 101)
                return Material.IRON_ORE;
        }
        if(Number == 2)
        {
            int chance = random.nextInt(100);
            if (chance < 65)
                return Material.DEEPSLATE;
            if (chance < 75)
                return Material.TUFF;
            if (chance < 80)
                return Material.DEEPSLATE_COAL_ORE;
            if (chance < 85)
                return Material.DEEPSLATE_IRON_ORE;
            if (chance < 90)
                return Material.DEEPSLATE_REDSTONE_ORE;
            if (chance < 95)
                return Material.DEEPSLATE_LAPIS_ORE;
            if (chance < 98)
                return Material.DEEPSLATE_GOLD_ORE;
            if (chance < 99)
                return Material.DEEPSLATE_DIAMOND_ORE;
            if (chance < 100)
                return Material.OBSIDIAN;
            if (chance < 101)
                return Material.BONE_BLOCK;
        }

        if(Number == 3)
        {
            int chance = random.nextInt(100);

            if(chance < 40)
                return Material.NETHERRACK;
            if(chance < 50)
                return Material.MAGMA_BLOCK;
            if(chance < 60)
                return Material.SOUL_SOIL;
            if(chance < 70)
                return Material.SOUL_SAND;
            if(chance < 75)
                return Material.CRIMSON_NYLIUM;
            if(chance < 80)
                return Material.WARPED_NYLIUM;
            if(chance < 90)
                return Material.GLOWSTONE;
            if(chance < 95)
                return Material.NETHER_GOLD_ORE;
            if(chance < 100)
                return Material.NETHER_QUARTZ_ORE;
            if (chance < 101)
                return Material.ANCIENT_DEBRIS;
        }


        return Material.STONE;

    };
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
