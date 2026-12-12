package me.moonscenty.createmekanic.compat.jei.category.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import me.moonscenty.createmekanic.registry.CMBlocks;
import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.minecraft.client.gui.GuiGraphics;

/** JEI 화면의 Mechanical Crusher. Create Millstone 그림과 같다: 몸체 위에 안쪽 톱니바퀴가 돈다. */
public class AnimatedMechanicalCrusher extends AnimatedKinetics {

    private static final int SCALE = 22;

    @Override
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
        PoseStack ms = graphics.pose();
        ms.pushPose();
        ms.translate(xOffset, yOffset, 0);
        AllGuiTextures.JEI_SHADOW.render(graphics, -16, 13);
        ms.translate(-2, 18, 0);

        blockElement(CMPartialModels.MECHANICAL_CRUSHER_COG)
                .rotateBlock(22.5, getCurrentAngle() * 2, 0)
                .scale(SCALE)
                .render(graphics);

        blockElement(CMBlocks.MECHANICAL_CRUSHER.getDefaultState())
                .rotateBlock(22.5, 22.5, 0)
                .scale(SCALE)
                .render(graphics);

        ms.popPose();
    }
}
