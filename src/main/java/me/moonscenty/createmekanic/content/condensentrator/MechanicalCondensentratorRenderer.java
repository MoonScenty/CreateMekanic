package me.moonscenty.createmekanic.content.condensentrator;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour.TankSegment;

import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.platform.NeoForgeCatnipServices;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * {@code MechanicalDissolutionChamberRenderer}를 뒤집은 것: 하우징을 가로지르는 축, 그 아래 매달린 테이블,
 * 한 칸 아래 단 Basin - Basin은 바로 선 채라 유체가 그대로 담긴다.
 *
 * <p>헤드 모델은 이미 뒤집혀 있으므로(축을 중심으로 180도) 여기서는 Basin 자리와 움직임만 다르다. 챔버는
 * 흔들리지만 이건 돈다: 레시피가 도는 동안 테이블, Basin, 그 유체가 블록의 수직 중심선을 따라 함께 위에서 봐서
 * 시계 방향으로 돈다 - {@link MechanicalCondensentratorBlockEntity#getSpinAngle} 참고. Basin에 보이는 유체는
 * 기계의 유체 탱크다.</p>
 */
public class MechanicalCondensentratorRenderer extends KineticBlockEntityRenderer<MechanicalCondensentratorBlockEntity> {

    public MechanicalCondensentratorRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRenderOffScreen(MechanicalCondensentratorBlockEntity be) {
        return true;
    }

    @Override
    protected void renderSafe(MechanicalCondensentratorBlockEntity be, float partialTicks, PoseStack ms,
            MultiBufferSource buffer, int light, int overlay) {

        BlockState blockState = be.getBlockState();
        Axis axis = blockState.getValue(HorizontalAxisKineticBlock.HORIZONTAL_AXIS);

        // solid 축을 먼저 그리고 버퍼를 끝낸 뒤 cutout 버퍼를 꺼낸다 - MechanicalDissolutionChamberRenderer 참고.
        standardKineticRotationTransform(CachedBuffers.block(KINETIC_BLOCK, shaft(axis)), be, light)
                .renderInto(ms, buffer.getBuffer(RenderType.solid()));

        float angle = be.getSpinAngle(AnimationTickHolder.getRenderTime(be.getLevel()));

        spin(CachedBuffers.partial(CMPartialModels.MECHANICAL_CONDENSENTRATOR_HEAD, blockState), angle)
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));

        if (!be.hasBasin())
            return;

        spin(CachedBuffers.partial(CMPartialModels.CLOSED_BASIN, blockState), angle)
                .translate(0, -1, 0)
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));

        renderFluid(be, angle, ms, buffer, light);
    }

    /** 블록의 수직 중심선을 따라 돌린다. */
    private static SuperByteBuffer spin(SuperByteBuffer buffer, float angle) {
        return buffer.rotateCentered(angle * Mth.DEG_TO_RAD, Direction.UP);
    }

    /** 유체 탱크를 Create의 Basin이 내용물을 그리는 식으로 Basin 안에 그린다. */
    private void renderFluid(MechanicalCondensentratorBlockEntity be, float angle, PoseStack ms,
            MultiBufferSource buffer, int light) {
        if (be.fluidTank == null)
            return;

        TankSegment segment = be.fluidTank.getPrimaryTank();
        FluidStack fluid = segment.getRenderedFluid();
        float level = segment.getFluidLevel().getValue(AnimationTickHolder.getPartialTicks());
        if (fluid.isEmpty() || level == 0)
            return;

        float min = 2 / 16f;
        float max = 14 / 16f;
        // Basin은 자기 모델의 y2~y12에 유체를 담는다. 우리보다 한 칸 아래다.
        float yMin = -1 + 2 / 16f;
        float yMax = yMin + (10 / 16f) * level;

        ms.pushPose();
        // 위 부품들과 같은 회전. 유체 렌더러는 SuperByteBuffer가 아니라 스택에 바로 그리므로 스택에 적용한다.
        ms.translate(0.5, 0, 0.5);
        ms.mulPose(com.mojang.math.Axis.YP.rotationDegrees(angle));
        ms.translate(-0.5, 0, -0.5);
        NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(fluid, min, yMin, min, max, yMax, max,
                buffer, ms, light, false, true);
        ms.popPose();
    }
}
