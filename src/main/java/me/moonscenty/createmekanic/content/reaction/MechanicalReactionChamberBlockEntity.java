package me.moonscenty.createmekanic.content.reaction;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import me.moonscenty.createmekanic.content.vat.VatBlockEntity;
import me.moonscenty.createmekanic.foundation.CMChemicalTanks;
import me.moonscenty.createmekanic.foundation.SidedChemicalAccess;

import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.chemical.IMekanismChemicalHandler;
import mekanism.api.recipes.PressurizedReactionRecipe;
import mekanism.api.recipes.PressurizedReactionRecipe.PressurizedReactionRecipeOutput;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.recipe.MekanismRecipeType;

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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * Mekanism Pressurized Reaction Chamber의 회전력 버전. 레시피는 Mekanism의 {@code mekanism:reaction}을
 * 그대로 쓴다.
 *
 * <p>Mekanism의 반응실은 아이템·유체·기체를 받아 아이템과 기체를 내놓는다. 셋은 갈 수 있는 곳으로 간다:
 * 아래 <b>Basin</b>이 유체와 아이템을 담고 아이템 결과를 받으며, 반응실은 <b>기체 탱크 두 개</b>를
 * 갖는다 - 반응이 꺼내 쓰는 것과 채우는 것. Basin은 Mekanism 화학 물질을 담을 수 없다.</p>
 *
 * <p>자기가 일하는 Basin 위에 앉아 있으므로 두 칸이 아니라 한 칸 아래를 본다.</p>
 */
public class MechanicalReactionChamberBlockEntity extends VatBlockEntity implements IMekanismChemicalHandler {

    /** 탱크 용량(mB). Mekanism 기본 레시피 중 가장 많이 쓰는 것(1000mB)이 한 번에 들어간다. */
    public static final long CAPACITY = 1000;

    /**
     * 반응이 꺼내 쓰는 탱크. 튜브로 채우고, 밖에서 꺼낼 수는 없다. 반응 레시피에 쓰이는 기체만 받는다.
     * 플루토늄·폴로늄 반응이 있으므로 방사성 물질도 받는다.
     */
    public final IChemicalTank inputGasTank = CMChemicalTanks.radioactiveInput(CAPACITY, this::isValidChemical, this);

    /** 반응이 채우는 탱크. 반대로 튜브로만 비운다. */
    public final IChemicalTank outputGasTank = BasicChemicalTank.output(CAPACITY, this);

    private final List<IChemicalTank> tanks = List.of(inputGasTank, outputGasTank);

    public MechanicalReactionChamberBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /**
     * 요청받은 면에 묶어서 내준다 - {@link SidedChemicalAccess} 참고. 탱크는 밖에서 오는 요청일 때만 잘못된
     * 방향(입력 탱크 빼기, 출력 탱크 넣기)을 거부하므로, 면 없이 내주면 그 거부가 의미를 잃는다.
     */
    public static void registerCapabilities(RegisterCapabilitiesEvent event,
            BlockEntityType<MechanicalReactionChamberBlockEntity> type) {
        event.registerBlockEntity(Capabilities.CHEMICAL.block(), type, (be, side) -> new SidedChemicalAccess(be, side));
    }

    /** 두 탱크를 모든 면에. 어느 탱크에 닿을지는 탱크 스스로 정한다. */
    @Override
    public List<IChemicalTank> getChemicalTanks(@Nullable Direction side) {
        return tanks;
    }

    /**
     * 기체가 들어오면 Basin이 바뀐 것처럼 다시 일을 찾는다. 쉬고 있을 때 클라이언트가 탱크 소식을 듣는
     * 유일한 길이기도 하다 - 이게 없으면 고글에 기체가 보이지 않는다.
     */
    @Override
    public void onContentsChanged() {
        notifyUpdate();
        if (basinChecker != null)
            basinChecker.scheduleUpdate();
    }

    /** 두 칸 아래가 아니라 바로 아래 블록. 이 기계는 Basin 위에 틈 없이 앉는다. */
    @Override
    protected Optional<BasinBlockEntity> getBasin() {
        if (level == null)
            return Optional.empty();
        BlockEntity basin = level.getBlockEntity(worldPosition.below());
        return basin instanceof BasinBlockEntity found ? Optional.of(found) : Optional.empty();
    }

