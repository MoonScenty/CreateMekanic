package me.moonscenty.createmekanic.compat.jei.category.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;

import me.moonscenty.createmekanic.registry.CMBlocks;
import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

/** JEI 화면에서 Basin을 얹고 떠는 Purification Vibrator. */
public class AnimatedPurificationVibrator extends AnimatedKinetics {

    @Override
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
        PoseStack ms = graphics.pose();
        ms.pushPose();
        ms.translate(xOffset, yOffset, 200);
        ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
        ms.mulPose(Axis.YP.rotationDegrees(22.5f));

        int scale = 23;

        // HORIZONTAL_AXIS는 X가 Z보다 먼저라 기본 상태가 axis=x이고, 블록스테이트가 몸체를 90도 돌린다.
        // 축도 같은 축으로 그려야 기계를 가로지른다.
        blockElement(shaft(Direction.Axis.X)).rotateBlock(getCurrentAngle(), 0, 0)
                .scale(scale)
                .render(graphics);

        blockElement(CMBlocks.PURIFICATION_VIBRATOR.getDefaultState()).scale(scale)
                .render(graphics);

        float shake = Mth.sin(AnimationTickHolder.getRenderTime() / 4f) * (1 / 16f);

        blockElement(CMPartialModels.PURIFICATION_VIBRATOR_HEAD).atLocal(0, -shake, 0)
                .scale(scale)
                .render(graphics);

        blockElement(CMPartialModels.CLOSED_BASIN).atLocal(0, -(1 + shake), 0)
                .scale(scale)
                .render(graphics);

        ms.popPose();
    }
}
