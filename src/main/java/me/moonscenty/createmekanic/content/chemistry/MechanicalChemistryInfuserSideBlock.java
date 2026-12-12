package me.moonscenty.createmekanic.content.chemistry;

import com.simibubi.create.api.equipment.goggles.IProxyHoveringInformation;

import me.moonscenty.createmekanic.foundation.SidedChemicalAccess;
import me.moonscenty.createmekanic.registry.CMBlocks;

import mekanism.common.capabilities.Capabilities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Mechanical Chemistry Infuser의 바깥 두 칸 중 하나 - {@link MechanicalChemistryInfuserBlock} 참고.
 *
 * <p>아무것도 그리지 않는다. 가운데 블록의 모델이 이 칸까지 뻗어 있다. 이 블록은 칸 자체를 위한 것으로,
 * 옆 탱크와 파이프의 히트박스, 그리고 그쪽 기체가 들어오는 바깥 면을 맡는다. 그 면에서만 가운데 블록의
 * 해당 입력 탱크를 내준다.</p>
 *
 * <p>{@link #FACING}은 가운데 블록 것을 따르고, {@link #LEFT}는 어느 쪽 칸인지 말한다.</p>
 */
public class MechanicalChemistryInfuserSideBlock extends Block implements IProxyHoveringInformation {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty LEFT = BooleanProperty.create("left");

    public MechanicalChemistryInfuserSideBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LEFT, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LEFT);
    }

    public static BlockState stateFor(Direction facing, boolean left) {
        return CMBlocks.MECHANICAL_CHEMISTRY_INFUSER_SIDE.getDefaultState()
                .setValue(FACING, facing)
                .setValue(LEFT, left);
    }

    /** 여기서 가운데 블록이 있는 방향. */
    public static Direction towardMiddle(BlockState state) {
        Direction facing = state.getValue(FACING);
        return state.getValue(LEFT) ? facing.getCounterClockWise() : facing.getClockWise();
    }

    /** 이쪽 기체가 들어오는 면: 가운데에서 먼 쪽. */
    public static Direction outerFace(BlockState state) {
        return towardMiddle(state).getOpposite();
    }

    public static BlockPos middlePos(BlockPos pos, BlockState state) {
        return pos.relative(towardMiddle(state));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return (state.getValue(LEFT) ? ChemistryInfuserShapes.LEFT : ChemistryInfuserShapes.RIGHT)
                .get(state.getValue(FACING));
    }

    /** 옆 탱크를 고글로 보면 기계를 읽는다. 탱크는 가운데에 있다. */
    @Override
    public BlockPos getInformationSource(Level level, BlockPos pos, BlockState state) {
        return middlePos(pos, state);
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos,
            Player player) {
        return CMBlocks.MECHANICAL_CHEMISTRY_INFUSER.asStack();
    }

    /** 옆 칸을 부수면 기계가 부서지고, 떨어지는 것은 기계다. */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            BlockPos middle = middlePos(pos, state);
            if (CMBlocks.MECHANICAL_CHEMISTRY_INFUSER.has(level.getBlockState(middle)))
                level.destroyBlock(middle, true);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    /** 명령어나 폭발 등 어떤 식으로든 가운데가 사라지면 옆 칸도 사라진다. */
    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level,
            BlockPos pos, BlockPos neighbourPos) {
        if (direction == towardMiddle(state) && !CMBlocks.MECHANICAL_CHEMISTRY_INFUSER.has(neighbour))
            return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    /** 바깥 면은 이쪽의 입력 탱크를 내주고, 다른 면은 아무것도 내주지 않는다. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlock(Capabilities.CHEMICAL.block(), (level, pos, state, be, side) -> {
            if (side == null || side != outerFace(state))
                return null;
            if (!(level.getBlockEntity(middlePos(pos, state)) instanceof MechanicalChemistryInfuserBlockEntity machine))
                return null;
            return new SidedChemicalAccess(machine, side);
        }, CMBlocks.MECHANICAL_CHEMISTRY_INFUSER_SIDE.get());
    }
}
