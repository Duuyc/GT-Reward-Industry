package com.gri.machine;

import com.gri.structure.Layout;

import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.MultiblockTooltipBuilder;

public final class LootBagFabricator extends BaseWorks {
    private static final int MAX_ITEM_INPUTS = 5;
    private static final int UNIQUE_MASTER_BAG = 13;
    private static final int LEGENDARY_BAG = 14;

    public LootBagFabricator(int id, int parallelLimit) {
        super(id, "gri.fabricator", "Loot Bag Fabricator", MAX_ITEM_INPUTS, parallelLimit);
    }

    private LootBagFabricator(LootBagFabricator prototype) {
        super(prototype);
    }

    @Override
    public LootBagFabricator newMetaEntity(IGregTechTileEntity tile) {
        return new LootBagFabricator(this);
    }

    @Override
    protected Layout layout() {
        return Layout.FABRICATOR;
    }

    @Override
    protected int stageParallel(int poweredStage) {
        return 1 << Math.max(0, poweredStage - 1);
    }

    @Override
    protected int parallelForRecipe(GTRecipe recipe, long voltage, int cap) {
        if (recipe.mOutputs.length > 0) {
            int bagId = recipe.mOutputs[0].func_77960_j();
            if (bagId == UNIQUE_MASTER_BAG || bagId == LEGENDARY_BAG) {
                return 1;
            }
        }
        return super.parallelForRecipe(recipe, voltage, cap);
    }

    @Override
    protected void addUnlocks(MultiblockTooltipBuilder tip) {
        tip.addInfo(text("unlock1"))
            .addInfo(text("unlock2"))
            .addInfo(text("extra"))
            .addInfo(text("unlock3"))
            .addInfo(text("unlock4"));
    }

    @Override
    protected void addParallelInfo(MultiblockTooltipBuilder tip) {
        super.addParallelInfo(tip);
        tip.addInfo(text("single"));
    }
}
