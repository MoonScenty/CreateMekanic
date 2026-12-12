package me.moonscenty.createmekanic.content.chemistry;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import me.moonscenty.createmekanic.registry.CMBlockEntityTypes;
import me.moonscenty.createmekanic.registry.CMBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Mekanism Chemical Infuser: 양옆으로 기체 둘이 들어가 가운데에서 하나가 나온다. 세 칸 너비.
 *
 * <p>이 블록이 가운데이고 모든 것(탱크, 레시피, 양옆으로 한 칸씩 뻗은 모델)을 갖는다. 양옆 두 칸은
 * {@link MechanicalChemistryInfuserSideBlock}으로, 손으로 놓지 않고 {@link #tick}이 놓는다. 옆 탱크의
 * 히트박스와 그쪽 기체가 들어오는 면을 맡는다. 양옆 칸 중 하나라도 막혀 있으면 설치를 거부한다.</p>
 *
 * <p>{@link #FACING}은 앞면(가운데 탱크의 유리벽)이 보는 방향이다. 돌리지 않은 모델은
 * {@code facing=north}이고, 앞에서 볼 때 "왼쪽" 탱크는 +X, 즉 {@code facing.getClockWise()} 쪽이다.</p>
 *
 * <p>모델의 축이 뚜껑 위로 나와 있어 위에서 Y축으로 돌린다.</p>
 */
public class MechanicalChemistryInfuserBlock extends KineticBlock
        implements IWrenchable, IBE<MechanicalChemistryInfuserBlockEntity> {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public MechanicalChemistryInfuserBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING));
    }

    /** 왼쪽 탱크가 서는 칸. */
    public static BlockPos leftPos(BlockPos pos, Direction facing) {
        return pos.relative(facing.getClockWise());
    }

    /** 오른쪽 탱크가 서는 칸. */
    public static BlockPos rightPos(BlockPos pos, Direction facing) {
        return pos.relative(facing.getCounterClockWise());
    }

    /**
     * 꽉 찬 블록이 아니라 실제 부피. 충돌 모양이 칸을 채우면 그 안의 모델 면이 모두 칸 경계에 붙은 것으로
     * 취급되어, 유리 뒤의 기체가 까맣게 그려진다.
     */
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return ChemistryInfuserShapes.MIDDLE.get(state.getValue(FACING));
    }

    /** 플레이어를 보게 놓되, 양옆 칸이 모두 비어 있을 때만. null이면 설치를 거부한다. */
    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        if (!level.getBlockState(leftPos(pos, facing)).canBeReplaced()
                || !level.getBlockState(rightPos(pos, facing)).canBeReplaced())
            return null;
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (!level.getBlockTicks().hasScheduledTick(pos, this))
            level.scheduleTick(pos, this, 1);
    }

    /**
     * 양옆 칸을 놓거나, 그새 무언가 들어왔으면 포기한다. {@code onPlace}에서 바로 놓으면 다른 설치 도중에
     * 끼어들 수 있어 한 틱 뒤에 한다.
     */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Direction facing = state.getValue(FACING);
        BlockPos left = leftPos(pos, facing);
        BlockPos right = rightPos(pos, facing);
        BlockState wantedLeft = MechanicalChemistryInfuserSideBlock.stateFor(facing, true);
        BlockState wantedRight = MechanicalChemistryInfuserSideBlock.stateFor(facing, false);

        BlockState atLeft = level.getBlockState(left);
        BlockState atRight = level.getBlockState(right);
        boolean leftOk = atLeft == wantedLeft || atLeft.canBeReplaced();
        boolean rightOk = atRight == wantedRight || atRight.canBeReplaced();
        if (!leftOk || !rightOk) {
            level.destroyBlock(pos, true);
            return;
        }
        if (atLeft != wantedLeft)
            level.setBlockAndUpdate(left, wantedLeft);
        if (atRight != wantedRight)
            level.setBlockAndUpdate(right, wantedRight);
    }

    /**
     * 가운데를 부수면 양옆도 치운다. 이 시점엔 이미 여기에 새 상태가 들어 있어 옆 칸에게 "가운데가 아직
     * 있나"를 물으면 늘 아니라고 하므로, 옆 칸이 무엇인지만 확인한다.
     */
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            Direction facing = state.getValue(FACING);
            for (BlockPos side : new BlockPos[] { leftPos(pos, facing), rightPos(pos, facing) })
                if (CMBlocks.MECHANICAL_CHEMISTRY_INFUSER_SIDE.has(level.getBlockState(side)))
                    level.setBlockAndUpdate(side, Blocks.AIR.defaultBlockState());
        }
        IBE.onRemove(state, level, pos, newState);
        super.onRemove(state, level, pos, newState, isMoving);
    }

    /** 렌치로 돌리지 않는다. 양옆 칸이 예전 방향을 보는 채로 남는다. */
    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        return InteractionResult.PASS;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.UP;
    }

    @Override
    public Class<MechanicalChemistryInfuserBlockEntity> getBlockEntityClass() {
        return MechanicalChemistryInfuserBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MechanicalChemistryInfuserBlockEntity> getBlockEntityType() {
        return CMBlockEntityTypes.MECHANICAL_CHEMISTRY_INFUSER.get();
    }
}
