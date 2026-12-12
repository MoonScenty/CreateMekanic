package me.moonscenty.createmekanic.compat.jei.category.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;

import me.moonscenty.createmekanic.content.compressor.MechanicalCompressorBlockEntity;
import me.moonscenty.createmekanic.registry.CMBlocks;
import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.client.gui.GuiGraphics;

/**
 * JEI 화면에서 일하는 Mechanical Compressor.
 *
 * <p>실제 기계의 레시피 시간 대신 고정 주기로 왕복한다. JEI에는 맞출 가공 과정이 없기 때문이다.</p>
 */
public class AnimatedMechanicalCompressor extends AnimatedKinetics {

    /** 헤드 이동 거리. 기계의 값을 그대로 읽어 둘이 어긋나지 않게 한다. */
    private static final float TRAVEL = MechanicalCompressorBlockEntity.TRAVEL_PIXELS / 16f;

    /**
     * 반 블록 앞으로. 기계가 z 0~2의 두 칸이라 그대로 그리면 한쪽으로 치우친다. 반 블록 당기면 중심이
     * 한 칸짜리 기계의 중심과 같은 자리에 온다.
     */
    private static final float CENTRED = -0.5f;

    @Override
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
        PoseStack ms = graphics.pose();
        ms.pushPose();
        ms.translate(xOffset, yOffset, 200);
        ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
        // Create의 기본 22.5도에서 90도 더 돌려, 긴 축이 화면을 가로지르게 한다.
        ms.mulPose(Axis.YP.rotationDegrees(112.5f));

        double scale = 22.5;

        // 기본 상태가 북쪽을 보므로 축은 Z 방향이다. Create의 축을 겹쳐 그리지 않는다.
        blockElement(CMPartialModels.MECHANICAL_COMPRESSOR_SHAFT).rotateBlock(0, 0, getCurrentAngle())
                .atLocal(0, 0, CENTRED)
                .scale(scale)
                .render(graphics);

        blockElement(CMBlocks.MECHANICAL_COMPRESSOR.getDefaultState()).atLocal(0, 0, CENTRED)
                .scale(scale)
                .render(graphics);

        blockElement(CMPartialModels.MECHANICAL_COMPRESSOR_HEAD)
                .atLocal(0, 0, CENTRED + ramOffset())
                .scale(scale)
                .render(graphics);

        ms.popPose();
    }

    /** 나갔다가, 닿고, 돌아온다. */
    private float ramOffset() {
        float cycle = (AnimationTickHolder.getRenderTime() - offset * 8) % 60 / 60;
        return (cycle <= .5f ? cycle : 1 - cycle) * 2 * TRAVEL;
    }
}
