package Bik.skyBlock;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Locale;

import net.kyori.adventure.text.Component;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.entity.Villager;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class Trader
{
    private YamlConfiguration config;
    private final JavaPlugin plugin;

    public Trader(JavaPlugin plugin)
    {
        this.plugin = plugin;

        File file = new File(plugin.getDataFolder(), "traders.yml");

        if (!file.exists())
        {
            plugin.saveResource("traders.yml", false);
        }

        config = YamlConfiguration.loadConfiguration(file);
    }
    public List<String> GetTraderTypes()
    {
        return new ArrayList<>(config.getKeys(false));
    }

    public boolean HasTrader(String type)
    {
        return config.isConfigurationSection(type);
    }
    void Setting(Villager villager)
    {
        villager.setAI(false);
        villager.setInvulnerable(true);
        villager.setPersistent(true);
        villager.setCollidable(false);
    }


    public void CreateTrader(Location spawnLocal, String type)
    {
        if (!config.isConfigurationSection(type))
        {
            plugin.getLogger().warning("Торговец не найден: " + type);
            return;
        }
        // Получение имени и профессии
        String name = config.getString(type + ".name", type);

        String profession = config.getString(type + ".profession", "NONE");

        Villager.Profession villagerProfession = Registry.VILLAGER_PROFESSION.get(NamespacedKey.minecraft(profession.toLowerCase(Locale.ROOT)));

        if (villagerProfession == null)
        {
            plugin.getLogger().warning("Неизвестная профессия: " + profession);
            return;
        }

        // Получение ассортимента
        List<MerchantRecipe> recipes = new ArrayList<>();

        List<Map<?, ?>> trades = config.getMapList(type + ".trades");

        for (Map<?, ?> trade : trades)
        {
            Material cost = Material.valueOf(trade.get("cost").toString());


            int costAmount = ((Number) trade.get("costAmount")).intValue();

            Material result = Material.valueOf(trade.get("result").toString());

            int resultAmount = ((Number) trade.get("resultAmount")).intValue();

            boolean hasCost2 = trade.containsKey("cost2");
            boolean hasCostAmount2 = trade.containsKey("costAmount2");

            if (hasCost2 != hasCostAmount2) {
                throw new IllegalArgumentException(
                        "Укажи cost2 и costAmount2 вместе для торговца " + type
                );
            }

            Material cost2 = hasCost2
                    ? Material.valueOf(trade.get("cost2").toString())
                    : null;
            int costAmount2 = hasCost2
                    ? ((Number) trade.get("costAmount2")).intValue()
                    : 0;

            recipes.add(CreateTrade(cost, costAmount, result, resultAmount, cost2, costAmount2));
        }

        // Создание жителя
        Villager villager = spawnLocal.getWorld().spawn(spawnLocal, Villager.class);

        villager.customName(Component.text(name));
        villager.setProfession(villagerProfession);

        Setting(villager);
        villager.setRecipes(recipes);
    }

    private MerchantRecipe CreateTrade(
            Material cost, int costAmount,
            Material result, int resultAmount,
            Material cost2, int costAmount2
    ) {
        int maxStack = cost.getMaxStackSize();
        int maxCostAmount = cost2 == null ? maxStack * 2 : maxStack;

        if (costAmount <= 0 || costAmount > maxCostAmount) {
            throw new IllegalArgumentException("Недопустимая стоимость: " + costAmount);
        }

        if (cost2 != null && (costAmount2 <= 0 || costAmount2 > cost2.getMaxStackSize())) {
            throw new IllegalArgumentException("Недопустимая вторая стоимость: " + costAmount2);
        }

        if (resultAmount <= 0 || resultAmount > result.getMaxStackSize()) {
            throw new IllegalArgumentException("Недопустимое количество товара");
        }

        MerchantRecipe recipe = new MerchantRecipe(
                new ItemStack(result, resultAmount), Integer.MAX_VALUE
        );

        recipe.addIngredient(new ItemStack(cost, Math.min(costAmount, maxStack)));

        if (cost2 != null) {
            recipe.addIngredient(new ItemStack(cost2, costAmount2));
        } else if (costAmount > maxStack) {
            recipe.addIngredient(new ItemStack(cost, costAmount - maxStack));
        }

        recipe.setPriceMultiplier(0.0F);
        recipe.setExperienceReward(false);
        return recipe;
    }

    public void Reload()
    {
        File file = new File(plugin.getDataFolder(), "traders.yml");

        config = YamlConfiguration.loadConfiguration(file);
    }
}