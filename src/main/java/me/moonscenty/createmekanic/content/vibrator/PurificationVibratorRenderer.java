package me.moonscenty.createmekanic.content.vibrator;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 가로지르는 축, 흔들리는 헤드, 끼운 Basin.
 *
 * <p>Flywheel 비주얼이 없으므로 Flywheel이 켜져 있어도 직접 그린다. 그러지 않으면 축·헤드·Basin이
 * 모두 사라진다.</p>
 */
public class PurificationVibratorRenderer extends KineticBlockEntityRenderer<PurificationVibratorBlockEntity> {

    public PurificationVibratorRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRenderOffScreen(PurificationVibratorBlockEntity be) {
        return true;
    }

    @Override
    protected void renderSafe(PurificationVibratorBlockEntity be, float partialTicks, PoseStack ms,
            MultiBufferSource buffer, int light, int overlay) {

        BlockState blockState = be.getBlockState();

        // solid 타입인 축은 아래 cutout 버퍼를 꺼내기 전에 그려야 한다. MultiBufferSource는 다른 타입을
        // 요청하는 순간 이전 타입의 배치를 끝내므로, 먼저 꺼낸 VertexConsumer를 타입 전환 뒤에 다시 쓰면
        // "Not building!"으로 터진다.
        standardKineticRotationTransform(
                CachedBuffers.block(KINETIC_BLOCK, shaft(blockState.getValue(HorizontalAxisKineticBlock.HORIZONTAL_AXIS))),
                be, light)
                .renderInto(ms, buffer.getBuffer(RenderType.solid()));

        float shake = be.getShakeOffset(AnimationTickHolder.getRenderTime(be.getLevel()));

        CachedBuffers.partial(CMPartialModels.PURIFICATION_VIBRATOR_HEAD, blockState)
                .translate(0, shake, 0)
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));

        if (!be.hasBasin())
            return;

        CachedBuffers.partial(CMPartialModels.CLOSED_BASIN, blockState)
                .translate(0, 1 + shake, 0)
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));
    }
}
