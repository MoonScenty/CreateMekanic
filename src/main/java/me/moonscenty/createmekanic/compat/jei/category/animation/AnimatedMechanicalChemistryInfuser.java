package me.moonscenty.createmekanic.compat.jei.category.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;

import me.moonscenty.createmekanic.content.chemistry.MechanicalChemistryInfuserBlock;
import me.moonscenty.createmekanic.content.chemistry.MechanicalChemistryInfuserRenderer;
import me.moonscenty.createmekanic.registry.CMBlocks;
import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;

/**
 * JEI 화면의 Mechanical Chemistry Infuser: 세 칸 너비, 뚜껑 위 축이 돈다.
 *
 * <p>블록 모델이 양옆 탱크까지 품고 있어 블록 하나만 그리면 기계 전체가 그려진다. 축과 두 파이프는 부분
 * 모델이라 따로 그린다. 파이프는 쉬는 위치(가운데 쪽으로 3px 들어간 곳)에 둔다.</p>
 *
 * <p>화면을 보도록 남향으로 돌린다. 그러면 모델의 왼쪽 탱크가 화면 왼쪽, 오른쪽 탱크가 오른쪽에 와서
 * 카테고리의 슬롯 위치와 맞는다. 부분 모델은 블록스테이트가 돌려 주지 않으므로 같은 반 바퀴를 직접 준다.</p>
 */
public class AnimatedMechanicalChemistryInfuser extends AnimatedKinetics {

    @Override
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
        PoseStack ms = graphics.pose();
        ms.pushPose();
        ms.translate(xOffset, yOffset, 100);
        ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
        ms.mulPose(Axis.YP.rotationDegrees(22.5f));
        int scale = 20;

        blockElement(CMPartialModels.MECHANICAL_CHEMISTRY_INFUSER_AXIS).rotateBlock(0, getCurrentAngle() * 2, 0)
                .scale(scale)
                .render(graphics);

        blockElement(CMBlocks.MECHANICAL_CHEMISTRY_INFUSER.getDefaultState()
                .setValue(MechanicalChemistryInfuserBlock.FACING, Direction.SOUTH)).scale(scale)
                .render(graphics);

        // 남향은 모델을 반 바퀴 돌리므로 왼쪽 파이프가 -X 쪽에 있고 안쪽은 +X다.
        float inset = MechanicalChemistryInfuserRenderer.PIPE_TRAVEL / 16f;
        blockElement(CMPartialModels.MECHANICAL_CHEMISTRY_INFUSER_LEFT_PIPE).rotateBlock(0, 180, 0)
                .atLocal(inset, 0, 0)
                .scale(scale)
                .render(graphics);
        blockElement(CMPartialModels.MECHANICAL_CHEMISTRY_INFUSER_RIGHT_PIPE).rotateBlock(0, 180, 0)
                .atLocal(-inset, 0, 0)
                .scale(scale)
                .render(graphics);

        ms.popPose();
    }
}
