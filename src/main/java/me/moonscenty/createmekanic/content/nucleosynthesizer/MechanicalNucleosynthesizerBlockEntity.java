package me.moonscenty.createmekanic.content.nucleosynthesizer;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import me.moonscenty.createmekanic.content.vat.VatBlockEntity;
import me.moonscenty.createmekanic.foundation.MekanismRecipes;
import me.moonscenty.createmekanic.foundation.SidedChemicalAccess;

import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.chemical.IMekanismChemicalHandler;
import mekanism.api.recipes.NucleosynthesizingRecipe;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.common.tile.machine.TileEntityAntiprotonicNucleosynthesizer;

import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Mekanism Antiprotonic Nucleosynthesizer의 회전력 버전. 레시피는 Mekanism의 {@code mekanism:nucleosynthesizing}을
 * 그대로 쓴다. 구조는 {@code MechanicalInjectionChamberBlockEntity}와 같고, 레시피 종류와 가공 시간만 다르다.
 *
 * <p>아이템은 다른 Vat처럼 아래 Basin에서, 화학 물질은 이 기계의 탱크에서 가져온다. 결과물은 Basin
 * 출력 칸으로 가고 Basin 필터를 따른다.</p>
 *
 * <p>Create 유체 탱크가 아닌 Mekanism 화학 탱크다. 반물질은 유체 형태가 없어서 Create 파이프로는 옮길
 * 수 없으므로 가압 튜브로 받는다.</p>
 */
public class MechanicalNucleosynthesizerBlockEntity extends VatBlockEntity implements IMekanismChemicalHandler {

    /** 헤드가 Vat의 쉬는 위치(7px)에서 더 내려가는 거리. Mixer의 거의 한 블록 대신 10px만 누른다. */
    private static final float PLUNGE_AMPLITUDE = 10 / 16f;

    /** 탱크 용량(mB). 반물질 펠릿 하나 분량이다. 레시피는 한 번에 1~5mB를 쓴다. */
    public static final long CAPACITY = 1000;

    /** nucleosynthesizing 레시피에 쓰이는 화학 물질(반물질)만 받는다. */
    public final IChemicalTank chemicalTank = BasicChemicalTank.inputModern(CAPACITY, this::isValidChemical, this);

    private final List<IChemicalTank> tanks = List.of(chemicalTank);

    /** 탱크가 차 보이는 정도. 실제 양을 부드럽게 따라간다. */
    public final LerpedFloat fillLevel = LerpedFloat.linear()
            .startWithValue(0)
            .chase(0, .25f, Chaser.EXP);

    public MechanicalNucleosynthesizerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event,
            BlockEntityType<MechanicalNucleosynthesizerBlockEntity> type) {
        event.registerBlockEntity(Capabilities.CHEMICAL.block(), type, (be, side) -> new SidedChemicalAccess(be, side));
    }

    /**
     * 탱크의 리스너이기도 하다. Basin 검사기는 Basin이 바뀔 때만 깨어나는데, 튜브가 탱크를 채우는 것은
     * 그게 아니다. 이게 없으면 Basin을 미리 채워 둔 기계가 Basin이 다시 바뀔 때까지 가만히 있는다.
     */
    @Override
    public void onContentsChanged() {
        setChanged();
        if (basinChecker != null)
            basinChecker.scheduleUpdate();
    }

    @Override
    public List<IChemicalTank> getChemicalTanks(@Nullable Direction side) {
        return tanks;
    }

    public ChemicalStack getStoredChemical() {
        return chemicalTank.getStack();
    }

    public float getFillFraction() {
        return chemicalTank.isEmpty() ? 0 : chemicalTank.getStored() / (float) CAPACITY;
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && level.isClientSide) {
            fillLevel.chase(getFillFraction(), .25f, Chaser.EXP);
            fillLevel.tickChaser();
        }
    }

    /** Vat의 곡선을 그대로 쓰되 폭만 줄인다. "플런저가 움직였다"로만 읽히면 된다. */
    @Override
    public float getRenderedHeadOffset(float partialTicks) {
        float hump = super.getRenderedHeadOffset(partialTicks) - 7 / 16f;
        return 7 / 16f + hump * PLUNGE_AMPLITUDE;
    }

    // --- 레시피 ---------------------------------------------------------------------------------

    private boolean isValidChemical(ChemicalStack stack) {
        return level != null && MekanismRecipeType.NUCLEOSYNTHESIZING.getInputCache().containsInputB(level, stack);
    }

    @Override
    protected List<Recipe<?>> getMatchingRecipes() {
        List<Recipe<?>> list = new ArrayList<>();
        if (level == null)
            return list;
        ChemicalStack chemical = getStoredChemical();
        if (chemical.isEmpty())
            return list;
        BasinBlockEntity basin = getBasin().orElse(null);
        if (basin == null)
            return list;

        for (ItemStack item : pooledInputs(basin)) {
            NucleosynthesizingRecipe recipe = MekanismRecipeType.NUCLEOSYNTHESIZING.getInputCache()
                    .findFirstRecipe(level, item, chemical);
            if (recipe != null && matchBasinRecipe(recipe)) {
                list.add(recipe);
                break;
            }
        }
        return list;
    }

    /** Basin의 아이템, 탱크의 한 번 분량, Basin 필터, 출력 자리가 모두 맞아야 헤드가 내려온다. */
    @Override
    protected <I extends RecipeInput> boolean matchBasinRecipe(Recipe<I> recipe) {
        if (!(recipe instanceof NucleosynthesizingRecipe nucleosynthesizing))
            return false;
        BasinBlockEntity basin = getBasin().orElse(null);
        return basin != null && prepare(basin, nucleosynthesizing) != null;
    }

    /** 이번에 쓸 아이템과 결과. 하나라도 안 맞으면 null. */
    @Nullable
    private Craft prepare(BasinBlockEntity basin, NucleosynthesizingRecipe recipe) {
        if (level == null)
            return null;
        ChemicalStack chemical = getStoredChemical();
        if (!recipe.getChemicalInput().testType(chemical)
                || chemical.getAmount() < MekanismRecipes.totalChemicalCost(recipe, chemical))
            return null;

        for (ItemStack item : pooledInputs(basin)) {
            if (!recipe.getItemInput().test(item))
                continue;
            ItemStack used = recipe.getItemInput().getMatchingInstance(item);
            ItemStack result = recipe.getOutput(used, recipe.getChemicalInput().getMatchingInstance(chemical));
            if (result.isEmpty())
                return null;
            FilteringBehaviour filter = basin.getFilter();
            if (filter == null || !filter.test(result))
                return null;
            if (!basin.acceptOutputs(List.of(result.copy()), List.of(), true))
                return null;
            return new Craft(used, result);
        }
        return null;
    }

    private record Craft(ItemStack used, ItemStack result) {}

    @Override
    protected boolean applyRecipe(BasinBlockEntity basin, Recipe<?> recipe) {
        if (!(recipe instanceof NucleosynthesizingRecipe nucleosynthesizing))
            return false;
        Craft craft = prepare(basin, nucleosynthesizing);
        if (craft == null)
            return false;

        chemicalTank.extract(MekanismRecipes.totalChemicalCost(nucleosynthesizing, getStoredChemical()), Action.EXECUTE,
                AutomationType.INTERNAL);
        consumeInput(basin, craft.used());
        basin.acceptOutputs(List.of(craft.result().copy()), List.of(), false);
        return true;
    }

    /** 레시피마다 정해진 Mekanism 가공 시간(200~1250틱). Vat의 계산식이 RPM에 맞춰 줄인다. */
    @Override
    protected int getProcessingDuration(Recipe<?> recipe) {
        return recipe instanceof NucleosynthesizingRecipe nucleosynthesizing ? nucleosynthesizing.getDuration()
                : TileEntityAntiprotonicNucleosynthesizer.BASE_TICKS_REQUIRED;
    }

    /** {@link #getMatchingRecipes}를 직접 구현하므로 Create의 레시피 캐시는 쓰이지 않는다. */
    @Override
    protected boolean matchStaticFilters(RecipeHolder<? extends Recipe<?>> recipe) {
        return recipe.value() instanceof NucleosynthesizingRecipe;
    }

    @Override
    protected Object getRecipeCacheKey() {
        return MekanismRecipeType.NUCLEOSYNTHESIZING;
    }

    // --- 저장 -----------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("ChemicalTank", chemicalTank.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (compound.contains("ChemicalTank"))
            chemicalTank.deserializeNBT(registries, compound.getCompound("ChemicalTank"));
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);

        ChemicalStack held = getStoredChemical();
        if (held.isEmpty())
            return true;

        CreateLang.text("")
                .add(Component.translatable(held.getChemical().getTranslationKey()))
                .style(ChatFormatting.GRAY)
                .forGoggles(tooltip);
        CreateLang.number(held.getAmount())
                .add(CreateLang.text(" / "))
                .add(CreateLang.number(CAPACITY))
                .add(CreateLang.text("mB"))
                .style(ChatFormatting.GOLD)
                .forGoggles(tooltip, 1);
        return true;
    }
}
