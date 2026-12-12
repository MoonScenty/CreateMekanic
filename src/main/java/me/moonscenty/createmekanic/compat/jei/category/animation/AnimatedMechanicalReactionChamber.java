package me.moonscenty.createmekanic.compat.jei.category.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;

import me.moonscenty.createmekanic.registry.CMBlocks;
import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.minecraft.client.gui.GuiGraphics;

/** JEI 화면에서 Basin 위에 바로 앉은 Mechanical Reaction Chamber. */
public class AnimatedMechanicalReactionChamber extends AnimatedKinetics {

    @Override
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
        PoseStack ms = graphics.pose();
        ms.pushPose();
        ms.translate(xOffset, yOffset, 200);
        ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
        ms.mulPose(Axis.YP.rotationDegrees(22.5f));

        int scale = 23;

        blockElement(CMBlocks.MECHANICAL_REACTION_CHAMBER.getDefaultState()).scale(scale)
                .render(graphics);

        // 기본 상태는 X축 방향이고 축 모델도 X축 기준이라, 여기서는 X축으로 돌리기만 하면 된다.
        blockElement(CMPartialModels.MECHANICAL_REACTION_CHAMBER_SHAFT).rotateBlock(getCurrentAngle() * 2, 0, 0)
                .scale(scale)
                .render(graphics);

        // 다른 Vat처럼 두 칸이 아니라 한 칸 아래. 이 기계는 틈 없이 Basin 위에 앉는다.
        blockElement(AllBlocks.BASIN.getDefaultState()).atLocal(0, 1, 0)
                .scale(scale)
                .render(graphics);

        ms.popPose();
    }
}