    /**
     * Basin이 위를 이만큼 보지 않으므로 이쪽에서 내려다본다.
     *
     * <p>Create의 Basin은 무언가 들어오면 기계에 알리지만, 그 기계를 두 칸 위에서 찾는다. 이 기계는 바로
     * 위에 있어서 플레이어가 넣은 석탄과 물을 듣지 못하고, 튜브가 입력 탱크를 가득 채워 둔 상태면 아무것도
     * 바뀌지 않아 기계가 가만히 있는다. 10틱 간격 폴링이 그 첫 출발을 맡는다. 한 번 돌기 시작하면
     * {@code applyBasinRecipe}가 Basin에 묻지 않고 바로 다음 배치로 이어간다.</p>
     */
    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide || isRunning())
            return;
        if (getBasin().isPresent())
            basinChecker.scheduleUpdate();
    }

    // --- 레시피 ---------------------------------------------------------------------------------

    private boolean isValidChemical(ChemicalStack stack) {
        return level != null && MekanismRecipeType.REACTION.getInputCache().containsInputC(level, stack);
    }

    /** Basin 입력 탱크의 유체들. */
    private static List<FluidStack> basinFluids(BasinBlockEntity basin) {
        IFluidHandler tanks = basin.getTanks().getFirst().getCapability();
        List<FluidStack> fluids = new ArrayList<>();
        for (int i = 0; i < tanks.getTanks(); i++) {
            FluidStack held = tanks.getFluidInTank(i);
            if (!held.isEmpty())
                fluids.add(held.copy());
        }
        return fluids;
    }

    @Override
    protected List<Recipe<?>> getMatchingRecipes() {
        List<Recipe<?>> list = new ArrayList<>();
        if (level == null)
            return list;
        ChemicalStack chemical = inputGasTank.getStack();
        if (chemical.isEmpty())
            return list;
        BasinBlockEntity basin = getBasin().orElse(null);
        if (basin == null)
            return list;

        for (FluidStack fluid : basinFluids(basin))
            for (ItemStack item : pooledInputs(basin)) {
                PressurizedReactionRecipe recipe = MekanismRecipeType.REACTION.getInputCache()
                        .findFirstRecipe(level, item, fluid, chemical);
                if (recipe != null && matchBasinRecipe(recipe)) {
                    list.add(recipe);
                    return list;
                }
            }
        return list;
    }

    /** 입력 기체, Basin의 유체와 아이템, 출력 자리(Basin과 출력 탱크), Basin 필터가 모두 맞아야 한다. */
    @Override
    protected <I extends RecipeInput> boolean matchBasinRecipe(Recipe<I> recipe) {
        if (!(recipe instanceof PressurizedReactionRecipe reaction))
            return false;
        BasinBlockEntity basin = getBasin().orElse(null);
        return basin != null && prepare(basin, reaction) != null;
    }

    /** 이번에 쓸 세 입력과 결과. 하나라도 안 맞으면 null. */
    @Nullable
    private Craft prepare(BasinBlockEntity basin, PressurizedReactionRecipe recipe) {
        ChemicalStack chemical = inputGasTank.getStack();
        if (!recipe.getInputChemical().test(chemical))
            return null;

        FluidStack fluid = basinFluids(basin).stream()
                .filter(recipe.getInputFluid())
                .findFirst()
                .orElse(FluidStack.EMPTY);
        if (fluid.isEmpty())
            return null;
        ItemStack item = pooledInputs(basin).stream()
                .filter(recipe.getInputSolid())
                .findFirst()
                .orElse(ItemStack.EMPTY);
        if (item.isEmpty())
            return null;

        ItemStack usedItem = recipe.getInputSolid().getMatchingInstance(item);
        FluidStack usedFluid = recipe.getInputFluid().getMatchingInstance(fluid);
        ChemicalStack usedChemical = recipe.getInputChemical().getMatchingInstance(chemical);
        PressurizedReactionRecipeOutput output = recipe.getOutput(usedItem, usedFluid, usedChemical);

        List<ItemStack> items = output.item().isEmpty() ? List.of() : List.of(output.item().copy());
        if (!items.isEmpty()) {
            FilteringBehaviour filter = basin.getFilter();
            if (filter == null || !filter.test(output.item()))
                return null;
        }
        if (!basin.acceptOutputs(items, List.of(), true))
            return null;
        if (!output.chemical().isEmpty()
                && !outputGasTank.insert(output.chemical(), Action.SIMULATE, AutomationType.INTERNAL).isEmpty())
            return null;
        return new Craft(usedItem, usedFluid, usedChemical, output);
    }

    private record Craft(ItemStack item, FluidStack fluid, ChemicalStack chemical,
            PressurizedReactionRecipeOutput output) {}

    @Override
    protected boolean applyRecipe(BasinBlockEntity basin, Recipe<?> recipe) {
        if (!(recipe instanceof PressurizedReactionRecipe reaction))
            return false;
        Craft craft = prepare(basin, reaction);
        if (craft == null)
            return false;

        consumeInput(basin, craft.item());
        basin.getTanks().getFirst().getCapability().drain(craft.fluid(), FluidAction.EXECUTE);
        inputGasTank.extract(craft.chemical().getAmount(), Action.EXECUTE, AutomationType.INTERNAL);

        ItemStack madeItem = craft.output().item();
        if (!madeItem.isEmpty())
            basin.acceptOutputs(List.of(madeItem.copy()), List.of(), false);
        ChemicalStack madeChemical = craft.output().chemical();
        if (!madeChemical.isEmpty())
            outputGasTank.insert(madeChemical, Action.EXECUTE, AutomationType.INTERNAL);
        return true;
    }

    /** Mekanism 레시피에 적힌 반응 시간. */
    @Override
    protected int getProcessingDuration(Recipe<?> recipe) {
        return recipe instanceof PressurizedReactionRecipe reaction ? reaction.getDuration() : 100;
    }

    /** {@link #getMatchingRecipes}를 직접 구현하므로 Create의 레시피 캐시는 쓰이지 않는다. */
    @Override
    protected boolean matchStaticFilters(RecipeHolder<? extends Recipe<?>> recipe) {
        return recipe.value() instanceof PressurizedReactionRecipe;
    }

    @Override
    protected Object getRecipeCacheKey() {
        return MekanismRecipeType.REACTION;
    }

    // --- 표시·저장 ------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        describe(tooltip, inputGasTank);
        describe(tooltip, outputGasTank);
        return true;
    }

    private static void describe(List<Component> tooltip, IChemicalTank tank) {
        ChemicalStack held = tank.getStack();
        if (held.isEmpty())
            return;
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
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("InputGas", inputGasTank.serializeNBT(registries));
        compound.put("OutputGas", outputGasTank.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (compound.contains("InputGas"))
            inputGasTank.deserializeNBT(registries, compound.getCompound("InputGas"));
        if (compound.contains("OutputGas"))
            outputGasTank.deserializeNBT(registries, compound.getCompound("OutputGas"));
        super.read(compound, registries, clientPacket);
    }
}
