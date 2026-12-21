package me.moonscenty.createmekanic.registry;

import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.BlockEntityEntry;

import me.moonscenty.createmekanic.CreateMekanic;
import me.moonscenty.createmekanic.content.chargepad.MechanicalChargepadBlockEntity;
import me.moonscenty.createmekanic.content.chemistry.MechanicalChemistryInfuserBlockEntity;
import me.moonscenty.createmekanic.content.chemistry.MechanicalChemistryInfuserRenderer;
import me.moonscenty.createmekanic.content.crystallizer.MechanicalCrystallizerBlockEntity;
import me.moonscenty.createmekanic.content.crystallizer.MechanicalCrystallizerRenderer;
import me.moonscenty.createmekanic.content.dissolution.MechanicalDissolutionChamberBlockEntity;
import me.moonscenty.createmekanic.content.dissolution.MechanicalDissolutionChamberRenderer;
import me.moonscenty.createmekanic.content.combiner.MechanicalCombinerBlockEntity;
import me.moonscenty.createmekanic.content.combiner.MechanicalCombinerRenderer;
import me.moonscenty.createmekanic.content.compressor.MechanicalCompressorBlockEntity;
import me.moonscenty.createmekanic.content.compressor.MechanicalCompressorCradleBlockEntity;
import me.moonscenty.createmekanic.content.compressor.MechanicalCompressorRenderer;
import me.moonscenty.createmekanic.content.enricher.MechanicalEnricherBlockEntity;
import me.moonscenty.createmekanic.content.infuser.MechanicalMetallurgicInfuserBlockEntity;
import me.moonscenty.createmekanic.content.infuser.MechanicalMetallurgicInfuserRenderer;
import me.moonscenty.createmekanic.content.injection.MechanicalInjectionChamberBlockEntity;
import me.moonscenty.createmekanic.content.injection.MechanicalInjectionChamberRenderer;
import me.moonscenty.createmekanic.content.oxidizer.MechanicalOxidizerBlockEntity;
import me.moonscenty.createmekanic.content.electrolyzer.MechanicalElectrolyzerBlockEntity;
import me.moonscenty.createmekanic.content.electrolyzer.MechanicalElectrolyzerRenderer;
import me.moonscenty.createmekanic.content.nucleosynthesizer.MechanicalNucleosynthesizerBlockEntity;
import me.moonscenty.createmekanic.content.nucleosynthesizer.MechanicalNucleosynthesizerRenderer;
import me.moonscenty.createmekanic.content.nutrition.NutritionalLiquidMixerBlockEntity;
import me.moonscenty.createmekanic.content.nutrition.NutritionalLiquidMixerRenderer;
import me.moonscenty.createmekanic.content.centrifuge.MechanicalIsotopicCentrifugeBlockEntity;
import me.moonscenty.createmekanic.content.centrifuge.MechanicalIsotopicCentrifugeRenderer;
import me.moonscenty.createmekanic.content.solar.SolarNeutronCollectorBlockEntity;
import me.moonscenty.createmekanic.content.crusher.MechanicalCrusherBlockEntity;
import me.moonscenty.createmekanic.content.crusher.MechanicalCrusherRenderer;
import me.moonscenty.createmekanic.content.sawmill.MechanicalSawmillBlockEntity;
import me.moonscenty.createmekanic.content.sawmill.MechanicalSawmillRenderer;
import me.moonscenty.createmekanic.content.oxidizer.MechanicalOxidizerRenderer;
import me.moonscenty.createmekanic.content.reaction.MechanicalReactionChamberBlockEntity;
import me.moonscenty.createmekanic.content.reaction.MechanicalReactionChamberRenderer;
import me.moonscenty.createmekanic.content.condensentrator.MechanicalCondensentratorBlockEntity;
import me.moonscenty.createmekanic.content.condensentrator.MechanicalCondensentratorRenderer;
import me.moonscenty.createmekanic.content.washer.MechanicalWasherBlockEntity;
import me.moonscenty.createmekanic.content.washer.MechanicalWasherRenderer;
import me.moonscenty.createmekanic.content.vibrator.PurificationVibratorBlockEntity;
import me.moonscenty.createmekanic.content.vibrator.PurificationVibratorRenderer;
import me.moonscenty.createmekanic.content.enricher.MechanicalEnricherRenderer;
import me.moonscenty.createmekanic.content.enricher.MechanicalEnricherVisual;

