package me.moonscenty.createmekanic.content.electrolyzer;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;

import me.moonscenty.createmekanic.content.vat.VatBlockEntity;
import me.moonscenty.createmekanic.foundation.SidedChemicalAccess;

import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.chemical.IMekanismChemicalHandler;
import mekanism.api.recipes.ElectrolysisRecipe;
import mekanism.api.recipes.ElectrolysisRecipe.ElectrolysisRecipeOutput;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.common.tile.machine.TileEntityElectrolyticSeparator;

import net.createmod.catnip.data.Couple;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * Mekanism Electrolytic Separator의 회전력 버전. 레시피는 Mekanism의 {@code mekanism:separating}을 그대로 쓴다.
 *
 * <p>아래 Basin의 유체(물, 소금물 등)를 갈라 두 기체를 만든다. Basin은 화학 물질을 담을 수 없으므로 결과는
 * 기계의 두 출력 탱크에 쌓인다: 레시피의 왼쪽 결과는 {@link #outputSides()}의 첫 면, 오른쪽 결과는 둘째 면
 * 탱크로. 각 탱크는 자기 면에서만 가압 튜브로 비울 수 있다. 물을 넣으면 한쪽으로 수소, 다른 쪽으로 산소가
 * 나온다.</p>
 *
 * <p>Mekanism 기계는 틱마다 한 번씩 가르므로(물 2mB) 헤드가 한 번 내려올 때 {@value #OPERATIONS_PER_PROCESS}번
 * 분량을 한꺼번에 처리한다. 유체나 탱크 자리가 모자라면 되는 만큼만 처리한다.</p>
 */
public class MechanicalElectrolyzerBlockEntity extends VatBlockEntity implements IMekanismChemicalHandler {

    /** 출력 탱크 하나의 용량(mB). Mekanism Electrolytic Separator와 같다. */
    public static final long CAPACITY = TileEntityElectrolyticSeparator.MAX_GAS;

    /** 한 번 처리할 때 돌리는 Mekanism 레시피 횟수. Mekanism 기계의 {@value}틱 분량이다. */
    public static final int OPERATIONS_PER_PROCESS = 100;

    /** 레시피의 왼쪽 결과. 레시피만 채우고, 밖에서는 빼기만 한다. */
    public final IChemicalTank leftTank = BasicChemicalTank.output(CAPACITY, this);
    /** 레시피의 오른쪽 결과. */
    public final IChemicalTank rightTank = BasicChemicalTank.output(CAPACITY, this);

    private final List<IChemicalTank> allTanks = List.of(leftTank, rightTank);

    /** 탱크가 바뀌었는데 아직 클라이언트에 보내지 않았는지. 튜브가 매 틱 빼 가도 lazyTick마다 한 번만 보낸다. */
    private boolean tanksDirty;

    public MechanicalElectrolyzerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** 축은 두 면에만 닿으므로, 나머지 면에만 탱크를 연다. 내부 요청(면 없음)은 두 탱크를 모두 본다. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event,
            BlockEntityType<MechanicalElectrolyzerBlockEntity> type) {
        event.registerBlockEntity(Capabilities.CHEMICAL.block(), type,
                (be, side) -> side == null || be.tankOn(side) != null ? new SidedChemicalAccess(be, side) : null);
    }

    /** 축과 수직인 두 옆면. 첫 면이 왼쪽 결과, 둘째 면이 오른쪽 결과의 출구다. */
    public Couple<Direction> outputSides() {
        Axis axis = getBlockState().hasProperty(MechanicalElectrolyzerBlock.HORIZONTAL_AXIS)
                ? getBlockState().getValue(MechanicalElectrolyzerBlock.HORIZONTAL_AXIS)
                : Axis.Z;
        return axis == Axis.Z ? Couple.create(Direction.WEST, Direction.EAST)
                : Couple.create(Direction.NORTH, Direction.SOUTH);
    }

    @Nullable
    private IChemicalTank tankOn(Direction side) {
        Couple<Direction> sides = outputSides();
        if (side == sides.getFirst())
            return leftTank;
        if (side == sides.getSecond())
            return rightTank;
        return null;
    }

    @Override
    public List<IChemicalTank> getChemicalTanks(@Nullable Direction side) {
        if (side == null)
            return allTanks;
        IChemicalTank tank = tankOn(side);
        return tank == null ? List.of() : List.of(tank);
    }

    /** 렌치로 돌려 축이 바뀌면 탱크가 열린 면도 바뀐다. 이웃 튜브가 쥐고 있는 capability를 버리게 한다. */
    @Override
    @SuppressWarnings("deprecation")
    public void setBlockState(BlockState state) {
        boolean axisChanged = state.hasProperty(MechanicalElectrolyzerBlock.HORIZONTAL_AXIS)
                && getBlockState().hasProperty(MechanicalElectrolyzerBlock.HORIZONTAL_AXIS)
                && state.getValue(MechanicalElectrolyzerBlock.HORIZONTAL_AXIS) != getBlockState()
                        .getValue(MechanicalElectrolyzerBlock.HORIZONTAL_AXIS);
        super.setBlockState(state);
        if (axisChanged && level != null)
            level.invalidateCapabilities(worldPosition);
    }

    /**
     * 탱크의 리스너이기도 하다. 탱크가 가득 차 멈춘 기계는 튜브가 탱크를 비웠다는 소식을 들어야 Basin에 유체가
     * 남아 있을 때 다시 출발한다.
     */
    @Override
    public void onContentsChanged() {
        setChanged();
        tanksDirty = true;
        if (basinChecker != null)
            basinChecker.scheduleUpdate();
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide || !tanksDirty)
            return;
        tanksDirty = false;
        sendData();
    }

    // --- 레시피 ---------------------------------------------------------------------------------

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
        BasinBlockEntity basin = getBasin().orElse(null);
        if (basin == null)
            return list;
        for (FluidStack fluid : basinFluids(basin)) {
            ElectrolysisRecipe recipe = MekanismRecipeType.SEPARATING.getInputCache().findFirstRecipe(level, fluid);
            if (recipe != null && matchBasinRecipe(recipe)) {
                list.add(recipe);
                break;
            }
        }
        return list;
    }

    /** Basin의 유체와 두 탱크의 자리가 모두 맞아야 헤드가 내려온다. */
    @Override
    protected <I extends RecipeInput> boolean matchBasinRecipe(Recipe<I> recipe) {
        if (!(recipe instanceof ElectrolysisRecipe separating))
            return false;
        BasinBlockEntity basin = getBasin().orElse(null);
        return basin != null && prepare(basin, separating) != null;
    }

    /** 이번에 쓸 유체와 두 결과, 되는 만큼의 횟수로 곱한 양. 한 번도 안 되면 null. */
    @Nullable
    private Craft prepare(BasinBlockEntity basin, ElectrolysisRecipe recipe) {
        FluidStack fluid = basinFluids(basin).stream()
                .filter(recipe)
                .findFirst()
                .orElse(FluidStack.EMPTY);
        if (fluid.isEmpty())
            return null;

        FluidStack perOperation = recipe.getInput().getMatchingInstance(fluid);
        if (perOperation.isEmpty())
            return null;
        ElectrolysisRecipeOutput output = recipe.getOutput(perOperation);

        int operations = Math.min(OPERATIONS_PER_PROCESS, fluid.getAmount() / perOperation.getAmount());
        operations = Math.min(operations, fits(leftTank, output.left(), operations));
        operations = Math.min(operations, fits(rightTank, output.right(), operations));
        if (operations <= 0)
            return null;

        return new Craft(perOperation.copyWithAmount(perOperation.getAmount() * operations),
                scaled(output.left(), operations), scaled(output.right(), operations));
    }

    private static ChemicalStack scaled(ChemicalStack perOperation, int operations) {
        return perOperation.isEmpty() ? ChemicalStack.EMPTY
                : perOperation.copyWithAmount(perOperation.getAmount() * operations);
    }

    /** 탱크에 들어가는 최대 횟수. 다른 기체가 들어 있으면 0. */
    private static int fits(IChemicalTank tank, ChemicalStack perOperation, int operations) {
        if (perOperation.isEmpty())
            return operations;
        long wanted = perOperation.getAmount() * operations;
        ChemicalStack remainder = tank.insert(perOperation.copyWithAmount(wanted), Action.SIMULATE,
                AutomationType.INTERNAL);
        return (int) ((wanted - remainder.getAmount()) / perOperation.getAmount());
    }

    private record Craft(FluidStack fluid, ChemicalStack left, ChemicalStack right) {}

    @Override
    protected boolean applyRecipe(BasinBlockEntity basin, Recipe<?> recipe) {
        if (!(recipe instanceof ElectrolysisRecipe separating))
            return false;
        Craft craft = prepare(basin, separating);
        if (craft == null)
            return false;
        basin.getTanks().getFirst().getCapability().drain(craft.fluid(), FluidAction.EXECUTE);
        if (!craft.left().isEmpty())
            leftTank.insert(craft.left(), Action.EXECUTE, AutomationType.INTERNAL);
        if (!craft.right().isEmpty())
            rightTank.insert(craft.right(), Action.EXECUTE, AutomationType.INTERNAL);
        return true;
    }

    /** 한 번에 {@value #OPERATIONS_PER_PROCESS}틱 분량을 처리하므로 기준 시간도 그만큼. */
    @Override
    protected int getProcessingDuration(Recipe<?> recipe) {
        return OPERATIONS_PER_PROCESS;
    }

    /** {@link #getMatchingRecipes}를 직접 구현하므로 Create의 레시피 캐시는 쓰이지 않는다. */
    @Override
    protected boolean matchStaticFilters(RecipeHolder<? extends Recipe<?>> recipe) {
        return recipe.value() instanceof ElectrolysisRecipe;
    }

    @Override
    protected Object getRecipeCacheKey() {
        return MekanismRecipeType.SEPARATING;
    }

    // --- 저장 -----------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("LeftTank", leftTank.serializeNBT(registries));
        compound.put("RightTank", rightTank.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (compound.contains("LeftTank"))
            leftTank.deserializeNBT(registries, compound.getCompound("LeftTank"));
        if (compound.contains("RightTank"))
            rightTank.deserializeNBT(registries, compound.getCompound("RightTank"));
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        addTankTooltip(tooltip, leftTank);
        addTankTooltip(tooltip, rightTank);
        return true;
    }

    private static void addTankTooltip(List<Component> tooltip, IChemicalTank tank) {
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
}
