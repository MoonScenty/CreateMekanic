package me.moonscenty.createmekanic.content.enricher;

import java.util.function.Consumer;

import com.mojang.math.Axis;
import com.simibubi.create.content.kinetics.base.ShaftVisual;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;

import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.createmod.catnip.math.AngleHelper;

import org.joml.Quaternionf;

/**
 * Flywheel로 그리는 축과 헤드. Create의 {@code PressVisual}을 따른다.
 *
 * <p>{@link ShaftVisual}이 회전하는 축을 그리고, 그 위에 블록 방향에 맞춘 헤드를 얹어 매 프레임
 * {@link EnrichingBehaviour}의 위치만큼 내린다. 렌더러와 같은 값을 읽으므로 두 경로가 일치한다.</p>
 */
public class MechanicalEnricherVisual extends ShaftVisual<MechanicalEnricherBlockEntity>
    implements SimpleDynamicVisual {

    private final OrientedInstance head;

    public MechanicalEnricherVisual(VisualizationContext context, MechanicalEnricherBlockEntity blockEntity,
        float partialTick) {
        super(context, blockEntity, partialTick);

        head = instancerProvider()
            .instancer(InstanceTypes.ORIENTED, Models.partial(CMPartialModels.MECHANICAL_ENRICHER_HEAD))
            .createInstance();

        head.rotation(Axis.YP.rotationDegrees(AngleHelper.horizontalAngle(
            blockState.getValue(MechanicalEnricherBlock.HORIZONTAL_FACING))));

        moveHead(partialTick);
    }

    @Override
    public void beginFrame(DynamicVisual.Context ctx) {
        moveHead(ctx.partialTick());
    }

    private void moveHead(float partialTick) {
        EnrichingBehaviour pressing = blockEntity.getPressingBehaviour();
        head.position(getVisualPosition())
            .translatePosition(0, -pressing.getRenderedHeadOffset(partialTick) * pressing.mode.headOffset, 0)
            .setChanged();
    }

    @Override
    public void updateLight(float partialTick) {
        super.updateLight(partialTick);
        relight(head);
    }

    @Override
    protected void _delete() {
        super._delete();
        head.delete();
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        super.collectCrumblingInstances(consumer);
        consumer.accept(head);
    }
}
