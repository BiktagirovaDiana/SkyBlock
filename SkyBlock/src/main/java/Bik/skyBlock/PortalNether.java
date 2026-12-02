package Bik.skyBlock;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class PortalNether implements Listener
{
    private final JavaPlugin plugin;
    private Location TeleportLocation;

    public PortalNether(JavaPlugin plugin, Location location)
    {
        this.plugin = plugin;
        this.TeleportLocation = location;
    }
    @EventHandler
    public void OnPortal(PlayerPortalEvent event)
    {
        if (event.getCause() != PlayerTeleportEvent.TeleportCause.NETHER_PORTAL)
            return;

        Player player = event.getPlayer();

        World world = Bukkit.getWorld("skyblocklobby");

        if (world == null)
            return;

        //Location destination = new Location(world, 100, 65, 200);

        event.setCancelled(true);

        Bukkit.getScheduler().runTask(plugin, () ->
        {
            player.teleport(TeleportLocation);
        });
    }
}
