package me.moonscenty.createmekanic.content.dissolution;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.foundation.utility.CreateLang;

import me.moonscenty.createmekanic.content.machine.BasinCarryingBlockEntity;
import me.moonscenty.createmekanic.foundation.MekanismRecipes;
import me.moonscenty.createmekanic.foundation.SidedChemicalAccess;

import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.chemical.IMekanismChemicalHandler;
import mekanism.api.recipes.ChemicalDissolutionRecipe;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.common.tile.machine.TileEntityChemicalDissolutionChamber;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Mekanism: Chemical Dissolution Chamber. 광석 5배 단계의 첫 단계.
 *
 * <p>레시피는 Mekanism의 {@code mekanism:dissolution}을 그대로 쓴다. 광석 등은 끼운 Basin(입력 칸)에,
 * 황산은 기계의 입력 탱크에 가압 튜브로 넣는다. 결과는 아이템이 아니라 더러운 슬러리이고, 출력 탱크에
 * 쌓여 튜브로 빼낸다.</p>
 *
 * <p>Basin을 품는 것은 {@link BasinCarryingBlockEntity}가 하고, 여기 남은 것은 흔들림(Purification
 * Vibrator처럼 떨지 않고 천천히 기울어진다)과 두 탱크다.</p>
 */
public class MechanicalDissolutionChamberBlockEntity extends BasinCarryingBlockEntity
        implements IMekanismChemicalHandler {

    /** 테이블이 수평에서 기울어지는 각도(도). */
    public static final float ROCK_ANGLE = 7f;

    /** 산 탱크 용량(mB). 가장 많이 쓰는 레시피(형석, 틱당 9mB × 100틱 = 900mB)가 넉넉히 들어간다. */
    public static final long INPUT_CAPACITY = 4000;

    /** 슬러리 탱크 용량(mB). 원석 블록 하나가 한 번에 6000mB를 만든다. */
    public static final long OUTPUT_CAPACITY = 10000;

    // 방향이 아니라 담는 것으로 이름 붙였다. 기반 클래스의 inputInventory·outputInventory와 헷갈리지 않게.
    /** 밖에서 채우고, 레시피만 꺼내 쓴다. dissolution 레시피에 쓰이는 화학 물질만 받는다. */
    public final IChemicalTank acidTank = BasicChemicalTank.inputModern(INPUT_CAPACITY, this::isValidChemical, this);

    /** 레시피만 채우고, 밖에서 끌어가는 쪽으로 비운다. */
    public final IChemicalTank slurryTank = BasicChemicalTank.output(OUTPUT_CAPACITY, this);

    private final List<IChemicalTank> tanks = List.of(acidTank, slurryTank);

    public MechanicalDissolutionChamberBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event,
            BlockEntityType<MechanicalDissolutionChamberBlockEntity> type) {
        BasinCarryingBlockEntity.registerItemCapability(event, type);
        event.registerBlockEntity(Capabilities.CHEMICAL.block(), type, (be, side) -> new SidedChemicalAccess(be, side));
    }

    /**
     * 탱크의 리스너이기도 하다. 이 기계는 내용물이 바뀌었을 때만 일을 찾으므로, 튜브가 산을 채우거나
     * 슬러리를 빼 갈 때도 알려야 한다. 슬러리 탱크가 가득 차 멈춘 기계는 비워졌다는 이 소식으로 다시
     * 출발한다.
     */
    @Override
    public void onContentsChanged() {
        setChanged();
        contentsChanged = true;
    }

    /** 두 탱크를 모든 면에. 탱크 스스로 방향을 거부하므로 튜브가 슬러리를 넣거나 산을 빼 갈 수 없다. */
    @Override
    public List<IChemicalTank> getChemicalTanks(@Nullable Direction side) {
        return tanks;
    }

    // --- 레시피 ---------------------------------------------------------------------------------

    private boolean isValidChemical(ChemicalStack stack) {
        return level != null && MekanismRecipeType.DISSOLUTION.getInputCache().containsInputB(level, stack);
    }

    @Override
    protected boolean isValidInput(ItemStack stack) {
        return level != null && MekanismRecipeType.DISSOLUTION.getInputCache().containsInputA(level, stack);
    }

    /** 한 번 분량의 산. Mekanism Chemical Dissolution Chamber의 기본 가공 시간(100틱)분이다. */
    private static long acidCost(ChemicalDissolutionRecipe recipe, ChemicalStack acid) {
        return MekanismRecipes.totalChemicalCost(recipe, acid, TileEntityChemicalDissolutionChamber.BASE_TICKS_REQUIRED);
    }

    @Override
    @Nullable
    protected Recipe<?> findRecipe() {
        if (level == null || !hasBasin())
            return null;
        ChemicalStack acid = acidTank.getStack();
        if (acid.isEmpty())
            return null;
        for (ItemStack item : pooledInputs()) {
            ChemicalDissolutionRecipe recipe = MekanismRecipeType.DISSOLUTION.getInputCache()
                    .findFirstRecipe(level, item, acid);
            if (recipe != null && prepare(recipe) != null)
                return recipe;
        }
        return null;
    }

    /** 이번에 쓸 아이템과 결과 슬러리. 아이템, 한 번 분량의 산, 슬러리 탱크 자리 중 하나라도 모자라면 null. */
    @Nullable
    private Craft prepare(ChemicalDissolutionRecipe recipe) {
        ChemicalStack acid = acidTank.getStack();
        if (!recipe.getChemicalInput().testType(acid) || acid.getAmount() < acidCost(recipe, acid))
            return null;
        for (ItemStack item : pooledInputs()) {
            if (!recipe.getItemInput().test(item))
                continue;
            ItemStack used = recipe.getItemInput().getMatchingInstance(item);
            ChemicalStack slurry = recipe.getOutput(used, recipe.getChemicalInput().getMatchingInstance(acid));
            if (slurry.isEmpty()
                    || !slurryTank.insert(slurry, Action.SIMULATE, AutomationType.INTERNAL).isEmpty())
                return null;
            return new Craft(used, slurry);
        }
        return null;
    }

    private record Craft(ItemStack used, ChemicalStack slurry) {}

    @Override
    protected boolean applyRecipe(Recipe<?> recipe) {
        if (!(recipe instanceof ChemicalDissolutionRecipe dissolution))
            return false;
        Craft craft = prepare(dissolution);
        if (craft == null)
            return false;
        acidTank.extract(acidCost(dissolution, acidTank.getStack()), Action.EXECUTE, AutomationType.INTERNAL);
        consumeInput(craft.used());
        slurryTank.insert(craft.slurry(), Action.EXECUTE, AutomationType.INTERNAL);
        return true;
    }

    /** Mekanism Chemical Dissolution Chamber의 기본 가공 시간과 같게. */
    @Override
    protected int getProcessingDuration(Recipe<?> recipe) {
        return TileEntityChemicalDissolutionChamber.BASE_TICKS_REQUIRED;
    }

    // --- 표시 -----------------------------------------------------------------------------------

    /**
     * 테이블이 기운 각도(도). Purification Vibrator의 떨림보다 느리고, 사인 곡선을 세제곱해 끝에서 잠깐
     * 멈췄다 가운데서 빨리 넘어간다 - 흔들림이 아니라 의도한 기울임으로 읽히게.
     */
    public float getRockAngle(float renderTime) {
        if (!running)
            return 0;
        return rockAngle(renderTime, getSpeed());
    }

    /** 주어진 회전 속도(RPM)로 돌 때 기운 각도(도). JEI 애니메이션도 이 식을 쓴다. */
    public static float rockAngle(float renderTime, float speed) {
        float frequency = 0.12f + Math.min(Math.abs(speed) / 128f, 1f) * 0.18f;
        float phase = Mth.sin(renderTime * frequency);
        return phase * phase * phase * ROCK_ANGLE;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("AcidTank", acidTank.serializeNBT(registries));
        compound.put("SlurryTank", slurryTank.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (compound.contains("AcidTank"))
            acidTank.deserializeNBT(registries, compound.getCompound("AcidTank"));
        if (compound.contains("SlurryTank"))
            slurryTank.deserializeNBT(registries, compound.getCompound("SlurryTank"));
        super.read(compound, registries, clientPacket);
    }

    /** 두 탱크 모두 창이 없으므로 고글로만 읽을 수 있다. */
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        describe(tooltip, acidTank, INPUT_CAPACITY);
        describe(tooltip, slurryTank, OUTPUT_CAPACITY);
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
