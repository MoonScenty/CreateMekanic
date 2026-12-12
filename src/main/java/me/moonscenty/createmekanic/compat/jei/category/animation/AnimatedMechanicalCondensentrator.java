package me.moonscenty.createmekanic.compat.jei.category.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;

import me.moonscenty.createmekanic.registry.CMBlocks;
import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;

/**
 * JEI 화면의 Mechanical Condensentrator: 하우징, 그 아래 매달린 테이블, 한 칸 더 아래의 Basin. 테이블과
 * Basin은 월드에서처럼 함께 시계 방향으로 돈다.
 *
 * <p>Basin 아래 열원은 여기서 그리지 않는다. 카테고리가 방향에 맞는 블록(Blaze Burner 또는 Packed Ice)을
 * 따로 그린다.</p>
 */
public class AnimatedMechanicalCondensentrator extends AnimatedKinetics {

    @Override
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
        PoseStack ms = graphics.pose();
        ms.pushPose();
        ms.translate(xOffset, yOffset, 200);
        ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
        ms.mulPose(Axis.YP.rotationDegrees(22.5f));

        int scale = 23;
        float shaftAngle = getCurrentAngle() * 2;

        // 기본 상태가 axis=x라 축도 X로 그린다 - AnimatedMechanicalDissolutionChamber 참고.
        blockElement(shaft(Direction.Axis.X)).rotateBlock(shaftAngle, 0, 0)
                .scale(scale)
                .render(graphics);

        blockElement(CMBlocks.MECHANICAL_CONDENSENTRATOR.getDefaultState()).scale(scale)
                .render(graphics);

        // 월드처럼 축과 같은 빠르기로, 위에서 봐서 시계 방향.
        float angle = -shaftAngle;

        blockElement(CMPartialModels.MECHANICAL_CONDENSENTRATOR_HEAD).rotateBlock(0, angle, 0)
                .scale(scale)
                .render(graphics);

        // atLocal의 Y는 월드와 반대라 한 칸 아래는 +1이다.
        blockElement(CMPartialModels.CLOSED_BASIN).rotateBlock(0, angle, 0)
                .atLocal(0, 1, 0)
                .scale(scale)
                .render(graphics);

        ms.popPose();
    }
}
