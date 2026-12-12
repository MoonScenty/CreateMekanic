package me.moonscenty.createmekanic.content.washer;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import me.moonscenty.createmekanic.registry.CMBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Mekanism Chemical Washer를 가운데에 스크루가 도는 밀폐 용기로 만든 것.
 *
 * <p>아래에서 Y축으로 돌린다. 용기가 자기 칸을 다 차지하므로 아래에 Basin을 둘 자리도, 둘 이유도 없다 -
 * 그래서 축이 들어올 수 있는 면은 아랫면뿐이다.</p>
 */
public class MechanicalWasherBlock extends KineticBlock implements IBE<MechanicalWasherBlockEntity> {

    public MechanicalWasherBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.DOWN;
    }

    @Override
    public Class<MechanicalWasherBlockEntity> getBlockEntityClass() {
        return MechanicalWasherBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MechanicalWasherBlockEntity> getBlockEntityType() {
        return CMBlockEntityTypes.MECHANICAL_WASHER.get();
    }
}
