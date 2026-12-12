package me.moonscenty.createmekanic.content.sawmill;

import com.simibubi.create.AllShapes;
import com.simibubi.create.content.kinetics.base.DirectionalAxisKineticBlock;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.content.kinetics.drill.DrillBlock;
import com.simibubi.create.content.kinetics.saw.SawBlock;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.damageTypes.CreateDamageSources;

import me.moonscenty.createmekanic.registry.CMBlockEntityTypes;

import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Mechanical Sawmill. Mekanism Precision Sawmill에 대응하는 기계로, Create Mechanical Saw를 옮긴 것이다.
 *
 * <p>Create 톱은 놓는 방향에 따라 두 가지 일을 한다: 옆을 보면 앞의 나무를 베고, 위를 보면 위로 지나가는 아이템을
 * 가공한다. 이 기계는 가공만 하므로 늘 위를 본다. 그래서 Create 톱의 {@code FACING} 속성이 없고, 축 방향(어느 수평
 * 축으로 도는지)과 윗면 무늬 방향만 갖는다. 블록을 부수는 기능과 장치에 실려 움직이는 기능도 없다.</p>
 *
 * <p>나머지는 Create 톱과 같다: 축 방향으로 아이템을 밀어 보내고, 위에 선 엔티티를 다치게 하고, 빈손으로 누르면
 * 안의 아이템을 꺼내 준다. 레시피는 {@link MechanicalSawmillBlockEntity}에서 Mekanism을 따른다.</p>
 *
 * <p>Create 코드를 옮긴 부분은 MIT - LICENSE-THIRD-PARTY.md 참고.</p>
 */
public class MechanicalSawmillBlock extends KineticBlock implements IBE<MechanicalSawmillBlockEntity> {

    /** 참이면 X축으로 돈다(아이템은 Z축으로 지나간다). Create 톱과 같은 속성을 써서 모델 상태 이름도 같다. */
    public static final BooleanProperty AXIS_ALONG_FIRST_COORDINATE =
            DirectionalAxisKineticBlock.AXIS_ALONG_FIRST_COORDINATE;
    /** 윗면 무늬를 반대로 돌려 그릴지. 모양만 바꾼다. */
    public static final BooleanProperty FLIPPED = SawBlock.FLIPPED;

    public MechanicalSawmillBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(AXIS_ALONG_FIRST_COORDINATE, FLIPPED));
    }

    /**
     * Create 톱을 위로 놓을 때와 같다: 바라보는 수평 방향을 따르되, 옆에 축이 하나 있으면 그 축에 맞춘다.
     */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        boolean alongFirst = context.getHorizontalDirection().getAxis() == Axis.X;

        Direction preferredSide = null;
        for (Direction side : Iterate.horizontalDirections) {
            if (!hasShaftFrom(world, pos, side))
                continue;
            if (preferredSide != null && preferredSide.getAxis() != side.getAxis()) {
                preferredSide = null;
                break;
            }
            preferredSide = side;
        }
        if (preferredSide != null)
            alongFirst = preferredSide.getAxis() == Axis.X;

        return defaultBlockState()
                .setValue(AXIS_ALONG_FIRST_COORDINATE, alongFirst)
                .setValue(FLIPPED, context.getHorizontalDirection().getAxisDirection() == AxisDirection.POSITIVE);
    }

    private static boolean hasShaftFrom(LevelReader reader, BlockPos pos, Direction side) {
        BlockPos neighbourPos = pos.relative(side);
        BlockState neighbour = reader.getBlockState(neighbourPos);
        return neighbour.getBlock() instanceof IRotate rotate
                && rotate.hasShaftTowards(reader, neighbourPos, neighbour, side.getOpposite());
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(AXIS_ALONG_FIRST_COORDINATE) ? Axis.X : Axis.Z;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == getRotationAxis(state);
    }

    /** 렌치로 돌리면 축만 바뀐다. 무늬 방향은 Create 톱이 위를 볼 때와 같이 맞춘다. */
    @Override
    public BlockState getRotatedBlockState(BlockState originalState, Direction targetedFace) {
        BlockState newState = originalState.cycle(AXIS_ALONG_FIRST_COORDINATE);
        if (targetedFace.getAxis() == Axis.Y && !originalState.getValue(AXIS_ALONG_FIRST_COORDINATE))
            newState = newState.cycle(FLIPPED);
        return newState;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rot) {
        BlockState newState = state;
        if (rot.ordinal() % 2 == 1)
            newState = newState.cycle(AXIS_ALONG_FIRST_COORDINATE);
        if (rot.ordinal() % 2 == 1 && (rot == Rotation.CLOCKWISE_90) != state.getValue(AXIS_ALONG_FIRST_COORDINATE))
            newState = newState.cycle(FLIPPED);
        if (rot == Rotation.CLOCKWISE_180)
            newState = newState.cycle(FLIPPED);
        return newState;
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirrorIn) {
        boolean alongX = state.getValue(AXIS_ALONG_FIRST_COORDINATE);
        if (alongX && mirrorIn == Mirror.FRONT_BACK)
            return state.cycle(FLIPPED);
        if (!alongX && mirrorIn == Mirror.LEFT_RIGHT)
            return state.cycle(FLIPPED);
        return state;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
        return AllShapes.CASING_12PX.get(Direction.UP);
    }

    /** 빈손으로 누르면 안의 아이템을 모두 꺼내 준다. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (player.isSpectator() || !stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

        return onBlockEntityUseItemOn(level, pos, be -> {
            for (int i = 0; i < be.inventory.getSlots(); i++) {
                ItemStack heldItemStack = be.inventory.getStackInSlot(i);
                if (!level.isClientSide && !heldItemStack.isEmpty())
                    player.getInventory().placeItemBackInInventory(heldItemStack);
            }
            be.inventory.clear();
            be.notifyUpdate();
            return ItemInteractionResult.SUCCESS;
        });
    }

    /** 돌고 있는 톱날 위에 선 엔티티는 다친다. 아이템은 다치지 않고 {@link #updateEntityAfterFallOn}에서 받는다. */
    @Override
    public void entityInside(BlockState state, Level worldIn, BlockPos pos, Entity entityIn) {
        if (entityIn instanceof ItemEntity)
            return;
        if (!new AABB(pos).deflate(.1f).intersects(entityIn.getBoundingBox()))
            return;
        withBlockEntityDo(worldIn, pos, be -> {
            if (be.getSpeed() == 0)
                return;
            entityIn.hurt(CreateDamageSources.saw(worldIn), (float) DrillBlock.getDamage(be.getSpeed()));
        });
    }

    @Override
    public void updateEntityAfterFallOn(BlockGetter worldIn, Entity entityIn) {
        super.updateEntityAfterFallOn(worldIn, entityIn);
        if (!(entityIn instanceof ItemEntity itemEntity))
            return;
        if (entityIn.level().isClientSide)
            return;

        withBlockEntityDo(entityIn.level(), entityIn.blockPosition(), be -> {
            if (be.getSpeed() == 0)
                return;
            be.insertItem(itemEntity);
        });
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.NORMAL;
    }

    @Override
    public Class<MechanicalSawmillBlockEntity> getBlockEntityClass() {
        return MechanicalSawmillBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MechanicalSawmillBlockEntity> getBlockEntityType() {
        return CMBlockEntityTypes.MECHANICAL_SAWMILL.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
        return false;
    }
}
