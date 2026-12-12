package me.moonscenty.createmekanic.content.crusher;

import com.simibubi.create.AllShapes;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.foundation.block.IBE;

import me.moonscenty.createmekanic.registry.CMBlockEntityTypes;

import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/**
 * Mechanical Crusher. Mekanism Crusher에 대응하는 기계로, Create Millstone을 옮긴 것이다.
 *
 * <p>Millstone과 같다: 아래에서 축으로, 옆에서 톱니바퀴로 돌리고, 위에 떨어진 아이템과 벨트·호퍼로 들어온 아이템을
 * 갈아 안에 쌓아 두며, 빈손으로 누르면 결과물을 꺼내 준다(결과물이 없으면 넣은 것을). 무엇으로 가는지만
 * {@link MechanicalCrusherBlockEntity}에서 Mekanism 레시피를 따른다.</p>
 *
 * <p>Create 코드를 옮긴 부분은 MIT - LICENSE-THIRD-PARTY.md 참고.</p>
 */
public class MechanicalCrusherBlock extends KineticBlock implements IBE<MechanicalCrusherBlockEntity>, ICogWheel {

    public MechanicalCrusherBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
        return AllShapes.MILLSTONE;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.DOWN;
    }

    /** 빈손으로 누르면 결과물을, 결과물이 없으면 넣어 둔 것을 돌려받는다. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;

        withBlockEntityDo(level, pos, crusher -> {
            boolean emptyOutput = true;
            IItemHandlerModifiable inv = crusher.outputInv;
            for (int slot = 0; slot < inv.getSlots(); slot++) {
                ItemStack stackInSlot = inv.getStackInSlot(slot);
                if (!stackInSlot.isEmpty())
                    emptyOutput = false;
                player.getInventory().placeItemBackInInventory(stackInSlot);
                inv.setStackInSlot(slot, ItemStack.EMPTY);
            }

            if (emptyOutput) {
                inv = crusher.inputInv;
                for (int slot = 0; slot < inv.getSlots(); slot++) {
                    player.getInventory().placeItemBackInInventory(inv.getStackInSlot(slot));
                    inv.setStackInSlot(slot, ItemStack.EMPTY);
                }
            }

            crusher.setChanged();
            crusher.sendData();
        });

        return ItemInteractionResult.SUCCESS;
    }

    /** 위에 떨어진 아이템을 받아들인다. 갈 수 있는 것만 들어가고 나머지는 그대로 남는다. */
    @Override
    public void updateEntityAfterFallOn(BlockGetter worldIn, Entity entityIn) {
        super.updateEntityAfterFallOn(worldIn, entityIn);

        if (entityIn.level().isClientSide)
            return;
        if (!(entityIn instanceof ItemEntity itemEntity))
            return;
        if (!entityIn.isAlive())
            return;

        MechanicalCrusherBlockEntity crusher = null;
        for (BlockPos pos : Iterate.hereAndBelow(entityIn.blockPosition()))
            if (crusher == null)
                crusher = getBlockEntity(worldIn, pos);

        if (crusher == null)
            return;

        IItemHandler capability = crusher.getLevel()
                .getCapability(Capabilities.ItemHandler.BLOCK, crusher.getBlockPos(), null);
        if (capability == null)
            return;

        ItemStack remainder = capability.insertItem(0, itemEntity.getItem(), false);
        if (remainder.isEmpty())
            itemEntity.discard();
        if (remainder.getCount() < itemEntity.getItem().getCount())
            itemEntity.setItem(remainder);
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return Axis.Y;
    }

    @Override
    public Class<MechanicalCrusherBlockEntity> getBlockEntityClass() {
        return MechanicalCrusherBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MechanicalCrusherBlockEntity> getBlockEntityType() {
        return CMBlockEntityTypes.MECHANICAL_CRUSHER.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
        return false;
    }
}
