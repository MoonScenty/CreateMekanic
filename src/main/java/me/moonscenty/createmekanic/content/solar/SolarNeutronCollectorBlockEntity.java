package me.moonscenty.createmekanic.content.solar;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import me.moonscenty.createmekanic.CreateMekanic;
import me.moonscenty.createmekanic.foundation.CMChemicalTanks;
import me.moonscenty.createmekanic.foundation.SidedChemicalAccess;

import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.chemical.IMekanismChemicalHandler;
import mekanism.api.recipes.ChemicalToChemicalRecipe;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.config.MekanismConfig;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.common.tile.machine.TileEntitySolarNeutronActivator;
import mekanism.common.util.WorldUtils;

import net.createmod.catnip.lang.LangBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * 햇빛을 받아 기체 하나를 다른 기체로. 레시피는 Mekanism의 {@code mekanism:activating}을 그대로 쓴다 - 핵폐기물을
 * 폴로늄으로, 리튬을 삼중수소로.
 *
 * <p>처리 속도도 Mekanism Solar Neutron Activator의 계산을 그대로 따른다: 설정의 최대 속도(기본 틱당 64회)에
 * 바이옴의 온도·습도 보정, 해의 밝기를 곱하고, 비가 올 수 있는 바이옴에서 비가 오면 80% 깎는다. 틱당 처리 횟수가
 * 1보다 작으면 남는 몫을 다음 틱으로 넘긴다.</p>
 *
 * <p>하늘을 봐야 하는 것은 위의 패널이다 - {@link #canSeeSun()}.</p>
 */
public class SolarNeutronCollectorBlockEntity extends SmartBlockEntity
        implements IMekanismChemicalHandler, IHaveGoggleInformation {

    /** 각 탱크의 용량(mB). Mekanism Solar Neutron Activator와 같다. */
    public static final long CAPACITY = TileEntitySolarNeutronActivator.MAX_GAS;

    /** 밖에서 채우고 레시피로만 비운다. 이 기계의 주 입력인 핵폐기물이 방사성이라 방사성 허가가 필요하다. */
    public final IChemicalTank inputTank = CMChemicalTanks.radioactiveInput(CAPACITY, this::isValidChemical, this);
    /** 레시피로만 채우고 밖에서 끌어가는 쪽으로 비운다. */
    public final IChemicalTank outputTank = BasicChemicalTank.output(CAPACITY, this);

    private final List<IChemicalTank> tanks = List.of(inputTank, outputTank);

    /** 바이옴으로 정해지는 최대 속도. 처음 틱에 한 번 계산한다. */
    private float peakProductionRate = -1;
    private boolean needsRainCheck;
    /** 아직 쓰지 못한 처리 횟수의 소수 부분. */
    private float pendingOperations;
    private boolean tanksDirty;

    public SolarNeutronCollectorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    /** 면에 묶은 핸들러. 기계 자신을 내주면 파이프가 내부 권한으로 출력에 넣고 입력에서 뺄 수 있다. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event,
            BlockEntityType<SolarNeutronCollectorBlockEntity> type) {
        event.registerBlockEntity(Capabilities.CHEMICAL.block(), type, (be, side) -> new SidedChemicalAccess(be, side));
    }

    @Override
    public List<IChemicalTank> getChemicalTanks(@Nullable Direction side) {
        return tanks;
    }

    private boolean isValidChemical(ChemicalStack stack) {
        return level == null || MekanismRecipeType.ACTIVATING.getInputCache().containsInput(level, stack);
    }

    /** 튜브는 매 틱 기체를 옮기므로 동기화는 {@link #lazyTick}에서 묶어서 한다. */
    @Override
    public void onContentsChanged() {
        setChanged();
        tanksDirty = true;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (tanksDirty && level != null && !level.isClientSide) {
            tanksDirty = false;
            sendData();
        }
    }

    // --- 햇빛 -----------------------------------------------------------------------------------

    /**
     * 하늘이 있는 차원에서, 낮이고, 패널 위가 하늘로 트여 있는지. Mekanism의 {@code WorldUtils.canSeeSun}을 쓴다.
     * 패널 블록은 자기 칸을 차지하므로 패널의 한 칸 위를 묻는다.
     */
    public boolean canSeeSun() {
        return WorldUtils.canSeeSun(level, worldPosition.above(2));
    }

    /**
     * Mekanism Solar Neutron Activator의 {@code recheckSettings}: 서늘하고 건조한 바이옴일수록 빠르다.
     *
     * <p>Mekanism은 접근 변환기로 연 {@code Biome.getTemperature(BlockPos)}(높이 보정 포함)를 쓴다. 여기서는 공개된
     * 바이옴 기후 값을 쓴다 - 아주 높은 곳에서만 조금 다르다.</p>
     */
    private void computePeakRate() {
        Biome biome = level.getBiomeManager().getBiome(worldPosition).value();
        Biome.ClimateSettings climate = biome.getModifiedClimateSettings();
        needsRainCheck = biome.getPrecipitationAt(worldPosition) != Precipitation.NONE;
        float temperatureEffect = 0.3F * (0.8F - climate.temperature());
        float humidityEffect = needsRainCheck ? -0.3F * climate.downfall() : 0;
        peakProductionRate = MekanismConfig.general.maxSolarNeutronActivatorRate.get()
                * (1 + temperatureEffect + humidityEffect);
    }

    /** Mekanism Solar Neutron Activator의 {@code recalculateProductionRate}: 이번 틱의 처리 횟수. */
    private float productionRate() {
        if (!canSeeSun())
            return 0;
        float production = peakProductionRate * WorldUtils.getSunBrightness(level, 1);
        if (needsRainCheck && (level.isRaining() || level.isThundering()))
            production *= 0.2F;
        return production;
    }

    // --- 처리 -----------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (peakProductionRate < 0)
            computePeakRate();

        float rate = productionRate();
        if (rate <= 0)
            return;
        pendingOperations += rate;
        int operations = (int) pendingOperations;
        if (operations <= 0)
            return;
        pendingOperations -= operations;
        if (!activate(operations))
            // 할 일이 없으면 쌓아 두지 않는다. 입력이 들어오는 순간 몰아서 처리하지 않게.
            pendingOperations = 0;
    }

    /** 입력 탱크에서 출력 탱크로, 되는 만큼. */
    private boolean activate(int operations) {
        ChemicalStack held = inputTank.getStack();
        if (held.isEmpty())
            return false;
        ChemicalToChemicalRecipe recipe = MekanismRecipeType.ACTIVATING.getInputCache().findFirstRecipe(level, held);
        if (recipe == null)
            return false;

        ChemicalStack perRun = recipe.getInput().getMatchingInstance(held);
        if (perRun.isEmpty())
            return false;
        ChemicalStack product = recipe.getOutput(perRun);
        if (product.isEmpty())
            return false;

        long runs = Math.min(operations, held.getAmount() / perRun.getAmount());
        ChemicalStack remainder = outputTank.insert(product.copyWithAmount(CAPACITY), Action.SIMULATE,
                AutomationType.INTERNAL);
        runs = Math.min(runs, (CAPACITY - remainder.getAmount()) / product.getAmount());
        if (runs <= 0)
            return false;

        inputTank.extract(perRun.getAmount() * runs, Action.EXECUTE, AutomationType.INTERNAL);
        outputTank.insert(product.copyWithAmount(product.getAmount() * runs), Action.EXECUTE,
                AutomationType.INTERNAL);
        return true;
    }

    // --- 저장·표시 ------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("InputTank", inputTank.serializeNBT(registries));
        compound.put("OutputTank", outputTank.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (compound.contains("InputTank"))
            inputTank.deserializeNBT(registries, compound.getCompound("InputTank"));
        if (compound.contains("OutputTank"))
            outputTank.deserializeNBT(registries, compound.getCompound("OutputTank"));
        super.read(compound, registries, clientPacket);
    }

    /**
     * 비어 있어도 늘 무언가를 말한다. 축이 없어 다른 기계처럼 응력 줄이 붙지 않으므로, 비어 있을 때 아무것도 안
     * 보이면 덜 만든 블록처럼 읽힌다. 두 탱크와 햇빛 여부를 늘 보여 준다.
     */
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        CreateLang.text("")
                .add(getBlockState().getBlock().getName())
                .forGoggles(tooltip);

        describe(tooltip, "input", inputTank);
        describe(tooltip, "output", outputTank);

        boolean sunlit = canSeeSun();
        lang().translate("gui.solar_neutron_collector." + (sunlit ? "sunlit" : "no_sun"))
                .style(sunlit ? ChatFormatting.GRAY : ChatFormatting.GOLD)
                .forGoggles(tooltip);
        return true;
    }

    private static void describe(List<Component> tooltip, String label, IChemicalTank tank) {
        lang().translate("gui.solar_neutron_collector." + label)
                .style(ChatFormatting.GRAY)
                .forGoggles(tooltip);

        ChemicalStack held = tank.getStack();
        if (held.isEmpty()) {
            lang().translate("gui.solar_neutron_collector.empty")
                    .style(ChatFormatting.DARK_GRAY)
                    .forGoggles(tooltip, 1);
            return;
        }
        CreateLang.text("")
                .add(Component.translatable(held.getChemical().getTranslationKey()))
                .style(ChatFormatting.GRAY)
                .forGoggles(tooltip, 1);
        CreateLang.number(held.getAmount())
                .add(CreateLang.text(" / "))
                .add(CreateLang.number(CAPACITY))
                .add(CreateLang.text("mB"))
                .style(ChatFormatting.GOLD)
                .forGoggles(tooltip, 1);
    }

    private static LangBuilder lang() {
        return new LangBuilder(CreateMekanic.MODID);
    }
}
