package Bik.skyBlock;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

public class Spawn
{
    private Location SpawnLocation;

    public void TeleportSpawn(Player player)
    {
        World world = Bukkit.getWorld("skyblocklobby");
        if (world == null)
            return;
        player.teleport(SpawnLocation);
    }
    public void SetSpawn(Player player)
    {
        SpawnLocation = player.getLocation();
    }
}
