package me.moonscenty.createmekanic.compat.jei.category.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;

import me.moonscenty.createmekanic.registry.CMBlocks;

import net.minecraft.client.gui.GuiGraphics;

/**
 * JEI 화면의 Solar Neutron Collector. 블록 하나만 그린다 - Basin은 기계 모델의 일부이고, 돌아가는 부분도 없다.
 */
public class AnimatedSolarNeutronCollector extends AnimatedKinetics {

    private static final int SCALE = 23;

    /**
     * 화면 픽셀 단위로 아래로 내리는 양. 모델이 패널 칸까지 7픽셀 올라와 23픽셀 높이라, 그대로 두면 화면에서 높이
     * 떠 보인다.
     */
    private static final int DROP = 5;

    @Override
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
        PoseStack ms = graphics.pose();
        ms.pushPose();
        ms.translate(xOffset, yOffset + DROP, 200);
        ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
        ms.mulPose(Axis.YP.rotationDegrees(22.5f));
        blockElement(CMBlocks.SOLAR_NEUTRON_COLLECTOR.getDefaultState()).scale(SCALE)
                .render(graphics);
        ms.popPose();
    }
}
