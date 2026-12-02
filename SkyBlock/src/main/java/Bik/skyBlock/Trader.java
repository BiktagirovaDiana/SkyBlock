package Bik.skyBlock;

import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Villager;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MerchantRecipe;

import java.util.ArrayList;
import java.util.List;

public class Trader
{
    void Setting(Villager villager)
    {
        villager.setAI(false);
        villager.setInvulnerable(true);
        villager.setPersistent(true);
        villager.setCollidable(false);
    }

    public void CreateMason(Location spawnLocal)
    {
        Villager Mason = spawnLocal.getWorld().spawn(spawnLocal, Villager.class);
        Mason.customName(Component.text("Шахтер"));
        Mason.setProfession(Villager.Profession.MASON);
        Setting(Mason);

        List<MerchantRecipe> recipes = new ArrayList<>();

        recipes.add(CreateTrade(Material.GRANITE, 64, Material.EMERALD, 1));
        recipes.add(CreateTrade(Material.DIORITE, 64, Material.EMERALD, 1));
        recipes.add(CreateTrade(Material.ANDESITE, 64, Material.EMERALD, 1));
        recipes.add(CreateTrade(Material.SAND, 64, Material.EMERALD, 1));
        recipes.add(CreateTrade(Material.GRAVEL, 64, Material.EMERALD, 1));
        recipes.add(CreateTrade(Material.COBBLESTONE, 32, Material.EMERALD, 1));
        recipes.add(CreateTrade(Material.OAK_LOG, 32, Material.EMERALD, 1));
        recipes.add(CreateTrade(Material.COAL, 16, Material.EMERALD, 1));

        recipes.add(CreateTrade(Material.EMERALD, 1, Material.COAL, 4));
        recipes.add(CreateTrade(Material.EMERALD, 1, Material.LAPIS_LAZULI, 3));
        recipes.add(CreateTrade(Material.EMERALD, 1, Material.REDSTONE, 3));
        recipes.add(CreateTrade(Material.EMERALD, 1, Material.IRON_INGOT, 1));
        recipes.add(CreateTrade(Material.EMERALD, 2, Material.GOLD_INGOT, 1));

        Mason.setRecipes(recipes);
    }

    public void CreateFarmer(Location spawnLocal)
    {
        Villager Mason = spawnLocal.getWorld().spawn(spawnLocal, Villager.class);
        Mason.customName(Component.text("Фермер"));
        Mason.setProfession(Villager.Profession.FARMER);
        Setting(Mason);

        List<MerchantRecipe> recipes = new ArrayList<>();


        recipes.add(CreateTrade(Material.PUMPKIN, 8, Material.EMERALD, 1));
        recipes.add(CreateTrade(Material.POTATO, 32, Material.EMERALD, 1));
        recipes.add(CreateTrade(Material.CARROT, 32, Material.EMERALD, 1));
        recipes.add(CreateTrade(Material.WHEAT, 32, Material.EMERALD, 1));
        recipes.add(CreateTrade(Material.BEETROOT, 32, Material.EMERALD, 1));
        recipes.add(CreateTrade(Material.SWEET_BERRIES, 32, Material.EMERALD, 1));

        recipes.add(CreateTrade(Material.SUGAR_CANE, 64, Material.EMERALD, 1));
        recipes.add(CreateTrade(Material.MELON_SLICE, 64, Material.EMERALD, 1));
        recipes.add(CreateTrade(Material.BAMBOO, 128, Material.EMERALD, 1));


        recipes.add(CreateTrade(Material.EMERALD, 1, Material.POTATO, 2));
        recipes.add(CreateTrade(Material.EMERALD, 1, Material.CARROT, 2));
        recipes.add(CreateTrade(Material.EMERALD, 1, Material.WHEAT_SEEDS, 4));
        recipes.add(CreateTrade(Material.EMERALD, 1, Material.BEETROOT_SEEDS, 2));
        recipes.add(CreateTrade(Material.EMERALD, 1, Material.SWEET_BERRIES, 2));
        recipes.add(CreateTrade(Material.EMERALD, 1, Material.SUGAR_CANE, 1));
        recipes.add(CreateTrade(Material.EMERALD, 1, Material.BAMBOO, 1));
        recipes.add(CreateTrade(Material.EMERALD, 1, Material.PUMPKIN_SEEDS, 1));
        recipes.add(CreateTrade(Material.EMERALD, 1, Material.MELON_SEEDS, 1));

        Mason.setRecipes(recipes);
    }

    private MerchantRecipe CreateTrade(Material cost, int costAmount,
                                       Material result, int resultAmount)
    {
        MerchantRecipe recipe = new MerchantRecipe(
                new ItemStack(result, resultAmount),
                Integer.MAX_VALUE
        );

        if (costAmount > 64)
        {
            recipe.addIngredient(new ItemStack(cost, 64));
            recipe.addIngredient(new ItemStack(cost, costAmount - 64));
        }
        else
        {
            recipe.addIngredient(new ItemStack(cost, costAmount));
        }

        recipe.setPriceMultiplier(0.0f);
        recipe.setExperienceReward(false);

        return recipe;
    }
}
