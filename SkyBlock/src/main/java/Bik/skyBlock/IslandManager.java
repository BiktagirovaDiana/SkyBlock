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

public class IslandManager
{

    private final JavaPlugin plugin;

    private final int distance = 1000;
    private final int islandsPerRow = 100;
    private final int islandSize = 100;

    public IslandManager(JavaPlugin plugin)
    {
        this.plugin = plugin;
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

        //Получаем ID нового острова
        int id = plugin.getConfig().getInt("next-island-id", 1);

        //Рассчитываем координаты
        int x = (id % islandsPerRow) * distance;
        int z = (id / islandsPerRow) * distance;
        int y = 100;

        try
        {
            // Загружаем шаблон
            Clipboard clipboard = LoadSchematic();

            // Резервируем ID острова
            plugin.getConfig().set("next-island-id", id + 1);
            plugin.saveConfig();

            // Вставляем остров в мир
            PasteIsland(world, clipboard, x, y, z);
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
        Location island = GetIsland(player);

        if (island == null)
        {
            player.sendMessage("У вас нет острова!");
            return;
        }

        World world = island.getWorld();
        World lobby = Bukkit.getWorld("skyblocklobby");

        if (lobby == null)
        {
            player.sendMessage("Мир лобби не найден!");
            return;
        }

        // Телепортируем игрока в лобби
        if (!player.teleport(lobby.getSpawnLocation()))
        {
            player.sendMessage("Не удалось телепортироваться!");
            return;
        }

        try
        {
            // Удаляем блоки острова
            ClearIsland(world, island);

            // Удаляем информацию об острове
            String path = "islands." +
                    player.getName().toLowerCase();

            plugin.getConfig().set(path, null);
            plugin.saveConfig();

            player.sendMessage("Ваш остров удалён!");
        }
        catch (WorldEditException e)
        {
            player.sendMessage("Ошибка удаления острова!");
            e.printStackTrace();
        }
    }

    private void ClearIsland(World world, Location island)
            throws WorldEditException
    {
        int x = island.getBlockX();
        int z = island.getBlockZ();

        int radius = islandSize / 2;

        BlockVector3 min = BlockVector3.at(
                x - radius,
                world.getMinHeight(),
                z - radius
        );

        BlockVector3 max = BlockVector3.at(
                x + radius - 1,
                world.getMaxHeight() - 1,
                z + radius - 1
        );

        CuboidRegion region = new CuboidRegion(
                BukkitAdapter.adapt(world),
                min,
                max
        );

        try (EditSession editSession = WorldEdit.getInstance()
                .newEditSession(BukkitAdapter.adapt(world)))
        {
            editSession.setBlocks(
                    region,
                    BlockTypes.AIR.getDefaultState()
            );
        }
    }

}
