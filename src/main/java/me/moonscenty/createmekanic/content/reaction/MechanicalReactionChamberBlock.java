package me.moonscenty.createmekanic.content.reaction;

import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import me.moonscenty.createmekanic.registry.CMBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Mechanical Reaction Chamber. Basin 위에 <em>바로</em> 앉는다.
 *
 * <p>다른 Basin 기계는 Create의 Mixer·Press처럼 Basin 위로 한 칸 띄워 놓고 아래로 손을 뻗는다. 이것은
 * Basin을 바닥으로 삼는 용기라서 Basin 위에 앉고, 축은 윗면이 아니라 몸체 가운데를 가로지른다. 그래서
 * Basin 위 설치를 막는 {@code VatBlock}을 쓰지 않는다.</p>
 */
public class MechanicalReactionChamberBlock extends HorizontalAxisKineticBlock
        implements IBE<MechanicalReactionChamberBlockEntity> {

    private static final VoxelShape HOUSING = Shapes.box(0, 0, 0, 1, 15 / 16d, 1);

    public MechanicalReactionChamberBlock(Properties properties) {
        super(properties);
    }

    /** 축이 곧게 지나가므로 축 방향 양 끝 모두 연결된다. */
    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(HORIZONTAL_AXIS);
    }

    /**
     * 하우징이 실제로 끝나는 곳, 윗면에서 한 픽셀 아래까지. 16까지 닿는 것은 얇은 레일 두 개뿐이다.
     *
     * <p>올라선 것보다 렌더러에 훨씬 중요하다. 모양이 블록을 꽉 채우면 빛에 대해 불투명으로 취급되어,
     * 하우징 안쪽 면이 벽 너머 블록 기준으로 밝혀지고(옆에 뭘 지으면 바로 까매진다), 그림자 밝기가
     * 0.2로 떨어지고, 하늘빛이 칸 안으로 들어오지 않는다. Create의 Basin도 같은 방식으로 피한다.</p>
     */
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return HOUSING;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
        return false;
    }

    @Override
    public Class<MechanicalReactionChamberBlockEntity> getBlockEntityClass() {
        return MechanicalReactionChamberBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MechanicalReactionChamberBlockEntity> getBlockEntityType() {
        return CMBlockEntityTypes.MECHANICAL_REACTION_CHAMBER.get();
    }
}
