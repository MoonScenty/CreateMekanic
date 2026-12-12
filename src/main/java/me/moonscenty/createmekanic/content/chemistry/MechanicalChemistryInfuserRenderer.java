package me.moonscenty.createmekanic.content.chemistry;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import me.moonscenty.createmekanic.foundation.client.ChemicalBoxRenderer;
import me.moonscenty.createmekanic.registry.CMPartialModels;

import mekanism.api.chemical.ChemicalStack;

import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 움직이는 부분과 가운데 탱크의 기체.
 *
 * <ul>
 *   <li>위의 축. Create의 키네틱 변환으로 Y축을 돈다.</li>
 *   <li>가운데 탱크와 옆 탱크 사이의 두 파이프. 쉬는 동안엔 모델 위치에서 {@value #PIPE_TRAVEL}px 가운데
 *       쪽으로 들어가 있고, 레시피가 도는 동안 그만큼 밀려 나가 옆 탱크에 꽂힌다.</li>
 *   <li>유리 뒤 가운데 탱크의 기체. 유체가 아니라 Mekanism 화학 물질이므로 {@link ChemicalBoxRenderer}로.</li>
 * </ul>
 *
 * <p>부분 모델은 블록스테이트가 돌려 주지 않으므로, 파이프와 기체는 블록스테이트가 모델에 주는 것과 같은
 * Y 회전 안에서 그린다: {@code facing=north}가 돌리지 않은 것이고, 시계 방향 한 칸마다 90도씩.</p>
 */
public class MechanicalChemistryInfuserRenderer
        extends KineticBlockEntityRenderer<MechanicalChemistryInfuserBlockEntity> {

    private static final float PX = 1 / 16f;

    /** 파이프가 밀려 나가는 거리(px). */
    public static final float PIPE_TRAVEL = 3;

    /** 유리 바로 안쪽. 이게 없으면 두 면이 서로 깜빡인다. */
    private static final float INSET = 0.01f;

    public MechanicalChemistryInfuserRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRenderOffScreen(MechanicalChemistryInfuserBlockEntity be) {
        return true;
    }

    @Override
    protected void renderSafe(MechanicalChemistryInfuserBlockEntity be, float partialTicks, PoseStack ms,
            MultiBufferSource buffer, int light, int overlay) {

        BlockState blockState = be.getBlockState();

        // cutout: 축 끝 텍스처는 대부분 투명한 종이 위의 작은 단면이다.
        standardKineticRotationTransform(
                CachedBuffers.partial(CMPartialModels.MECHANICAL_CHEMISTRY_INFUSER_AXIS, blockState), be, light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));

        float modelAngle = modelAngle(blockState.getValue(MechanicalChemistryInfuserBlock.FACING));
        // 각 파이프가 모델 위치에서 들어가 있는 거리: 쉬면 끝까지, 다 나가면 0.
        float inset = (1 - be.pipeExtension.getValue(partialTicks)) * PIPE_TRAVEL * PX;

        // 왼쪽 파이프는 모델에서 +X에 있으니 들어가는 쪽은 -X, 오른쪽은 반대.
        CachedBuffers.partial(CMPartialModels.MECHANICAL_CHEMISTRY_INFUSER_LEFT_PIPE, blockState)
                .rotateCentered(modelAngle * Mth.DEG_TO_RAD, Direction.UP)
                .translate(-inset, 0, 0)
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));
        CachedBuffers.partial(CMPartialModels.MECHANICAL_CHEMISTRY_INFUSER_RIGHT_PIPE, blockState)
                .rotateCentered(modelAngle * Mth.DEG_TO_RAD, Direction.UP)
                .translate(inset, 0, 0)
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));

        renderGas(be, partialTicks, modelAngle, ms, buffer, light);
    }

    /**
     * 방향에 대한 모델의 Y 회전. 블록스테이트는 위에서 볼 때 시계 방향으로 돌리고(동쪽이 {@code y: 90}),
     * UP 기준 양의 각도는 반대로 돌리므로 부호를 뒤집는다.
     */
    private static float modelAngle(Direction facing) {
        return -((facing.toYRot() + 180) % 360);
    }

    /**
     * 가운데 탱크의 내용물. 바닥판(y 3)과 뚜껑(y 15) 사이를 바닥부터 채우고, 폭 전체, 두 유리벽 바로
     * 안쪽(z 0.1 ~ 15.9). 거의 빈 탱크도 아무것도 없는 대신 얇은 층이 보이게 한다.
     */
    private static void renderGas(MechanicalChemistryInfuserBlockEntity be, float partialTicks, float modelAngle,
            PoseStack ms, MultiBufferSource buffer, int light) {

        ChemicalStack held = be.mainTank.getStack();
        if (held.isEmpty())
            return;
        float level = be.mainLevel.getValue(partialTicks);
        if (level <= 0)
            return;
        level = Math.max(level, 0.05f);

        float bottom = 3 * PX + INSET;
        float top = bottom + (15 * PX - INSET - bottom) * level;

        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(Axis.YP.rotationDegrees(modelAngle));
        ms.translate(-0.5, 0, -0.5);
        ChemicalBoxRenderer.renderChemicalBox(held, INSET, bottom, 0.1f * PX + INSET, 1 - INSET, top,
                15.9f * PX - INSET, buffer, ms, light, false);
        ms.popPose();
    }
}
