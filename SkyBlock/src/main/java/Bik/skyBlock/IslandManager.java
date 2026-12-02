package Bik.skyBlock;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.*;
import com.sk89q.worldedit.session.ClipboardHolder;
import com.sk89q.worldedit.function.operation.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import com.sk89q.worldedit.regions.CuboidRegion;
import com.sk89q.worldedit.world.block.BlockTypes;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashSet;
import java.util.Set;

import java.util.List;

public class IslandManager
{

    private final JavaPlugin plugin;

    private final int distance = 250;
    private final int islandsPerRow = 100;
    private final int islandSize = 100;

    private final Set<String> deletingIslands = new HashSet<>();

    public IslandManager(JavaPlugin plugin)
    {
        this.plugin = plugin;
    }
    private int GetFreeIslandId()
    {
        List<Integer> freeIds =
                plugin.getConfig().getIntegerList("free-island-ids");

        int id;

        if (!freeIds.isEmpty())
        {
            id = freeIds.remove(0);

            plugin.getConfig().set("free-island-ids", freeIds);
        }
        else
        {
            id = plugin.getConfig().getInt("next-island-id", 1);

            plugin.getConfig().set("next-island-id", id + 1);
        }

        plugin.saveConfig();

        return id;
    }

    private void ReleaseIslandId(int id)
    {
        List<Integer> freeIds = plugin.getConfig().getIntegerList("free-island-ids");

        if (!freeIds.contains(id))
        {
            freeIds.add(id);
        }

        plugin.getConfig().set("free-island-ids", freeIds);
    }

    public void CreateIsland(Player player)
    {
        String playerName = player.getName();
        String path = "islands." + playerName.toLowerCase();

        if (plugin.getConfig().contains(path))
        {
            player.sendMessage("У вас уже есть остров!");
            return;
        }

        World world = Bukkit.getWorld("SkyBlockIslands");

        if (world == null)
        {
            player.sendMessage("Мир островов не найден!");
            return;
        }

        try
        {
            Clipboard clipboard = LoadSchematic();

            // Получаем и резервируем свободный ID
            int id = GetFreeIslandId();

            // Рассчитываем координаты острова
            int x = (id % islandsPerRow) * distance;
            int z = (id / islandsPerRow) * distance;
            int y = 100;

            // Вставляем остров в мир
            PasteIsland(world, clipboard, x, y, z);

            // Сохраняем информацию об острове
            plugin.getConfig().set(path + ".id", id);
            plugin.getConfig().set(path + ".owner", playerName);
            plugin.getConfig().set(path + ".world", world.getName());

            plugin.getConfig().set(path + ".x", x);
            plugin.getConfig().set(path + ".y", y);
            plugin.getConfig().set(path + ".z", z);

            plugin.saveConfig();

            // Телепортируем игрока
            Location spawn = new Location(world, x + 0.5, y, z + 0.5);

            if (player.teleport(spawn))
                player.sendMessage("Остров создан!");
            else
                player.sendMessage("Остров создан, но телепортация не удалась.");
        }
        catch (IOException e)
        {
            player.sendMessage("Ошибка чтения файла острова!");
            e.printStackTrace();
        }
        catch (WorldEditException e)
        {
            player.sendMessage("Ошибка размещения острова!");
            e.printStackTrace();
        }
    }
    public Location GetIsland(Player player)
    {
        String path = "islands." + player.getName().toLowerCase();

        if (!plugin.getConfig().contains(path))
            return null;

        World world = Bukkit.getWorld(
                plugin.getConfig().getString(path + ".world")
        );

        if (world == null)
            return null;

        double x = plugin.getConfig().getDouble(path + ".x");
        double y = plugin.getConfig().getDouble(path + ".y");
        double z = plugin.getConfig().getDouble(path + ".z");

        return new Location(world, x, y, z);
    }

    private Clipboard LoadSchematic() throws IOException
    {
        File file = new File("plugins/WorldEdit/schematics/skyblock_base_island.schem");

        ClipboardFormat format = ClipboardFormats.findByFile(file);

        if (format == null)
            throw new IOException("Шаблон острова не найден");

        try (ClipboardReader reader = format.getReader(new FileInputStream(file)))
        {
            return reader.read();
        }
    }

