package me.moonscenty.createmekanic.content.machine;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Create Basin을 직접 품는 기계 - 이유는 {@link BasinCarryingBlockEntity} 참고.
 *
 * <p>Basin을 들고 우클릭하면 끼우고, 빈손으로 우클릭하면 Basin과 그 안의 것을 돌려받는다. 블록을 부숴도
 * 모두 돌려준다. Basin으로 무엇을 하든 이 처리는 같으므로 여기에 둔다.</p>
 *
 * <p>위쪽 톱니바퀴가 아니라 Create의 Speed Controller처럼 몸체를 가로지르는 축으로 돌린다.</p>
 */
public abstract class BasinCarryingBlock<T extends BasinCarryingBlockEntity> extends HorizontalAxisKineticBlock
        implements IBE<T> {

    protected BasinCarryingBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hitResult) {

        return onBlockEntityUseItemOn(level, pos, be -> {
            if (stack.isEmpty()) {
                if (!be.hasBasin())
                    return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
                if (!level.isClientSide) {
                    be.spillContents()
                            .forEach(spilled -> player.getInventory().placeItemBackInInventory(spilled));
                    player.getInventory().placeItemBackInInventory(be.removeBasin());
                }
                return ItemInteractionResult.SUCCESS;
            }

            if (!stack.is(AllBlocks.BASIN.asItem()) || be.hasBasin())
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            if (!level.isClientSide) {
                be.installBasin(stack);
                if (!player.isCreative())
                    stack.shrink(1);
            }
            return ItemInteractionResult.SUCCESS;
        });
    }

    /** 부수면 Basin과 그 안의 것이 나온다. */
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (state.getBlock() == newState.getBlock()) {
            super.onRemove(state, level, pos, newState, movedByPiston);
            return;
        }
        withBlockEntityDo(level, pos, be -> {
            be.spillContents().forEach(spilled -> Block.popResource(level, pos, spilled));
            ItemStack basin = be.removeBasin();
            if (!basin.isEmpty())
                Block.popResource(level, pos, basin);
        });
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
