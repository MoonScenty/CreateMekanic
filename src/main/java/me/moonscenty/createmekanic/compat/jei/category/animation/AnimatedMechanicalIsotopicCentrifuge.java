package me.moonscenty.createmekanic.compat.jei.category.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;

import me.moonscenty.createmekanic.content.centrifuge.MechanicalIsotopicCentrifugeBlockEntity;
import me.moonscenty.createmekanic.registry.CMBlocks;
import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;

/**
 * JEI 화면에서 Basin을 흔드는 Mechanical Isotopic Centrifuge.
 *
 * <p>Mechanical Dissolution Chamber와 모델이 같아서, 짓기 전에 둘을 구별할 곳은 이 화면뿐이다. 그쪽은 테이블을
 * 몇 도 기울이고, 이쪽은 양쪽으로 4분의 1바퀴씩 흔든다. 테이블과 Basin 모두 블록 중심을 지나는 수직선을
 * 중심으로 돌므로 {@code rotateBlock}만으로 충분하다.</p>
 */
public class AnimatedMechanicalIsotopicCentrifuge extends AnimatedKinetics {

    @Override
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
        PoseStack ms = graphics.pose();
        ms.pushPose();
        ms.translate(xOffset, yOffset, 200);
        ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
        ms.mulPose(Axis.YP.rotationDegrees(22.5f));

        int scale = 23;

        // HORIZONTAL_AXIS는 X가 Z보다 먼저라 기본 상태가 axis=x다. 축도 같은 축으로 그린다.
        blockElement(shaft(Direction.Axis.X)).rotateBlock(getCurrentAngle() * 2, 0, 0)
                .scale(scale)
                .render(graphics);

        blockElement(CMBlocks.MECHANICAL_ISOTOPIC_CENTRIFUGE.getDefaultState()).scale(scale)
                .render(graphics);

        float angle = MechanicalIsotopicCentrifugeBlockEntity.swingAngle(AnimationTickHolder.getRenderTime() / 40f);

        blockElement(CMPartialModels.MECHANICAL_ISOTOPIC_CENTRIFUGE_HEAD).rotateBlock(0, angle, 0)
                .scale(scale)
                .render(graphics);

        // atLocal의 Y는 월드와 반대라 기계 위에 얹힌 Basin은 음수로 옮긴다.
        blockElement(CMPartialModels.CLOSED_BASIN).rotateBlock(0, angle, 0)
                .atLocal(0, -1, 0)
                .scale(scale)
                .render(graphics);

        ms.popPose();
    }
}
