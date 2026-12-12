package me.moonscenty.createmekanic.content.solar;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.api.equipment.goggles.IProxyHoveringInformation;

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
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Solar Neutron Collector의 위 칸, 하늘을 봐야 하는 쪽.
 *
 * <p>아무것도 그리지 않는다: 아래 기계의 모델이 두 칸 높이라 이 칸까지 올라온다. 이 블록은 그 칸을 차지해 다른
 * 블록이 들어오지 못하게 하는 자리다. 기계가 자기 틱에 놓고, 어느 쪽을 부수든 다른 쪽도 같이 사라진다.</p>
 */
public class SolarNeutronCollectorPanelBlock extends Block implements IProxyHoveringInformation {

    public static final MapCodec<SolarNeutronCollectorPanelBlock> CODEC = simpleCodec(SolarNeutronCollectorPanelBlock::new);

    /** 패널 중 이 칸에 걸친 부분만. 꽉 찬 블록이면 아래 기계 모델의 안쪽 면이 어둡게 그려진다. */
    private static final VoxelShape PANEL = Shapes.box(0, 0, 0, 1, 7 / 16d, 1);

    public SolarNeutronCollectorPanelBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    /** 기계 자리: 바로 아래. */
    public static BlockPos machinePos(BlockPos pos) {
        return pos.below();
    }

    /** 패널을 고글로 보면 아래 기계의 내용을 보여 준다. 탱크는 아래 블록에 있다. */
    @Override
    public BlockPos getInformationSource(Level level, BlockPos pos, BlockState state) {
        return machinePos(pos);
    }

    public static boolean stillValid(BlockGetter level, BlockPos pos, BlockState state) {
        return state.getBlock() instanceof SolarNeutronCollectorPanelBlock
                && level.getBlockState(machinePos(pos)).getBlock() instanceof SolarNeutronCollectorBlock;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return PANEL;
    }

    /** 패널을 집으면 기계를 준다. 아이템이 있는 것은 기계뿐이다. */
    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos,
            Player player) {
        return level.getBlockState(machinePos(pos)).getBlock().asItem().getDefaultInstance();
    }

    /** 패널을 부수면 기계가 부서지고, 기계가 떨어진다. */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && stillValid(level, pos, state))
            level.destroyBlock(machinePos(pos), true);
        super.onRemove(state, level, pos, newState, isMoving);
    }

    /**
     * 기계가 사라지면 패널도 사라진다. {@code /setblock}, 장치가 기계를 끌어가는 경우, 갱신을 누르는 폭발처럼
     * 기계가 직접 치울 기회가 없는 경우까지 이웃 갱신으로 덮는다.
     */
    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbour, LevelAccessor level,
            BlockPos pos, BlockPos neighbourPos) {
        if (direction == Direction.DOWN && !(neighbour.getBlock() instanceof SolarNeutronCollectorBlock))
            return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, direction, neighbour, level, pos, neighbourPos);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
        return false;
    }
}