    private void PasteIsland(World world, Clipboard clipboard, int x, int y, int z) throws WorldEditException
    {
        try (EditSession editSession = WorldEdit.getInstance().newEditSession(BukkitAdapter.adapt(world)))
        {
            Operation operation = new ClipboardHolder(clipboard).createPaste(editSession).to(BlockVector3.at(x, y, z)).ignoreAirBlocks(true).copyEntities(true).build();
            Operations.complete(operation);
        }
    }
    public void TeleportIsland(Player player)
    {
        String path = "islands." + player.getName().toLowerCase();

        if (deletingIslands.contains(path))
        {
            player.sendMessage("Ваш остров сейчас удаляется!");
            return;
        }
        Location location = GetIsland(player);

        if (location != null)
        {
            player.teleport(location);
        }
        else
        {
            player.sendMessage("У вас ещё нет острова!");
        }
    }
    public void DeleteIsland(Player player)
    {
        String path = "islands." + player.getName().toLowerCase();

        if (deletingIslands.contains(path))
        {
            player.sendMessage("Остров уже удаляется!");
            return;
        }

        Location island = GetIsland(player);

        if (island == null)
        {
            player.sendMessage("У вас нет острова!");
            return;
        }

        World lobby = Bukkit.getWorld("skyblocklobby");

        if (lobby == null)
        {
            player.sendMessage("Мир лобби не найден!");
            return;
        }

        if (!player.teleport(lobby.getSpawnLocation()))
        {
            player.sendMessage("Ошибка телепортации!");
            return;
        }

        deletingIslands.add(path);

        player.sendMessage("Началось удаление острова!");

        // Начинаем удаление не в текущем тике
        Bukkit.getScheduler().runTaskLater(plugin, () ->
        {
            if (player.isOnline() && !player.getWorld().equals(lobby))
            {
                deletingIslands.remove(path);
                player.sendMessage("Телепортация в лобби не завершена!");
                return;
            }

            ClearIsland(island, player, path);

        }, 1L);
    }
    private void ClearIsland(Location island, Player player, String path)
{
    World world = island.getWorld();

    int radius = islandSize / 2;

    int minX = island.getBlockX() - radius;
    int maxX = minX + islandSize - 1;

    int minZ = island.getBlockZ() - radius;
    int maxZ = minZ + islandSize - 1;

    int minY = world.getMinHeight();
    int maxY = world.getMaxHeight() - 1;

    new BukkitRunnable()
    {
        private int x = minX;
        private int y = maxY;
        private int z = minZ;

        @Override
        public void run()
        {
            long startTime = System.nanoTime();

            try
            {
                for (int i = 0; i < 5000; i++)
                {
                    Block block = world.getBlockAt(x, y, z);

                    // Удаляем только существующие блоки
                    if (!block.getType().isAir())
                    {
                        block.setType(Material.AIR, false);
                    }

                    // Переходим к следующему блоку
                    y--;

                    if (y < minY)
                    {
                        y = maxY;
                        z++;
                    }

                    if (z > maxZ)
                    {
                        z = minZ;
                        x++;
                    }

                    if (x > maxX)
                    {
                        cancel();

                        //Получаем ID острова
                        int id = plugin.getConfig().getInt(path + ".id");

                        //Для старых островов, у которых ещё нет сохранённого ID
                        if (!plugin.getConfig().contains(path + ".id"))
                        {
                            id = (island.getBlockZ() / distance) * islandsPerRow
                                    + (island.getBlockX() / distance);
                        }

                        // Освобождаем позицию
                        ReleaseIslandId(id);

                        // Удаляем данные острова
                        plugin.getConfig().set(path, null);
                        plugin.saveConfig();

                        deletingIslands.remove(path);

                        if (player.isOnline())
                            player.sendMessage("Ваш остров удалён!");

                        return;
                    }

                    // Ограничиваем нагрузку на сервер
                    if (System.nanoTime() - startTime >= 3_000_000L)
                        return;
                }
            }
            catch (RuntimeException e)
            {
                cancel();
                deletingIslands.remove(path);

                player.sendMessage("Ошибка удаления острова!");
                e.printStackTrace();
            }
        }

    }.runTaskTimer(plugin, 1L, 1L);
}

}
