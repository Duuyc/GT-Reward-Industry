package com.gri.recipe;

import static com.gri.recipe.MachineRecipes.circuit;
import static com.gri.recipe.MachineRecipes.coin;
import static com.gri.recipe.MachineRecipes.item;
import static com.gri.recipe.MachineRecipes.ore;
import static com.gri.recipe.MachineRecipes.recipe;
import static com.gri.recipe.MachineRecipes.vanilla;
import static com.gri.recipe.MachineRecipes.verify;
import static gregtech.api.enums.VoltageIndex.EV;
import static gregtech.api.enums.VoltageIndex.HV;
import static gregtech.api.enums.VoltageIndex.IV;
import static gregtech.api.enums.VoltageIndex.LV;
import static gregtech.api.enums.VoltageIndex.LuV;
import static gregtech.api.enums.VoltageIndex.MV;
import static gregtech.api.enums.VoltageIndex.UHV;
import static gregtech.api.enums.VoltageIndex.UV;
import static gregtech.api.enums.VoltageIndex.ZPM;

import java.util.HashSet;
import java.util.Set;

import com.gri.structure.Layout;
import com.gtnewhorizon.cropsnh.api.CropsNHItemList;

import gregtech.api.enums.Materials;
import gregtech.api.recipe.RecipeMap;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

final class LootBagRecipes {
    private final RecipeMap<?> map;
    private final boolean fortuneEnabled;
    private final Set<Integer> registeredBags = new HashSet<>();
    private int enchanted;

    LootBagRecipes(RecipeMap<?> map, boolean fortuneEnabled) {
        this.map = map;
        this.fortuneEnabled = fortuneEnabled;
    }

    int standardCount() {
        return registeredBags.size();
    }

    int fortuneCount() {
        return enchanted;
    }

    void register() {
        bag(0, MV, 5, "Survivor", 1, vanilla("rotten_flesh", 4)); // 默认
        bag(1, MV, 8, "Survivor", 1, vanilla("flint", 4)); // 石器时代
        bag(2, MV, 8, "Smith", 1, ore("plateBronze", 4)); // 蒸汽时代
        bag(4, MV, 10, "Technician", 1, circuit(LV, 1), ore("plateSteel", 4)); // LV
        bag(5, MV, 15, "Technician", 2, circuit(MV, 1), ore("plateAluminium", 4)); // MV

        bag(6, HV, 20, "Technician", 4, circuit(HV, 1), ore("plateStainlessSteel", 4)); // HV
        bag(7, EV, 25, "Technician", 8, circuit(EV, 1), ore("plateTitanium", 4)); // EV
        bag(8, IV, 30, "Technician", 20, circuit(IV, 1), ore("plateTungstenSteel", 4)); // IV
        bag(41, LuV, 40, "Technician", 40, circuit(LuV, 1), ore("plateHSSG", 4)); // LuV
        bag(42, ZPM, 50, "Technician", 80, circuit(ZPM, 1), ore("plateNaquadahAlloy", 4)); // ZPM
        bag(43, UV, 60, "Technician", 200, circuit(UV, 1), ore("plateNeutronium", 4)); // UV
        bag(44, UHV, 60, "Technician", 400, circuit(UHV, 1), ore("plateNeutronium", 8)); // UHV

        bag(9, MV, 12, "DarkWizard", 2, item("Thaumcraft:ItemManaBean", 4)); // 神秘·学徒
        bag(10, HV, 20, "DarkWizard", 4, item("Thaumcraft:ItemResource", 2, 7)); // 神秘·进阶
        bag(11, EV, 30, "DarkWizard", 10, item("Thaumcraft:ItemResource", 4, 2)); // 神秘·大师
        bag(12, IV, 45, "DarkWizard", 40, item("Thaumcraft:ItemResource", 4, 16)); // 神秘·宗师
        bag(13, LuV, 90, "DarkWizard", 100,
            item("Thaumcraft:ItemResource", 18, 16), vanilla("nether_star", 1)); // 神秘·宗师独特
        bag(14, LuV, 120, "Adventure", 1000,
            vanilla("nether_star", 4), item("DraconicEvolution:dragonHeart", 1)); // 传奇

        bag(16, MV, 12, "Blood", 2, item("AWWayofTime:blankSlate", 2)); // 血魔法·初阶
        bag(17, HV, 20, "Blood", 8, item("AWWayofTime:reinforcedSlate", 2)); // 血魔法·中阶
        bag(18, EV, 30, "Blood", 20, item("AWWayofTime:imbuedSlate", 2)); // 血魔法·高阶

        bag(19, MV, 12, "Forestry", 2, item("Forestry:oakStick", 4)); // 林业·基础
        bag(20, HV, 20, "Forestry", 6, item("Forestry:sturdyMachine", 1)); // 林业·进阶
        bag(21, EV, 30, "Forestry", 20, item("Forestry:hardenedMachine", 1)); // 林业·专家

        bag(22, EV, 25, "Space", 4, item("GalacticraftCore:tile.moonBlock", 16, 4)); // 太空·月球
        bag(23, IV, 35, "Space", 10, item("GalacticraftMars:tile.mars", 16, 9)); // 太空·火星
        bag(24, LuV, 45, "Space", 20, item("GalacticraftMars:tile.asteroidsBlock", 16, 0)); // 太空·小行星

        bag(25, MV, 12, "Bees", 2, item("Forestry:honeyDrop", 8)); // 养蜂·基础
        bag(26, HV, 20, "Bees", 6, item("Forestry:royalJelly", 4)); // 养蜂·进阶
        bag(27, EV, 30, "Bees", 20, item("Forestry:royalJelly", 16), vanilla("diamond", 2)); // 养蜂·专家

        bag(28, MV, 8, "Cook", 1, vanilla("bread", 4)); // 快餐
        bag(29, MV, 12, "Cook", 2, vanilla("cooked_beef", 4)); // 慢食
        bag(30, HV, 20, "Cook", 8, vanilla("cake", 2)); // 高级料理
        bag(31, IV, 45, "Cook", 40, vanilla("cake", 4), vanilla("nether_star", 1)); // 甜点

        bag(32, MV, 12, "Smith", 2, vanilla("rail", 16)); // 运输·三等
        bag(33, HV, 20, "Smith", 6, vanilla("golden_rail", 8)); // 运输·二等
        bag(34, EV, 30, "Smith", 20, vanilla("minecart", 2), ore("plateTitanium", 2)); // 运输·一等

        bag(35, MV, 8, "Farmer", 1, vanilla("wheat_seeds", 16)); // 种子
        bag(36, MV, 8, "Flower", 1, item("minecraft:dye", 8, 1)); // 花园

        bag(37, HV, 20, "Technician", 4, ore("gemCertusQuartz", 8)); // AE·基础
        bag(38, EV, 30, "Technician", 10,
            item("appliedenergistics2:item.ItemMultiMaterial", 8, 7),
            item("appliedenergistics2:item.ItemMultiMaterial", 1, 24)); // AE·进阶

        bag(45, MV, 12, "Technician", 2, ore("stickIronMagnetic", 2), ore("platePlastic", 2)); // 计算机·软盘
        bag(46, HV, 20, "Technician", 4, circuit(HV, 1), vanilla("redstone", 16)); // 计算机·一级

        bag(51, MV, 12, "Farmer", 2, CropsNHItemList.cropSticks.get(8)); // 作物·雇农
        bag(52, MV, 12, "Witch", 2, item("witchery:ingredient", 4, 22)); // 巫术·学徒
        bag(53, HV, 20, "Witch", 4, item("witchery:ingredient", 8, 21)); // 巫术·进阶
        bag(54, EV, 30, "Witch", 10, item("witchery:cauldron", 1)); // 巫术·大师
        bag(55, IV, 40, "Witch", 20, item("witchery:chalkritual", 1)); // 巫术·女巫
        bag(56, IV, 60, "Witch", 40, item("witchery:ingredient", 1, 23)); // 巫术·恶魔

        bag(57, HV, 20, "Adventure", 4, vanilla("end_stone", 32), vanilla("ender_eye", 2)); // 末地·基础
        bag(58, EV, 40, "Adventure", 20, vanilla("dragon_egg", 0), vanilla("ender_eye", 8)); // 末地·进阶
        bag(59, HV, 25, "Farmer", 10,
            CropsNHItemList.cropSticks.get(32), CropsNHItemList.fertilizer.get(16)); // 作物·农业家

        if (standardCount() != 52 || enchanted != (fortuneEnabled ? 40 : 0)) {
            throw new IllegalStateException("Incomplete loot bag recipes for GTNH 2.9.3");
        }
    }

