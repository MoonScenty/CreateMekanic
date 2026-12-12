package me.moonscenty.createmekanic.content.condensentrator;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.fluid.SmartFluidTank;
import com.simibubi.create.foundation.utility.CreateLang;

import me.moonscenty.createmekanic.content.machine.BasinCarryingBlockEntity;
import me.moonscenty.createmekanic.foundation.SidedChemicalAccess;

import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.chemical.IMekanismChemicalHandler;
import mekanism.api.chemical.attribute.ChemicalAttributeValidator;
import mekanism.api.functions.ConstantPredicates;
import mekanism.api.recipes.RotaryRecipe;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.recipe.MekanismRecipeType;

import net.createmod.catnip.lang.LangBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * Mekanism: Rotary Condensentrator. 기체를 액체로, 액체를 기체로. 레시피는 Mekanism의
 * {@code mekanism:rotary}를 그대로 쓴다.
 *
 * <p>Mekanism은 버튼으로 방향을 고른다. 여기서는 기계가 단 Basin 아래 블록이 정한다. Basin은 기계 바로
 * 아래 칸에 그려지므로, 그 블록은 두 칸 아래({@link #HEATER_OFFSET})에 둔다:</p>
 * <ul>
 *   <li>{@link Mode#CONDENSENTRATING} - Packed Ice: 기체 탱크의 내용물이 유체 탱크의 액체가 된다.</li>
 *   <li>{@link Mode#DECONDENSENTRATING} - 가열(불 붙은 Blaze Burner) 이상: 유체 탱크의 내용물이 기체가 된다.</li>
 * </ul>
 * <p>그 밖에는 아무 일도 하지 않는다.</p>
 *
 * <p>유체 탱크 하나와 기체 탱크 하나, 둘 다 Mekanism처럼 {@value #CAPACITY}mB이고 모든 면에서 양방향이다:
 * 어느 방향으로 돌든 하나가 입력이고 다른 하나가 출력이므로, 관은 어느 쪽이든 채우고 뺄 수 있다. 각 탱크는
 * rotary 레시피가 시작하는 것만 받는다. 물려받은 아이템 칸은 쓰지 않는다.</p>
 *
 * <p>Mekanism처럼 묶음이 아니라 연속으로 돈다: 매 틱 {@value #RPM_PER_OPERATION} RPM마다 레시피 한 번씩(최소
 * 한 번), 입력과 출력 자리가 허락하는 만큼. Basin이 끼워져 있고 축이 돌 때만 돈다.</p>
 */
public class MechanicalCondensentratorBlockEntity extends BasinCarryingBlockEntity implements IMekanismChemicalHandler {

    /** 각 탱크의 용량(mB). Rotary Condensentrator의 10버킷. */
    public static final int CAPACITY = 10_000;

    /** 틱당 레시피를 한 번 더 돌리게 하는 축 속도. */
    public static final int RPM_PER_OPERATION = 8;

    /** 방향을 정하는 블록의 위치: 기계에서 몇 칸 아래인지. 바로 아래 칸에는 Basin이 그려진다. */
    public static final int HEATER_OFFSET = 2;

    public enum Mode {
        /** 기체 → 액체. Packed Ice 위에서. */
        CONDENSENTRATING,
        /** 액체 → 기체. 가열 이상에서. */
        DECONDENSENTRATING
    }

    /** 액체 쪽. 기계가 어느 방향으로 돌든 밖에서 채우거나 뺄 수 있다. */
    public SmartFluidTankBehaviour fluidTank;
    private IFluidHandler fluidCapability;

    /** 기체 쪽도 같다. 방사성 기체도 받는다 - 육불화 우라늄에 rotary 레시피가 있다. */
    public final IChemicalTank chemicalTank = BasicChemicalTank.createModern(CAPACITY,
            ConstantPredicates.alwaysTrue(), ConstantPredicates.alwaysTrue(), this::isValidChemical,
            ChemicalAttributeValidator.ALWAYS_ALLOW, this);

    private final List<IChemicalTank> chemicalTanks = List.of(chemicalTank);

    /** 이번 틱에 레시피가 돌았는지 - 테이블을 돌리는 것. 동기화된다. */
    private boolean converting;
    private boolean chemicalDirty;

    public MechanicalCondensentratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        fluidTank = new SmartFluidTankBehaviour(SmartFluidTankBehaviour.TYPE, this, 1, CAPACITY, false);
        behaviours.add(fluidTank);
        fluidCapability = new RotaryFluidHandler(fluidTank.getCapability());
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event,
            BlockEntityType<MechanicalCondensentratorBlockEntity> type) {
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK, type,
                (be, side) -> be.fluidCapability);
        event.registerBlockEntity(Capabilities.CHEMICAL.block(), type, (be, side) -> new SidedChemicalAccess(be, side));
    }

    // --- BasinCarryingBlockEntity의 묶음 처리는 쓰지 않는다 -----------------------------------------

    @Override
    protected boolean isValidInput(ItemStack stack) {
        return false;
    }

    @Nullable
    @Override
    protected Recipe<?> findRecipe() {
        return null;
    }

    @Override
    protected boolean applyRecipe(Recipe<?> recipe) {
        return false;
    }

    @Override
    protected int getProcessingDuration(Recipe<?> recipe) {
        return 0;
    }

    // --- 처리 -----------------------------------------------------------------------------------

    /** Basin 아래 블록이 고르는 방향. 어느 쪽도 아니면 null. */
    @Nullable
    public Mode getMode() {
        if (level == null)
            return null;
        BlockState below = level.getBlockState(worldPosition.below(HEATER_OFFSET));
        if (below.is(Blocks.PACKED_ICE))
            return Mode.CONDENSENTRATING;
        HeatLevel heat = BasinBlockEntity.getHeatLevelOf(below);
        if (HeatCondition.HEATED.testBlazeBurner(heat))
            return Mode.DECONDENSENTRATING;
        return null;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        boolean ran = false;
        if (hasBasin() && getSpeed() != 0) {
            int operations = Math.max(1, (int) Math.abs(getSpeed()) / RPM_PER_OPERATION);
            Mode mode = getMode();
            if (mode == Mode.CONDENSENTRATING)
                ran = condensentrate(operations);
            else if (mode == Mode.DECONDENSENTRATING)
                ran = decondensentrate(operations);
        }

        if (ran != converting) {
            converting = ran;
            sendData();
        }
    }

    /** 기체 탱크에서 유체 탱크로. */
    private boolean condensentrate(int operations) {
        ChemicalStack held = chemicalTank.getStack();
        if (held.isEmpty())
            return false;
        RotaryRecipe recipe = MekanismRecipeType.ROTARY.getInputCache().findFirstRecipe(level, held);
        if (recipe == null || !recipe.hasChemicalToFluid())
            return false;

        ChemicalStack perRun = recipe.getChemicalInput().getMatchingInstance(held);
        if (perRun.isEmpty())
            return false;
        FluidStack product = recipe.getFluidOutput(perRun);
        if (product.isEmpty())
            return false;

        SmartFluidTank tank = fluidTank.getPrimaryHandler();
        long runs = Math.min(operations, held.getAmount() / perRun.getAmount());
        int room = tank.fill(product.copyWithAmount(CAPACITY), FluidAction.SIMULATE);
        runs = Math.min(runs, room / product.getAmount());
        if (runs <= 0)
            return false;

        chemicalTank.extract(perRun.getAmount() * runs, Action.EXECUTE, AutomationType.INTERNAL);
        tank.fill(product.copyWithAmount((int) (product.getAmount() * runs)), FluidAction.EXECUTE);
        return true;
    }

    /** 유체 탱크에서 기체 탱크로. */
    private boolean decondensentrate(int operations) {
        SmartFluidTank tank = fluidTank.getPrimaryHandler();
        FluidStack held = tank.getFluid();
        if (held.isEmpty())
            return false;
        RotaryRecipe recipe = MekanismRecipeType.ROTARY.getInputCache().findFirstRecipe(level, held);
        if (recipe == null || !recipe.hasFluidToChemical())
            return false;

        FluidStack perRun = recipe.getFluidInput().getMatchingInstance(held);
        if (perRun.isEmpty())
            return false;
        ChemicalStack product = recipe.getChemicalOutput(perRun);
        if (product.isEmpty())
            return false;

        long runs = Math.min(operations, held.getAmount() / perRun.getAmount());
        ChemicalStack remainder = chemicalTank.insert(product.copyWithAmount(CAPACITY), Action.SIMULATE,
                AutomationType.INTERNAL);
        long room = CAPACITY - remainder.getAmount();
        runs = Math.min(runs, room / product.getAmount());
        if (runs <= 0)
            return false;

        tank.drain(perRun.getAmount() * (int) runs, FluidAction.EXECUTE);
        chemicalTank.insert(product.copyWithAmount(product.getAmount() * runs), Action.EXECUTE,
                AutomationType.INTERNAL);
        return true;
    }

    /** 이게 참인 동안 테이블이 돈다 - {@link #getSpinAngle} 참고. */
    public boolean isConverting() {
        return converting;
    }

    /**
     * 레시피가 도는 동안 테이블이 수직축으로 돈 각도(도). 축이 어느 쪽으로 돌든 위에서 봐서 시계 방향 -
     * Minecraft의 위쪽 축으로는 음수 - 으로, 축 속도의 부품에 대한 Create의 비율(RPM당 틱마다 0.3도)로 돈다.
     * 멈추면 테이블은 반듯하게 선다.
     */
    public float getSpinAngle(float renderTime) {
        if (!converting)
            return 0;
        return -(renderTime * Math.abs(getSpeed()) * 0.3f % 360);
    }

    // --- 탱크 -----------------------------------------------------------------------------------

    private boolean isValidChemical(ChemicalStack stack) {
        return level == null || MekanismRecipeType.ROTARY.getInputCache().containsInput(level, stack);
    }

    private boolean isValidFluid(FluidStack stack) {
        return level == null || MekanismRecipeType.ROTARY.getInputCache().containsInput(level, stack);
    }

    @Override
    public List<IChemicalTank> getChemicalTanks(@Nullable Direction side) {
        return chemicalTanks;
    }

    /** 튜브는 매 틱 기체를 옮기므로 동기화는 {@link #lazyTick}에서 묶어서 한다. */
    @Override
    public void onContentsChanged() {
        setChanged();
        chemicalDirty = true;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (chemicalDirty && level != null && !level.isClientSide) {
            chemicalDirty = false;
            sendData();
        }
    }

    /** 관이 보는 유체 탱크: 양방향이지만 rotary 레시피가 시작하는 유체만 받는다. */
    private class RotaryFluidHandler implements IFluidHandler {

        private final IFluidHandler tank;

        RotaryFluidHandler(IFluidHandler tank) {
            this.tank = tank;
        }

        @Override
        public int getTanks() {
            return tank.getTanks();
        }

        @Override
        public FluidStack getFluidInTank(int index) {
            return tank.getFluidInTank(index);
        }

        @Override
        public int getTankCapacity(int index) {
            return tank.getTankCapacity(index);
        }

        @Override
        public boolean isFluidValid(int index, FluidStack stack) {
            return isValidFluid(stack) && tank.isFluidValid(index, stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return isValidFluid(resource) ? tank.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return tank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return tank.drain(maxDrain, action);
        }
    }

    // --- 저장·표시 ------------------------------------------------------------------------------

    @Override
    protected AABB createRenderBoundingBox() {
        // Basin이 한 칸 아래에 매달려 있다.
        return new AABB(worldPosition).expandTowards(0, -1.5, 0);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("ChemicalTank", chemicalTank.serializeNBT(registries));
        if (clientPacket)
            compound.putBoolean("Converting", converting);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (compound.contains("ChemicalTank"))
            chemicalTank.deserializeNBT(registries, compound.getCompound("ChemicalTank"));
        if (clientPacket)
            converting = compound.getBoolean("Converting");
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);

        FluidStack fluid = fluidTank.getPrimaryHandler().getFluid();
        if (!fluid.isEmpty()) {
            CreateLang.text("")
                    .add(CreateLang.fluidName(fluid))
                    .style(ChatFormatting.GRAY)
                    .forGoggles(tooltip);
            amount(fluid.getAmount()).forGoggles(tooltip, 1);
            added = true;
        }

        ChemicalStack chemical = chemicalTank.getStack();
        if (!chemical.isEmpty()) {
            CreateLang.text("")
                    .add(Component.translatable(chemical.getChemical().getTranslationKey()))
                    .style(ChatFormatting.GRAY)
                    .forGoggles(tooltip);
            amount(chemical.getAmount()).forGoggles(tooltip, 1);
            added = true;
        }
        return added;
    }

    private static LangBuilder amount(long amount) {
        return CreateLang.number(amount)
                .add(CreateLang.text(" / "))
                .add(CreateLang.number(CAPACITY))
                .add(CreateLang.text("mB"))
                .style(ChatFormatting.GOLD);
    }
}
