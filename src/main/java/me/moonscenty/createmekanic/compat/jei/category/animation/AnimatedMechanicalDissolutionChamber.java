package me.moonscenty.createmekanic.compat.jei.category.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;

import me.moonscenty.createmekanic.content.dissolution.MechanicalDissolutionChamberBlockEntity;
import me.moonscenty.createmekanic.registry.CMBlocks;
import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/** JEI 화면에서 Basin을 얹고 기울어지는 Mechanical Dissolution Chamber. */
public class AnimatedMechanicalDissolutionChamber extends AnimatedKinetics {

    /** 테이블 아랫면, 피스톤과 만나는 곳. 월드 렌더러와 같은 회전점이다. */
    private static final double PIVOT_Y = 12 / 16d;

    /** 기울기 빠르기를 정하는 회전 속도(RPM). 월드에서 흔한 중간 속도. */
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

        blockElement(CMBlocks.MECHANICAL_DISSOLUTION_CHAMBER.getDefaultState()).scale(scale)
                .render(graphics);

        // 월드와 같은 식을 64 RPM 기준으로.
        float angle = MechanicalDissolutionChamberBlockEntity.rockAngle(AnimationTickHolder.getRenderTime(), JEI_SPEED);

        // 테이블과 Basin은 한 몸으로 기울어야 하므로 각자의 중심이 아니라 같은 점을 중심으로 돈다.
        // rotationOffset은 요소 자신의 좌표로 적용되므로, Basin은 한 블록 위에 있는 만큼 빼서 같은 점을 준다.
        blockElement(CMPartialModels.MECHANICAL_DISSOLUTION_CHAMBER_HEAD).rotate(angle, 0, 0)
                .withRotationOffset(new Vec3(0.5, PIVOT_Y, 0.5))
                .scale(scale)
                .render(graphics);

        // atLocal의 Y는 월드와 반대라 기계 위에 얹힌 Basin은 음수로 옮긴다.
        blockElement(CMPartialModels.CLOSED_BASIN).rotate(angle, 0, 0)
                .withRotationOffset(new Vec3(0.5, PIVOT_Y - 1, 0.5))
                .atLocal(0, -1, 0)
                .scale(scale)
                .render(graphics);

        ms.popPose();
    }
}
