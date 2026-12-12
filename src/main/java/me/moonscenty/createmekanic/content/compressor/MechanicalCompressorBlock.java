package me.moonscenty.createmekanic.content.compressor;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import me.moonscenty.createmekanic.registry.CMBlockEntityTypes;
import me.moonscenty.createmekanic.registry.CMBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Mechanical Compressor의 앞쪽 절반이자 실제로 일하는 쪽.
 *
 * <p>기계는 바라보는 방향으로 두 칸 깊이다. 이 블록이 헤드·탱크·레시피를 갖고, 뒤쪽 받침대는 모델의
 * 나머지 칸을 차지한다 - {@link MechanicalCompressorCradleBlock} 참고. 손으로 놓는 것은 이 블록뿐이고,
 * 받침대는 {@link #tick}에서 놓는다. 그 자리가 막혀 있으면 Create의 Large Water Wheel처럼 설치 자체를
 * 거부한다.</p>
 *
 * <p>앞면의 축 하나가 전체를 돌린다. 그 속도가 헤드 회전과 이동 시간을 모두 정한다.</p>
 */
public class MechanicalCompressorBlock extends HorizontalKineticBlock implements IBE<MechanicalCompressorBlockEntity> {

    public MechanicalCompressorBlock(Properties properties) {
        super(properties);
    }

    /** 받침대 위치: 바라보는 방향의 바로 뒤. */
    public static BlockPos cradlePos(BlockPos pos, BlockState state) {
        return pos.relative(state.getValue(HORIZONTAL_FACING).getOpposite());
    }

    /** null을 돌려주면 설치가 거부된다. 바닐라가 "자리가 없다"를 알리는 방식이다. */
    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        if (state == null)
            return null;
        if (!context.getLevel().getBlockState(cradlePos(context.getClickedPos(), state)).canBeReplaced())
            return null;
        return state;
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        super.onPlace(state, level, pos, oldState, isMoving);
        if (!level.getBlockTicks().hasScheduledTick(pos, this))
            level.scheduleTick(pos, this, 1);
    }

    /**
     * 받침대를 놓거나, 다른 것이 먼저 자리를 차지했으면 포기한다.
     *
     * <p>{@code onPlace}에서 바로 놓지 않고 한 틱 미루는 것은 Create와 같은 이유다. 다른 블록의 설치
     * 도중에 구조물을 놓으면 꼬일 수 있다.</p>
     */
    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos cradlePos = cradlePos(pos, state);
        BlockState occupied = level.getBlockState(cradlePos);
        BlockState wanted = CMBlocks.MECHANICAL_COMPRESSOR_CRADLE.getDefaultState()
                .setValue(MechanicalCompressorCradleBlock.FACING, state.getValue(HORIZONTAL_FACING));

        if (occupied == wanted)
            return;
        if (!occupied.canBeReplaced()) {
            level.destroyBlock(pos, false);
            return;
        }
        level.setBlockAndUpdate(cradlePos, wanted);
    }

    /** 앞면에만 축이 연결된다. 받침대 쪽 이음새는 연결하지 않는다. */
    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(HORIZONTAL_FACING);
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return false;
    }

    @Override
    public Class<MechanicalCompressorBlockEntity> getBlockEntityClass() {
        return MechanicalCompressorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MechanicalCompressorBlockEntity> getBlockEntityType() {
        return CMBlockEntityTypes.MECHANICAL_COMPRESSOR.get();
    }
}
