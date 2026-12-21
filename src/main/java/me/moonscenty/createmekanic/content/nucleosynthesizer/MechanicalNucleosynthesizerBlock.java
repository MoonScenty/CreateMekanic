package me.moonscenty.createmekanic.content.nucleosynthesizer;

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
 * Mechanical Nucleosynthesizer. 반물질 탱크를 가진 Vat으로, Mechanical Injection Chamber와 구조가 같다.
 *
 * <p>설치와 구동은 Mechanical Mixer·Mechanical Combiner와 같다. 다른 것은 블록엔티티(보조 슬롯 대신
 * 반물질 탱크)와 모양이다. Vat의 속이 빈 {@code MECHANICAL_PROCESSOR_SHAPE}는 Create Mixer 몸체에 맞춘
 * 것인데, 이 하우징은 비율이 다른 자체 모델이라 꽉 찬 블록 히트박스를 쓴다.</p>
 */
public class MechanicalNucleosynthesizerBlock extends CogVatBlock {

    public MechanicalNucleosynthesizerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    public BlockEntityType<? extends VatBlockEntity> getBlockEntityType() {
        return CMBlockEntityTypes.MECHANICAL_NUCLEOSYNTHESIZER.get();
    }
}
