package me.moonscenty.createmekanic.registry;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.content.decoration.encasing.CasingBlock;
import com.simibubi.create.content.processing.AssemblyOperatorBlockItem;
import com.simibubi.create.foundation.data.BuilderTransformers;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.data.SharedProperties;
import com.tterrag.registrate.util.entry.BlockEntry;

import me.moonscenty.createmekanic.CreateMekanic;
import me.moonscenty.createmekanic.config.CMStress;
import me.moonscenty.createmekanic.content.chargepad.MechanicalChargepadBlock;
import me.moonscenty.createmekanic.content.chemistry.MechanicalChemistryInfuserBlock;
import me.moonscenty.createmekanic.content.chemistry.MechanicalChemistryInfuserSideBlock;
import me.moonscenty.createmekanic.content.crystallizer.MechanicalCrystallizerBlock;
import me.moonscenty.createmekanic.content.dissolution.MechanicalDissolutionChamberBlock;
import me.moonscenty.createmekanic.content.condensentrator.MechanicalCondensentratorBlock;
import me.moonscenty.createmekanic.content.combiner.MechanicalCombinerBlock;
import me.moonscenty.createmekanic.content.compressor.MechanicalCompressorBlock;
import me.moonscenty.createmekanic.content.compressor.MechanicalCompressorCradleBlock;
import me.moonscenty.createmekanic.content.enricher.MechanicalEnricherBlock;
import me.moonscenty.createmekanic.content.infuser.MechanicalMetallurgicInfuserBlock;
import me.moonscenty.createmekanic.content.injection.MechanicalInjectionChamberBlock;
import me.moonscenty.createmekanic.content.oxidizer.MechanicalOxidizerBlock;
import me.moonscenty.createmekanic.content.electrolyzer.MechanicalElectrolyzerBlock;
import me.moonscenty.createmekanic.content.nucleosynthesizer.MechanicalNucleosynthesizerBlock;
import me.moonscenty.createmekanic.content.nutrition.NutritionalLiquidMixerBlock;
import me.moonscenty.createmekanic.content.centrifuge.MechanicalIsotopicCentrifugeBlock;
import me.moonscenty.createmekanic.content.solar.SolarNeutronCollectorBlock;
import me.moonscenty.createmekanic.content.crusher.MechanicalCrusherBlock;
import me.moonscenty.createmekanic.content.sawmill.MechanicalSawmillBlock;
import me.moonscenty.createmekanic.content.solar.SolarNeutronCollectorPanelBlock;
import me.moonscenty.createmekanic.content.reaction.MechanicalReactionChamberBlock;
import me.moonscenty.createmekanic.content.vibrator.PurificationVibratorBlock;
import me.moonscenty.createmekanic.content.washer.MechanicalWasherBlock;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/**
 * 모든 기계 블록. Stress Impact는 Create 단위(SU/RPM)로, Mekanism의 틱당 에너지 소모를 대신한다.
 */
public class CMBlocks {

    private static final CreateRegistrate REGISTRATE = CreateMekanic.registrate();

    /** 크리에이티브 탭 순서대로 모은 전체 목록. */
    public static final List<BlockEntry<?>> ALL = new ArrayList<>();

    /**
     * Steel Casing의 테두리와 보강재에 나무를 댄 케이싱. Create Andesite Casing처럼 껍질 벗긴 나무에 Steel Casing을
     * 대어 만들고, 붙여 놓으면 테두리가 이어진다.
     */
    public static final BlockEntry<CasingBlock> REINFORCED_STEEL_CASING = register(REGISTRATE
            .block("reinforced_steel_casing", CasingBlock::new)
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .transform(BuilderTransformers.casing(() -> CMSpriteShifts.REINFORCED_STEEL_CASING))
            .register());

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

    /**
     * Mekanism: Osmium Compressor. 두 칸 깊이의 기계로, 뒤쪽 받침대는 본체가 스스로 놓는다.
     */
    public static final BlockEntry<MechanicalCompressorBlock> MECHANICAL_COMPRESSOR = register(REGISTRATE
            .block("mechanical_compressor", MechanicalCompressorBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .noOcclusion()
                    .sound(SoundType.NETHERITE_BLOCK))
            .transform(CMStress.setImpact(8.0))
            .item()
            .build()
            .register());

    /** 압축기의 뒤쪽 절반. 아이템이 없고 본체만 놓는다. 축이 없어 Stress도 받지 않는다. */
    public static final BlockEntry<MechanicalCompressorCradleBlock> MECHANICAL_COMPRESSOR_CRADLE = REGISTRATE
            .block("mechanical_compressor_cradle", MechanicalCompressorCradleBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .noOcclusion()
                    .noLootTable()
                    .sound(SoundType.NETHERITE_BLOCK))
            .register();

