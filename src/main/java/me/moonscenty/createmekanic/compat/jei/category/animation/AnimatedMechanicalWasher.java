package me.moonscenty.createmekanic.compat.jei.category.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;

import me.moonscenty.createmekanic.registry.CMBlocks;
import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.minecraft.client.gui.GuiGraphics;

/**
 * JEI 화면의 Mechanical Washer, 스크루가 돈다.
 *
 * <p>Basin은 그리지 않는다. 이 기계는 물을 자기 용기에 담는다. Basin 위의 기계가 아니라 기계만 덩그러니
 * 있는 화면이, 플레이어가 그걸 알아채는 방법이다.</p>
 */
public class AnimatedMechanicalWasher extends AnimatedKinetics {

    @Override
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
        PoseStack ms = graphics.pose();
        ms.pushPose();
        ms.translate(xOffset, yOffset, 200);
        ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
        ms.mulPose(Axis.YP.rotationDegrees(22.5f));

        int scale = 23;

        blockElement(CMBlocks.MECHANICAL_WASHER.getDefaultState()).scale(scale)
                .render(graphics);

        // 스크루는 아래에서 들어오는 축과 같은 Y축으로 돈다.
        blockElement(CMPartialModels.MECHANICAL_WASHER_PROPELLER).rotateBlock(0, getCurrentAngle() * 2, 0)
                .scale(scale)
                .render(graphics);

        ms.popPose();
    }
}
