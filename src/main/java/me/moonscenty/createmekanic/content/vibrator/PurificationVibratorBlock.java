package me.moonscenty.createmekanic.content.vibrator;

import me.moonscenty.createmekanic.content.machine.BasinCarryingBlock;
import me.moonscenty.createmekanic.registry.CMBlockEntityTypes;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Mekanism Purification Chamber를 진동 테이블로 만든 것.
 *
 * <p>Basin을 끼우고 빼는 것과 축이 가로지르는 배치는 {@link BasinCarryingBlock}이 한다. 여기서는 어떤
 * 블록엔티티를 만들지만 정한다.</p>
 */
public class PurificationVibratorBlock extends BasinCarryingBlock<PurificationVibratorBlockEntity> {

    public PurificationVibratorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<PurificationVibratorBlockEntity> getBlockEntityClass() {
        return PurificationVibratorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PurificationVibratorBlockEntity> getBlockEntityType() {
        return CMBlockEntityTypes.PURIFICATION_VIBRATOR.get();
    }
}
