package me.moonscenty.createmekanic.content.nutrition;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import me.moonscenty.createmekanic.content.vat.VatBlockEntity;

import mekanism.api.recipes.ItemStackToFluidOptionalItemRecipe;
import mekanism.api.recipes.ItemStackToFluidOptionalItemRecipe.FluidOptionalItemOutput;
import mekanism.common.tile.machine.TileEntityNutritionalLiquifier;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Mekanism Nutritional Liquifier의 회전력 버전.
 *
 * <p>Nutritional Liquifier에는 레시피 파일이 없다. Mekanism은 음식의 포만도를 읽어 그 자리에서 레시피를 만든다:
 * 포만도 × 50mB의 Nutritional Paste와, 먹고 남는 그릇(스튜의 그릇, 꿀의 병). 이 기계도 Mekanism의
 * {@link TileEntityNutritionalLiquifier#getRecipe(ItemStack)}로 같은 레시피를 만들어 쓰므로, 다른 모드의 음식까지
 * 모두 Mekanism 기계와 같은 양으로 처리된다.</p>
 *
 * <p>페이스트는 Basin의 유체 출력으로, 남은 그릇은 Basin의 아이템 출력으로 간다. 헤드가 한 번 내려올 때 음식 하나를
 * 처리한다.</p>
 */
public class NutritionalLiquidMixerBlockEntity extends VatBlockEntity {

    public NutritionalLiquidMixerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /**
     * Create Mixer처럼 헤드도 돈다 - 이 기계는 실제로 섞는다. 내려가 있는 동안은 두 배로, 쉬는 동안은 절반으로.
     */
    public float getRenderedHeadRotationSpeed(float partialTicks) {
        float speed = getSpeed();
        if (running) {
            if (runningTicks < 15)
                return speed;
            if (runningTicks <= 20)
                return speed * 2;
            return speed;
        }
        return speed / 2;
    }

    // --- 레시피 ---------------------------------------------------------------------------------

    /** Basin의 첫 음식으로 Mekanism이 만드는 레시피. 포만도가 없는 아이템은 Mekanism처럼 건너뛴다. */
    @Override
    protected List<Recipe<?>> getMatchingRecipes() {
        List<Recipe<?>> list = new ArrayList<>();
        if (level == null)
            return list;
        BasinBlockEntity basin = getBasin().orElse(null);
        if (basin == null)
            return list;
        for (ItemStack item : pooledInputs(basin)) {
            ItemStackToFluidOptionalItemRecipe recipe = TileEntityNutritionalLiquifier.getRecipe(item.copyWithCount(1));
            if (recipe != null && matchBasinRecipe(recipe)) {
                list.add(recipe);
                break;
            }
        }
        return list;
    }

    /** Basin의 음식, 출력 자리(페이스트와 그릇), Basin 필터가 모두 맞아야 헤드가 내려온다. */
    @Override
    protected <I extends RecipeInput> boolean matchBasinRecipe(Recipe<I> recipe) {
        if (!(recipe instanceof ItemStackToFluidOptionalItemRecipe liquifying))
            return false;
        BasinBlockEntity basin = getBasin().orElse(null);
        return basin != null && prepare(basin, liquifying) != null;
    }

    /** 이번에 쓸 음식과 결과. 하나라도 안 맞으면 null. */
    @Nullable
    private Craft prepare(BasinBlockEntity basin, ItemStackToFluidOptionalItemRecipe recipe) {
        for (ItemStack item : pooledInputs(basin)) {
            if (!recipe.test(item))
                continue;
            ItemStack used = recipe.getInput().getMatchingInstance(item);
            FluidOptionalItemOutput output = recipe.getOutput(used);
            FluidStack paste = output.fluid();
            if (paste.isEmpty())
                return null;

            FilteringBehaviour filter = basin.getFilter();
            if (filter == null || !filter.test(paste))
                return null;

            List<ItemStack> items = output.optionalItem().isEmpty() ? List.of()
                    : List.of(output.optionalItem().copy());
            if (!basin.acceptOutputs(items, List.of(paste.copy()), true))
                return null;
            return new Craft(used, paste, output.optionalItem());
        }
        return null;
    }

    private record Craft(ItemStack used, FluidStack paste, ItemStack leftover) {}

    @Override
    protected boolean applyRecipe(BasinBlockEntity basin, Recipe<?> recipe) {
        if (!(recipe instanceof ItemStackToFluidOptionalItemRecipe liquifying))
            return false;
        Craft craft = prepare(basin, liquifying);
        if (craft == null)
            return false;
        consumeInput(basin, craft.used());
        List<ItemStack> items = craft.leftover().isEmpty() ? List.of() : List.of(craft.leftover().copy());
        basin.acceptOutputs(items, List.of(craft.paste().copy()), false);
        return true;
    }

    /** Mekanism Nutritional Liquifier의 기본 가공 시간과 같게. */
    @Override
    protected int getProcessingDuration(Recipe<?> recipe) {
        return TileEntityNutritionalLiquifier.BASE_TICKS_REQUIRED;
    }

    /** {@link #getMatchingRecipes}를 직접 구현하므로 Create의 레시피 캐시는 쓰이지 않는다. */
    @Override
    protected boolean matchStaticFilters(RecipeHolder<? extends Recipe<?>> recipe) {
        return recipe.value() instanceof ItemStackToFluidOptionalItemRecipe;
    }

    /** Mekanism도 이 레시피에 레시피 타입을 두지 않는다. 캐시 열쇠로만 쓰인다. */
    @Override
    protected Object getRecipeCacheKey() {
        return TileEntityNutritionalLiquifier.class;
    }
}
