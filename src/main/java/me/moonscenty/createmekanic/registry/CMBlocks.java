package me.moonscenty.createmekanic.registry;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.content.processing.AssemblyOperatorBlockItem;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.data.SharedProperties;
import com.tterrag.registrate.util.entry.BlockEntry;

import me.moonscenty.createmekanic.CreateMekanic;
import me.moonscenty.createmekanic.config.CMStress;
import me.moonscenty.createmekanic.content.enricher.MechanicalEnricherBlock;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

/**
 * 모든 기계 블록. Stress Impact는 Create 단위(SU/RPM)로, Mekanism의 틱당 에너지 소모를 대신한다.
 */
public class CMBlocks {

    private static final CreateRegistrate REGISTRATE = CreateMekanic.registrate();

    /** 크리에이티브 탭 순서대로 모은 전체 목록. */
    public static final List<BlockEntry<?>> ALL = new ArrayList<>();

    /** Mekanism: Enrichment Chamber. 프레스 방식으로 아래의 Depot·벨트·바닥 아이템을 가공한다. */
    public static final BlockEntry<MechanicalEnricherBlock> MECHANICAL_ENRICHER = register(REGISTRATE
            .block("mechanical_enricher", MechanicalEnricherBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.METAL)
                    .noOcclusion()
                    .sound(SoundType.NETHERITE_BLOCK))
            .transform(CMStress.setImpact(4.0))
            .item(AssemblyOperatorBlockItem::new)
            .build()
            .register());

    private static <T extends Block> BlockEntry<T> register(BlockEntry<T> entry) {
        ALL.add(entry);
        return entry;
    }

    /** 클래스 로딩용. 모드 생성자에서 호출한다. */
    public static void register() {
    }
}
