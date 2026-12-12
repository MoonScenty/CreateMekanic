package me.moonscenty.createmekanic.content.centrifuge;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.foundation.utility.CreateLang;

import me.moonscenty.createmekanic.content.machine.BasinCarryingBlockEntity;
import me.moonscenty.createmekanic.foundation.CMChemicalTanks;
import me.moonscenty.createmekanic.foundation.SidedChemicalAccess;

import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.chemical.IMekanismChemicalHandler;
import mekanism.api.recipes.ChemicalToChemicalRecipe;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.common.tile.machine.TileEntityIsotopicCentrifuge;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Mekanism: Isotopic Centrifuge. 핵폐기물을 플루토늄으로, 육불화 우라늄을 핵분열 연료로. 레시피는 Mekanism의
 * {@code mekanism:centrifuging}을 그대로 쓴다.
 *
 * <p>Mechanical Dissolution Chamber처럼 Basin을 끼워 쓰고 모양도 같다. 그쪽은 산이 광석 위를 흐르도록 테이블을
 * 몇 도 기울이지만, 이쪽은 테이블을 수직축으로 4분의 1바퀴씩 오가게 한다.</p>
 *
 * <p>Basin에는 아무것도 담기지 않는다. Mekanism 원심분리기는 아이템 칸 없이 기체를 받아 기체를 내므로 입력과
 * 출력 모두 기계의 화학 탱크다. Basin은 회전자다 - 흔들리는 부분이고, 없으면 기계가 돌지 않는다.</p>
 *
 * <p>Mechanical Condensentrator처럼 묶음이 아니라 연속으로 돈다: 매 틱 {@value #RPM_PER_OPERATION} RPM마다
 * 레시피 한 번씩(최소 한 번), 입력과 출력 자리가 허락하는 만큼. Basin이 끼워져 있고 축이 돌 때만 돈다.</p>
 */
public class MechanicalIsotopicCentrifugeBlockEntity extends BasinCarryingBlockEntity
        implements IMekanismChemicalHandler {

    /** 테이블이 가운데에서 도는 최대 각도(도). 양쪽으로 4분의 1바퀴. */
    public static final float SWING_ANGLE = 90f;

    /** 각 탱크의 용량(mB). Mekanism Isotopic Centrifuge와 같다. */
    public static final long CAPACITY = TileEntityIsotopicCentrifuge.MAX_GAS;

    /** 틱당 레시피를 한 번 더 돌리게 하는 축 속도. */
    public static final int RPM_PER_OPERATION = 8;

    /**
     * 밖에서 채우고, 레시피로만 비운다. 이 기계가 받는 핵폐기물과 육불화 우라늄은 둘 다 방사성이라 보통 입력
     * 탱크로는 받을 수 없다 - {@link CMChemicalTanks} 참고.
     */
    public final IChemicalTank inputGasTank = CMChemicalTanks.radioactiveInput(CAPACITY, this::isValidChemical, this);

    /** 레시피로만 채우고, 밖에서 끌어가는 쪽으로 비운다. */
    public final IChemicalTank outputGasTank = BasicChemicalTank.output(CAPACITY, this);

    private final List<IChemicalTank> tanks = List.of(inputGasTank, outputGasTank);

    /** 이번 틱에 레시피가 돌았는지 - 테이블을 흔드는 것. 동기화된다. */
    private boolean converting;
    private boolean tanksDirty;

    public MechanicalIsotopicCentrifugeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event,
            BlockEntityType<MechanicalIsotopicCentrifugeBlockEntity> type) {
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

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        boolean ran = false;
        if (hasBasin() && getSpeed() != 0)
            ran = centrifuge(Math.max(1, (int) Math.abs(getSpeed()) / RPM_PER_OPERATION));

        if (ran != converting) {
            converting = ran;
            sendData();
        }
    }

    /** 입력 탱크에서 출력 탱크로, 되는 만큼. */
    private boolean centrifuge(int operations) {
        ChemicalStack held = inputGasTank.getStack();
        if (held.isEmpty())
            return false;
        ChemicalToChemicalRecipe recipe = MekanismRecipeType.CENTRIFUGING.getInputCache().findFirstRecipe(level, held);
        if (recipe == null)
            return false;

        ChemicalStack perRun = recipe.getInput().getMatchingInstance(held);
        if (perRun.isEmpty())
            return false;
        ChemicalStack product = recipe.getOutput(perRun);
        if (product.isEmpty())
            return false;

        long runs = Math.min(operations, held.getAmount() / perRun.getAmount());
        ChemicalStack remainder = outputGasTank.insert(product.copyWithAmount(CAPACITY), Action.SIMULATE,
                AutomationType.INTERNAL);
        runs = Math.min(runs, (CAPACITY - remainder.getAmount()) / product.getAmount());
        if (runs <= 0)
            return false;

        inputGasTank.extract(perRun.getAmount() * runs, Action.EXECUTE, AutomationType.INTERNAL);
        outputGasTank.insert(product.copyWithAmount(product.getAmount() * runs), Action.EXECUTE,
                AutomationType.INTERNAL);
        return true;
    }

    public boolean isConverting() {
        return converting;
    }

    /**
     * 테이블이 향한 각도(도), -90에서 +90 사이.
     *
     * <p>사인이 아니다. 사인은 늘 돌고 있는데, 이것은 멈춘 데서 출발해 빨라지다가 끝에서 붙잡히는 것처럼 보여야
     * 한다. 그래서 위상을 삼각파로 만들어 smoothstep을 거친다 - 양 끝에서 속도 0, 가운데에서 가장 빠르다. 축이
     * 빨라지면 주기만 짧아지고 모양은 같다.</p>
     */
    public float getSwingAngle(float renderTime) {
        if (!converting)
            return 0;
        float frequency = 0.010f + Math.min(Math.abs(getSpeed()) / 128f, 1f) * 0.020f;
        return swingAngle(renderTime * frequency);
    }

    /** 주기 단위 위치에서의 각도. JEI 화면이 월드와 같은 모양으로 흔들리도록 공개한다. */
    public static float swingAngle(float cycles) {
        float cycle = cycles % 2f;
        float triangle = cycle < 1 ? cycle : 2 - cycle;
        float eased = triangle * triangle * (3 - 2 * triangle);
        return (eased * 2 - 1) * SWING_ANGLE;
    }

    // --- 탱크 -----------------------------------------------------------------------------------

    private boolean isValidChemical(ChemicalStack stack) {
        return level == null || MekanismRecipeType.CENTRIFUGING.getInputCache().containsInput(level, stack);
    }

    /** 두 탱크 모두 모든 면에. 방향은 탱크가 정하므로 튜브가 플루토늄을 넣거나 폐기물을 빼 갈 수는 없다. */
    @Override
    public List<IChemicalTank> getChemicalTanks(@Nullable Direction side) {
        return tanks;
    }

    /** 튜브는 매 틱 기체를 옮기므로 동기화는 {@link #lazyTick}에서 묶어서 한다. */
    @Override
    public void onContentsChanged() {
        setChanged();
        tanksDirty = true;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (tanksDirty && level != null && !level.isClientSide) {
            tanksDirty = false;
            sendData();
        }
    }

    // --- 저장·표시 ------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("InputTank", inputGasTank.serializeNBT(registries));
        compound.put("OutputTank", outputGasTank.serializeNBT(registries));
        if (clientPacket)
            compound.putBoolean("Converting", converting);
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (compound.contains("InputTank"))
            inputGasTank.deserializeNBT(registries, compound.getCompound("InputTank"));
        if (compound.contains("OutputTank"))
            outputGasTank.deserializeNBT(registries, compound.getCompound("OutputTank"));
        if (clientPacket)
            converting = compound.getBoolean("Converting");
        super.read(compound, registries, clientPacket);
    }

    /** 두 탱크 모두 창이 없어 고글로만 읽을 수 있다. */
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        added |= describe(tooltip, inputGasTank);
        added |= describe(tooltip, outputGasTank);
        return added;
    }

    private static boolean describe(List<Component> tooltip, IChemicalTank tank) {
        ChemicalStack held = tank.getStack();
        if (held.isEmpty())
            return false;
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
