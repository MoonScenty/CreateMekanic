package me.moonscenty.createmekanic.content.infuser;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour.ProcessingResult;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour.TransportedResult;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;

import me.moonscenty.createmekanic.foundation.MekanismRecipes;
import me.moonscenty.createmekanic.foundation.SidedChemicalAccess;

import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.chemical.IMekanismChemicalHandler;
import mekanism.api.recipes.ItemStackChemicalToItemStackRecipe;
import mekanism.api.recipes.ItemStackToChemicalRecipe;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.common.tile.machine.TileEntityMetallurgicInfuser;

import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Infuser의 일하는 쪽: 돌려야 움직이는 Spout.
 *
 * <p>레시피는 Mekanism의 {@code mekanism:metallurgic_infusing}을 그대로 쓴다. 아래 Depot이나 벨트 위의
 * 아이템에 탱크의 주입 물질(탄소, 레드스톤, 다이아몬드 등 Mekanism 화학 물질)을 떨어뜨려 결과물로 바꾼다.</p>
 *
 * <p>탱크는 Mekanism처럼 이 기계가 직접 채운다. 슬롯에 넣은 아이템을 Mekanism의
 * {@code mekanism:chemical_conversion} 레시피로 녹인다(석탄 10mB, Enriched Carbon 80mB 등). 가압 튜브로
 * 직접 넣을 수도 있다.</p>
 */
public class MechanicalMetallurgicInfuserBlockEntity extends KineticBlockEntity implements IMekanismChemicalHandler {

    /**
     * 아이템 하나를 처리하는 시간(틱). 노즐은 마지막 10틱 동안 올라오므로 그보다 짧으면 안 된다.
     * Kinetism의 Infuser 레시피 시간과 같다.
     */
    public static final int PROCESSING_TIME = 100;

    /** Mekanism Metallurgic Infuser와 같은 용량. */
    public static final long CAPACITY = TileEntityMetallurgicInfuser.MAX_INFUSE;

    protected BeltProcessingBehaviour beltProcessing;

    /** metallurgic_infusing 레시피에 쓰이는 화학 물질만 받는다. Mekanism Infuser와 같다. */
    public final IChemicalTank chemicalTank = BasicChemicalTank.inputModern(CAPACITY, this::isValidChemical, this);

    private final List<IChemicalTank> tanks = List.of(chemicalTank);

