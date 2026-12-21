package com.gri.machine;

import com.gri.structure.Layout;

import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.util.MultiblockTooltipBuilder;

public final class IndustrialMint extends BaseWorks {
    private static final int MAX_ITEM_INPUTS = 3;

    public IndustrialMint(int id, int parallelLimit) {
        super(id, "gri.mint", "Industrial Mint", MAX_ITEM_INPUTS, parallelLimit);
    }

    private IndustrialMint(IndustrialMint prototype) {
        super(prototype);
    }

    @Override
    public IndustrialMint newMetaEntity(IGregTechTileEntity tile) {
        return new IndustrialMint(this);
    }

    @Override
    protected Layout layout() {
        return Layout.MINT;
    }

    @Override
    protected int stageParallel(int poweredStage) {
        return 1 << poweredStage;
    }

    @Override
    protected void addUnlocks(MultiblockTooltipBuilder tip) {
        tip.addInfo(text("unlock1"))
            .addInfo(text("unlock2"))
            .addInfo(text("unlock3"))
            .addInfo(text("unlock4"))
            .addInfo(text("extra"));
    }
}
