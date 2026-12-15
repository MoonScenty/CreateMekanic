package me.moonscenty.createmekanic.registry;

import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;

import me.moonscenty.createmekanic.CreateMekanic;

/** 이어지는 텍스처(Connected Texture). Create 케이싱과 같은 방식으로, 붙여 놓으면 테두리가 이어진다. */
public final class CMSpriteShifts {

    public static final CTSpriteShiftEntry REINFORCED_STEEL_CASING = omni("reinforced_steel_casing");

    private CMSpriteShifts() {}

    private static CTSpriteShiftEntry omni(String name) {
        return CTSpriteShifter.getCT(AllCTTypes.OMNIDIRECTIONAL, CreateMekanic.asResource("block/" + name),
                CreateMekanic.asResource("block/" + name + "_connected"));
    }
}
