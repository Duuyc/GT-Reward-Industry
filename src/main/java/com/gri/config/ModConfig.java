package com.gri.config;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

/** Loaded once before GregTech registers the controllers. Existing worlds depend on the IDs. */
public final class ModConfig {
    public final int mintId;
    public final int fabricatorId;
    public final int mintParallel;
    public final int fabricatorParallel;
    public final boolean chunkLoaderCoins;
    public final boolean donationCoin;
    public final boolean fortuneBags;

    public ModConfig(File file) {
        Configuration config = new Configuration(file);
        config.load();

        String idHelp = "Use identical IDs on both sides. Never change an ID already in use.";
        mintId = config.getInt("mint", "metaTileIds", 32472, 1, 32765, idHelp);
        fabricatorId = config.getInt("fabricator", "metaTileIds", 32473, 1, 32765, idHelp);
        if (mintId == fabricatorId) {
            throw new IllegalArgumentException("GRI controller IDs must differ");
        }

        mintParallel = config.getInt("mint", "parallel", 16, 1, 16, "Maximum simultaneous mint operations.");
        fabricatorParallel = config.getInt("fabricator", "parallel", 8, 1, 8, "Maximum simultaneous packing operations.");
        chunkLoaderCoins = config.getBoolean("chunkloader", "recipes", true, "Enable tier I-V chunkloader coins.");
        donationCoin = config.getBoolean("donation", "recipes", true,
            "Enable donation coin recipe. Disable for restricted server economies.");
        fortuneBags = config.getBoolean("fortune", "recipes", true, "Allow resealing compatible bags with a Fortune III book.");

        if (config.hasChanged()) {
            config.save();
        }
    }
}
