package me.moonscenty.createmekanic.content.enricher;

import com.simibubi.create.AllShapes;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import me.moonscenty.createmekanic.registry.CMBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Mekanism의 Enrichment Chamber를 Create의 Mechanical Press 형태로 옮긴 블록.
 *
 * <p>{@code MechanicalPressBlock}을 바탕으로 했다. 자체 인벤토리 없이 측면에서 축을 받아 아래에 놓인
 * Depot·벨트·바닥 아이템을 가공한다. 어떤 레시피를 쓰는지는 {@link MechanicalEnricherBlockEntity}에 있다.</p>
 */
public class MechanicalEnricherBlock extends HorizontalKineticBlock implements IBE<MechanicalEnricherBlockEntity> {

    public MechanicalEnricherBlock(Properties properties) {
        super(properties);
    }

    /** 프레스와 같은 모양. 플레이어에게는 지나가기 쉽게 단순한 상자를 돌려준다. */
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (context instanceof EntityCollisionContext entityContext
                && entityContext.getEntity() instanceof Player)
            return AllShapes.CASING_14PX.get(Direction.DOWN);
        return AllShapes.MECHANICAL_PROCESSOR_SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction preferred = getPreferredHorizontalFacing(context);
        if (preferred != null)
            return defaultBlockState().setValue(HORIZONTAL_FACING, preferred);
        return super.getStateForPlacement(context);
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public Class<MechanicalEnricherBlockEntity> getBlockEntityClass() {
        return MechanicalEnricherBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MechanicalEnricherBlockEntity> getBlockEntityType() {
        return CMBlockEntityTypes.MECHANICAL_ENRICHER.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
        return false;
    }
}
