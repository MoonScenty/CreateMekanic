package me.moonscenty.createmekanic.content.compressor;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import me.moonscenty.createmekanic.registry.CMBlockEntityTypes;
import me.moonscenty.createmekanic.registry.CMBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.HitResult;

/**
 * Mechanical Compressor의 뒤쪽 절반.
 *
 * <p>앞쪽 블록의 모델이 두 칸을 모두 덮으므로 보이지 않는다. 자리를 차지하고, 이쪽 면의 슬롯(화학
 * 변환용 아이템)을 제공하는 역할만 한다. 축은 받지 않는다.</p>
 *
 * <p>{@code FACING}은 본체를 가리킨다. 어느 쪽을 부숴도 다른 쪽이 함께 부서진다.</p>
 */
public class MechanicalCompressorCradleBlock extends KineticBlock implements IBE<MechanicalCompressorCradleBlockEntity> {

    public static final MapCodec<MechanicalCompressorCradleBlock> CODEC = simpleCodec(MechanicalCompressorCradleBlock::new);

    /** 본체가 있는 방향. */
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public MechanicalCompressorCradleBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends KineticBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING));
    }

    public static BlockPos masterPos(BlockPos pos, BlockState state) {
        return pos.relative(state.getValue(FACING));
    }

    public static boolean stillValid(BlockGetter level, BlockPos pos, BlockState state) {
        return state.getBlock() instanceof MechanicalCompressorCradleBlock
                && level.getBlockState(masterPos(pos, state)).getBlock() instanceof MechanicalCompressorBlock;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.BLOCK;
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos,
            Player player) {
        return new ItemStack(CMBlocks.MECHANICAL_COMPRESSOR.get());
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && stillValid(level, pos, state))
            level.destroyBlock(masterPos(pos, state), true);
        super.onRemove(state, level, pos, newState, isMoving);
    }

    /**
     * 이웃이 바뀔 때마다 다시 검사하도록 예약한다. 이게 없으면 본체가 사라져도 받침대가 알 방법이 없어,
     * 보이지 않고 부서지지 않는 블록이 남는다.
     */
    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbour,
            LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        if (level instanceof Level actual && !actual.isClientSide()
                && !actual.getBlockTicks().hasScheduledTick(pos, this))
            actual.scheduleTick(pos, this, 1);
        return state;
    }

    /** 본체 없이 남았으면 스스로 사라진다. */
    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!stillValid(level, pos, state))
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
    }

    /** 어느 면에도 축이 없다. */
    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return false;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getClockWise().getAxis();
    }

    @Override
    public boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return false;
    }

    @Override
    public Class<MechanicalCompressorCradleBlockEntity> getBlockEntityClass() {
        return MechanicalCompressorCradleBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MechanicalCompressorCradleBlockEntity> getBlockEntityType() {
        return CMBlockEntityTypes.MECHANICAL_COMPRESSOR_CRADLE.get();
    }
}
