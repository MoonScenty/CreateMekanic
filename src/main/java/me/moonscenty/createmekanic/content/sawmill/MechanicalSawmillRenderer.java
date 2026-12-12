package me.moonscenty.createmekanic.content.sawmill;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Create 톱 렌더러에서 위를 보는 경우만 옮겼다: 톱날, 위를 지나가는 아이템, 그리고 Flywheel이 꺼져 있을 때의 축.
 * 톱날은 Create의 모델을 그대로 쓴다.
 */
public class MechanicalSawmillRenderer extends SafeBlockEntityRenderer<MechanicalSawmillBlockEntity> {

    public MechanicalSawmillRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    protected void renderSafe(MechanicalSawmillBlockEntity be, float partialTicks, PoseStack ms,
            MultiBufferSource buffer, int light, int overlay) {
        renderBlade(be, ms, buffer, light);
        renderItems(be, partialTicks, ms, buffer, light, overlay);

        if (VisualizationManager.supportsVisualization(be.getLevel()))
            return;

        KineticBlockEntityRenderer.renderRotatingBuffer(be,
                CachedBuffers.block(KineticBlockEntityRenderer.KINETIC_BLOCK,
                        KineticBlockEntityRenderer.shaft(KineticBlockEntityRenderer.getRotationAxisOf(be))),
                ms, buffer.getBuffer(RenderType.solid()), light);
    }

    protected void renderBlade(MechanicalSawmillBlockEntity be, PoseStack ms, MultiBufferSource buffer, int light) {
        BlockState blockState = be.getBlockState();
        float speed = be.getSpeed();
        PartialModel partial = speed > 0 ? AllPartialModels.SAW_BLADE_VERTICAL_ACTIVE
                : speed < 0 ? AllPartialModels.SAW_BLADE_VERTICAL_REVERSED
                        : AllPartialModels.SAW_BLADE_VERTICAL_INACTIVE;

        // Create 톱이 위를 볼 때와 같은 돌림. 이 블록에는 방향 속성이 없으므로 방향을 직접 준다.
        SuperByteBuffer superBuffer = CachedBuffers.partialFacing(partial, blockState, Direction.UP);
        if (blockState.getValue(MechanicalSawmillBlock.AXIS_ALONG_FIRST_COORDINATE))
            superBuffer.rotateCentered(AngleHelper.rad(90), Direction.UP);
        superBuffer.color(0xFFFFFF)
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));
    }

    protected void renderItems(MechanicalSawmillBlockEntity be, float partialTicks, PoseStack ms,
            MultiBufferSource buffer, int light, int overlay) {
        if (be.inventory.isEmpty())
            return;

        boolean alongZ = !be.getBlockState().getValue(MechanicalSawmillBlock.AXIS_ALONG_FIRST_COORDINATE);

        float duration = be.inventory.recipeDuration;
        boolean moving = duration != 0;
        float offset = moving ? be.inventory.remainingTime / duration : 0;
        float processingSpeed = Mth.clamp(Math.abs(be.getSpeed()) / 32, 1, 128);
        if (moving) {
            offset = Mth.clamp(offset + ((-partialTicks + .5f) * processingSpeed) / duration, 0.125f, 1f);
            if (!be.inventory.appliedRecipe)
                offset += 1;
            offset /= 2;
        }

        if (be.getSpeed() == 0)
            offset = .5f;
        if (be.getSpeed() < 0 ^ alongZ)
            offset = 1 - offset;

        int outputs = 0;
        for (int i = 1; i < be.inventory.getSlots(); i++)
            if (!be.inventory.getStackInSlot(i).isEmpty())
                outputs++;

        ms.pushPose();
        if (alongZ)
            ms.mulPose(Axis.YP.rotationDegrees(90));
        ms.translate(outputs <= 1 ? .5 : .25, 0, offset);
        ms.translate(alongZ ? -1 : 0, 0, 0);

        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        int renderedI = 0;
        for (int i = 0; i < be.inventory.getSlots(); i++) {
            ItemStack stack = be.inventory.getStackInSlot(i);
            if (stack.isEmpty())
                continue;

            BakedModel modelWithOverrides = itemRenderer.getModel(stack, be.getLevel(), null, 0);
            boolean blockItem = modelWithOverrides.isGui3d();

            ms.pushPose();
            ms.translate(0, blockItem ? .925f : 13f / 16f, 0);

            if (i > 0 && outputs > 1) {
                ms.translate((0.5 / (outputs - 1)) * renderedI, 0, 0);
                TransformStack.of(ms).nudge(i * 133);
            }

            ms.scale(.5f, .5f, .5f);
            ms.mulPose(Axis.XP.rotationDegrees(90));

            itemRenderer.render(stack, ItemDisplayContext.FIXED, false, ms, buffer, light, overlay,
                    modelWithOverrides);
            renderedI++;
            ms.popPose();
        }

        ms.popPose();
    }
}
