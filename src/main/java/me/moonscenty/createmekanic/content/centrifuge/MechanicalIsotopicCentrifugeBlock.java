package me.moonscenty.createmekanic.content.centrifuge;

import me.moonscenty.createmekanic.content.machine.BasinCarryingBlock;
import me.moonscenty.createmekanic.registry.CMBlockEntityTypes;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Mekanism Isotopic Centrifuge를 회전 테이블로 만든 것.
 *
 * <p>Mechanical Dissolution Chamber와 같은 몸체다 - 가운데를 가로지르는 축, 기계 위에 끼우는 Basin. 다른 것은
 * 테이블이 하는 일이다: 기울지 않고 수직축으로 4분의 1바퀴씩 오간다.
 * {@link MechanicalIsotopicCentrifugeBlockEntity#getSwingAngle} 참고.</p>
 */
public class MechanicalIsotopicCentrifugeBlock extends BasinCarryingBlock<MechanicalIsotopicCentrifugeBlockEntity> {

    public MechanicalIsotopicCentrifugeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<MechanicalIsotopicCentrifugeBlockEntity> getBlockEntityClass() {
        return MechanicalIsotopicCentrifugeBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MechanicalIsotopicCentrifugeBlockEntity> getBlockEntityType() {
        return CMBlockEntityTypes.MECHANICAL_ISOTOPIC_CENTRIFUGE.get();
    }
}
