package me.moonscenty.createmekanic.registry;

import com.tterrag.registrate.util.entry.BlockEntry;

import me.moonscenty.createmekanic.CreateMekanic;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 모든 기계를 담는 탭 하나. */
public class CMCreativeTabs {

    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CreateMekanic.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.createmekanic"))
                    .icon(() -> new ItemStack(CMBlocks.MECHANICAL_ENRICHER.get()))
                    .displayItems((parameters, output) -> {
                        // 아이템 없이 등록된 블록은 공기를 돌려주고, 탭은 빈 스택을 받으면 예외를 던지므로 거른다.
                        for (BlockEntry<?> block : CMBlocks.ALL) {
                            Item item = block.get().asItem();
                            if (item != Items.AIR)
                                output.accept(item);
                        }
                    })
                    .build());

    public static void register(IEventBus modEventBus) {
        TABS.register(modEventBus);
    }
}
