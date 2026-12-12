package me.moonscenty.createmekanic.content.chemistry;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;

import me.moonscenty.createmekanic.foundation.CMChemicalTanks;
import me.moonscenty.createmekanic.foundation.SidedChemicalAccess;

import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.chemical.IMekanismChemicalHandler;
import mekanism.api.recipes.ChemicalChemicalToChemicalRecipe;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.recipe.MekanismRecipeType;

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
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * 양옆으로 기체 둘이 들어가 가운데에서 하나가 나온다. 레시피는 Mekanism의 {@code mekanism:chemical_infusing}을
 * 그대로 쓴다.
 *
 * <p>화학 탱크 셋뿐이다 - 인벤토리도, 유체 탱크도, Basin도 없다. 입력 탱크 둘은 양옆 칸의 바깥 면으로
 * 닿고({@link MechanicalChemistryInfuserSideBlock} 참고) 밖에서 빼낼 수 없다. 출력 탱크는 반대로, 가운데
 * 블록의 앞·뒤·아래 면으로 닿는다.</p>
 *
 * <p>Mekanism Chemical Infuser는 매 틱 레시피를 한 번씩 돌린다. 이 기계는 위의 축이 도는 동안
 * {@link #CYCLE_TICKS}틱마다 최대 {@link #OPERATIONS_PER_CYCLE}번을 한꺼번에 돌려, 기본 속도가 Mekanism과
 * 같다. 입력이나 출력 자리가 모자라면 되는 만큼만 돌린다. 도는 동안 두 파이프가 몇 픽셀 밀려 나가 옆
 * 탱크에 꽂힌다 - {@link #pipeExtension} 참고.</p>
 */
public class MechanicalChemistryInfuserBlockEntity extends KineticBlockEntity implements IMekanismChemicalHandler {

    /** 한 주기의 길이(틱). */
    public static final int CYCLE_TICKS = 100;

    /** 한 주기에 레시피를 돌리는 최대 횟수. Mekanism처럼 틱당 한 번이 되도록 주기 길이와 같다. */
    public static final int OPERATIONS_PER_CYCLE = CYCLE_TICKS;

    /** 옆 탱크 하나의 용량(mB). */
    public static final long SIDE_CAPACITY = 4000;

    /** 가운데 탱크. 튜브로 빼 주지 않으면 비지 않으므로 더 크다. */
    public static final long MAIN_CAPACITY = 8000;

    /**
     * 왼쪽 면으로 채운다. 튜브가 도로 빼낼 수 없다. 우라늄 헥사플루오라이드로 가는 산화 우라늄 때문에
     * 방사성 물질도 받는다 - {@link CMChemicalTanks} 참고.
     */
    public final IChemicalTank leftTank = CMChemicalTanks.radioactiveInput(SIDE_CAPACITY, this::isValidLeft, this);

    /** 오른쪽 면으로 채운다. 조건은 왼쪽과 같다. */
    public final IChemicalTank rightTank = CMChemicalTanks.radioactiveInput(SIDE_CAPACITY, this::isValidRight, this);

    /** 레시피만 채우고, 끌어가는 쪽으로 비운다. */
    public final IChemicalTank mainTank = BasicChemicalTank.output(MAIN_CAPACITY, this);

    private final List<IChemicalTank> all = List.of(leftTank, rightTank, mainTank);
    private final List<IChemicalTank> leftOnly = List.of(leftTank);
    private final List<IChemicalTank> rightOnly = List.of(rightTank);
    private final List<IChemicalTank> mainOnly = List.of(mainTank);

    /** 가운데 탱크가 차 보이는 정도. 실제 양을 따라간다. 클라이언트 전용. */
    public final LerpedFloat mainLevel = LerpedFloat.linear()
            .startWithValue(0)
            .chase(0, .25f, Chaser.EXP);

    /**
     * 두 파이프가 나간 정도. 0은 들어간 상태, 1은 옆 탱크에 꽂힌 상태. 레시피가 도는지를 틱당 10분의 1씩
     * 따라가 반 초 만에 붙고 떨어진다. 클라이언트 전용.
     */
    public final LerpedFloat pipeExtension = LerpedFloat.linear()
            .startWithValue(0)
            .chase(0, .1f, Chaser.LINEAR);

    /** 남은 가공 시간. -1이면 쉬는 중, 0이면 "이번 틱에 마친다". */
    public int processingTicks = -1;
    private boolean contentsChanged = true;

    public MechanicalChemistryInfuserBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** 탱크의 리스너이기도 하다. 내용물이 바뀌었을 때만 일을 찾는다. */
    @Override
    public void onContentsChanged() {
        setChanged();
        contentsChanged = true;
    }

    /** 왼쪽 탱크의 입구가 보는 방향: 왼쪽 칸의 먼 쪽. 북향일 때 왼쪽 탱크는 +X(동쪽)다. */
    public Direction leftFace() {
        return getBlockState().getValue(MechanicalChemistryInfuserBlock.FACING).getClockWise();
    }

    public Direction rightFace() {
        return getBlockState().getValue(MechanicalChemistryInfuserBlock.FACING).getCounterClockWise();
    }

    /**
     * 면마다 탱크 하나. 양옆 칸은 바깥 면으로 물어 자기 입력 탱크를 받고, 가운데 블록의 면은 출력 탱크를
     * 받는다. 면 없는 질의(무엇을 담고 있는지 묻는 것)는 셋 다 받는다.
     */
    @Override
    public List<IChemicalTank> getChemicalTanks(@Nullable Direction side) {
        if (side == null)
            return all;
        if (side == leftFace())
            return leftOnly;
        if (side == rightFace())
            return rightOnly;
        return mainOnly;
    }

    /**
     * 가운데 블록 자신의 면: 앞·뒤·아래로 출력 탱크. 축이 들어가는 위와 옆 칸이 덮는 두 면은 아무것도
     * 내주지 않는다 - 옆 칸은 스스로 답한다.
     *
     * <p>면 없는 질의도 내주지 않는다. {@link #getChemicalTanks}는 그것에 세 탱크를 다 답하고, Mekanism은
     * 면이 없으면 {@link AutomationType#INTERNAL}로 읽는다. 그러면 면을 대지 않고 묻는 무엇이든 입력
     * 탱크를 빼거나 아무거나 밀어 넣을 수 있게 된다 - {@link SidedChemicalAccess}가 막으려는 바로 그것이다.</p>
     */
    public static void registerCapabilities(RegisterCapabilitiesEvent event,
            BlockEntityType<MechanicalChemistryInfuserBlockEntity> type) {
        event.registerBlockEntity(Capabilities.CHEMICAL.block(), type, (be, side) -> {
            if (side == null || side == Direction.UP || side == be.leftFace() || side == be.rightFace())
                return null;
            return new SidedChemicalAccess(be, side);
        });
        MechanicalChemistryInfuserSideBlock.registerCapabilities(event);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;

        if (level.isClientSide) {
            mainLevel.chase(mainTank.isEmpty() ? 0 : mainTank.getStored() / (float) MAIN_CAPACITY, .25f, Chaser.EXP);
            mainLevel.tickChaser();
            pipeExtension.updateChaseTarget(processingTicks >= 0 ? 1 : 0);
            pipeExtension.tickChaser();
            return;
        }

        if (getSpeed() == 0) {
            if (processingTicks != -1) {
                processingTicks = -1;
                // 다시 돌기 시작하면 찾아보도록. 아래 검색은 탱크가 바뀌었다고 알릴 때만 도는데, 두 탱크가 가득
                // 찬 채 멈춘 기계는 그 소식을 다시 듣지 못한다 - 자리 없는 탱크에 넣기는 리스너를 부르지 않는다.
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
            // 기억해 둔 것이 아니라 다시 찾는다: 도는 동안 탱크가 바뀔 수 있고, 더는 맞지 않는 레시피를
            // 마치면 없던 기체가 생긴다.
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

    // --- 레시피 ---------------------------------------------------------------------------------

    /** 반대편 탱크와 짝이 맞는 레시피가 있는 화학 물질만. Mekanism Chemical Infuser와 같은 조건이다. */
    private boolean isValidLeft(ChemicalStack stack) {
        return isValidPair(stack, rightTank);
    }

    private boolean isValidRight(ChemicalStack stack) {
        return isValidPair(stack, leftTank);
    }

    private boolean isValidPair(ChemicalStack stack, @Nullable IChemicalTank other) {
        if (level == null)
            return false;
        var cache = MekanismRecipeType.CHEMICAL_INFUSING.getInputCache();
        if (other == null || other.isEmpty())
            return cache.containsInput(level, stack);
        return cache.containsInput(level, stack, other.getStack());
    }

    /**
     * 이번 주기에 돌릴 레시피와 횟수. 두 입력 탱크가 맞는 레시피를 찾고, 양쪽 입력과 가운데 탱크 자리가
     * 허락하는 만큼(최대 {@link #OPERATIONS_PER_CYCLE}번). 한 번도 못 돌리면 null.
     */
    @Nullable
    private Batch findBatch() {
        if (level == null)
            return null;
        ChemicalStack left = leftTank.getStack();
        ChemicalStack right = rightTank.getStack();
        if (left.isEmpty() || right.isEmpty())
            return null;
        ChemicalChemicalToChemicalRecipe recipe = MekanismRecipeType.CHEMICAL_INFUSING.getInputCache()
                .findFirstRecipe(level, left, right);
        if (recipe == null || !recipe.test(left, right))
            return null;

        // 왼쪽·오른쪽은 이름일 뿐이다. Mekanism처럼 탱크에 어느 쪽으로 넣었든 맞춰 준다.
        boolean straight = recipe.getLeftInput().testType(left) && recipe.getRightInput().testType(right);
        long leftCost = (straight ? recipe.getLeftInput() : recipe.getRightInput()).getNeededAmount(left);
        long rightCost = (straight ? recipe.getRightInput() : recipe.getLeftInput()).getNeededAmount(right);
        ChemicalStack perOperation = recipe.getOutput(left, right);
        if (leftCost <= 0 || rightCost <= 0 || perOperation.isEmpty())
            return null;

        long operations = Math.min(OPERATIONS_PER_CYCLE, Math.min(left.getAmount() / leftCost, right.getAmount() / rightCost));
        if (operations <= 0)
            return null;
        ChemicalStack wanted = perOperation.copyWithAmount(perOperation.getAmount() * operations);
        long fits = wanted.getAmount()
                - mainTank.insert(wanted, Action.SIMULATE, AutomationType.INTERNAL).getAmount();
        operations = Math.min(operations, fits / perOperation.getAmount());
        if (operations <= 0)
            return null;
        return new Batch(leftCost * operations, rightCost * operations,
                perOperation.copyWithAmount(perOperation.getAmount() * operations));
    }

    private record Batch(long leftCost, long rightCost, ChemicalStack output) {}

    /** 두 비용은 {@link #findBatch}가 어느 탱크도 건드리기 전에 다 계산해 두었다. */
    private void apply(Batch batch) {
        leftTank.extract(batch.leftCost(), Action.EXECUTE, AutomationType.INTERNAL);
        rightTank.extract(batch.rightCost(), Action.EXECUTE, AutomationType.INTERNAL);
        mainTank.insert(batch.output(), Action.EXECUTE, AutomationType.INTERNAL);
    }

    /** 모델이 양옆으로 한 칸씩 뻗어 있어 렌더러는 세 칸 모두에서 불려야 한다. */
    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(1, 0.1, 1);
    }

    // --- 저장·표시 ------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("ProcessingTicks", processingTicks);
        compound.put("LeftTank", leftTank.serializeNBT(registries));
        compound.put("RightTank", rightTank.serializeNBT(registries));
        compound.put("MainTank", mainTank.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        // 키가 없으면 0으로 읽히는데, 0은 쉬는 게 아니라 "이번 틱에 마친다"다. 쉬는 것은 -1.
        processingTicks = compound.contains("ProcessingTicks") ? compound.getInt("ProcessingTicks") : -1;
        if (compound.contains("LeftTank"))
            leftTank.deserializeNBT(registries, compound.getCompound("LeftTank"));
        if (compound.contains("RightTank"))
            rightTank.deserializeNBT(registries, compound.getCompound("RightTank"));
        if (compound.contains("MainTank"))
            mainTank.deserializeNBT(registries, compound.getCompound("MainTank"));
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        describe(tooltip, leftTank, SIDE_CAPACITY);
        describe(tooltip, rightTank, SIDE_CAPACITY);
        describe(tooltip, mainTank, MAIN_CAPACITY);
        return true;
    }

    private static void describe(List<Component> tooltip, IChemicalTank tank, long capacity) {
        ChemicalStack held = tank.getStack();
        if (held.isEmpty())
            return;
        CreateLang.text("")
                .add(Component.translatable(held.getChemical().getTranslationKey()))
                .style(ChatFormatting.GRAY)
                .forGoggles(tooltip);
        CreateLang.number(held.getAmount())
                .add(CreateLang.text(" / "))
                .add(CreateLang.number(capacity))
                .add(CreateLang.text("mB"))
                .style(ChatFormatting.GOLD)
                .forGoggles(tooltip, 1);
    }
}
