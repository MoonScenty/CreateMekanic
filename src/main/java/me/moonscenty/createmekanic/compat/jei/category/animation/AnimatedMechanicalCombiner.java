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
 * JEI 화면의 Basin 위 Mechanical Combiner.
 *
 * <p>Create의 {@code AnimatedMixer}처럼 만들되 이 모드의 블록과 헤드를 쓴다. 실제 기계처럼 헤드는
 * 오르내리기만 하고, 도는 것은 톱니바퀴뿐이다.</p>
 */
public class AnimatedMechanicalCombiner extends AnimatedKinetics {

    @Override
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
        PoseStack ms = graphics.pose();
        ms.pushPose();
        ms.translate(xOffset, yOffset, 200);
        ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
        ms.mulPose(Axis.YP.rotationDegrees(22.5f));

        int scale = 23;

        blockElement(CMPartialModels.MECHANICAL_COMBINER_COGWHEEL).rotateBlock(0, getCurrentAngle() * 2, 0)
                .scale(scale)
                .render(graphics);

        blockElement(CMBlocks.MECHANICAL_COMBINER.getDefaultState()).scale(scale)
                .render(graphics);

        float travel = ((Mth.sin(AnimationTickHolder.getRenderTime() / 32f) + 1) / 5) + .5f;

        blockElement(CMPartialModels.MECHANICAL_COMBINER_POLE).atLocal(0, travel, 0)
                .scale(scale)
                .render(graphics);

        blockElement(CMPartialModels.MECHANICAL_COMBINER_HEAD).atLocal(0, travel, 0)
                .scale(scale)
                .render(graphics);

        blockElement(AllBlocks.BASIN.getDefaultState()).atLocal(0, 1.65, 0)
                .scale(scale)
                .render(graphics);

        ms.popPose();
    }
}
