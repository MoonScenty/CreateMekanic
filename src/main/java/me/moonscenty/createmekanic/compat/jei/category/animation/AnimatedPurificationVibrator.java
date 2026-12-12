package me.moonscenty.createmekanic.compat.jei.category.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;

import me.moonscenty.createmekanic.content.vibrator.PurificationVibratorBlockEntity;
import me.moonscenty.createmekanic.registry.CMBlocks;
import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;

/** JEI 화면에서 Basin을 얹고 떠는 Purification Vibrator. */
public class AnimatedPurificationVibrator extends AnimatedKinetics {

    /** 떨림 빠르기를 정하는 회전 속도(RPM). 월드에서 흔한 중간 속도. */
    private static final float JEI_SPEED = 64;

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
        blockElement(shaft(Direction.Axis.X)).rotateBlock(getCurrentAngle() * 2, 0, 0)
                .scale(scale)
                .render(graphics);

        blockElement(CMBlocks.PURIFICATION_VIBRATOR.getDefaultState()).scale(scale)
                .render(graphics);

        // 월드와 같은 식을 64 RPM 기준으로.
        float shake = PurificationVibratorBlockEntity.shakeOffset(AnimationTickHolder.getRenderTime(), JEI_SPEED);

        blockElement(CMPartialModels.PURIFICATION_VIBRATOR_HEAD).atLocal(0, -shake, 0)
                .scale(scale)
                .render(graphics);

        blockElement(CMPartialModels.CLOSED_BASIN).atLocal(0, -(1 + shake), 0)
                .scale(scale)
                .render(graphics);

        ms.popPose();
    }
}
