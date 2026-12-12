package me.moonscenty.createmekanic.content.washer;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import me.moonscenty.createmekanic.foundation.SidedChemicalAccess;

import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.chemical.IMekanismChemicalHandler;
import mekanism.api.recipes.FluidChemicalToChemicalRecipe;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.recipe.MekanismRecipeType;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * Mekanism: Chemical Washer. 더러운 슬러리를 물로 씻어 깨끗한 슬러리로. 레시피는 Mekanism의
 * {@code mekanism:washing}을 그대로 쓴다.
 *
 * <p>Vat과 달리 Basin이 아니라 자기 용기에 물을 담는다. 연결은 셋이다: 물은 Create 파이프로 물 탱크에,
 * 더러운 슬러리는 가압 튜브로 {@link #dirtyTank}에, 깨끗한 슬러리는 {@link #cleanTank}에서 튜브로.
 * 물은 진짜 유체이고 슬러리는 Mekanism 화학 물질로만 존재하므로, 이 기계는 두 종류의 관이 다 필요하다.</p>
 *
 * <p>Mekanism Chemical Washer는 매 틱 레시피를 한 번씩 돌린다. 이 기계는 아래 축이 도는 동안
 * {@link #CYCLE_TICKS}틱마다 최대 {@link #OPERATIONS_PER_CYCLE}번을 한꺼번에 돌려, 기본 속도가 Mekanism과
 * 같다. 입력이나 출력 자리가 모자라면 되는 만큼만 돌린다.</p>
 */
public class MechanicalWasherBlockEntity extends KineticBlockEntity implements IMekanismChemicalHandler {

    /** 한 주기의 길이(틱). */
    public static final int CYCLE_TICKS = 20;

    /** 한 주기에 레시피를 돌리는 최대 횟수. Mekanism처럼 틱당 한 번이 되도록 주기 길이와 같다. */
    public static final int OPERATIONS_PER_CYCLE = CYCLE_TICKS;

    /** 슬러리 탱크 용량(mB). 광석 하나분의 더러운 슬러리가 1000mB다. */
    public static final long TANK_CAPACITY = 4000;

    /** 물 탱크 용량(mB). 한 번에 물 5mB를 쓰므로 800번분이다. */
    public static final int WATER_CAPACITY = 4000;

    // 방향이 아니라 담는 것으로 이름 붙였다.
    /** 밖에서 채우고, 레시피만 꺼내 쓴다. washing 레시피에 쓰이는 슬러리만 받는다. */
    public final IChemicalTank dirtyTank = BasicChemicalTank.inputModern(TANK_CAPACITY, this::isValidSlurry, this);

    /** 레시피만 채우고, 밖에서 끌어가는 쪽으로 비운다. */
    public final IChemicalTank cleanTank = BasicChemicalTank.output(TANK_CAPACITY, this);

    private final List<IChemicalTank> tanks = List.of(dirtyTank, cleanTank);

    /** 물 탱크. Create 파이프로 채우고, 밖에서 빼낼 수 없다. {@link #addBehaviours}에서 만든다. */
    public SmartFluidTankBehaviour waterTank;

    /** 두 슬러리 탱크가 차 보이는 정도. 클라이언트 전용. */
    public final LerpedFloat dirtyLevel = chaser();
    public final LerpedFloat cleanLevel = chaser();

    /** 남은 가공 시간. -1이면 쉬는 중, 0이면 "이번 틱에 마친다". */
    public int processingTicks = -1;
    private boolean contentsChanged = true;

    public MechanicalWasherBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    private static LerpedFloat chaser() {
        return LerpedFloat.linear()
                .startWithValue(0)
                .chase(0, .25f, Chaser.EXP);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        waterTank = new SmartFluidTankBehaviour(SmartFluidTankBehaviour.INPUT, this, 1, WATER_CAPACITY, true)
                .whenFluidUpdates(() -> contentsChanged = true)
                .forbidExtraction();
        waterTank.getPrimaryHandler().setValidator(this::isValidFluid);
        behaviours.add(waterTank);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event,
            BlockEntityType<MechanicalWasherBlockEntity> type) {
        event.registerBlockEntity(Capabilities.CHEMICAL.block(), type, (be, side) -> new SidedChemicalAccess(be, side));
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK, type,
                (be, side) -> be.waterTank.getCapability());
    }

    /** 탱크의 리스너이기도 하다. 내용물이 바뀌었을 때만 일을 찾는다. */
    @Override
    public void onContentsChanged() {
        setChanged();
        contentsChanged = true;
    }

    /** 두 탱크를 모든 면에. 탱크 스스로 방향을 거부하므로 튜브가 깨끗한 슬러리를 넣거나 더러운 것을 빼 갈 수 없다. */
    @Override
    public List<IChemicalTank> getChemicalTanks(@Nullable Direction side) {
        return tanks;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;

        if (level.isClientSide) {
            chase(dirtyLevel, dirtyTank);
            chase(cleanLevel, cleanTank);
            return;
        }

        if (getSpeed() == 0) {
            if (processingTicks != -1) {
                processingTicks = -1;
                // 다시 돌기 시작하면 찾아보도록 - 멈춘 사이 탱크가 바뀌었다는 소식을 놓쳤을 수 있다.
                contentsChanged = true;
                sendData();
            }
            return;
        }

        if (processingTicks > 0) {
            processingTicks--;
            return;
        }

        if (processingTicks == 0) {
            // 기억해 둔 것이 아니라 다시 찾는다: 도는 동안 탱크가 바뀔 수 있다.
            Batch batch = findBatch();
            if (batch != null)
                apply(batch);
            processingTicks = -1;
            contentsChanged = true;
            sendData();
            return;
        }

        if (!contentsChanged)
            return;
        contentsChanged = false;
        if (findBatch() == null)
            return;
        processingTicks = CYCLE_TICKS;
        sendData();
    }

    private static void chase(LerpedFloat lerp, IChemicalTank tank) {
        lerp.chase(tank.isEmpty() ? 0 : tank.getStored() / (float) TANK_CAPACITY, .25f, Chaser.EXP);
        lerp.tickChaser();
    }

    // --- 레시피 ---------------------------------------------------------------------------------

    private boolean isValidSlurry(ChemicalStack stack) {
        return level != null && MekanismRecipeType.WASHING.getInputCache().containsInputB(level, stack);
    }

    private boolean isValidFluid(FluidStack stack) {
        return level != null && MekanismRecipeType.WASHING.getInputCache().containsInputA(level, stack);
    }

    /**
     * 이번 주기에 돌릴 레시피와 횟수. 물·더러운 슬러리·깨끗한 슬러리 탱크 자리가 허락하는 만큼(최대
     * {@link #OPERATIONS_PER_CYCLE}번). 한 번도 못 돌리면 null.
     */
    @Nullable
    private Batch findBatch() {
        if (level == null || waterTank == null)
            return null;
        FluidStack water = waterTank.getPrimaryHandler().getFluid();
        ChemicalStack dirty = dirtyTank.getStack();
        if (water.isEmpty() || dirty.isEmpty())
            return null;
        FluidChemicalToChemicalRecipe recipe = MekanismRecipeType.WASHING.getInputCache()
                .findFirstRecipe(level, water, dirty);
        if (recipe == null || !recipe.test(water, dirty))
            return null;

        long waterCost = recipe.getFluidInput().getNeededAmount(water);
        long dirtyCost = recipe.getChemicalInput().getNeededAmount(dirty);
        ChemicalStack perOperation = recipe.getOutput(water, dirty);
        if (waterCost <= 0 || dirtyCost <= 0 || perOperation.isEmpty())
            return null;

        long operations = Math.min(OPERATIONS_PER_CYCLE, Math.min(water.getAmount() / waterCost, dirty.getAmount() / dirtyCost));
        if (operations <= 0)
            return null;
        ChemicalStack wanted = perOperation.copyWithAmount(perOperation.getAmount() * operations);
        long fits = wanted.getAmount()
                - cleanTank.insert(wanted, Action.SIMULATE, AutomationType.INTERNAL).getAmount();
        operations = Math.min(operations, fits / perOperation.getAmount());
        if (operations <= 0)
            return null;
        return new Batch(water.copyWithAmount((int) (waterCost * operations)), dirtyCost * operations,
                perOperation.copyWithAmount(perOperation.getAmount() * operations));
    }

    private record Batch(FluidStack water, long dirtyCost, ChemicalStack clean) {}

    private void apply(Batch batch) {
        waterTank.getPrimaryHandler().drain(batch.water(), FluidAction.EXECUTE);
        dirtyTank.extract(batch.dirtyCost(), Action.EXECUTE, AutomationType.INTERNAL);
        cleanTank.insert(batch.clean(), Action.EXECUTE, AutomationType.INTERNAL);
    }

    // --- 표시·저장 ------------------------------------------------------------------------------

    /**
     * 스크루의 각도. 작업 타이머가 아니라 축에서 바로 가져오므로 빈 세척기도 돈다 - 축은 어차피 연결되어
     * 있고, 살아 있는 네트워크에서 멈춘 스크루는 고장 난 기계로 보인다.
     */
    public float getPropellerAngle() {
        return AnimationTickHolder.getRenderTime(level) * getSpeed() * 3 / 10f % 360;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("ProcessingTicks", processingTicks);
        compound.put("DirtyTank", dirtyTank.serializeNBT(registries));
        compound.put("CleanTank", cleanTank.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        // 키가 없으면 0으로 읽히는데, 0은 쉬는 게 아니라 "이번 틱에 마친다"다. 쉬는 것은 -1.
        processingTicks = compound.contains("ProcessingTicks") ? compound.getInt("ProcessingTicks") : -1;
        if (compound.contains("DirtyTank"))
            dirtyTank.deserializeNBT(registries, compound.getCompound("DirtyTank"));
        if (compound.contains("CleanTank"))
            cleanTank.deserializeNBT(registries, compound.getCompound("CleanTank"));
        super.read(compound, registries, clientPacket);
    }

    /** 물은 Create가 고글에 보여 주고, 두 슬러리 탱크는 여기서 덧붙인다. */
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        containedFluidTooltip(tooltip, isPlayerSneaking, waterTank.getCapability());
        describe(tooltip, dirtyTank);
        describe(tooltip, cleanTank);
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
                .add(CreateLang.number(TANK_CAPACITY))
                .add(CreateLang.text("mB"))
                .style(ChatFormatting.GOLD)
                .forGoggles(tooltip, 1);
    }
}
