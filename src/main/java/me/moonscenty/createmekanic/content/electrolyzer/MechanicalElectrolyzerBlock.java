package me.moonscenty.createmekanic.content.electrolyzer;

import me.moonscenty.createmekanic.content.vat.VatBlock;
import me.moonscenty.createmekanic.content.vat.VatBlockEntity;
import me.moonscenty.createmekanic.registry.CMBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * Mechanical Electrolyzer. 톱니바퀴가 아니라 축으로 돌리는 Vat이다.
 *
 * <p>축은 한쪽 옆면으로 들어와 반대쪽 옆면으로 나간다. 축 방향은 설치할 때 플레이어가 바라보는 방향을
 * 따른다(Create의 {@code HorizontalAxisKineticBlock}과 달리 시선을 가로지르지 않는다). 축과 수직인 나머지 두
 * 옆면이 두 결과 기체의 출구다 - {@link MechanicalElectrolyzerBlockEntity#outputSides()}.</p>
 *
 * <p>{@link me.moonscenty.createmekanic.content.vat.CogVatBlock}을 상속하지 않는다: 톱니바퀴 표시가 붙으면
 * 옆 톱니바퀴가 이 기계를 돌릴 수 있게 된다.</p>
 */
public class MechanicalElectrolyzerBlock extends VatBlock {

    public static final EnumProperty<Axis> HORIZONTAL_AXIS = BlockStateProperties.HORIZONTAL_AXIS;

    public MechanicalElectrolyzerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(HORIZONTAL_AXIS, Axis.Z));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HORIZONTAL_AXIS);
        super.createBlockStateDefinition(builder);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(HORIZONTAL_AXIS, context.getHorizontalDirection().getAxis());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        if (rotation.rotate(Direction.NORTH).getAxis() != Axis.Z)
            return state.setValue(HORIZONTAL_AXIS, state.getValue(HORIZONTAL_AXIS) == Axis.X ? Axis.Z : Axis.X);
        return state;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_AXIS);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(HORIZONTAL_AXIS);
    }

    @Override
    public BlockEntityType<? extends VatBlockEntity> getBlockEntityType() {
        return CMBlockEntityTypes.MECHANICAL_ELECTROLYZER.get();
    }
}
