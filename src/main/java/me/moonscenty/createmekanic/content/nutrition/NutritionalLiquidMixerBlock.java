package me.moonscenty.createmekanic.content.nutrition;

import me.moonscenty.createmekanic.content.vat.CogVatBlock;
import me.moonscenty.createmekanic.content.vat.VatBlockEntity;
import me.moonscenty.createmekanic.registry.CMBlockEntityTypes;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Nutritional Liquid Mixer. 설치와 구동은 Mechanical Mixer와 같다 - 위의 톱니바퀴, 한 칸 아래의 Basin.
 *
 * <p>Basin의 음식을 Nutritional Paste로 만든다. {@link NutritionalLiquidMixerBlockEntity} 참고.</p>
 */
public class NutritionalLiquidMixerBlock extends CogVatBlock {

    public NutritionalLiquidMixerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends VatBlockEntity> getBlockEntityType() {
        return CMBlockEntityTypes.NUTRITIONAL_LIQUID_MIXER.get();
    }
}
