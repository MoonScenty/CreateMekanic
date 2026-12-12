package me.moonscenty.createmekanic.content.vibrator;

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
import mekanism.api.recipes.ItemStackChemicalToItemStackRecipe;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.common.tile.prefab.TileEntityAdvancedElectricMachine;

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
 * Mekanism: Purification Chamber. 광석 3배 단계.
 *
 * <p>레시피는 Mekanism의 {@code mekanism:purifying}을 그대로 쓴다. 광석 등은 끼운 Basin(입력 칸)에,
 * 산소는 기계의 화학 탱크에 가압 튜브로 넣는다. Mekanism처럼 광석은 기계에, 기체는 파이프로.</p>
 *
 * <p>Basin을 품는 것은 {@link BasinCarryingBlockEntity}가 하고, 여기 남은 것은 흔들림(Vat처럼 천천히
 * 누르지 않고 빠르고 얕게 떤다)과 산소다.</p>
 */
public class PurificationVibratorBlockEntity extends BasinCarryingBlockEntity implements IMekanismChemicalHandler {

    /** 헤드와 Basin이 흔들리는 폭(블록). */
    public static final float SHAKE_AMPLITUDE = 1 / 16f;

    /** 탱크 용량(mB). 기본 레시피 기준 다섯 번 분량이다. */
    public static final long CAPACITY = 1000;

    /** purifying 레시피에 쓰이는 화학 물질만 받는다. */
    public final IChemicalTank chemicalTank = BasicChemicalTank.inputModern(CAPACITY, this::isValidChemical, this);

    private final List<IChemicalTank> tanks = List.of(chemicalTank);

    public PurificationVibratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event,
            BlockEntityType<PurificationVibratorBlockEntity> type) {
        BasinCarryingBlockEntity.registerItemCapability(event, type);
        event.registerBlockEntity(Capabilities.CHEMICAL.block(), type, (be, side) -> new SidedChemicalAccess(be, side));
    }

    /**
     * 탱크의 리스너이기도 하다. 이 기계는 내용물이 바뀌었을 때만 일을 찾으므로, 튜브가 탱크를 채울 때도
     * 알려야 다른 것이 다 갖춰진 기계가 출발한다.
     */
    @Override
    public void onContentsChanged() {
        setChanged();
        contentsChanged = true;
    }

    @Override
    public List<IChemicalTank> getChemicalTanks(@Nullable Direction side) {
        return tanks;
    }

    public ChemicalStack getStoredChemical() {
        return chemicalTank.getStack();
    }

    // --- 레시피 ---------------------------------------------------------------------------------

    private boolean isValidChemical(ChemicalStack stack) {
        return level != null && MekanismRecipeType.PURIFYING.getInputCache().containsInputB(level, stack);
    }

    @Override
    protected boolean isValidInput(ItemStack stack) {
        return level != null && MekanismRecipeType.PURIFYING.getInputCache().containsInputA(level, stack);
    }

    @Override
    @Nullable
    protected Recipe<?> findRecipe() {
        if (level == null || !hasBasin())
            return null;
        ChemicalStack chemical = getStoredChemical();
        if (chemical.isEmpty())
            return null;
        for (ItemStack item : pooledInputs()) {
            ItemStackChemicalToItemStackRecipe recipe = MekanismRecipeType.PURIFYING.getInputCache()
                    .findFirstRecipe(level, item, chemical);
            if (recipe != null && prepare(recipe) != null)
                return recipe;
        }
        return null;
    }

    /** 이번에 쓸 아이템과 결과. 아이템, 한 번 분량의 기체, 출력 자리 중 하나라도 모자라면 null. */
    @Nullable
    private Craft prepare(ItemStackChemicalToItemStackRecipe recipe) {
        ChemicalStack chemical = getStoredChemical();
        if (!recipe.getChemicalInput().testType(chemical)
                || chemical.getAmount() < MekanismRecipes.totalChemicalCost(recipe, chemical))
            return null;
        for (ItemStack item : pooledInputs()) {
            if (!recipe.getItemInput().test(item))
                continue;
            ItemStack used = recipe.getItemInput().getMatchingInstance(item);
            ItemStack result = recipe.getOutput(used, recipe.getChemicalInput().getMatchingInstance(chemical));
            if (result.isEmpty() || !acceptOutput(result, true))
                return null;
            return new Craft(used, result);
        }
        return null;
    }

    private record Craft(ItemStack used, ItemStack result) {}

    @Override
    protected boolean applyRecipe(Recipe<?> recipe) {
        if (!(recipe instanceof ItemStackChemicalToItemStackRecipe purifying))
            return false;
        Craft craft = prepare(purifying);
        if (craft == null)
            return false;
        ChemicalStack chemical = getStoredChemical();
        chemicalTank.extract(MekanismRecipes.totalChemicalCost(purifying, chemical), Action.EXECUTE,
                AutomationType.INTERNAL);
        consumeInput(craft.used());
        acceptOutput(craft.result(), false);
        return true;
    }

    /** Mekanism Purification Chamber의 기본 가공 시간과 같게. */
    @Override
    protected int getProcessingDuration(Recipe<?> recipe) {
        return TileEntityAdvancedElectricMachine.BASE_TICKS_REQUIRED;
    }

    // --- 표시 -----------------------------------------------------------------------------------

    /** 헤드와 Basin이 흔들린 정도. 빠르게 돌릴수록 빨리 떤다. */
    public float getShakeOffset(float renderTime) {
        if (!running)
            return 0;
        return shakeOffset(renderTime, getSpeed());
    }

    /** 주어진 회전 속도(RPM)로 돌 때의 흔들린 정도. JEI 애니메이션도 이 식을 쓴다. */
    public static float shakeOffset(float renderTime, float speed) {
        float frequency = 0.6f + Math.min(Math.abs(speed) / 128f, 1f) * 0.8f;
        return Mth.sin(renderTime * frequency) * SHAKE_AMPLITUDE;
    }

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

    /** 기체를 보여 줄 창이 없으므로 고글로만 탱크를 읽을 수 있다. */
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
