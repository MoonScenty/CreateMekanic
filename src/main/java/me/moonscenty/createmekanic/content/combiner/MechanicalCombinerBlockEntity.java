package me.moonscenty.createmekanic.content.combiner;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import me.moonscenty.createmekanic.content.vat.VatBlockEntity;

import mekanism.api.recipes.CombinerRecipe;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.common.tile.machine.TileEntityCombiner;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Mekanism Combiner의 회전력 버전. 레시피는 Mekanism의 {@code mekanism:combining}을 그대로 쓴다.
 *
 * <p>Mekanism Combiner의 두 입력은 성격이 다르다. 주 입력(가루, 부싯돌, 밀 등)은 레시피마다 바뀌고,
 * 보조 입력(조약돌, 심층암 조약돌, 진흙)은 그 재료를 눌러 넣을 바탕이다. 그래서 주 입력은 아래 Basin에,
 * 보조 입력은 이 기계가 직접 든다. 바탕을 한 묶음 채워 두고 Basin에 재료만 흘려보내면 된다.</p>
 *
 * <p>Create의 Basin 매칭은 Basin만 볼 줄 알고 Mekanism 레시피도 모르므로, 레시피 찾기·확인·적용을 모두
 * 여기서 한다. 출력은 Create Basin의 출력 칸으로 가고 Basin 필터도 따른다.</p>
 */
public class MechanicalCombinerBlockEntity extends VatBlockEntity {

