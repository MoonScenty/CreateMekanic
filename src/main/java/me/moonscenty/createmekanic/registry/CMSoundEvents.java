package me.moonscenty.createmekanic.registry;

import me.moonscenty.createmekanic.CreateMekanic;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** 사운드 이벤트. 파일 정의는 assets/createmekanic/sounds.json에 직접 작성한다. */
public class CMSoundEvents {

    private static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, CreateMekanic.MODID);

    /** Mechanical Enricher 헤드가 내려찍을 때 한 번 재생된다. */
    public static final DeferredHolder<SoundEvent, SoundEvent> ENRICHING_PROCESS = create("enriching_process");

    private static DeferredHolder<SoundEvent, SoundEvent> create(String name) {
        ResourceLocation id = CreateMekanic.asResource(name);
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }

    public static void register(IEventBus modEventBus) {
        SOUNDS.register(modEventBus);
    }
}
