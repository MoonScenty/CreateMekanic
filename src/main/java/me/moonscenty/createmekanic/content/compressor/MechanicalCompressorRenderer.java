package me.moonscenty.createmekanic.content.compressor;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;

import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 축, 회전 헤드, 그리고 양쪽이 들고 있는 아이템.
 *
 * <p>모든 부품을 여기서 직접 그린다. 키네틱 기본 렌더는 Flywheel이 있으면 손을 떼는데, 이 기계는
 * Flywheel 비주얼이 없으므로 직접 그리지 않으면 움직이는 부분이 보이지 않는다.</p>
 */
public class MechanicalCompressorRenderer extends KineticBlockEntityRenderer<MechanicalCompressorBlockEntity> {

    public MechanicalCompressorRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    /** 기계의 뒤쪽 절반이 이 블록 밖에 있으므로 화면 밖에서도 그려야 한다. */
    @Override
    public boolean shouldRenderOffScreen(MechanicalCompressorBlockEntity be) {
        return true;
    }

    @Override
    protected void renderSafe(MechanicalCompressorBlockEntity be, float partialTicks, PoseStack ms,
            MultiBufferSource buffer, int light, int overlay) {

        BlockState state = be.getBlockState();
        Direction facing = state.getValue(HORIZONTAL_FACING);
        VertexConsumer vb = buffer.getBuffer(RenderType.solid());

        // 앞쪽 축.
        spin(be, CMPartialModels.MECHANICAL_COMPRESSOR_SHAFT, state, facing, light)
                .renderInto(ms, vb);

        // 헤드는 앞에서 받침대 쪽으로 움직인다. 방향 회전 뒤에 이동을 호출하므로 모델 공간 기준
        // (앞이 -Z, 기계는 +Z로 뻗음)으로 적용된다.
        float offset = be.getRamOffset(partialTicks);
        aimed(CMPartialModels.MECHANICAL_COMPRESSOR_HEAD, state, facing).translate(0, 0, offset)
                .light(light)
                .renderInto(ms, vb);

        renderHeldItems(be, ms, buffer, light, overlay, facing, offset);
    }

    /**
     * 부품을 축 방향으로 돌린 뒤 기계 방향으로 돌린다.
     *
     * <p>호출 순서가 거꾸로 읽힌다. {@code SuperByteBuffer}는 뒤에서 곱하므로 정점에는 마지막 호출이
     * 먼저 적용된다. 모델 방향에서 월드 방향으로 먼저 돌리고, 그 다음 실제 월드 축으로 회전시켜야
     * 북쪽이 아닌 방향에서도 축이 옆으로 구르지 않는다.</p>
     */
    private static SuperByteBuffer spin(KineticBlockEntity driver, PartialModel model, BlockState state,
            Direction facing, int light) {
        SuperByteBuffer buffer = CachedBuffers.partial(model, state);
        standardKineticRotationTransform(buffer, driver, light);
        return yaw(buffer, facing);
    }

    /**
     * 모델이 그려진 방향(북쪽)에서 기계 방향으로 돌린다. 북쪽이 0, 남쪽 180, 서쪽 90, 동쪽 270.
     * Catnip의 {@code partialFacing}은 기준이 달라 부품이 뒤집혀 붙는다.
     */
    private static SuperByteBuffer yaw(SuperByteBuffer buffer, Direction facing) {
        return buffer.rotateCentered((float) Math.toRadians(180 - facing.toYRot()), Direction.UP);
    }

    private static SuperByteBuffer aimed(PartialModel model, BlockState state, Direction facing) {
        return yaw(CachedBuffers.partial(model, state), facing);
    }

    /** 회전 헤드의 대상 아이템과 램의 화학 변환 아이템. 두 물건이 맞닿는 모습이 보이도록. */
    private void renderHeldItems(MechanicalCompressorBlockEntity be, PoseStack ms, MultiBufferSource buffer,
            int light, int overlay, Direction facing, float offset) {
        Vec3i step = facing.getNormal();
        renderItem(be.getTargetItem(), ms, buffer, light, overlay,
                .5f + step.getX() * (9.5f / 16), .5f, .5f + step.getZ() * (9.5f / 16));
        renderItem(be.getChemicalItem(), ms, buffer, light, overlay,
                .5f - step.getX() * (2.5f / 16 - offset), .5f, .5f - step.getZ() * (2.5f / 16 - offset));
    }

    private void renderItem(ItemStack stack, PoseStack ms, MultiBufferSource buffer, int light, int overlay,
            float x, float y, float z) {
        if (stack.isEmpty())
            return;
        ms.pushPose();
        ms.translate(x, y, z);
        ms.scale(.5f, .5f, .5f);
        Minecraft.getInstance()
                .getItemRenderer()
                .renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, ms, buffer, null, 0);
        ms.popPose();
    }

    /** 키네틱 기본 렌더에서 그릴 것은 없다 - 움직이는 부분은 모두 위에서 그린다. */
    @Override
    protected BlockState getRenderedBlockState(MechanicalCompressorBlockEntity be) {
        return be.getBlockState();
    }
}
