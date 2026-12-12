package me.moonscenty.createmekanic.content.combiner;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Mechanical Combiner의 톱니바퀴, 막대, 헤드, 그리고 들고 있는 보조 입력.
 *
 * <p>Flywheel 비주얼이 없으므로 Flywheel이 켜져 있어도 손을 떼지 않고 직접 그린다. 그러지 않으면
 * 움직이는 부분이 모두 사라진다.</p>
 *
 * <p>들고 있는 아이템은 헤드와 같이 움직인다. 모델에는 그 슬롯을 암시하는 것이 없으므로, 헤드 아래에
 * 그려야 "이걸 Basin에 눌러 넣는다"가 한눈에 읽힌다.</p>
 */
public class MechanicalCombinerRenderer extends KineticBlockEntityRenderer<MechanicalCombinerBlockEntity> {

    public MechanicalCombinerRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRenderOffScreen(MechanicalCombinerBlockEntity be) {
        return true;
    }

    @Override
    protected void renderSafe(MechanicalCombinerBlockEntity be, float partialTicks, PoseStack ms,
            MultiBufferSource buffer, int light, int overlay) {

        BlockState blockState = be.getBlockState();
        VertexConsumer vb = buffer.getBuffer(RenderType.solid());

        SuperByteBuffer cog = CachedBuffers.partial(CMPartialModels.MECHANICAL_COMBINER_COGWHEEL, blockState);
        standardKineticRotationTransform(cog, be, light).renderInto(ms, vb);

        // Mixer 헤드가 멈추는 자리보다 한 픽셀 위.
        float headOffset = be.getRenderedHeadOffset(partialTicks) - 1 / 16f;

        CachedBuffers.partial(CMPartialModels.MECHANICAL_COMBINER_POLE, blockState)
                .translate(0, -headOffset, 0)
                .light(light)
                .renderInto(ms, vb);

        // 헤드는 오르내리기만 하고 돌지 않는다.
        CachedBuffers.partial(CMPartialModels.MECHANICAL_COMBINER_HEAD, blockState)
                .translate(0, -headOffset, 0)
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));

        renderHeldExtra(be, ms, buffer, light, overlay, headOffset);
    }

    private static void renderHeldExtra(MechanicalCombinerBlockEntity be, PoseStack ms, MultiBufferSource buffer,
            int light, int overlay, float headOffset) {

        ItemStack held = be.getHeldExtra();
        if (held.isEmpty())
            return;

        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        BakedModel model = itemRenderer.getModel(held, be.getLevel(), null, 0);
        boolean blockItem = held.getItem() instanceof BlockItem && model.isGui3d();

        ms.pushPose();
        ms.translate(0.5, 0.5f - headOffset - 3 / 16f, 0.5);

        // Basin을 향해 엎어 놓는다. 평평한 아이템은 남쪽을 보고 서 있으므로 X축으로 90도 돌리면 아래를 본다.
        ms.mulPose(Axis.XP.rotationDegrees(90));

        // 돌리지 않는다. 회전은 기계가 일하는 것처럼 보이는데, 위의 헤드도 돌지 않는다.
        float scale = blockItem ? 1f : .75f;
        ms.scale(scale, scale, scale);

        // GROUND가 아닌 FIXED: GROUND 변환은 자체 이동을 갖고 있어, 먼저 돌려 두면 그 이동이 옆으로
        // 꺾여 아이템이 중심에서 밀려난다. FIXED는 이동이 없어 이 자세 그대로 그려진다.
        itemRenderer.render(held, ItemDisplayContext.FIXED, false, ms, buffer, light, overlay, model);
        ms.popPose();
    }
}
