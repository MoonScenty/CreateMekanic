package me.moonscenty.createmekanic.content.nutrition;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 톱니바퀴, 막대, 도는 헤드. Create의 {@code MechanicalMixerRenderer}를 이 블록의 부분 모델로 바꿨다.
 *
 * <p>Flywheel 비주얼이 없으므로 Flywheel이 켜져 있어도 직접 그린다.</p>
 */
public class NutritionalLiquidMixerRenderer extends KineticBlockEntityRenderer<NutritionalLiquidMixerBlockEntity> {

    public NutritionalLiquidMixerRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRenderOffScreen(NutritionalLiquidMixerBlockEntity be) {
        return true;
    }

    @Override
    protected void renderSafe(NutritionalLiquidMixerBlockEntity be, float partialTicks, PoseStack ms,
            MultiBufferSource buffer, int light, int overlay) {

        BlockState blockState = be.getBlockState();
        VertexConsumer vb = buffer.getBuffer(RenderType.solid());

        standardKineticRotationTransform(
                CachedBuffers.partial(CMPartialModels.NUTRITIONAL_LIQUID_MIXER_COGWHEEL, blockState), be, light)
                .renderInto(ms, vb);

        float headOffset = be.getRenderedHeadOffset(partialTicks);

        CachedBuffers.partial(CMPartialModels.NUTRITIONAL_LIQUID_MIXER_POLE, blockState)
                .translate(0, -headOffset, 0)
                .light(light)
                .renderInto(ms, vb);

        float speed = be.getRenderedHeadRotationSpeed(partialTicks);
        float time = AnimationTickHolder.getRenderTime(be.getLevel());
        float angle = ((time * speed * 6 / 10f) % 360) / 180 * (float) Math.PI;

        CachedBuffers.partial(CMPartialModels.NUTRITIONAL_LIQUID_MIXER_HEAD, blockState)
                .rotateCentered(angle, Direction.UP)
                .translate(0, -headOffset, 0)
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));
    }
}
