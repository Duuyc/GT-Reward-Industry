package com.gri.recipe;

import static gregtech.api.enums.VoltageIndex.MV;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.logging.log4j.Logger;

import com.gri.config.ModConfig;
import com.gri.machine.IndustrialMint;
import com.gri.machine.LootBagFabricator;

import cpw.mods.fml.common.registry.GameRegistry;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.objects.OreDictItemStack;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTRecipeBuilder;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.oredict.OreDictionary;

/** Controller assembly and shared ingredient resolution for the GTNH 2.9.3 recipe sets. */
public final class MachineRecipes {
    private static final String[] DENOMINATION_SUFFIX = {"", "I", "II", "III", "IV"};
    private static final String[] CIRCUITS = {
        "Primitive", "Basic", "Good", "Advanced", "Data",
        "Elite", "Master", "Ultimate", "Superconductor", "Infinite"
    };
    private static final Map<String, String> FILTERED_GROUPS = new HashMap<>();

    private MachineRecipes() {}

    public static void register(IndustrialMint mint, LootBagFabricator fabricator, ModConfig config, Logger log) {
        registerControllers(mint, fabricator);
        MintRecipes coins = new MintRecipes(mint.getRecipeMap());
        coins.register(config.chunkLoaderCoins, config.donationCoin);
        LootBagRecipes bags = new LootBagRecipes(fabricator.getRecipeMap(), config.fortuneBags);
        bags.register();
        log.info("GRI registered 2 assembler, {} coin, {} standard bag, {} Fortune III recipes",
            coins.count(), bags.standardCount(), bags.fortuneCount());
    }

    private static void registerControllers(IndustrialMint mint, LootBagFabricator fabricator) {
        verify(recipe(MV, 30, mint.getStackForm(1), Materials.Tin.getMolten(288),
            ItemList.Machine_MV_Press.get(1), ItemList.Electric_Piston_MV.get(2),
            circuit(MV, 4), ore("gearGtSteel", 4))
            .addTo(RecipeMaps.assemblerRecipes), "mint");

        verify(recipe(MV, 30, fabricator.getStackForm(1), Materials.Tin.getMolten(288),
            ItemList.Machine_MV_Boxinator.get(1), ItemList.Conveyor_Module_MV.get(2),
            ItemList.Robot_Arm_MV.get(1), circuit(MV, 4))
            .addTo(RecipeMaps.assemblerRecipes), "fabricator");
    }

    static GTRecipeBuilder recipe(int tier, int seconds, ItemStack result, FluidStack liquid, Object... ingredients) {
        Objects.requireNonNull(liquid, "GRI: unavailable fluid for " + result);
        for (Object ingredient : ingredients) {
            Objects.requireNonNull(ingredient, "GRI: unavailable ingredient for " + result);
        }
        return GTValues.RA.stdBuilder()
            .itemInputs(ingredients)
            .itemOutputs(result)
            .fluidInputs(liquid)
            .duration(20 * seconds)
            .eut(GTValues.VP[tier]);
    }

    static void verify(Collection<GTRecipe> added, String description) {
        if (added == null || added.isEmpty()) {
            throw new IllegalStateException("GRI recipe rejected: " + description);
        }
    }

    static ItemStack item(String id, int count) {
        return item(id, count, 0);
    }

    static ItemStack item(String id, int count, int meta) {
        int split = id.indexOf(':');
        Item item = GameRegistry.findItem(id.substring(0, split), id.substring(split + 1));
        if (item == null) {
            throw new IllegalStateException("GRI missing " + id);
        }
        return new ItemStack(item, count, meta);
    }

    static ItemStack vanilla(String name, int count) {
        return item("minecraft:" + name, count);
    }

    static ItemStack coin(String type, int denomination, int count) {
        return item("dreamcraft:Coin" + type + DENOMINATION_SUFFIX[denomination], count);
    }

    static OreDictItemStack circuit(int tier, int count) {
        return ore("circuit" + CIRCUITS[tier], count);
    }

    static OreDictItemStack ore(String id, int count) {
        String group = FILTERED_GROUPS.computeIfAbsent(id, MachineRecipes::filteredGroup);
        return new OreDictItemStack(group, count);
    }

    private static String owner(ItemStack stack) {
        return GameRegistry.findUniqueIdentifierFor(stack.func_77973_b()).modId;
    }

    // GT unifies ordinary stacks. An isolated ore group also restricts inputs during processing
    // without changing other mods' registrations. GTNH circuits may come from multiple mods.
    private static String filteredGroup(String id) {
        boolean circuit = id.startsWith("circuit");
        List<ItemStack> source = OreDictionary.getOres(id);
        List<ItemStack> allowed = new ArrayList<>();
        for (ItemStack stack : source) {
            String mod = owner(stack);
            if ("gregtech".equals(mod) || (circuit && !"IC2".equalsIgnoreCase(mod))) {
                allowed.add(stack);
            }
        }
        if (allowed.isEmpty()) {
            throw new IllegalStateException("GRI missing ingredients for " + id);
        }
        if (allowed.size() == source.size()) {
            return id;
        }

        String group = "gri" + Character.toUpperCase(id.charAt(0)) + id.substring(1);
        allowed.sort(Comparator.comparing(stack -> !"gregtech".equals(owner(stack))));
        for (ItemStack stack : allowed) {
            OreDictionary.registerOre(group, stack.func_77946_l());
        }
        return group;
    }
}
