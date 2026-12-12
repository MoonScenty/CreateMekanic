package me.moonscenty.createmekanic;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.KineticStats;
import com.simibubi.create.foundation.item.TooltipModifier;

import me.moonscenty.createmekanic.config.CMConfigs;
import me.moonscenty.createmekanic.registry.CMBlockEntityTypes;
import me.moonscenty.createmekanic.registry.CMBlocks;
import me.moonscenty.createmekanic.registry.CMCreativeTabs;
import me.moonscenty.createmekanic.registry.CMSoundEvents;

import net.createmod.catnip.lang.FontHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Create: Mekanic - Mekanism의 단일 블록 기계를 Create의 회전력으로 구동한다.
 */
@Mod(CreateMekanic.MODID)
public class CreateMekanic {

    public static final String MODID = "createmekanic";
    public static final String NAME = "Create: Mekanic";

    public static final Logger LOGGER = LogUtils.getLogger();

    /**
     * Create는 애드온이 자기 Registrate 인스턴스를 쓰지 못하게 하므로 따로 만든다. Create의 툴팁
     * 처리기를 넘겨 줘야 Stress Impact와 고글 툴팁이 Create 블록과 똑같이 표시된다.
     */
    private static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MODID)
            .defaultCreativeTab((ResourceKey<CreativeModeTab>) null)
            .setTooltipModifierFactory(item ->
                    new ItemDescription.Modifier(item, FontHelper.Palette.STANDARD_CREATE)
                            .andThen(TooltipModifier.mapNull(KineticStats.create(item))));

    public CreateMekanic(IEventBus modEventBus, ModContainer modContainer) {
        REGISTRATE.registerEventListeners(modEventBus);

        CMCreativeTabs.register(modEventBus);
        CMBlocks.register();
        CMBlockEntityTypes.register();
        CMSoundEvents.register(modEventBus);

        // 블록 등록 뒤에 호출해야 setImpact 기본값이 모두 모인 상태로 설정 스펙이 만들어진다.
        CMConfigs.register(modContainer);

        modEventBus.addListener(CreateMekanic::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        CMBlockEntityTypes.registerCapabilities(event);
    }

    public static CreateRegistrate registrate() {
        return REGISTRATE;
    }

    public static ResourceLocation asResource(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
