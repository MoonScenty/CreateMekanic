package me.moonscenty.createmekanic.content.solar;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.AllShapes;
import com.simibubi.create.foundation.block.IBE;

import me.moonscenty.createmekanic.registry.CMBlockEntityTypes;
import me.moonscenty.createmekanic.registry.CMBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Solar Neutron Collector. Mekanism Solar Neutron Activator에 대응하는, 이 모드에서 유일하게 회전력을 받지 않는 기계.
 *
 * <p>다른 기계는 Mekanism 기계의 전력 소모를 Create의 회전력으로 옮긴 것이다. Mekanism의 Solar Neutron
 * Activator는 햇빛만으로 돌고 전력을 쓰지 않으므로, 축을 달면 원래 없던 비용을 만들어 내는 셈이다. 그래서 축
 * 없는 평범한 블록이고, 작동을 막는 것은 하늘이다 - {@link SolarNeutronCollectorBlockEntity#canSeeSun()}.</p>
 *
 * <p>두 칸 높이이고 Basin을 따로 쓰지 않는다. 레시피의 양쪽이 모두 기체라 두 탱크가 기계 안에 있다. 위 칸은
 * {@link SolarNeutronCollectorPanelBlock}으로, {@link #tick}이 놓으며 손으로는 놓을 수 없다. 그 자리가 막혀
 * 있으면 설치 자체가 거부된다.</p>
 */
public class SolarNeutronCollectorBlock extends Block implements IBE<SolarNeutronCollectorBlockEntity> {

    public SolarNeutronCollectorBlock(Properties properties) {
        super(properties);
    }

    /** 패널 자리: 바로 위. */
    public static BlockPos panelPos(BlockPos pos) {
        return pos.above();
    }

    /** null을 돌려주면 설치가 거부된다 - 바닐라가 "자리가 없다"를 알리는 방식이다. */
    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null)
            return null;
        if (!context.getLevel().getBlockState(panelPos(context.getClickedPos())).canBeReplaced())
            return null;
        return state;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (!level.getBlockTicks().hasScheduledTick(pos, this))
            level.scheduleTick(pos, this, 1);
    }

    /**
     * 패널을 세우거나, 그 사이 무언가가 자리를 차지했으면 포기한다. Create처럼 {@code onPlace}가 아니라 다음 틱에
     * 한다: {@code onPlace}에서 바로 놓으면 다른 블록의 설치 도중에 끼어들 수 있다.
     */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos panel = panelPos(pos);
        BlockState occupied = level.getBlockState(panel);
        BlockState wanted = CMBlocks.SOLAR_NEUTRON_COLLECTOR_PANEL.getDefaultState();

        if (occupied.is(wanted.getBlock()))
            return;
        if (!occupied.canBeReplaced()) {
            level.destroyBlock(pos, false);
            return;
        }
        level.setBlockAndUpdate(panel, wanted);
    }

    /**
     * 기계를 부수면 패널도 치운다. {@code onRemove}는 월드가 이미 새 상태를 가진 뒤에 불리므로, 패널 아래에 기계가
     * 아직 있는지는 묻지 않는다 - 늘 없다고 나와 패널이 남는다.
     */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        BlockPos panel = panelPos(pos);
        if (!state.is(newState.getBlock())
                && level.getBlockState(panel).getBlock() instanceof SolarNeutronCollectorPanelBlock)
            level.setBlockAndUpdate(panel, Blocks.AIR.defaultBlockState());
        IBE.onRemove(state, level, pos, newState);
    }

    /** 모델의 아래 절반이 Basin이므로 Basin의 모양을 쓴다. 가운데가 비어 있어 모델 안쪽이 어둡게 그려지지 않는다. */
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return AllShapes.BASIN_BLOCK_SHAPE;
    }

    /** 클릭은 속을 채운 모양으로 받아 Basin 속을 통과해 누르지 않게 한다. */
    @Override
    protected VoxelShape getInteractionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return AllShapes.BASIN_RAYTRACE_SHAPE;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
        return false;
    }

    @Override
    public Class<SolarNeutronCollectorBlockEntity> getBlockEntityClass() {
        return SolarNeutronCollectorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SolarNeutronCollectorBlockEntity> getBlockEntityType() {
        return CMBlockEntityTypes.SOLAR_NEUTRON_COLLECTOR.get();
    }
}
