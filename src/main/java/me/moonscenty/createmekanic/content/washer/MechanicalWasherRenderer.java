package me.moonscenty.createmekanic.content.washer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour.TankSegment;

import me.moonscenty.createmekanic.foundation.client.ChemicalBoxRenderer;
import me.moonscenty.createmekanic.registry.CMPartialModels;

import mekanism.api.chemical.ChemicalStack;

import net.createmod.catnip.platform.NeoForgeCatnipServices;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 용기 안에서 도는 스크루와 용기에 담긴 것.
 *
 * <p>이 기계는 Basin이 없으니 내용물도 직접 그린다. 모델은 닫힌 상자이고, 내용물은 안쪽 벽이 둘러싼
 * 공간에 바닥부터 쌓인다: 물, 더러운 슬러리, 깨끗한 슬러리 순서로. 그래서 일하는 도중의 세척기는 들어가는
 * 것과 나오는 것이 다 보인다.</p>
 */
public class MechanicalWasherRenderer extends KineticBlockEntityRenderer<MechanicalWasherBlockEntity> {

    /** 모델의 안쪽 벽이 둘러싼 공간 - mechanical_washer/block.json 참고. */
    private static final float WALL = 2 / 16f;
    private static final float FLOOR = 2 / 16f;
    private static final float LID = 15 / 16f;

    public MechanicalWasherRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void renderSafe(MechanicalWasherBlockEntity be, float partialTicks, PoseStack ms,
            MultiBufferSource buffer, int light, int overlay) {

        // Flywheel 비주얼이 없으니 Flywheel이 켜져 있어도 직접 그린다. 그러지 않으면 스크루가 사라진다.
        CachedBuffers.partial(CMPartialModels.MECHANICAL_WASHER_PROPELLER, be.getBlockState())
                .center()
                .rotateYDegrees(be.getPropellerAngle())
                .uncenter()
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutoutMipped()));

        renderContents(be, partialTicks, ms, buffer, light);
    }

    private void renderContents(MechanicalWasherBlockEntity be, float partialTicks, PoseStack ms,
            MultiBufferSource buffer, int light) {
        if (be.waterTank == null)
            return;

        TankSegment water = be.waterTank.getPrimaryTank();
        FluidStack fluid = water.getRenderedFluid();
        float waterLevel = fluid.isEmpty() ? 0 : water.getFluidLevel().getValue(partialTicks);
        ChemicalStack dirty = be.dirtyTank.getStack();
        float dirtyLevel = dirty.isEmpty() ? 0 : be.dirtyLevel.getValue(partialTicks);
        ChemicalStack clean = be.cleanTank.getStack();
        float cleanLevel = clean.isEmpty() ? 0 : be.cleanLevel.getValue(partialTicks);

        float total = waterLevel + dirtyLevel + cleanLevel;
        if (total <= 0)
            return;
        // 높이는 탱크별 비율이라, 여러 탱크가 차면 공간을 넘친다. 넘치지 않게 함께 줄인다.
        float scale = Math.min(1f, 1f / total);
        float height = LID - FLOOR;
        float y = FLOOR;

        if (waterLevel > 0) {
            float top = y + height * waterLevel * scale;
            NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(fluid, WALL, y, WALL, 1 - WALL, top, 1 - WALL,
                    buffer, ms, light, false, true);
            y = top;
        }
        if (dirtyLevel > 0) {
            float top = y + height * dirtyLevel * scale;
            ChemicalBoxRenderer.renderChemicalBox(dirty, WALL, y, WALL, 1 - WALL, top, 1 - WALL, buffer, ms, light,
                    y == FLOOR);
            y = top;
        }
        if (cleanLevel > 0) {
            float top = y + height * cleanLevel * scale;
            ChemicalBoxRenderer.renderChemicalBox(clean, WALL, y, WALL, 1 - WALL, top, 1 - WALL, buffer, ms, light,
                    y == FLOOR);
        }
    }
}
