package me.moonscenty.createmekanic.compat.jei.category.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;

import me.moonscenty.createmekanic.registry.CMBlocks;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;

/** JEI 화면의 Mechanical Sawmill. Create Sawing 화면의 톱 그림과 같다: 도는 축, 몸체, 톱날. */
public class AnimatedMechanicalSawmill extends AnimatedKinetics {

    private static final int SCALE = 25;

    @Override
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
        PoseStack ms = graphics.pose();
        ms.pushPose();
        ms.translate(xOffset, yOffset, 0);
        ms.translate(0, 0, 200);
        ms.translate(2, 22, 0);
        ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
        ms.mulPose(Axis.YP.rotationDegrees(22.5f + 90));

        blockElement(shaft(Direction.Axis.X))
                .rotateBlock(-getCurrentAngle(), 0, 0)
                .scale(SCALE)
                .render(graphics);

        blockElement(CMBlocks.MECHANICAL_SAWMILL.getDefaultState())
                .rotateBlock(0, 0, 0)
                .scale(SCALE)
                .render(graphics);

        blockElement(AllPartialModels.SAW_BLADE_VERTICAL_ACTIVE)
                .rotateBlock(0, -90, -90)
                .scale(SCALE)
                .render(graphics);

        ms.popPose();
    }
}
