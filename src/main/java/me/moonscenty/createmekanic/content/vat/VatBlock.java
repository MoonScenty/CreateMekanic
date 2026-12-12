package me.moonscenty.createmekanic.content.vat;

import com.simibubi.create.AllShapes;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.content.processing.basin.BasinBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Basin 위에서 일하는 기계의 공통 몸체. Create의 {@code MechanicalMixerBlock}에서 가져왔다.
 *
 * <p>Mechanical Mixer처럼 Basin 위로 한 칸 띄워 놓는다. Basin이 기계의 입력 슬롯과 출력 버퍼가 되므로
 * 깔때기·필터·호퍼를 그대로 쓸 수 있고, 따로 GUI가 필요 없다.</p>
 *
 * <p>어떻게 돌리는지는 여기서 정하지 않는다. 톱니바퀴로 돌리는 기계는 {@link CogVatBlock}을 쓴다.</p>
 */
public abstract class VatBlock extends KineticBlock implements IBE<VatBlockEntity> {

    public VatBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader worldIn, BlockPos pos) {
        return !BasinBlock.isBasin(worldIn, pos.below());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
        if (context instanceof EntityCollisionContext entityContext
                && entityContext.getEntity() instanceof Player)
            return AllShapes.CASING_14PX.get(Direction.DOWN);

        return AllShapes.MECHANICAL_PROCESSOR_SHAPE;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return Axis.Y;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return false;
    }

    @Override
    public float getParticleTargetRadius() {
        return .85f;
    }

    @Override
    public float getParticleInitialRadius() {
        return .75f;
    }

    @Override
    public SpeedLevel getMinimumRequiredSpeedLevel() {
        return SpeedLevel.MEDIUM;
    }

    @Override
    public Class<VatBlockEntity> getBlockEntityClass() {
        return VatBlockEntity.class;
    }

    /** 렌더러는 블록엔티티 타입에 붙으므로, 기계마다 자기 타입을 갖는다. */
    @Override
    public abstract BlockEntityType<? extends VatBlockEntity> getBlockEntityType();

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
        return false;
    }
}
