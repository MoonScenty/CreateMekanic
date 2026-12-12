package me.moonscenty.createmekanic.content.combiner;

import me.moonscenty.createmekanic.content.vat.CogVatBlock;
import me.moonscenty.createmekanic.content.vat.VatBlockEntity;
import me.moonscenty.createmekanic.registry.CMBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Mechanical Combiner. 물건 하나를 직접 들고 있는 Vat이다.
 *
 * <p>설치와 구동은 Mechanical Mixer와 같다. 다른 점은 블록엔티티가 Mekanism Combiner의 보조 입력 슬롯을
 * 갖고 있다는 것이다 - {@link MechanicalCombinerBlockEntity} 참고.</p>
 */
public class MechanicalCombinerBlock extends CogVatBlock {

    public MechanicalCombinerBlock(Properties properties) {
        super(properties);
    }

    /**
     * 우클릭으로 보조 슬롯을 손으로 채우고 비운다. 아이템을 들고 있으면 넣고, 빈손이면 꺼낸다.
     *
     * <p>자동화는 위에서만 닿는다. 옆면은 일부러 막았다 - Vat과 Basin 사이 틈은 Basin에 재료를 넣는
     * 깔때기·호퍼가 지나가는 자리다. 그래서 이게 없으면 잘못 넣은 것을 고칠 방법이 기계를 부수는 것뿐이다.</p>
     */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hitResult) {

        return onBlockEntityUseItemOn(level, pos, be -> {
            if (!(be instanceof MechanicalCombinerBlockEntity combiner))
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

            if (stack.isEmpty()) {
                ItemStack held = combiner.extraInv.extractItem(0, Integer.MAX_VALUE, level.isClientSide);
                if (held.isEmpty())
                    return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
                if (!level.isClientSide)
                    player.getInventory().placeItemBackInInventory(held);
                return ItemInteractionResult.SUCCESS;
            }

            // 클라이언트에서는 시뮬레이션만 해서, 실제로 옮기지 않고도 양쪽이 결과를 똑같이 판단한다.
            ItemStack remainder = combiner.extraInv.insertItem(0, stack, level.isClientSide);
            if (remainder.getCount() == stack.getCount())
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            if (!level.isClientSide)
                player.setItemInHand(hand, remainder);
            return ItemInteractionResult.SUCCESS;
        });
    }

    @Override
    public BlockEntityType<? extends VatBlockEntity> getBlockEntityType() {
        return CMBlockEntityTypes.MECHANICAL_COMBINER.get();
    }
}
