package me.moonscenty.createmekanic.compat.jei.category.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;

import me.moonscenty.createmekanic.registry.CMBlocks;
import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;

/**
 * JEI 화면에서 돌아가는 Mechanical Enricher.
 *
 * <p>Create의 {@code AnimatedPress}와 같은 움직임이지만, 그쪽은 Mechanical Press 블록과 헤드를
 * 그리므로 이 모드의 블록과 헤드로 바꿔 그린다.</p>
 */
public class AnimatedEnricher extends AnimatedKinetics {

    @Override
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
        PoseStack ms = graphics.pose();
        ms.pushPose();
        ms.translate(xOffset, yOffset, 200);
        ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
        ms.mulPose(Axis.YP.rotationDegrees(22.5f));

        int scale = 24;

        // 기본 상태가 북쪽을 보므로 회전축과 축은 Z 방향이다.
        blockElement(shaft(Direction.Axis.Z)).rotateBlock(0, 0, getCurrentAngle())
                .scale(scale)
                .render(graphics);

        blockElement(CMBlocks.MECHANICAL_ENRICHER.getDefaultState()).scale(scale)
                .render(graphics);

        blockElement(CMPartialModels.MECHANICAL_ENRICHER_HEAD).atLocal(0, -headOffset(), 0)
                .scale(scale)
                .render(graphics);

        ms.popPose();
    }

    /** Create 프레스와 같은 곡선: 3차 곡선으로 내려와 잠시 멈췄다가 직선으로 올라간다. */
    private float headOffset() {
        float cycle = (AnimationTickHolder.getRenderTime() - offset * 8) % 30;
        if (cycle < 10) {
            float progress = cycle / 10;
            return -(progress * progress * progress);
        }
        if (cycle < 15)
            return -1;
        if (cycle < 20)
            return -1 + (1 - ((20 - cycle) / 5));
        return 0;
    }
}
