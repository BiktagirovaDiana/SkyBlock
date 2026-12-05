package Bik.skyBlock;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.managers.RegionManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.scheduler.BukkitTask;


public class Duels
{
    private Location SpawnPlayer1;
    private Location SpawnPlayer2;

    private String Player1;
    private String Player2;

    private boolean isBusy;

    private Map<String, String> requests = new HashMap<>();
    private final Map<String, BukkitTask> requestTimers = new HashMap<>();

    private JavaPlugin _plugin;

    Duels(CommandSender sender, JavaPlugin plugin, String regionName)
    {
        _plugin = plugin;
        if (!(sender instanceof Player player))
        {
            sender.sendMessage("Команда доступна только игрокам");
            return;
        }

        World world = player.getWorld();
        RegionManager manager = WorldGuard.getInstance().getPlatform().getRegionContainer().get(BukkitAdapter.adapt(world));
    }

    public void SetSpawnPlayer(CommandSender sender, int NumberPlayer)
    {
        if (sender instanceof Player player)
        {
            player = ((Player) sender).getPlayer();

            if(NumberPlayer == 1)
            {
                SpawnPlayer1 = player.getLocation();
            }
            else if (NumberPlayer == 2)
            {
                SpawnPlayer2 = player.getLocation();
            }
            else
            {
                player.sendMessage("Некорректный номер игрока");
            }
        }
    }
    public void ChallengeDuel(CommandSender sender, String NickOpponent)
    {
        if (sender instanceof Player player)
        {
            Player opponent = Bukkit.getPlayerExact(NickOpponent);
            if(opponent == null)
            {
                sender.sendMessage("Игрок не в сети");
                return;
            }
            if(isBusy)
            {
                sender.sendMessage("Арена занята");
                return;
            }
            if(opponent == sender)
            {
                sender.sendMessage("Поздравляем вы победили в дуэли с самим собой!");
                return;
            }

            String opponentName = opponent.getName();
            String playerName = player.getName();
            if (requests.containsKey(opponentName))
            {
                player.sendMessage("У игрока уже есть запрос на дуэль");
                return;
            }
            if (requests.containsValue(playerName))
            {
                player.sendMessage("Вы уже отправили запрос на дуэль");
                return;
            }

            requests.put(opponentName, playerName);

            opponent.sendMessage("Игрок" + sender + "вызвал вас на дуэлью.");
            opponent.sendMessage("В случае поражения вы потеряете все вещи в инвентаре.");
            opponent.sendMessage("А в случае победы вы получите все вещи противника в инвентаре.");
            opponent.sendMessage("Напишите /Duel Accept в течении минуты чтобы принять вызов");

            Component buttons = Component.text("[ПРИНЯТЬ]", NamedTextColor.GREEN).clickEvent(ClickEvent.runCommand("/duel accept"))
                    .append(Component.text("   "))
                    .append(Component.text("[ОТКЛОНИТЬ]", NamedTextColor.RED) .clickEvent(ClickEvent.runCommand("/duel decline")));
            opponent.sendMessage(buttons);

            player.sendMessage("Запрос на дуэль отправлен");

            requestTimers.put(opponentName, Bukkit.getScheduler().runTaskLater(_plugin, () ->
                    {
                        requests.remove(opponentName);
                        requestTimers.remove(opponentName);
                        if (player.isOnline()) player.sendMessage("Время ожидания дуэли истекло");
                        if (opponent.isOnline()) opponent.sendMessage("Запрос на дуэль истёк");
                    }, 20L * 60)
            );
        }
    }

    public void AcceptDuel(CommandSender sender)
    {
        if (!(sender instanceof Player opponent))
            return;

        String challengerName = requests.get(opponent.getName());

        if (challengerName == null)
        {
            opponent.sendMessage("У вас нет запросов на дуэль");
            return;
        }

        Player challenger = Bukkit.getPlayerExact(challengerName);

        if (challenger == null)
        {
            RemoveRequest(opponent.getName());
            opponent.sendMessage("Противник не в сети");
            return;
        }

        if (isBusy)
        {
            opponent.sendMessage("Арена занята");
            return;
        }

        if (SpawnPlayer1 == null || SpawnPlayer2 == null)
        {
            opponent.sendMessage("Арена не настроена");
            return;
        }

        RemoveRequest(opponent.getName());

        StartDuel(challenger, opponent);
    }
    private void RemoveRequest(String opponentName)
    {
        requests.remove(opponentName);

        BukkitTask timer = requestTimers.remove(opponentName);

        if (timer != null)  timer.cancel();
    }

    public void StartDuel(Player challenger, Player opponent)
    {
        if (isBusy) return;

        if (challenger == null || opponent == null) return;

        if (!challenger.isOnline() || !opponent.isOnline()) return;

        if (SpawnPlayer1 == null || SpawnPlayer2 == null) return;

        isBusy = true;

        Player1 = challenger.getName();
        Player2 = opponent.getName();

        Location previousLocation1 = challenger.getLocation();
        Location previousLocation2 = opponent.getLocation();

        boolean teleported1 = challenger.teleport(SpawnPlayer1);
        boolean teleported2 = teleported1 && opponent.teleport(SpawnPlayer2);

        if (!teleported1 || !teleported2)
        {
            if (teleported1) challenger.teleport(previousLocation1);

            if (teleported2) opponent.teleport(previousLocation2);

            //EndDuel();
            challenger.sendMessage("Не удалось начать дуэль");
            opponent.sendMessage("Не удалось начать дуэль");
            return;
        }

        challenger.sendMessage("Дуэль началась!");
        opponent.sendMessage("Дуэль началась!");
    }
    public void DeclineDuel(CommandSender sender)
    {
        if (!(sender instanceof Player opponent))
            return;

        String opponentName = opponent.getName();
        String challengerName = requests.get(opponentName);

        if (challengerName == null)
        {
            opponent.sendMessage("У вас нет запросов на дуэль");
            return;
        }

        RemoveRequest(opponentName);
        Player challenger = Bukkit.getPlayer(challengerName);

        if (challenger != null)
        {
            challenger.sendMessage(opponent.getName() + " отклонил вызов на дуэль");
        }

        opponent.sendMessage("Вы отклонили вызов на дуэль");
    }

}

