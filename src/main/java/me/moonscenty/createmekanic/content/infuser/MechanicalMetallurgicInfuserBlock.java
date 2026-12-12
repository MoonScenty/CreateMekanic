package me.moonscenty.createmekanic.content.infuser;

import com.simibubi.create.AllShapes;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.item.ItemHelper;

import me.moonscenty.createmekanic.registry.CMBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Mechanical Metallurgic Infuser. Create의 Spout 위에 지은 Mekanism Metallurgic Infuser다.
 *
 * <p>Spout는 아래에 놓인 것에 액체를 떨어뜨린다. 주입 물질이 슬롯이 아니라 아이템 위로 들어가는 것이
 * 딱 Infuser 모양이다. Create의 Spout는 돌릴 필요가 없지만 이것은 회전력으로 움직이고, 축이 멈추면
 * 같이 멈춘다.</p>
 *
 * <p>구동은 위에서 Y축으로 받는다. 노즐이 아래 공간을, 주입 물질이 옆면을 쓰므로 축을 받을 수 있는
 * 면은 위쪽뿐이다.</p>
 */
public class MechanicalMetallurgicInfuserBlock extends KineticBlock
        implements IWrenchable, IBE<MechanicalMetallurgicInfuserBlockEntity> {

    public MechanicalMetallurgicInfuserBlock(Properties properties) {
        super(properties);
    }

    /**
     * Spout가 아닌 Mixer의 모양. 몸체가 Mixer 모양이고 노즐이 아래에 달려 있기 때문이다. 플레이어용
     * 14px 상자는 지나가다 테두리에 걸리지 않게 하는 Create의 방식이다.
     */
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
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
        return face == Direction.UP;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** 주입 물질 탱크가 얼마나 찼는지. */
    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos)
                .map(MechanicalMetallurgicInfuserBlockEntity::getComparatorOutput)
                .orElse(0);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
        return false;
    }

    @Override
    public Class<MechanicalMetallurgicInfuserBlockEntity> getBlockEntityClass() {
        return MechanicalMetallurgicInfuserBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MechanicalMetallurgicInfuserBlockEntity> getBlockEntityType() {
        return CMBlockEntityTypes.MECHANICAL_METALLURGIC_INFUSER.get();
    }

    /** 주입 슬롯에 남은 것을 돌려준다. */
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()))
            withBlockEntityDo(level, pos, be -> ItemHelper.dropContents(level, pos, be.getInventory()));
        IBE.onRemove(state, level, pos, newState);
    }
}