    private void bag(int id, int tier, int seconds, String currency, int value, Object... extras) {
        if (!registeredBags.add(id)) {
            throw new IllegalStateException("Duplicate bag " + id);
        }

        Object[] inputs = new Object[3 + extras.length];
        inputs[0] = vanilla("paper", 4);
        inputs[1] = vanilla("string", 2);
        inputs[2] = payment(currency, value);
        System.arraycopy(extras, 0, inputs, 3, extras.length);

        ItemStack result = item("enhancedlootbags:lootbag", 1, id);
        int stage = Layout.stageForTier(tier);
        verify(recipe(tier, seconds, result, Materials.Glue.getFluid(36), inputs)
            .specialValue(stage)
            .addTo(map), "bag " + id);

        if (fortuneEnabled && canFortune(id)) {
            registerFortune(id, tier, stage, result);
        }
    }

    private static ItemStack payment(String currency, int value) {
        int denomination = 0;
        while (value % 10 == 0 && denomination < 4) {
            value /= 10;
            denomination++;
        }
        return coin(currency, denomination, value);
    }

    private void registerFortune(int id, int tier, int stage, ItemStack bag) {
        ItemStack lucky = bag.func_77946_l();
        lucky.func_77966_a(Enchantment.field_77346_s, 3);
        ItemStack book = Items.field_151134_bR.func_92111_a(new EnchantmentData(Enchantment.field_77346_s, 3));
        // Require an actual Fortune III book and a pristine, unenchanted bag.
        verify(recipe(Math.max(HV, tier), 10, lucky, Materials.Glue.getFluid(36), bag, book)
            .nbtSensitive()
            .specialValue(Math.max(2, stage))
            .addTo(map), "fortune " + id);
        enchanted++;
    }

    // Groups with CombineTrashGroup=false in GTNH 2.9.3's LootBags.xml.
    private static boolean canFortune(int id) {
        switch (id) {
            case 0: case 12: case 13: case 14:
            case 22: case 23: case 24: case 31:
            case 34: case 35: case 36: case 45:
                return false;
            default:
                return true;
        }
    }
}
