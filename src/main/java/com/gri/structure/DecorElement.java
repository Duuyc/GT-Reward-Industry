package com.gri.structure;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.gri.RewardIndustry;
import com.gtnewhorizon.structurelib.structure.AutoPlaceEnvironment;
import com.gtnewhorizon.structurelib.structure.IStructureElement;
import com.gtnewhorizon.structurelib.structure.StructureUtility;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Dyeable full blocks. StructureLib checks each candidate before it consumes the matching stack. */
final class DecorElement<T> implements IStructureElement<T> {
    private final Layout.Part part;
    private final IStructureElement<T> sample;
    private final BlocksToPlace choices;

    DecorElement(Layout.Part part) {
        this.part = part;
        sample = StructureUtility.ofBlock(part.block, part.meta);
        // Keep the original cyan first for the preview and creative construction.
        List<ItemStack> items = new ArrayList<>(17);
        items.add(new ItemStack(part.block, 1, part.meta));
        for (int dye = 0; dye < 16; dye++) {
            if (dye != part.meta) {
                items.add(new ItemStack(part.block, 1, dye));
            }
        }
        if (part == Layout.Part.W) {
            items.add(new ItemStack(Layout.Part.PLAIN_GLASS, 1, 0));
        }
        choices = BlocksToPlace.create(Collections.unmodifiableList(items));
    }

    @Override
    public boolean check(T machine, World world, int x, int y, int z) {
        return part.matches(world.func_147439_a(x, y, z), world.func_72805_g(x, y, z));
    }

    @Override
    public boolean couldBeValid(T machine, World world, int x, int y, int z, ItemStack trigger) {
        return check(machine, world, x, y, z);
    }

    @Override
    public boolean spawnHint(T machine, World world, int x, int y, int z, ItemStack trigger) {
        return sample.spawnHint(machine, world, x, y, z, trigger);
    }

    @Override
    public boolean placeBlock(T machine, World world, int x, int y, int z, ItemStack trigger) {
        return check(machine, world, x, y, z) || sample.placeBlock(machine, world, x, y, z, trigger);
    }

    @Override
    public BlocksToPlace getBlocksToPlace(T machine, World world, int x, int y, int z,
        ItemStack trigger, AutoPlaceEnvironment env) {
        return choices;
    }

    @Override
    public List<String> getDescription(T machine) {
        return Collections.singletonList(RewardIndustry.tr("gri.decor." + part.symbol));
    }
}
