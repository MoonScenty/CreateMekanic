package me.moonscenty.createmekanic;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import me.moonscenty.createmekanic.registry.CMRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(CreateMekanic.MODID)
public class CreateMekanic {
    public static final String MODID = "createmekanic";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CreateMekanic(IEventBus modEventBus, ModContainer modContainer) {
        CMRegistries.register(modEventBus);
    }

    public static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
