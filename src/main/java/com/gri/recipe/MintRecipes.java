package com.gri.recipe;

import static com.gri.recipe.MachineRecipes.circuit;
import static com.gri.recipe.MachineRecipes.coin;
import static com.gri.recipe.MachineRecipes.item;
import static com.gri.recipe.MachineRecipes.ore;
import static com.gri.recipe.MachineRecipes.recipe;
import static com.gri.recipe.MachineRecipes.vanilla;
import static com.gri.recipe.MachineRecipes.verify;
import static gregtech.api.enums.VoltageIndex.LuV;
import static gregtech.api.enums.VoltageIndex.MV;

import com.gri.structure.Layout;

import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.recipe.RecipeMap;
import net.minecraft.item.ItemStack;

final class MintRecipes {
    private static final String[] CHUNK_TIERS = {"I", "II", "III", "IV", "V"};
    private final RecipeMap<?> map;
    private int registered;

    MintRecipes(RecipeMap<?> map) {
        this.map = map;
    }

    int count() {
        return registered;
    }

    void register(boolean chunkLoaderCoins, boolean donationCoin) {
        mint(MV, 1, 5, coin("Blank", 0, 4), ore("plateGold", 1), ItemList.Shape_Mold_Credit.get(0));
        denominations("Blank");
        profession("Technician", ore("wireFineCopper", 4));
        profession("Farmer", vanilla("wheat", 4));
        profession("Flower", vanilla("yellow_flower", 4));
        profession("Forestry", vanilla("log", 4));
        profession("Bees", item("Forestry:beeswax", 4));
        profession("Cook", vanilla("bread", 4));
        profession("Adventure", vanilla("ender_pearl", 4));
        profession("Survivor", vanilla("bone", 4));
        profession("Smith", ore("screwSteel", 4));
        profession("Chemist", vanilla("glass_bottle", 4));
        profession("DarkWizard", item("Thaumcraft:ItemManaBean", 4));
        profession("Blood", item("AWWayofTime:blankSlate", 4));
        profession("Witch", item("witchery:ingredient", 4, 22));
        profession("Space", item("GalacticraftCore:tile.moonBlock", 4, 4));

        if (chunkLoaderCoins) {
            registerChunkLoaderCoins();
        }
        if (donationCoin) {
            mint(LuV, 4, 120, item("dreamcraft:CoinDonation", 1), coin("Blank", 4, 1),
                vanilla("nether_star", 4), vanilla("diamond_block", 4));
        }

        int expected = 75 + (chunkLoaderCoins ? CHUNK_TIERS.length : 0) + (donationCoin ? 1 : 0);
        if (registered != expected) {
            throw new IllegalStateException("Expected " + expected + " coin recipes, registered " + registered);
        }
    }

    private void profession(String name, Object token) {
        mint(MV, 1, 5, coin(name, 0, 4), coin("Blank", 0, 4), token);
        denominations(name);
    }

    private void denominations(String name) {
        for (int denomination = 1; denomination <= 4; denomination++) {
            mint(MV, denomination, 2, coin(name, denomination, 1), coin(name, denomination - 1, 10));
        }
    }

    private void registerChunkLoaderCoins() {
        for (int index = 0; index < CHUNK_TIERS.length; index++) {
            int tier = MV + index;
            int stage = 2 + index / 2; // Stages II, III and IV unlock two, two and one respectively.
            ItemStack result = item("dreamcraft:CoinChunkloaderTier" + CHUNK_TIERS[index], 1);
            mint(tier, stage, 20, result, coin("Blank", index, 1), vanilla("ender_pearl", 4), circuit(tier, 1));
        }
    }

    private void mint(int tier, int stage, int seconds, ItemStack result, Object... inputs) {
        int requiredTier = Math.max(tier, Layout.requiredTier(stage));
        verify(recipe(requiredTier, seconds, result, Materials.Lubricant.getFluid(10), inputs)
            .specialValue(stage)
            .addTo(map), result.func_77977_a());
        registered++;
    }
}