import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public class CMBlockEntityTypes {

    private static final CreateRegistrate REGISTRATE = CreateMekanic.registrate();

    public static final BlockEntityEntry<MechanicalEnricherBlockEntity> MECHANICAL_ENRICHER = REGISTRATE
            .blockEntity("mechanical_enricher", MechanicalEnricherBlockEntity::new)
            .visual(() -> MechanicalEnricherVisual::new)
            .validBlocks(CMBlocks.MECHANICAL_ENRICHER)
            .renderer(() -> MechanicalEnricherRenderer::new)
            .register();

    public static final BlockEntityEntry<MechanicalCompressorBlockEntity> MECHANICAL_COMPRESSOR = REGISTRATE
            .blockEntity("mechanical_compressor", MechanicalCompressorBlockEntity::new)
            .validBlocks(CMBlocks.MECHANICAL_COMPRESSOR)
            .renderer(() -> MechanicalCompressorRenderer::new)
            .register();

    public static final BlockEntityEntry<MechanicalCompressorCradleBlockEntity> MECHANICAL_COMPRESSOR_CRADLE = REGISTRATE
            .blockEntity("mechanical_compressor_cradle", MechanicalCompressorCradleBlockEntity::new)
            .validBlocks(CMBlocks.MECHANICAL_COMPRESSOR_CRADLE)
            .register();

    public static final BlockEntityEntry<MechanicalCombinerBlockEntity> MECHANICAL_COMBINER = REGISTRATE
            .blockEntity("mechanical_combiner", MechanicalCombinerBlockEntity::new)
            .validBlocks(CMBlocks.MECHANICAL_COMBINER)
            .renderer(() -> MechanicalCombinerRenderer::new)
            .register();

    public static final BlockEntityEntry<MechanicalMetallurgicInfuserBlockEntity> MECHANICAL_METALLURGIC_INFUSER = REGISTRATE
            .blockEntity("mechanical_metallurgic_infuser", MechanicalMetallurgicInfuserBlockEntity::new)
            .validBlocks(CMBlocks.MECHANICAL_METALLURGIC_INFUSER)
            .renderer(() -> MechanicalMetallurgicInfuserRenderer::new)
            .register();

    public static final BlockEntityEntry<PurificationVibratorBlockEntity> PURIFICATION_VIBRATOR = REGISTRATE
            .blockEntity("purification_vibrator", PurificationVibratorBlockEntity::new)
            .validBlocks(CMBlocks.PURIFICATION_VIBRATOR)
            .renderer(() -> PurificationVibratorRenderer::new)
            .register();

    public static final BlockEntityEntry<MechanicalInjectionChamberBlockEntity> MECHANICAL_INJECTION_CHAMBER = REGISTRATE
            .blockEntity("mechanical_injection_chamber", MechanicalInjectionChamberBlockEntity::new)
            .validBlocks(CMBlocks.MECHANICAL_INJECTION_CHAMBER)
            .renderer(() -> MechanicalInjectionChamberRenderer::new)
            .register();

    public static final BlockEntityEntry<MechanicalReactionChamberBlockEntity> MECHANICAL_REACTION_CHAMBER = REGISTRATE
            .blockEntity("mechanical_reaction_chamber", MechanicalReactionChamberBlockEntity::new)
            .validBlocks(CMBlocks.MECHANICAL_REACTION_CHAMBER)
            .renderer(() -> MechanicalReactionChamberRenderer::new)
            .register();

    public static final BlockEntityEntry<MechanicalCrystallizerBlockEntity> MECHANICAL_CRYSTALLIZER = REGISTRATE
            .blockEntity("mechanical_crystallizer", MechanicalCrystallizerBlockEntity::new)
            .validBlocks(CMBlocks.MECHANICAL_CRYSTALLIZER)
            .renderer(() -> MechanicalCrystallizerRenderer::new)
            .register();

    public static final BlockEntityEntry<MechanicalDissolutionChamberBlockEntity> MECHANICAL_DISSOLUTION_CHAMBER = REGISTRATE
            .blockEntity("mechanical_dissolution_chamber", MechanicalDissolutionChamberBlockEntity::new)
            .validBlocks(CMBlocks.MECHANICAL_DISSOLUTION_CHAMBER)
            .renderer(() -> MechanicalDissolutionChamberRenderer::new)
            .register();

    public static final BlockEntityEntry<MechanicalChemistryInfuserBlockEntity> MECHANICAL_CHEMISTRY_INFUSER = REGISTRATE
            .blockEntity("mechanical_chemistry_infuser", MechanicalChemistryInfuserBlockEntity::new)
            .validBlocks(CMBlocks.MECHANICAL_CHEMISTRY_INFUSER)
            .renderer(() -> MechanicalChemistryInfuserRenderer::new)
            .register();

    public static final BlockEntityEntry<MechanicalOxidizerBlockEntity> MECHANICAL_OXIDIZER = REGISTRATE
            .blockEntity("mechanical_oxidizer", MechanicalOxidizerBlockEntity::new)
            .validBlocks(CMBlocks.MECHANICAL_OXIDIZER)
            .renderer(() -> MechanicalOxidizerRenderer::new)
            .register();

    public static final BlockEntityEntry<MechanicalWasherBlockEntity> MECHANICAL_WASHER = REGISTRATE
            .blockEntity("mechanical_washer", MechanicalWasherBlockEntity::new)
            .validBlocks(CMBlocks.MECHANICAL_WASHER)
            .renderer(() -> MechanicalWasherRenderer::new)
            .register();

    public static final BlockEntityEntry<MechanicalCondensentratorBlockEntity> MECHANICAL_CONDENSENTRATOR = REGISTRATE
            .blockEntity("mechanical_condensentrator", MechanicalCondensentratorBlockEntity::new)
            .validBlocks(CMBlocks.MECHANICAL_CONDENSENTRATOR)
            .renderer(() -> MechanicalCondensentratorRenderer::new)
            .register();

    public static final BlockEntityEntry<MechanicalElectrolyzerBlockEntity> MECHANICAL_ELECTROLYZER = REGISTRATE
            .blockEntity("mechanical_electrolyzer", MechanicalElectrolyzerBlockEntity::new)
            .validBlocks(CMBlocks.MECHANICAL_ELECTROLYZER)
            .renderer(() -> MechanicalElectrolyzerRenderer::new)
            .register();

    public static final BlockEntityEntry<NutritionalLiquidMixerBlockEntity> NUTRITIONAL_LIQUID_MIXER = REGISTRATE
            .blockEntity("nutritional_liquid_mixer", NutritionalLiquidMixerBlockEntity::new)
            .validBlocks(CMBlocks.NUTRITIONAL_LIQUID_MIXER)
            .renderer(() -> NutritionalLiquidMixerRenderer::new)
            .register();

    public static final BlockEntityEntry<MechanicalIsotopicCentrifugeBlockEntity> MECHANICAL_ISOTOPIC_CENTRIFUGE = REGISTRATE
            .blockEntity("mechanical_isotopic_centrifuge", MechanicalIsotopicCentrifugeBlockEntity::new)
            .validBlocks(CMBlocks.MECHANICAL_ISOTOPIC_CENTRIFUGE)
            .renderer(() -> MechanicalIsotopicCentrifugeRenderer::new)
            .register();

    public static final BlockEntityEntry<SolarNeutronCollectorBlockEntity> SOLAR_NEUTRON_COLLECTOR = REGISTRATE
            .blockEntity("solar_neutron_collector", SolarNeutronCollectorBlockEntity::new)
            .validBlocks(CMBlocks.SOLAR_NEUTRON_COLLECTOR)
            .register();

    public static final BlockEntityEntry<MechanicalCrusherBlockEntity> MECHANICAL_CRUSHER = REGISTRATE
            .blockEntity("mechanical_crusher", MechanicalCrusherBlockEntity::new)
            .visual(() -> SingleAxisRotatingVisual.of(CMPartialModels.MECHANICAL_CRUSHER_COG), false)
            .validBlocks(CMBlocks.MECHANICAL_CRUSHER)
            .renderer(() -> MechanicalCrusherRenderer::new)
            .register();

    /** 축은 Flywheel이 Create의 축 모델로 돌리고, 톱날과 아이템은 렌더러가 그린다. Create 톱과 같다. */
    public static final BlockEntityEntry<MechanicalSawmillBlockEntity> MECHANICAL_SAWMILL = REGISTRATE
            .blockEntity("mechanical_sawmill", MechanicalSawmillBlockEntity::new)
            .visual(() -> SingleAxisRotatingVisual::shaft)
            .validBlocks(CMBlocks.MECHANICAL_SAWMILL)
            .renderer(() -> MechanicalSawmillRenderer::new)
            .register();

    /** 돌아가는 부분이 하우징 안에 가려 보이지 않으므로 그리는 것이 없다. */
    public static final BlockEntityEntry<MechanicalChargepadBlockEntity> MECHANICAL_CHARGEPAD = REGISTRATE
            .blockEntity("mechanical_chargepad", MechanicalChargepadBlockEntity::new)
            .validBlocks(CMBlocks.MECHANICAL_CHARGEPAD)
            .register();

    public static final BlockEntityEntry<MechanicalNucleosynthesizerBlockEntity> MECHANICAL_NUCLEOSYNTHESIZER = REGISTRATE
            .blockEntity("mechanical_nucleosynthesizer", MechanicalNucleosynthesizerBlockEntity::new)
            .validBlocks(CMBlocks.MECHANICAL_NUCLEOSYNTHESIZER)
            .renderer(() -> MechanicalNucleosynthesizerRenderer::new)
            .register();

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        MechanicalSawmillBlockEntity.registerCapabilities(event, MECHANICAL_SAWMILL.get());
        MechanicalCrusherBlockEntity.registerCapabilities(event, MECHANICAL_CRUSHER.get());
        SolarNeutronCollectorBlockEntity.registerCapabilities(event, SOLAR_NEUTRON_COLLECTOR.get());
        MechanicalIsotopicCentrifugeBlockEntity.registerCapabilities(event, MECHANICAL_ISOTOPIC_CENTRIFUGE.get());
        MechanicalElectrolyzerBlockEntity.registerCapabilities(event, MECHANICAL_ELECTROLYZER.get());
        MechanicalCondensentratorBlockEntity.registerCapabilities(event, MECHANICAL_CONDENSENTRATOR.get());
        MechanicalWasherBlockEntity.registerCapabilities(event, MECHANICAL_WASHER.get());
        MechanicalOxidizerBlockEntity.registerCapabilities(event, MECHANICAL_OXIDIZER.get());
        MechanicalChemistryInfuserBlockEntity.registerCapabilities(event, MECHANICAL_CHEMISTRY_INFUSER.get());
        MechanicalDissolutionChamberBlockEntity.registerCapabilities(event, MECHANICAL_DISSOLUTION_CHAMBER.get());
        MechanicalCrystallizerBlockEntity.registerCapabilities(event, MECHANICAL_CRYSTALLIZER.get());
        MechanicalReactionChamberBlockEntity.registerCapabilities(event, MECHANICAL_REACTION_CHAMBER.get());
        MechanicalInjectionChamberBlockEntity.registerCapabilities(event, MECHANICAL_INJECTION_CHAMBER.get());
        MechanicalNucleosynthesizerBlockEntity.registerCapabilities(event, MECHANICAL_NUCLEOSYNTHESIZER.get());
        PurificationVibratorBlockEntity.registerCapabilities(event, PURIFICATION_VIBRATOR.get());
        MechanicalMetallurgicInfuserBlockEntity.registerCapabilities(event, MECHANICAL_METALLURGIC_INFUSER.get());
        MechanicalCombinerBlockEntity.registerCapabilities(event, MECHANICAL_COMBINER.get());
        MechanicalCompressorBlockEntity.registerCapabilities(event, MECHANICAL_COMPRESSOR.get());
        MechanicalCompressorCradleBlockEntity.registerCapabilities(event, MECHANICAL_COMPRESSOR_CRADLE.get());
    }

    /** 클래스 로딩용. 모드 생성자에서 호출한다. */
    public static void register() {
    }
}
