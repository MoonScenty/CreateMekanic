package me.moonscenty.createmekanic.compat.jei.category.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;

import me.moonscenty.createmekanic.registry.CMBlocks;
import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

/**
 * JEI 화면에서 Basin 위에 놓인 Nutritional Liquid Mixer. Create의 {@code AnimatedMixer}를 이 블록의 모델로 바꿨다.
 * 실제 렌더러처럼 헤드가 오르내리면서 돈다.
 */
public class AnimatedNutritionalLiquidMixer extends AnimatedKinetics {

    @Override
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
        PoseStack ms = graphics.pose();
        ms.pushPose();
        ms.translate(xOffset, yOffset, 200);
        ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
        ms.mulPose(Axis.YP.rotationDegrees(22.5f));

        int scale = 23;

        blockElement(CMPartialModels.NUTRITIONAL_LIQUID_MIXER_COGWHEEL).rotateBlock(0, getCurrentAngle() * 2, 0)
                .scale(scale)
                .render(graphics);

        blockElement(CMBlocks.NUTRITIONAL_LIQUID_MIXER.getDefaultState()).scale(scale)
                .render(graphics);

        float travel = ((Mth.sin(AnimationTickHolder.getRenderTime() / 32f) + 1) / 5) + .5f;

        blockElement(CMPartialModels.NUTRITIONAL_LIQUID_MIXER_POLE).atLocal(0, travel, 0)
                .scale(scale)
                .render(graphics);

        // 톱니바퀴의 네 배. Create Mixer 화면의 비율이다.
        blockElement(CMPartialModels.NUTRITIONAL_LIQUID_MIXER_HEAD).rotateBlock(0, getCurrentAngle() * 4, 0)
                .atLocal(0, travel, 0)
                .scale(scale)
                .render(graphics);

        blockElement(AllBlocks.BASIN.getDefaultState()).atLocal(0, 1.65, 0)
                .scale(scale)
                .render(graphics);

        ms.popPose();
    }
}
