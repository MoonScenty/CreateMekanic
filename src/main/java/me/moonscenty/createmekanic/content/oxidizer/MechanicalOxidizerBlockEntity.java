package me.moonscenty.createmekanic.content.oxidizer;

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
import mekanism.api.recipes.ItemStackToChemicalRecipe;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.common.tile.machine.TileEntityChemicalOxidizer;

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
 * Mekanism Chemical Oxidizer의 회전력 버전. 레시피는 Mekanism의 {@code mekanism:oxidizing}을 그대로 쓴다.
 *
 * <p>Mechanical Crystallizer의 반대 방향이다: 아래 Basin의 아이템(황 가루, 소금, 바이오 연료 등)을 써서
 * 기계의 출력 탱크에 기체를 쌓는다. 탱크는 가압 튜브로만 비운다.</p>
 */
public class MechanicalOxidizerBlockEntity extends VatBlockEntity implements IMekanismChemicalHandler {

    /** 헤드가 Vat의 쉬는 위치(7px)에서 더 내려가는 거리. Mechanical Injection Chamber와 같다. */
    private static final float PLUNGE_AMPLITUDE = 10 / 16f;

    /** 탱크 용량(mB). 가장 많이 만드는 레시피(핵분열 연료 2000mB)가 두 번 들어간다. */
    public static final long CAPACITY = 4000;

    /** 레시피만 채우고, 밖에서 끌어가는 쪽으로 비운다. 방사성 기체(산화 우라늄 등)도 담는다. */
    public final IChemicalTank chemicalTank = BasicChemicalTank.output(CAPACITY, this);

    private final List<IChemicalTank> tanks = List.of(chemicalTank);

    /** 탱크가 차 보이는 정도. 실제 양을 부드럽게 따라간다. */
    public final LerpedFloat fillLevel = LerpedFloat.linear()
            .startWithValue(0)
            .chase(0, .25f, Chaser.EXP);

    public MechanicalOxidizerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event,
            BlockEntityType<MechanicalOxidizerBlockEntity> type) {
        event.registerBlockEntity(Capabilities.CHEMICAL.block(), type, (be, side) -> new SidedChemicalAccess(be, side));
    }

    /**
     * 탱크의 리스너이기도 하다. Basin 검사기는 Basin이 바뀔 때만 깨어난다. 탱크가 가득 차 멈춘 기계는
     * 튜브가 탱크를 비웠다는 소식을 들어야, Basin에 아이템이 있고 자리도 생겼을 때 다시 출발한다.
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

    @Override
    protected List<Recipe<?>> getMatchingRecipes() {
        List<Recipe<?>> list = new ArrayList<>();
        if (level == null)
            return list;
        BasinBlockEntity basin = getBasin().orElse(null);
        if (basin == null)
            return list;
        for (ItemStack item : pooledInputs(basin)) {
            ItemStackToChemicalRecipe recipe = MekanismRecipeType.OXIDIZING.getInputCache().findFirstRecipe(level, item);
            if (recipe != null && matchBasinRecipe(recipe)) {
                list.add(recipe);
                break;
            }
        }
        return list;
    }

    /** Basin의 아이템과 탱크의 자리가 모두 맞아야 헤드가 내려온다. 탱크가 차 있으면 광석을 먹지 않고 멈춘다. */
    @Override
    protected <I extends RecipeInput> boolean matchBasinRecipe(Recipe<I> recipe) {
        if (!(recipe instanceof ItemStackToChemicalRecipe oxidizing))
            return false;
        BasinBlockEntity basin = getBasin().orElse(null);
        return basin != null && prepare(basin, oxidizing) != null;
    }

    /** 이번에 쓸 아이템과 결과 기체. 하나라도 안 맞으면 null. */
    @Nullable
    private Craft prepare(BasinBlockEntity basin, ItemStackToChemicalRecipe recipe) {
        for (ItemStack item : pooledInputs(basin)) {
            if (!recipe.getInput().test(item))
                continue;
            ItemStack used = recipe.getInput().getMatchingInstance(item);
            ChemicalStack gas = recipe.getOutput(used);
            if (gas.isEmpty() || !chemicalTank.insert(gas, Action.SIMULATE, AutomationType.INTERNAL).isEmpty())
                return null;
            return new Craft(used, gas);
        }
        return null;
    }

    private record Craft(ItemStack used, ChemicalStack gas) {}

    @Override
    protected boolean applyRecipe(BasinBlockEntity basin, Recipe<?> recipe) {
        if (!(recipe instanceof ItemStackToChemicalRecipe oxidizing))
            return false;
        Craft craft = prepare(basin, oxidizing);
        if (craft == null)
            return false;
        consumeInput(basin, craft.used());
        chemicalTank.insert(craft.gas(), Action.EXECUTE, AutomationType.INTERNAL);
        return true;
    }

    /** Mekanism Chemical Oxidizer의 기본 가공 시간과 같게. */
    @Override
    protected int getProcessingDuration(Recipe<?> recipe) {
        return TileEntityChemicalOxidizer.BASE_TICKS_REQUIRED;
    }

    /** {@link #getMatchingRecipes}를 직접 구현하므로 Create의 레시피 캐시는 쓰이지 않는다. */
    @Override
    protected boolean matchStaticFilters(RecipeHolder<? extends Recipe<?>> recipe) {
        return recipe.value() instanceof ItemStackToChemicalRecipe;
    }

    @Override
    protected Object getRecipeCacheKey() {
        return MekanismRecipeType.OXIDIZING;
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
