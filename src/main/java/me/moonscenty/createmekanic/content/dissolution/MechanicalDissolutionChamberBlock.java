package me.moonscenty.createmekanic.content.dissolution;

import me.moonscenty.createmekanic.content.machine.BasinCarryingBlock;
import me.moonscenty.createmekanic.registry.CMBlockEntityTypes;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Mekanism Chemical Dissolution Chamber를 흔들 테이블로 만든 것.
 *
 * <p>Basin을 끼우고 빼는 것과 축이 가로지르는 배치는 {@link BasinCarryingBlock}이 한다. 여기서는 어떤
 * 블록엔티티를 만들지만 정한다.</p>
 */
public class MechanicalDissolutionChamberBlock extends BasinCarryingBlock<MechanicalDissolutionChamberBlockEntity> {

    public MechanicalDissolutionChamberBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<MechanicalDissolutionChamberBlockEntity> getBlockEntityClass() {
        return MechanicalDissolutionChamberBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MechanicalDissolutionChamberBlockEntity> getBlockEntityType() {
        return CMBlockEntityTypes.MECHANICAL_DISSOLUTION_CHAMBER.get();
    }
}