    /** 슬롯 하나. 손으로, 또는 위에서 깔때기·호퍼로 채운다. 보조 입력으로 쓰이는 아이템만 받는다. */
    public final ItemStackHandler extraInv = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return level != null && MekanismRecipeType.COMBINING.getInputCache().containsInputB(level, stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            sendData();
            basinChecker.scheduleUpdate();
        }
    };

    public MechanicalCombinerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event,
            BlockEntityType<MechanicalCombinerBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, MechanicalCombinerBlockEntity::getItemHandler);
    }

    public ItemStack getHeldExtra() {
        return extraInv.getStackInSlot(0);
    }

    /**
     * 위쪽 면만. 옆면을 비워 둬야 Vat과 Basin 사이 틈으로 Basin용 깔때기·호퍼를 놓을 수 있다.
     * 면 없이(null) 묻는 호출은 그대로 받는다.
     */
    @Nullable
    public IItemHandler getItemHandler(@Nullable Direction side) {
        return side == null || side == Direction.UP ? extraInv : null;
    }

    // --- 레시피 ---------------------------------------------------------------------------------

    /**
     * Basin의 같은 아이템끼리 합친 목록. Basin은 한 칸에 16개까지라 Mekanism 레시피의 개수 조건을
     * 한 칸만으로는 못 채울 수 있다.
     */
    private static List<ItemStack> pooledInputs(BasinBlockEntity basin) {
        IItemHandlerModifiable inv = basin.getInputInventory();
        List<ItemStack> pooled = new ArrayList<>();
        for (int slot = 0; slot < inv.getSlots(); slot++) {
            ItemStack stack = inv.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            ItemStack existing = pooled.stream()
                    .filter(p -> ItemStack.isSameItemSameComponents(p, stack))
                    .findFirst()
                    .orElse(null);
            if (existing == null)
                pooled.add(stack.copy());
            else
                existing.grow(stack.getCount());
        }
        return pooled;
    }

    /** 레시피의 주 입력에 맞는 Basin 아이템(합친 개수). 없으면 빈 스택. */
    private static ItemStack findMain(List<ItemStack> pooled, CombinerRecipe recipe) {
        for (ItemStack stack : pooled)
            if (recipe.getMainInput().test(stack))
                return stack;
        return ItemStack.EMPTY;
    }

    @Override
    protected List<Recipe<?>> getMatchingRecipes() {
        List<Recipe<?>> list = new ArrayList<>();
        if (level == null)
            return list;
        ItemStack extra = getHeldExtra();
        if (extra.isEmpty())
            return list;
        BasinBlockEntity basin = getBasin().orElse(null);
        if (basin == null)
            return list;

        for (ItemStack main : pooledInputs(basin)) {
            CombinerRecipe recipe = MekanismRecipeType.COMBINING.getInputCache().findFirstRecipe(level, main, extra);
            if (recipe != null && matchBasinRecipe(recipe)) {
                list.add(recipe);
                break;
            }
        }
        return list;
    }

    /** 보조 입력, Basin의 주 입력, Basin 필터, 출력 자리가 모두 맞아야 헤드가 내려온다. */
    @Override
    protected <I extends RecipeInput> boolean matchBasinRecipe(Recipe<I> recipe) {
        if (!(recipe instanceof CombinerRecipe combiner))
            return false;
        BasinBlockEntity basin = getBasin().orElse(null);
        if (basin == null)
            return false;
        return prepare(basin, combiner) != null;
    }

    /** 이번에 쓸 두 입력과 결과. 하나라도 안 맞으면 null. */
    @Nullable
    private Craft prepare(BasinBlockEntity basin, CombinerRecipe recipe) {
        if (level == null)
            return null;
        ItemStack extra = getHeldExtra();
        if (!recipe.getExtraInput().test(extra))
            return null;
        ItemStack main = findMain(pooledInputs(basin), recipe);
        if (main.isEmpty())
            return null;

        ItemStack usedMain = recipe.getMainInput().getMatchingInstance(main);
        ItemStack usedExtra = recipe.getExtraInput().getMatchingInstance(extra);
        ItemStack result = recipe.getOutput(usedMain, usedExtra);
        if (result.isEmpty())
            return null;

        FilteringBehaviour filter = basin.getFilter();
        if (filter == null || !filter.test(result))
            return null;
        if (!basin.acceptOutputs(List.of(result.copy()), List.of(), true))
            return null;
        return new Craft(usedMain, usedExtra, result);
    }

    private record Craft(ItemStack main, ItemStack extra, ItemStack result) {}

    @Override
    protected boolean applyRecipe(BasinBlockEntity basin, Recipe<?> recipe) {
        if (!(recipe instanceof CombinerRecipe combiner))
            return false;
        Craft craft = prepare(basin, combiner);
        if (craft == null)
            return false;

        // 같은 아이템이 여러 칸에 나뉘어 있을 수 있으므로 칸을 돌며 필요한 만큼 뺀다.
        IItemHandlerModifiable inv = basin.getInputInventory();
        int remaining = craft.main().getCount();
        for (int slot = 0; slot < inv.getSlots() && remaining > 0; slot++) {
            if (!ItemStack.isSameItemSameComponents(inv.getStackInSlot(slot), craft.main()))
                continue;
            remaining -= inv.extractItem(slot, remaining, false).getCount();
        }
        extraInv.extractItem(0, craft.extra().getCount(), false);
        basin.acceptOutputs(List.of(craft.result().copy()), List.of(), false);
        return true;
    }

    /** Mekanism Combiner의 기본 가공 시간과 같게. */
    @Override
    protected int getProcessingDuration(Recipe<?> recipe) {
        return TileEntityCombiner.BASE_TICKS_REQUIRED;
    }

    /** {@link #getMatchingRecipes}를 직접 구현하므로 Create의 레시피 캐시는 쓰이지 않는다. */
    @Override
    protected boolean matchStaticFilters(RecipeHolder<? extends Recipe<?>> recipe) {
        return recipe.value() instanceof CombinerRecipe;
    }

    @Override
    protected Object getRecipeCacheKey() {
        return MekanismRecipeType.COMBINING;
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, extraInv);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Extra", extraInv.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        extraInv.deserializeNBT(registries, compound.getCompound("Extra"));
        super.read(compound, registries, clientPacket);
    }
}
