package com.gri.machine;

import static com.gri.RewardIndustry.tr;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.concurrent.ConcurrentHashMap;

import com.gri.RewardIndustry;
import com.gri.structure.Layout;
import com.gtnewhorizon.structurelib.alignment.constructable.ChannelDataAccessor;
import com.gtnewhorizon.structurelib.alignment.constructable.ISurvivalConstructable;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;
import gregtech.api.enums.HatchElement;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.IIconContainer;
import gregtech.api.interfaces.IHasIndexedTexture;
import gregtech.api.interfaces.IHatchElement;
import gregtech.api.interfaces.INEIPreviewModifier;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.interfaces.tileentity.ICasingTextureProvider;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.metatileentity.implementations.MTEExtendedPowerMultiBlockBase;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMapBuilder;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.recipe.check.SimpleCheckRecipeResult;
import gregtech.api.render.TextureFactory;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTStructureUtility;
import gregtech.api.util.GTUtility;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.api.util.ParallelHelper;
import gregtech.common.misc.GTStructureChannels;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.ForgeDirection;

/** Shared GT controller behavior. Each concrete machine owns its layout, map and parallel rules. */
public abstract class BaseWorks extends MTEExtendedPowerMultiBlockBase<BaseWorks>
    implements ISurvivalConstructable, ICasingTextureProvider, INEIPreviewModifier {

    private static final int MAX_PARALLEL_DOUBLINGS = 4;
    private static final IIconContainer IDLE = Textures.BlockIcons.custom(RewardIndustry.ID, "console");
    private static final IIconContainer ACTIVE = Textures.BlockIcons.custom(RewardIndustry.ID, "console_on");
    private static final Map<Layout, IStructureDefinition<BaseWorks>> STRUCTURES = new ConcurrentHashMap<>();

    private final RecipeMap<?> recipeMap;
    private final int parallelLimit;
    private int stage;

    protected BaseWorks(int id, String name, String englishName, int maxInputs, int parallelLimit) {
        super(id, name, englishName);
        this.parallelLimit = parallelLimit;
        recipeMap = RecipeMapBuilder.of(name)
            .maxIO(maxInputs, 1, 1, 0)
            .minInputs(1, 1)
            .neiSpecialInfoFormatter(info -> Collections.singletonList(
                tr(name + ".stage" + info.recipe.mSpecialValue)))
            .build();
    }

    /** GT creates a new tile for every placement. Only the registered prototype creates a map. */
    protected BaseWorks(BaseWorks prototype) {
        super(prototype.mName);
        recipeMap = prototype.recipeMap;
        parallelLimit = prototype.parallelLimit;
    }

    protected abstract Layout layout();

    protected abstract int stageParallel(int poweredStage);

    protected abstract void addUnlocks(MultiblockTooltipBuilder tip);

    @Override
    public final RecipeMap<?> getRecipeMap() {
        return recipeMap;
    }

    @Override
    public final IStructureDefinition<BaseWorks> getStructureDefinition() {
        return STRUCTURES.computeIfAbsent(layout(), BaseWorks::defineStructure);
    }

    private static IStructureDefinition<BaseWorks> defineStructure(Layout layout) {
        StructureDefinition.Builder<BaseWorks> builder = StructureDefinition.builder();
        layout.addTo(builder);

        // The projector only targets the minimum. Zero keeps optional ports valid.
        Map<IHatchElement<? super BaseWorks>, Integer> sockets = new LinkedHashMap<>();
        sockets.put(HatchElement.Energy, 1);
        sockets.put(HatchElement.Maintenance, 1);
        sockets.put(HatchElement.InputBus, 0);
        sockets.put(HatchElement.OutputBus, 0);
        sockets.put(HatchElement.InputHatch, 0);
        sockets.put(HatchElement.OutputHatch, 0);

        int steelTexture = ((IHasIndexedTexture) Layout.steelBlock()).getTextureIndex(Layout.steelMeta());
        builder.addElement(Layout.SOCKET, GTStructureUtility.buildHatchAdder(BaseWorks.class)
            .atLeast(sockets)
            .casingIndex(steelTexture)
            .hint(1)
            .buildAndChain(Layout.steelBlock(), Layout.steelMeta()));
        return builder.build();
    }

    @Override
    public void onPreviewConstruct(ItemStack trigger) {
        // Use the steel fallback only in the simulated NEI build.
        if (trigger != null) {
            ChannelDataAccessor.unsetChannelData(trigger, GTStructureChannels.HATCH.get());
        }
    }

    private static int requestedStages(ItemStack stack) {
        return stack == null ? 1 : Math.max(1, Math.min(Layout.STAGES, stack.field_77994_a));
    }

    @Override
    public void construct(ItemStack stack, boolean hints) {
        int count = requestedStages(stack);
        for (int number = 1; number <= count; number++) {
            Layout.Piece piece = layout().stage(number);
            buildPiece(piece.name, stack, hints, piece.x, piece.y, piece.z);
        }
    }

    @Override
    public int survivalConstruct(ItemStack stack, int budget, ISurvivalBuildEnvironment env) {
        int count = requestedStages(stack);
        for (int number = 1; number <= count; number++) {
            Layout.Piece piece = layout().stage(number);
            int result = survivalBuildPiece(piece.name, stack, piece.x, piece.y, piece.z, budget, env, false);
            if (result >= 0) {
                return result;
            }
        }
        return -1;
    }

    @Override
    public void checkMachine(IGregTechTileEntity base, ItemStack stack, List<StructureError> errors) {
        // Never unlock a recipe from a stale value after a module is removed.
        stage = 0;
        Layout.Piece main = layout().stage(1);
        if (!checkPiece(main.name, main.x, main.y, main.z, errors)) {
            return;
        }
        checkHasEnergyHatch(errors);
        checkHatchMax(errors, HatchElement.Energy, 2);
        checkOneMaintenanceHatch(errors);
        if (!errors.isEmpty()) {
            return;
        }

        stage = 1;
        while (stage < Layout.STAGES && layout().stage(stage + 1).isComplete(
            base.getWorld(), getExtendedFacing(), base.getXCoord(), base.getYCoord(), base.getZCoord())) {
            stage++;
        }
    }

    private int poweredStage() {
        int available = stage;
        long voltage = getMaxInputVoltage();
        while (available > 0 && voltage < GTValues.V[Layout.requiredTier(available)]) {
            available--;
        }
        return available;
    }

    private int stageCap(int poweredStage) {
        return Math.min(parallelLimit, stageParallel(poweredStage));
    }

    @Override
    public final int getMaxParallelRecipes() {
        return stageCap(poweredStage());
    }

    protected int parallelForRecipe(GTRecipe recipe, long voltage, int cap) {
        int extraTiers = GTUtility.getTier(voltage) - GTUtility.getTier(recipe.mEUt);
        int doublings = Math.max(0, Math.min(extraTiers, MAX_PARALLEL_DOUBLINGS));
        return Math.min(cap, 1 << doublings);
    }

    @Override
    protected ProcessingLogic createProcessingLogic() {
        return new ProcessingLogic() {
            @Override
            protected CheckRecipeResult validateRecipe(GTRecipe recipe) {
                if (recipe.mSpecialValue > stage) {
                    return SimpleCheckRecipeResult.ofFailure("gri.stage" + recipe.mSpecialValue);
                }
                if (recipe.mEUt > availableVoltage) {
                    return CheckRecipeResultRegistry.insufficientVoltage(recipe.mEUt);
                }
                return CheckRecipeResultRegistry.SUCCESSFUL;
            }

            @Override
            protected ParallelHelper createParallelHelper(GTRecipe recipe) {
                return super.createParallelHelper(recipe)
                    .setMaxParallel(parallelForRecipe(recipe, availableVoltage, maxParallel));
            }
        }.setMaxParallelSupplier(this::getTrueParallel);
    }

    @Override
    public boolean supportsVoidProtection() {
        return true;
    }

    @Override
    public boolean supportsSingleRecipeLocking() {
        return true;
    }

    @Override
    public boolean supportsInputSeparation() {
        return true;
    }

    @Override
    public int getPollutionPerSecond(ItemStack part) {
        return 0;
    }

    @Override
    public String[] getInfoData() {
        String[] base = super.getInfoData();
        String[] data = Arrays.copyOf(base, base.length + 1);
        int powered = poweredStage();
        data[base.length] = tr("gri.progress") + " " + stage + "/" + Layout.STAGES + "  "
            + tr("gri.powered") + " " + powered + "/" + Layout.STAGES + "  "
            + tr("gri.parallel") + " " + stageCap(powered);
        return data;
    }

    @Override
    public ITexture getCasingTexture() {
        return TextureFactory.of(Layout.steelBlock(), Layout.steelMeta());
    }

    @Override
    public ITexture[] getTexture(IGregTechTileEntity base, ForgeDirection side, ForgeDirection front,
        int color, boolean active, boolean redstone) {
        ITexture metal = getCasingTexture();
        if (side != front) {
            return new ITexture[] {metal};
        }
        ITexture panel = TextureFactory.builder().addIcon(active ? ACTIVE : IDLE).extFacing().build();
        return new ITexture[] {metal, panel};
    }

    protected final String text(String key) {
        return tr(recipeMap.unlocalizedName + "." + key);
    }

    protected void addParallelInfo(MultiblockTooltipBuilder tip) {
        StringJoiner caps = new StringJoiner(" / ");
        for (int number = 1; number <= Layout.STAGES; number++) {
            caps.add(Integer.toString(stageCap(number)));
        }
        tip.addInfo(tr("gri.caps") + "  " + caps).addInfo(tr("gri.parallelRule"));
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        MultiblockTooltipBuilder tip = new MultiblockTooltipBuilder()
            .addInfo(text("description"))
            .addInfo(text("fluid"));
        addUnlocks(tip);
        addParallelInfo(tip);
        tip.addInfo(tr("gri.power"));
        tip.addStructureFooter(text("layout")).addStructureFooter(tr("gri.controller"));
        for (int number = 1; number <= Layout.STAGES; number++) {
            tip.addStructureFooter(text("stage" + number));
        }
        tip.addStructureFooter(text("decor"));
        for (String line : new String[] {"operate", "casings", "layer", "steel", "hatches", "buses"}) {
            tip.addStructureFooter(tr("gri." + line));
        }
        return tip.addStructureHint(tr("gri.slots"), 1).toolTipFinisher();
    }
}
