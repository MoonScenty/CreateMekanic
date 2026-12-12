package me.moonscenty.createmekanic.content.enricher;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import mekanism.api.recipes.ItemStackToItemStackRecipe;
import mekanism.common.recipe.MekanismRecipeType;

import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 프레스처럼 아래에 놓인 아이템을 가공하는 Enrichment Chamber.
 *
 * <p>레시피는 Mekanism의 {@code mekanism:enriching}을 그대로 읽는다. 그래서 Mekanism, 다른 애드온,
 * 데이터팩으로 추가된 레시피가 모두 동작한다. 헤드 동작과 벨트·Depot·바닥 처리는
 * {@link EnrichingBehaviour}가 맡고, 여기서는 레시피 조회와 결과 생성만 한다.</p>
 *
 * <p>Mekanism 레시피는 Create의 Basin 레시피 체계와 맞지 않으므로 Basin 모드는 없다.</p>
 */
public class MechanicalEnricherBlockEntity extends KineticBlockEntity
        implements EnrichingBehaviour.EnrichingBehaviourSpecifics {

    public EnrichingBehaviour pressingBehaviour;

    public MechanicalEnricherBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** 아래로 내려오는 헤드와 블록 위로 솟은 기둥이 잘리지 않도록 넓힌다. */
    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).expandTowards(0, -1.5, 0)
                .expandTowards(0, 1, 0);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        pressingBehaviour = new EnrichingBehaviour(this);
        behaviours.add(pressingBehaviour);
    }

    public EnrichingBehaviour getPressingBehaviour() {
        return pressingBehaviour;
    }

    /** 수량까지 만족하는 레시피만 돌려준다. Mekanism 입력 재료는 개수를 함께 검사한다. */
    @Nullable
    public ItemStackToItemStackRecipe getRecipe(ItemStack item) {
        if (level == null || item.isEmpty())
            return null;
        return MekanismRecipeType.ENRICHING.getInputCache()
                .findFirstRecipe(level, item);
    }

    @Override
    public int getInputAmount(ItemStack stack) {
        ItemStackToItemStackRecipe recipe = getRecipe(stack);
        if (recipe == null)
            return 0;
        return recipe.getInput()
                .getMatchingInstance(stack)
                .getCount();
    }

    /** 한 번 내려찍을 때의 결과. 입력은 레시피가 요구하는 개수만큼만 쓴다. */
    private ItemStack process(ItemStackToItemStackRecipe recipe, ItemStack input) {
        return recipe.getOutput(recipe.getInput()
                .getMatchingInstance(input));
    }

    @Override
    public boolean tryProcessInWorld(ItemEntity itemEntity, boolean simulate) {
        ItemStack item = itemEntity.getItem();
        ItemStackToItemStackRecipe recipe = getRecipe(item);
        if (recipe == null)
            return false;
        if (simulate)
            return true;

        int consumed = getInputAmount(item);
        pressingBehaviour.particleItems.add(item);

        // 한 번에 한 작업씩. 바닥에 던진 한 묶음이 한 번에 결과 한 묶음이 되지 않게 한다.
        ItemStack result = process(recipe, item);
        if (!result.isEmpty()) {
            ItemEntity created = new ItemEntity(level, itemEntity.getX(), itemEntity.getY(), itemEntity.getZ(), result);
            created.setDefaultPickUpDelay();
            created.setDeltaMovement(VecHelper.offsetRandomly(Vec3.ZERO, level.random, .05f));
            level.addFreshEntity(created);
        }
        item.shrink(consumed);
        return true;
    }

    @Override
    public boolean tryProcessOnBelt(TransportedItemStack input, List<ItemStack> outputList, boolean simulate) {
        ItemStackToItemStackRecipe recipe = getRecipe(input.stack);
        if (recipe == null)
            return false;
        if (simulate)
            return true;

        pressingBehaviour.particleItems.add(input.stack);
        ItemStack result = process(recipe, input.stack);
        if (!result.isEmpty())
            outputList.add(result);
        return true;
    }

    @Override
    public void onPressingCompleted() {
    }

    @Override
    public float getKineticSpeed() {
        return getSpeed();
    }

    @Override
    public int getParticleAmount() {
        return 15;
    }
}
