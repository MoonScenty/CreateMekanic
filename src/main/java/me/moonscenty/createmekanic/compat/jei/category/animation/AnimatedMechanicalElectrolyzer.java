package me.moonscenty.createmekanic.compat.jei.category.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;

import me.moonscenty.createmekanic.registry.CMBlocks;
import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

/**
 * JEI 화면에서 Basin 위에 놓인 Mechanical Electrolyzer. Create의 {@code AnimatedMixer}에서 톱니바퀴 대신
 * 몸체를 가로지르는 축을 돌리고, 헤드는 실제 렌더러처럼 돌리지 않고 오르내리기만 한다.
 */
public class AnimatedMechanicalElectrolyzer extends AnimatedKinetics {

    @Override
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
        PoseStack ms = graphics.pose();
        ms.pushPose();
        ms.translate(xOffset, yOffset, 200);
        ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
        ms.mulPose(Axis.YP.rotationDegrees(22.5f));

        int scale = 23;

        blockElement(shaft(Direction.Axis.Z)).rotateBlock(0, 0, getCurrentAngle() * 2)
                .scale(scale)
                .render(graphics);

        blockElement(CMBlocks.MECHANICAL_ELECTROLYZER.getDefaultState()).scale(scale)
                .render(graphics);

        float animation = ((Mth.sin(AnimationTickHolder.getRenderTime() / 32f) + 1) / 5) + .5f;

        blockElement(CMPartialModels.MECHANICAL_ELECTROLYZER_POLE).atLocal(0, animation, 0)
                .scale(scale)
                .render(graphics);

        blockElement(CMPartialModels.MECHANICAL_ELECTROLYZER_HEAD).atLocal(0, animation, 0)
                .scale(scale)
                .render(graphics);

        blockElement(AllBlocks.BASIN.getDefaultState()).atLocal(0, 1.65, 0)
                .scale(scale)
                .render(graphics);

        ms.popPose();
    }
}
