package me.moonscenty.createmekanic.content.crystallizer;

import me.moonscenty.createmekanic.content.vat.CogVatBlock;
import me.moonscenty.createmekanic.content.vat.VatBlockEntity;
import me.moonscenty.createmekanic.registry.CMBlockEntityTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Mechanical Crystallizer. Mechanical Injection Chamber와 같은 하우징을 쓰는 Vat이다.
 *
 * <p>하우징이 Create Mixer와 비율이 다른 자체 모델이라, Vat의 속 빈 모양 대신 꽉 찬 블록 히트박스를
 * 쓴다.</p>
 */
public class MechanicalCrystallizerBlock extends CogVatBlock {

    public MechanicalCrystallizerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    public BlockEntityType<? extends VatBlockEntity> getBlockEntityType() {
        return CMBlockEntityTypes.MECHANICAL_CRYSTALLIZER.get();
    }
}
