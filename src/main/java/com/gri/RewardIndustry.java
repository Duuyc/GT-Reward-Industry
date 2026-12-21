package com.gri;

import org.apache.logging.log4j.Logger;

import com.gri.config.ModConfig;
import com.gri.machine.IndustrialMint;
import com.gri.machine.LootBagFabricator;
import com.gri.recipe.MachineRecipes;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import gregtech.api.GregTechAPI;
import net.minecraft.util.StatCollector;

@Mod(
    modid = RewardIndustry.ID,
    name = "GT Reward Industry",
    version = "0.3.3",
    acceptedMinecraftVersions = "[1.7.10]",
    dependencies = "required-after:gregtech;required-after:structurelib;required-after:dreamcraft;"
        + "required-after:enhancedlootbags;required-after:cropsnh"
)
public final class RewardIndustry {
    public static final String ID = "gtrewardindustry";

    private Logger log;
    private ModConfig config;
    private IndustrialMint mint;
    private LootBagFabricator fabricator;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        log = event.getModLog();
        config = new ModConfig(event.getSuggestedConfigurationFile());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        // Check both slots before either constructor registers a MetaTileEntity.
        requireFreeId(config.mintId);
        requireFreeId(config.fabricatorId);
        mint = new IndustrialMint(config.mintId, config.mintParallel);
        fabricator = new LootBagFabricator(config.fabricatorId, config.fabricatorParallel);
        log.info("Controllers registered at {} and {}", config.mintId, config.fabricatorId);
    }

    private static void requireFreeId(int id) {
        if (GregTechAPI.METATILEENTITIES[id] != null) {
            throw new IllegalStateException("GRI ID " + id + " in use by "
                + GregTechAPI.METATILEENTITIES[id].getMetaName()
                + ". Assign an unused ID in config/gtrewardindustry.cfg before starting a world.");
        }
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        MachineRecipes.register(mint, fabricator, config, log);
    }

    public static String tr(String key) {
        return StatCollector.func_74838_a(key);
    }
}
