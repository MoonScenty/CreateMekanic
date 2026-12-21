package me.moonscenty.createmekanic.content.chargepad;

import com.simibubi.create.AllShapes;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import me.moonscenty.createmekanic.registry.CMBlockEntityTypes;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Mechanical Chargepad. Mekanism Chargepad에 대응하는 블록으로, 아래에서 축으로 돌리면 위에 올라선 플레이어와
 * Robit 같은 개체를 충전한다. 충전은 {@link MechanicalChargepadBlockEntity}가 한다.
 *
 * <p>Mekanism Chargepad처럼 놓을 때 앞면이 플레이어를 보고, 충전 포트는 뒤쪽에 선다. 누가 올라서서 충전이
 * 시작되면 {@link #ACTIVE}가 켜져 LED가 빛난다.</p>
 */
public class MechanicalChargepadBlock extends KineticBlock implements IBE<MechanicalChargepadBlockEntity> {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    /** 북쪽을 볼 때의 모양. 하우징과 발판, 남쪽(뒤)의 받침 기둥과 포트. */
    private static final VoxelShaper SHAPE = new AllShapes.Builder(Block.box(0, 0, 0, 16, 6, 16))
            .add(1, 6, 1, 15, 7, 15)
            .add(6.5, 7, 13, 9.5, 9, 15)
            .add(3, 9, 12.5, 13, 15, 15.5)
            .forHorizontal(Direction.NORTH);

    public MechanicalChargepadBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(ACTIVE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING, ACTIVE));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.get(state.getValue(FACING));
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.DOWN;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return Axis.Y;
    }

    @Override
    public Class<MechanicalChargepadBlockEntity> getBlockEntityClass() {
        return MechanicalChargepadBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MechanicalChargepadBlockEntity> getBlockEntityType() {
        return CMBlockEntityTypes.MECHANICAL_CHARGEPAD.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
        return false;
    }
}
