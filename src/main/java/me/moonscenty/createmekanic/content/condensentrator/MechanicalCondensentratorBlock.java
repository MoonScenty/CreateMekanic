package me.moonscenty.createmekanic.content.condensentrator;

import me.moonscenty.createmekanic.content.machine.BasinCarryingBlock;
import me.moonscenty.createmekanic.registry.CMBlockEntityTypes;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Mekanism Rotary Condensentrator를 Dissolution Chamber를 뒤집은 모양으로 만든 것: 하우징이 위, 테이블이 그
 * 아래에 매달리고, Basin은 블록 위가 아니라 아래에 단다.
 *
 * <p>Basin을 끼우고 빼는 것과 축 배치는 {@link BasinCarryingBlock}이 한다. 하는 일 - Basin 아래 블록에 따라
 * Mekanism rotary 레시피를 한쪽 방향으로 돌리는 것 - 은 {@link MechanicalCondensentratorBlockEntity}에 있다.</p>
 */
public class MechanicalCondensentratorBlock extends BasinCarryingBlock<MechanicalCondensentratorBlockEntity> {

    public MechanicalCondensentratorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<MechanicalCondensentratorBlockEntity> getBlockEntityClass() {
        return MechanicalCondensentratorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MechanicalCondensentratorBlockEntity> getBlockEntityType() {
        return CMBlockEntityTypes.MECHANICAL_CONDENSENTRATOR.get();
    }
}
