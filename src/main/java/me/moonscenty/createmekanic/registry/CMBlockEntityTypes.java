package me.moonscenty.createmekanic.registry;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.BlockEntityEntry;

import me.moonscenty.createmekanic.CreateMekanic;
import me.moonscenty.createmekanic.content.enricher.MechanicalEnricherBlockEntity;
import me.moonscenty.createmekanic.content.enricher.MechanicalEnricherRenderer;
import me.moonscenty.createmekanic.content.enricher.MechanicalEnricherVisual;

public class CMBlockEntityTypes {

    private static final CreateRegistrate REGISTRATE = CreateMekanic.registrate();

    public static final BlockEntityEntry<MechanicalEnricherBlockEntity> MECHANICAL_ENRICHER = REGISTRATE
            .blockEntity("mechanical_enricher", MechanicalEnricherBlockEntity::new)
            .visual(() -> MechanicalEnricherVisual::new)
            .validBlocks(CMBlocks.MECHANICAL_ENRICHER)
            .renderer(() -> MechanicalEnricherRenderer::new)
            .register();

    /** 클래스 로딩용. 모드 생성자에서 호출한다. */
    public static void register() {
    }
}
