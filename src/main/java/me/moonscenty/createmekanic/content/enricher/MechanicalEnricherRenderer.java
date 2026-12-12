package me.moonscenty.createmekanic.content.enricher;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;

import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Flywheel이 없을 때 쓰는 렌더러. Create의 {@code MechanicalPressRenderer}를 따른다.
 *
 * <p>{@code KineticBlockEntityRenderer}는 Flywheel을 쓸 수 있으면 손을 떼므로, 기본 설치에서는
 * {@link MechanicalEnricherVisual}이 대신 그린다.</p>
 */
public class MechanicalEnricherRenderer extends KineticBlockEntityRenderer<MechanicalEnricherBlockEntity> {

    public MechanicalEnricherRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    /** 기둥이 블록 한 칸 위까지 솟아 있으므로 화면 밖에서도 그려야 한다. */
    @Override
    public boolean shouldRenderOffScreen(MechanicalEnricherBlockEntity be) {
        return true;
    }

    @Override
    protected void renderSafe(MechanicalEnricherBlockEntity be, float partialTicks, PoseStack ms,
        MultiBufferSource buffer, int light, int overlay) {
        super.renderSafe(be, partialTicks, ms, buffer, light, overlay);

        if (VisualizationManager.supportsVisualization(be.getLevel()))
            return;

        BlockState state = be.getBlockState();
        EnrichingBehaviour pressing = be.getPressingBehaviour();
        float headOffset = pressing.getRenderedHeadOffset(partialTicks) * pressing.mode.headOffset;

        CachedBuffers.partialFacing(CMPartialModels.MECHANICAL_ENRICHER_HEAD, state,
            state.getValue(HORIZONTAL_FACING))
            .translate(0, -headOffset, 0)
            .light(light)
            .renderInto(ms, buffer.getBuffer(RenderType.solid()));
    }

    /** 프레스처럼 회전축 방향으로 축을 그린다. */
    @Override
    protected BlockState getRenderedBlockState(MechanicalEnricherBlockEntity be) {
        return shaft(getRotationAxisOf(be));
    }

    @Override
    protected SuperByteBuffer getRotatedModel(MechanicalEnricherBlockEntity be, BlockState state) {
        return CachedBuffers.block(KINETIC_BLOCK, state);
    }
}