    /** Mekanism: Combiner. Basin 위의 Vat으로, 보조 입력을 직접 든다. */
    public static final BlockEntry<MechanicalCombinerBlock> MECHANICAL_COMBINER = register(REGISTRATE
            .block("mechanical_combiner", MechanicalCombinerBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .noOcclusion()
                    .sound(SoundType.NETHERITE_BLOCK))
            .transform(CMStress.setImpact(8.0))
            .item(AssemblyOperatorBlockItem::new)
            .build()
            .register());

    /**
     * Mekanism: Metallurgic Infuser. 돌려야 움직이는 Spout로, 아래 Depot·벨트 위 아이템에 주입 물질을 떨어뜨린다.
     */
    public static final BlockEntry<MechanicalMetallurgicInfuserBlock> MECHANICAL_METALLURGIC_INFUSER = register(REGISTRATE
            .block("mechanical_metallurgic_infuser", MechanicalMetallurgicInfuserBlock::new)
            .initialProperties(SharedProperties::copperMetal)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)
                    .noOcclusion()
                    .sound(SoundType.COPPER))
            .transform(CMStress.setImpact(8.0))
            .item(AssemblyOperatorBlockItem::new)
            .build()
            .register());

    /**
     * Mekanism: Purification Chamber. Vat이 아니라 Basin을 품고 함께 떠는 진동 테이블이다 -
     * {@link me.moonscenty.createmekanic.content.vibrator.PurificationVibratorBlockEntity} 참고.
     */
    public static final BlockEntry<PurificationVibratorBlock> PURIFICATION_VIBRATOR = register(REGISTRATE
            .block("purification_vibrator", PurificationVibratorBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .noOcclusion()
                    .sound(SoundType.NETHERITE_BLOCK))
            .transform(CMStress.setImpact(8.0))
            .item()
            .build()
            .register());

    /** Mekanism: Chemical Injection Chamber. Combiner처럼 Basin 위의 Vat이고, 보조 슬롯 대신 기체 탱크를 갖는다. */
    public static final BlockEntry<MechanicalInjectionChamberBlock> MECHANICAL_INJECTION_CHAMBER = register(REGISTRATE
            .block("mechanical_injection_chamber", MechanicalInjectionChamberBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .noOcclusion()
                    .sound(SoundType.NETHERITE_BLOCK))
            .transform(CMStress.setImpact(8.0))
            .item(AssemblyOperatorBlockItem::new)
            .build()
            .register());

    /**
     * Mekanism: Pressurized Reaction Chamber. 다른 Vat처럼 한 칸 띄우지 않고 Basin 위에 바로 앉으며,
     * 반응의 기체 탱크를 직접 갖는다.
     */
    public static final BlockEntry<MechanicalReactionChamberBlock> MECHANICAL_REACTION_CHAMBER = register(REGISTRATE
            .block("mechanical_reaction_chamber", MechanicalReactionChamberBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .noOcclusion()
                    .sound(SoundType.NETHERITE_BLOCK))
            .transform(CMStress.setImpact(8.0))
            .item()
            .build()
            .register());

    /** Mekanism: Chemical Crystallizer. Mechanical Injection Chamber와 같은 하우징에 화학 탱크 하나를 갖는다. */
    public static final BlockEntry<MechanicalCrystallizerBlock> MECHANICAL_CRYSTALLIZER = register(REGISTRATE
            .block("mechanical_crystallizer", MechanicalCrystallizerBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .noOcclusion()
                    .sound(SoundType.NETHERITE_BLOCK))
            .transform(CMStress.setImpact(8.0))
            .item(AssemblyOperatorBlockItem::new)
            .build()
            .register());

    /**
     * Mekanism: Chemical Dissolution Chamber. Purification Vibrator처럼 Basin을 품지만, 떨지 않고 천천히
     * 기울어진다 - {@link me.moonscenty.createmekanic.content.dissolution.MechanicalDissolutionChamberBlockEntity} 참고.
     */
    public static final BlockEntry<MechanicalDissolutionChamberBlock> MECHANICAL_DISSOLUTION_CHAMBER = register(REGISTRATE
            .block("mechanical_dissolution_chamber", MechanicalDissolutionChamberBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .noOcclusion()
                    .sound(SoundType.NETHERITE_BLOCK))
            .transform(CMStress.setImpact(16.0))
            .item()
            .build()
            .register());

    /**
     * Mekanism: Chemical Infuser. 양옆 탱크로 기체 둘을 받아 가운데에서 하나를 내는 세 칸짜리 기계 -
     * {@link me.moonscenty.createmekanic.content.chemistry.MechanicalChemistryInfuserBlock} 참고.
     */
    public static final BlockEntry<MechanicalChemistryInfuserBlock> MECHANICAL_CHEMISTRY_INFUSER = register(REGISTRATE
            .block("mechanical_chemistry_infuser", MechanicalChemistryInfuserBlock::new)
            .initialProperties(SharedProperties::copperMetal)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)
                    .noOcclusion()
                    // 세 칸 너비라 피스톤이 한 칸만 밀면 찢어진다.
                    .pushReaction(PushReaction.BLOCK)
                    .sound(SoundType.COPPER))
            .transform(CMStress.setImpact(8.0))
            // 평범한 아이템: Basin을 쓰지 않으므로 Basin이 없다고 경고하는 AssemblyOperatorBlockItem이 필요 없다.
            .item()
            .build()
            .register());

    /** 위 기계의 바깥 두 칸. 기계가 놓고, 손으로 놓을 수 없고, 아무것도 떨구지 않는다. */
    public static final BlockEntry<MechanicalChemistryInfuserSideBlock> MECHANICAL_CHEMISTRY_INFUSER_SIDE = REGISTRATE
            .block("mechanical_chemistry_infuser_side", MechanicalChemistryInfuserSideBlock::new)
            .initialProperties(SharedProperties::copperMetal)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)
                    .noOcclusion()
                    .noLootTable()
                    .pushReaction(PushReaction.BLOCK)
                    .sound(SoundType.COPPER))
            .register();

    /** Mekanism: Chemical Oxidizer. Mechanical Crystallizer와 같은 하우징으로, Basin의 아이템을 기체로 만든다. */
    public static final BlockEntry<MechanicalOxidizerBlock> MECHANICAL_OXIDIZER = register(REGISTRATE
            .block("mechanical_oxidizer", MechanicalOxidizerBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .noOcclusion()
                    .sound(SoundType.NETHERITE_BLOCK))
            .transform(CMStress.setImpact(8.0))
            .item(AssemblyOperatorBlockItem::new)
            .build()
            .register());

    /**
     * Mekanism: Chemical Washer. Vat이 아니라 가운데에 스크루가 도는 밀폐 용기로, 물을 직접 담고 축을 아래에서
     * 받는다 - Basin을 둘 자리가 없다.
     */
    public static final BlockEntry<MechanicalWasherBlock> MECHANICAL_WASHER = register(REGISTRATE
            .block("mechanical_washer", MechanicalWasherBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .noOcclusion()
                    .sound(SoundType.NETHERITE_BLOCK))
            .transform(CMStress.setImpact(8.0))
            .item()
            .build()
            .register());

    /**
     * Mekanism: Rotary Condensentrator. Dissolution Chamber를 뒤집어, Basin을 위가 아니라 아래에 단다.
     * Packed Ice 위에서 응축하고, 가열된 Blaze Burner 위에서 기화한다.
     */
    public static final BlockEntry<MechanicalCondensentratorBlock> MECHANICAL_CONDENSENTRATOR = register(REGISTRATE
            .block("mechanical_condensentrator", MechanicalCondensentratorBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .noOcclusion()
                    .sound(SoundType.NETHERITE_BLOCK))
            .transform(CMStress.setImpact(16.0))
            .item()
            .build()
            .register());

    /**
     * Mekanism: Electrolytic Separator. 톱니바퀴 대신 옆면을 가로지르는 축으로 돌리는 Vat으로, Basin의 유체를
     * 두 기체로 갈라 축 좌우 면의 탱크에 따로 담는다.
     */
    public static final BlockEntry<MechanicalElectrolyzerBlock> MECHANICAL_ELECTROLYZER = register(REGISTRATE
            .block("mechanical_electrolyzer", MechanicalElectrolyzerBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .noOcclusion()
                    .sound(SoundType.NETHERITE_BLOCK))
            .transform(CMStress.setImpact(16.0))
            .item(AssemblyOperatorBlockItem::new)
            .build()
            .register());

    /** Mekanism: Nutritional Liquifier. Mechanical Mixer 모양의 Vat으로, Basin의 음식을 Nutritional Paste로 만든다. */
    public static final BlockEntry<NutritionalLiquidMixerBlock> NUTRITIONAL_LIQUID_MIXER = register(REGISTRATE
            .block("nutritional_liquid_mixer", NutritionalLiquidMixerBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .noOcclusion()
                    .sound(SoundType.NETHERITE_BLOCK))
            .transform(CMStress.setImpact(8.0))
            .item(AssemblyOperatorBlockItem::new)
            .build()
            .register());

    /**
     * Mekanism: Isotopic Centrifuge. Mechanical Dissolution Chamber의 몸체와 모델로, 테이블을 기울이는 대신 수직축으로
     * 흔든다. 기체를 받아 기체를 낸다.
     */
    public static final BlockEntry<MechanicalIsotopicCentrifugeBlock> MECHANICAL_ISOTOPIC_CENTRIFUGE = register(REGISTRATE
            .block("mechanical_isotopic_centrifuge", MechanicalIsotopicCentrifugeBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .noOcclusion()
                    .sound(SoundType.NETHERITE_BLOCK))
            .transform(CMStress.setImpact(16.0))
            .item()
            .build()
            .register());

    /**
     * Mekanism: Solar Neutron Activator. 축도 응력도 없다 - Mekanism 원본처럼 햇빛만으로 돈다. 이름은 원본과 겹치지
     * 않게 바꿨다.
     */
    public static final BlockEntry<SolarNeutronCollectorBlock> SOLAR_NEUTRON_COLLECTOR = register(REGISTRATE
            .block("solar_neutron_collector", SolarNeutronCollectorBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .noOcclusion()
                    .sound(SoundType.NETHERITE_BLOCK))
            .item()
            .build()
            .register());

    /** 위 기계의 위 칸. 기계가 놓고, 손으로 놓을 수 없고, 아무것도 떨구지 않는다. */
    public static final BlockEntry<SolarNeutronCollectorPanelBlock> SOLAR_NEUTRON_COLLECTOR_PANEL = REGISTRATE
            .block("solar_neutron_collector_panel", SolarNeutronCollectorPanelBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY)
                    .noOcclusion()
                    .noLootTable()
                    .sound(SoundType.NETHERITE_BLOCK))
            .register();

    /**
     * Mekanism: Crusher. Create Millstone을 옮긴 것으로, 레시피만 Mekanism {@code mekanism:crushing}이다.
     * 응력도 Millstone과 같다. 이름은 Mekanism 원본과 겹치지 않게 바꿨다.
     */
    public static final BlockEntry<MechanicalCrusherBlock> MECHANICAL_CRUSHER = register(REGISTRATE
            .block("mechanical_crusher", MechanicalCrusherBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.METAL))
            .transform(CMStress.setImpact(4.0))
            .item()
            .build()
            .register());

    /**
     * Mekanism: Precision Sawmill. Create Mechanical Saw를 옮긴 것으로, 늘 위를 보고 지나가는 아이템을 가공만 한다.
     * 레시피는 Mekanism {@code mekanism:sawing}이다. 응력은 Create 톱과 같다. 이름은 Mekanism 원본과 겹치지 않게 바꿨다.
     */
    public static final BlockEntry<MechanicalSawmillBlock> MECHANICAL_SAWMILL = register(REGISTRATE
            .block("mechanical_sawmill", MechanicalSawmillBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.PODZOL))
            .addLayer(() -> RenderType::cutoutMipped)
            .transform(CMStress.setImpact(4.0))
            .item()
            .build()
            .register());

    /**
     * Mekanism: Chargepad. 아래에서 축으로 돌리면 위에 올라선 플레이어와 Robit 같은 개체를 충전한다. 충전 속도는
     * 회전 속도에 비례한다. 이름은 Mekanism 원본과 겹치지 않게 바꿨다.
     */
    public static final BlockEntry<MechanicalChargepadBlock> MECHANICAL_CHARGEPAD = register(REGISTRATE
            .block("mechanical_chargepad", MechanicalChargepadBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.METAL).noOcclusion())
            .addLayer(() -> RenderType::cutoutMipped)
            .transform(CMStress.setImpact(8.0))
            .item()
            .build()
            .register());

    /**
     * Mekanism: Antiprotonic Nucleosynthesizer. Mechanical Injection Chamber처럼 Basin 위의 Vat이고, 탱크에 반물질을
     * 받는다. 원본이 Mekanism 최상위 기계이므로 응력도 이 모드에서 가장 무거운 등급이다. 이름은 Mekanism 원본과
     * 겹치지 않게 바꿨다.
     */
    public static final BlockEntry<MechanicalNucleosynthesizerBlock> MECHANICAL_NUCLEOSYNTHESIZER = register(REGISTRATE
            .block("mechanical_nucleosynthesizer", MechanicalNucleosynthesizerBlock::new)
            .initialProperties(SharedProperties::stone)
            .properties(p -> p.mapColor(MapColor.COLOR_PURPLE)
                    .noOcclusion()
                    .sound(SoundType.NETHERITE_BLOCK))
            .transform(CMStress.setImpact(16.0))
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