    /**
     * 주입 슬롯. 녹여서 쓸 수 있는 아이템만 받으므로, 이 기계를 향한 깔때기가 주입할 대상(철 등)으로
     * 슬롯을 막아 버리지 않는다.
     */
    private final ItemStackHandler inventory = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return findConversion(stack) != null;
        }
    };

    public int processingTicks = -1;
    public boolean sendSplash;

    /** 탱크가 차 보이는 정도. 실제 양을 부드럽게 따라간다. */
    public final LerpedFloat fillLevel = LerpedFloat.linear()
            .startWithValue(0)
            .chase(0, .25f, Chaser.EXP);

    public MechanicalMetallurgicInfuserBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event,
            BlockEntityType<MechanicalMetallurgicInfuserBlockEntity> type) {
        // 가압 튜브로 바로 채우는 길. 아이템을 녹여 채우는 것과 같은 탱크다.
        event.registerBlockEntity(mekanism.common.capabilities.Capabilities.CHEMICAL.block(), type,
                (be, side) -> new SidedChemicalAccess(be, side));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.inventory);
    }

    @Override
    public void onContentsChanged() {
        setChanged();
    }

    @Override
    public List<IChemicalTank> getChemicalTanks(@Nullable Direction side) {
        return tanks;
    }

    /** 노즐이 두 칸 아래 Depot까지 닿는다. */
    @Override
    protected AABB createRenderBoundingBox() {
        return super.createRenderBoundingBox().expandTowards(0, -2, 0);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);

        beltProcessing = new BeltProcessingBehaviour(this).whenItemEnters(this::onItemReceived)
                .whileItemHeld(this::whenItemHeld);
        behaviours.add(beltProcessing);
    }

    public ChemicalStack getStoredChemical() {
        return chemicalTank.getStack();
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    /** 비교기용: 탱크가 얼마나 찼는지 0-15로. */
    public int getComparatorOutput() {
        if (chemicalTank.isEmpty())
            return 0;
        return 1 + Mth.floor(chemicalTank.getStored() / (double) CAPACITY * 14);
    }

    // --- 레시피 ---------------------------------------------------------------------------------

    private boolean isValidChemical(ChemicalStack stack) {
        return level != null && MekanismRecipeType.METALLURGIC_INFUSING.getInputCache().containsInputB(level, stack);
    }

    /** 이 아이템을 이 기계가 쓸 수 있는 주입 물질로 녹이는 레시피. 없으면 null. */
    @Nullable
    private ItemStackToChemicalRecipe findConversion(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return null;
        ItemStackToChemicalRecipe recipe = MekanismRecipeType.CHEMICAL_CONVERSION.getInputCache()
                .findFirstRecipe(level, stack);
        if (recipe == null)
            return null;
        ChemicalStack output = recipe.getOutput(recipe.getInput().getMatchingInstance(stack));
        return isValidChemical(output) ? recipe : null;
    }

    /** 아래 아이템과 탱크의 주입 물질이 함께 맞는 레시피. 한 번 분량이 탱크에 다 있어야 한다. */
    @Nullable
    private ItemStackChemicalToItemStackRecipe findRecipe(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return null;
        ChemicalStack available = getStoredChemical();
        if (available.isEmpty())
            return null;
        ItemStackChemicalToItemStackRecipe recipe = MekanismRecipeType.METALLURGIC_INFUSING.getInputCache()
                .findFirstRecipe(level, stack, available);
        if (recipe == null || available.getAmount() < MekanismRecipes.totalChemicalCost(recipe, available))
            return null;
        return recipe;
    }

    /** 축이 멈춰 있으면 아무 일도 하지 않는다. Create의 Spout와 다른 점이 이것이다. */
    private boolean canProcess() {
        return getSpeed() != 0 && !chemicalTank.isEmpty();
    }

    // --- 벨트 -----------------------------------------------------------------------------------

    protected ProcessingResult onItemReceived(TransportedItemStack transported,
            TransportedItemStackHandlerBehaviour handler) {
        if (handler.blockEntity.isVirtual())
            return ProcessingResult.PASS;
        if (!canProcess())
            return ProcessingResult.PASS;
        // 레시피가 없는 아이템은 붙잡지 않고 보내, 일하는 Infuser 밑으로 다른 화물도 지나갈 수 있게 한다.
        return findRecipe(transported.stack) != null ? ProcessingResult.HOLD : ProcessingResult.PASS;
    }

    protected ProcessingResult whenItemHeld(TransportedItemStack transported,
            TransportedItemStackHandlerBehaviour handler) {
        if (processingTicks != -1 && processingTicks != 5)
            return ProcessingResult.HOLD;
        if (!canProcess())
            return ProcessingResult.PASS;

        ItemStackChemicalToItemStackRecipe recipe = findRecipe(transported.stack);
        if (recipe == null)
            return ProcessingResult.PASS;

        if (processingTicks == -1) {
            processingTicks = PROCESSING_TIME;
            notifyUpdate();
            AllSoundEvents.SPOUTING.playOnServer(level, worldPosition, 0.75f, 0.9f + 0.2f * (float) Math.random());
            return ProcessingResult.HOLD;
        }

        // 처리 완료
        ChemicalStack chemical = getStoredChemical();
        ItemStack usedItem = recipe.getItemInput().getMatchingInstance(transported.stack);
        ItemStack output = recipe.getOutput(usedItem, recipe.getChemicalInput().getMatchingInstance(chemical));
        chemicalTank.extract(MekanismRecipes.totalChemicalCost(recipe, chemical), Action.EXECUTE,
                AutomationType.INTERNAL);

        transported.stack.shrink(usedItem.getCount());
        transported.clearFanProcessingData();

        List<TransportedItemStack> outList = new ArrayList<>();
        TransportedItemStack result = transported.copy();
        result.stack = output;
        outList.add(result);
        TransportedItemStack held = transported.stack.isEmpty() ? null : transported.copy();
        handler.handleProcessingOnItem(transported, TransportedResult.convertToAndLeaveHeld(outList, held));

        sendSplash = true;
        notifyUpdate();
        return ProcessingResult.HOLD;
    }

    // --- 틱 -------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level != null && !level.isClientSide)
            dissolveOne();
        if (level != null && level.isClientSide) {
            fillLevel.chase(getFillFraction(), .25f, Chaser.EXP);
            fillLevel.tickChaser();
        }
        if (processingTicks >= 0)
            processingTicks--;
        if (processingTicks >= 8 && level != null && level.isClientSide)
            spawnProcessingParticles();
    }

    public float getFillFraction() {
        return chemicalTank.isEmpty() ? 0 : chemicalTank.getStored() / (float) CAPACITY;
    }

    /**
     * 한 틱에 아이템 하나까지, 녹인 양이 전부 들어갈 때만. 반만 들어가면 나머지가 버려진다.
     * 축과 상관없이 한다: 녹이는 것은 일이 아니고 떨어뜨리는 것이 일이므로, 멈춘 Infuser도 미리 채워 둘 수 있다.
     */
    private void dissolveOne() {
        ItemStack stack = inventory.getStackInSlot(0);
        ItemStackToChemicalRecipe recipe = findConversion(stack);
        if (recipe == null)
            return;

        ItemStack used = recipe.getInput().getMatchingInstance(stack);
        if (used.isEmpty())
            return;
        ChemicalStack yield = recipe.getOutput(used);
        if (!chemicalTank.insert(yield, Action.SIMULATE, AutomationType.INTERNAL).isEmpty())
            return;

        chemicalTank.insert(yield, Action.EXECUTE, AutomationType.INTERNAL);
        inventory.extractItem(0, used.getCount(), false);
        notifyUpdate();
    }

    // --- 입자 -----------------------------------------------------------------------------------

    /** 화학 물질에는 액체 입자가 없으므로, Mekanism이 탱크에 칠하는 색으로 대신 그린다. */
    private ParticleOptions infusionParticle() {
        return ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT,
                0xFF000000 | getStoredChemical().getChemical().getTint());
    }

    private void spawnProcessingParticles() {
        if (isVirtual() || getStoredChemical().isEmpty())
            return;
        Vec3 vec = VecHelper.getCenterOf(worldPosition).subtract(0, 8 / 16f, 0);
        level.addAlwaysVisibleParticle(infusionParticle(), vec.x, vec.y, vec.z, 0, -.1f, 0);
    }

    /** 두 칸 아래 아이템에 떨어지는 주입 물질. */
    private void spawnSplash() {
        if (isVirtual() || getStoredChemical().isEmpty())
            return;
        Vec3 vec = VecHelper.getCenterOf(worldPosition).subtract(0, 2 - 5 / 16f, 0);
        ParticleOptions particle = infusionParticle();
        for (int i = 0; i < 20; i++) {
            Vec3 m = VecHelper.offsetRandomly(Vec3.ZERO, level.random, 0.125f);
            m = new Vec3(m.x, Math.abs(m.y), m.z);
            level.addAlwaysVisibleParticle(particle, vec.x, vec.y, vec.z, m.x, m.y, m.z);
        }
    }

    // --- 저장 -----------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("ProcessingTicks", processingTicks);
        compound.put("Inventory", inventory.serializeNBT(registries));
        compound.put("ChemicalTank", chemicalTank.serializeNBT(registries));
        if (sendSplash && clientPacket) {
            compound.putBoolean("Splash", true);
            sendSplash = false;
        }
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        processingTicks = compound.getInt("ProcessingTicks");
        if (compound.contains("Inventory"))
            inventory.deserializeNBT(registries, compound.getCompound("Inventory"));
        if (compound.contains("ChemicalTank"))
            chemicalTank.deserializeNBT(registries, compound.getCompound("ChemicalTank"));
        super.read(compound, registries, clientPacket);
        if (clientPacket && compound.contains("Splash"))
            spawnSplash();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);

        ChemicalStack held = getStoredChemical();
        if (held.isEmpty())
            return true;

        CreateLang.text("")
                .add(Component.translatable(held.getChemical().getTranslationKey()))
                .style(ChatFormatting.GRAY)
                .forGoggles(tooltip);
        CreateLang.number(held.getAmount())
                .add(CreateLang.text(" / "))
                .add(CreateLang.number(CAPACITY))
                .add(CreateLang.text("mB"))
                .style(ChatFormatting.GOLD)
                .forGoggles(tooltip, 1);
        return true;
    }
}
