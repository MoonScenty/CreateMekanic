package me.moonscenty.createmekanic.content.compressor;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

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
import mekanism.common.tile.prefab.TileEntityAdvancedElectricMachine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

/**
 * Mekanism Osmium Compressor의 회전력 버전. 대상 아이템과 화학 물질(기본은 오스뮴)을 눌러 결과물을 만든다.
 *
 * <p>레시피는 Mekanism의 {@code mekanism:compressing}을 그대로 쓴다. 화학 물질은 뒤쪽 슬롯에 넣은
 * 아이템을 Mekanism의 {@code mekanism:chemical_conversion} 레시피로 바꿔 탱크에 채운다(오스뮴 주괴
 * 1개 = 200mB). Mekanism처럼 한 번에 다 들어갈 때만 변환해 남는 양이 증발하지 않게 한다.</p>
 *
 * <p>한 주기는 왕복이다. 헤드가 출발해 회전 헤드에 닿는 순간 결과물이 나오고, 다시 돌아온 뒤에야 다음
 * 레시피를 본다. 진행도는 서버·클라이언트 양쪽에서 같은 곡선으로 돌리고, 속도는 이미 동기화되어 있다.</p>
 *
 * <p>Mekanism 레시피 중 틱당 소모({@code per_tick_usage})인 것은 Mekanism 기계의 기본 가공 시간
 * (200틱)만큼 곱한 양을 한 번에 소모한다. 기본 레시피 기준으로 한 번에 200mB다.</p>
 */
public class MechanicalCompressorBlockEntity extends KineticBlockEntity implements IMekanismChemicalHandler {

    // 앞쪽이 넣고 빼는 슬롯을, 받침대가 화학 변환 슬롯을 갖도록 연속된 범위로 나눴다.
    public static final int TARGET_SLOT = 0;
    public static final int OUTPUT_SLOT = 1;
    public static final int CHEMICAL_ITEM_SLOT = 2;

    /** 헤드 이동 거리(픽셀). 모델이 이 값에 맞춰 그려졌다. */
    public static final float TRAVEL_PIXELS = 5;

    /** Mekanism Osmium Compressor와 같은 용량: 한 번 누를 양보다 조금 많다. */
    public static final long TANK_CAPACITY = TileEntityAdvancedElectricMachine.MAX_GAS;

    /** 64 RPM에서 왕복 한 번에 걸리는 틱. 빠를수록 짧아지되 하한이 있다. */
    private static final float CYCLE_TICKS_AT_64 = 60;

    public final IChemicalTank chemicalTank = BasicChemicalTank.inputModern(TANK_CAPACITY, this::isValidChemical, this);

    private final List<IChemicalTank> tanks = List.of(chemicalTank);

    public final ItemStackHandler inventory = new ItemStackHandler(3) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return switch (slot) {
                case TARGET_SLOT -> isValidTarget(stack);
                case CHEMICAL_ITEM_SLOT -> fitsInTank(stack);
                default -> false;
            };
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            sendData();
        }
    };

    /** 0은 정지, 1은 접촉, 2는 복귀. */
    public float progress;
    public float prevProgress;
    private boolean running;
    /** 접촉 순간 결과물을 한 번만 만들기 위한 표시. */
    private boolean pressed;

    public MechanicalCompressorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event,
            BlockEntityType<MechanicalCompressorBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.frontHandler());
        // 화학 탱크는 모든 면에서: 기계가 둘러싸여 있어도 튜브가 닿을 수 있게.
        event.registerBlockEntity(mekanism.common.capabilities.Capabilities.CHEMICAL.block(), type,
                (be, side) -> new SidedChemicalAccess(be, side));
    }

    // --- 레시피 ---------------------------------------------------------------------------------

    /** compressing 레시피의 화학 입력으로 쓰이는 물질만 받는다. */
    private boolean isValidChemical(ChemicalStack stack) {
        return level != null && MekanismRecipeType.COMPRESSING.getInputCache().containsInputB(level, stack);
    }

    /** compressing 레시피의 아이템 입력으로 쓰이는 아이템만 받는다. */
    private boolean isValidTarget(ItemStack stack) {
        return level != null && MekanismRecipeType.COMPRESSING.getInputCache().containsInputA(level, stack);
    }

    /** 아이템을 이 기계가 쓸 수 있는 화학 물질로 바꾸는 레시피. 없으면 null. */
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

    /**
     * 변환량이 탱크 용량 안에 드는 아이템만 받는다. 오스뮴 블록(1800mB)처럼 절대 들어갈 수 없는 것을
     * 받아 두면 슬롯이 영영 막힌다.
     */
    private boolean fitsInTank(ItemStack stack) {
        ItemStackToChemicalRecipe recipe = findConversion(stack);
        if (recipe == null)
            return false;
        ChemicalStack output = recipe.getOutput(recipe.getInput().getMatchingInstance(stack));
        return output.getAmount() <= TANK_CAPACITY;
    }

    @Nullable
    private ItemStackChemicalToItemStackRecipe findRecipe() {
        if (level == null)
            return null;
        ItemStack target = inventory.getStackInSlot(TARGET_SLOT);
        ChemicalStack chemical = chemicalTank.getStack();
        if (target.isEmpty() || chemical.isEmpty())
            return null;
        return MekanismRecipeType.COMPRESSING.getInputCache().findFirstRecipe(level, target, chemical);
    }

    /** 한 번 누를 때 소모하는 화학 물질 양. 틱당 소모 레시피는 Mekanism의 기본 가공 시간만큼 곱한다. */
    public static long totalChemicalCost(ItemStackChemicalToItemStackRecipe recipe, ChemicalStack chemical) {
        long amount = recipe.getChemicalInput().getNeededAmount(chemical);
        return recipe.perTickUsage() ? amount * TileEntityAdvancedElectricMachine.BASE_TICKS_REQUIRED : amount;
    }

    /**
     * 화학 변환 슬롯의 아이템 하나를 탱크에 넣는다. 변환량이 전부 들어갈 때만 한다 - 반만 들어가면 나머지가
     * 증발하므로, Mekanism처럼 그런 아이템은 슬롯에 남겨 둔다.
     */
    private void convertChemicalItem() {
        if (chemicalTank.getNeeded() == 0)
            return;
        ItemStack held = inventory.getStackInSlot(CHEMICAL_ITEM_SLOT);
        ItemStackToChemicalRecipe recipe = findConversion(held);
        if (recipe == null)
            return;

        ItemStack used = recipe.getInput().getMatchingInstance(held);
        if (used.isEmpty())
            return;
        ChemicalStack made = recipe.getOutput(used);
        if (!chemicalTank.insert(made, Action.SIMULATE, AutomationType.INTERNAL).isEmpty())
            return;
        chemicalTank.insert(made, Action.EXECUTE, AutomationType.INTERNAL);
        inventory.extractItem(CHEMICAL_ITEM_SLOT, used.getCount(), false);
        setChanged();
    }

    // --- 동작 -----------------------------------------------------------------------------------

    /** 이번 프레임 헤드 위치(블록 단위). */
    public float getRamOffset(float partialTicks) {
        float p = Mth.lerp(partialTicks, prevProgress, progress);
        float reach = p <= 1 ? p : 2 - p;
        return reach * TRAVEL_PIXELS / 16f;
    }

    @Override
    public void tick() {
        super.tick();
        prevProgress = progress;

        if (level != null && !level.isClientSide)
            convertChemicalItem();

        float rpm = Math.abs(getSpeed());
        if (rpm == 0)
            return;

        if (!running) {
            if (level != null && !level.isClientSide && canStart())
                start();
            return;
        }

        progress += 2 / (CYCLE_TICKS_AT_64 * Mth.clamp(64 / rpm, .25f, 4f));

        // 접촉. 결과물은 여기서 한 번만 만든다.
        if (progress >= 1 && !pressed) {
            pressed = true;
            if (level != null && !level.isClientSide)
                press();
        }

        // 복귀. 이제야 다음 레시피를 볼 수 있다.
        if (progress >= 2) {
            progress = 0;
            prevProgress = 0;
            running = false;
            pressed = false;
            if (level != null && !level.isClientSide)
                sendData();
        }
    }

    private boolean canStart() {
        ItemStackChemicalToItemStackRecipe recipe = findRecipe();
        return recipe != null && hasChemicalFor(recipe) && outputFits(recipe);
    }

    /** 탱크에 이번 한 번 누를 양이 전부 있는지. */
    private boolean hasChemicalFor(ItemStackChemicalToItemStackRecipe recipe) {
        ChemicalStack chemical = chemicalTank.getStack();
        return recipe.getChemicalInput().testType(chemical) && chemical.getAmount() >= totalChemicalCost(recipe, chemical);
    }

    private void start() {
        running = true;
        pressed = false;
        progress = 0;
        prevProgress = 0;
        sendData();
    }

    /** 두 입력을 쓰고 결과를 남긴다. 한 주기에 시간이 걸리므로 여기서 다시 확인한다. */
    private void press() {
        ItemStackChemicalToItemStackRecipe recipe = findRecipe();
        if (recipe == null || !hasChemicalFor(recipe) || !outputFits(recipe))
            return;

        ItemStack target = inventory.getStackInSlot(TARGET_SLOT);
        ChemicalStack chemical = chemicalTank.getStack();
        ItemStack usedItem = recipe.getItemInput().getMatchingInstance(target);
        ItemStack result = recipe.getOutput(usedItem, recipe.getChemicalInput().getMatchingInstance(chemical));

        inventory.extractItem(TARGET_SLOT, usedItem.getCount(), false);
        chemicalTank.extract(totalChemicalCost(recipe, chemical), Action.EXECUTE, AutomationType.INTERNAL);

        ItemStack held = inventory.getStackInSlot(OUTPUT_SLOT);
        if (held.isEmpty())
            inventory.setStackInSlot(OUTPUT_SLOT, result);
        else
            held.grow(result.getCount());
        setChanged();
        sendData();
    }

    private boolean outputFits(ItemStackChemicalToItemStackRecipe recipe) {
        ItemStack target = inventory.getStackInSlot(TARGET_SLOT);
        ItemStack result = recipe.getOutput(recipe.getItemInput().getMatchingInstance(target),
                recipe.getChemicalInput().getMatchingInstance(chemicalTank.getStack()));
        ItemStack held = inventory.getStackInSlot(OUTPUT_SLOT);
        if (held.isEmpty())
            return true;
        return ItemStack.isSameItemSameComponents(held, result)
                && held.getCount() + result.getCount() <= held.getMaxStackSize();
    }

    // --- 접근 -----------------------------------------------------------------------------------

    /** 앞쪽: 대상 아이템을 넣고 결과를 뺀다. */
    public IItemHandler frontHandler() {
        return new RangedWrapper(inventory, TARGET_SLOT, OUTPUT_SLOT + 1);
    }

    /** 받침대가 대신 내주는 것: 화학 변환 슬롯 하나. */
    public IItemHandler chemicalItemHandler() {
        return new RangedWrapper(inventory, CHEMICAL_ITEM_SLOT, CHEMICAL_ITEM_SLOT + 1);
    }

    /** 회전 헤드가 들고 있는 것과 램이 가져오는 것. 렌더러가 그린다. */
    public ItemStack getTargetItem() {
        return inventory.getStackInSlot(TARGET_SLOT);
    }

    public ItemStack getChemicalItem() {
        return inventory.getStackInSlot(CHEMICAL_ITEM_SLOT);
    }

    @Override
    public List<IChemicalTank> getChemicalTanks(@Nullable Direction side) {
        return tanks;
    }

    @Override
    public void onContentsChanged() {
        setChanged();
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Inventory", inventory.serializeNBT(registries));
        compound.putBoolean("Running", running);
        compound.putBoolean("Pressed", pressed);
        compound.putFloat("Progress", progress);
        compound.put("ChemicalTank", chemicalTank.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        if (compound.contains("Inventory"))
            inventory.deserializeNBT(registries, compound.getCompound("Inventory"));
        running = compound.getBoolean("Running");
        pressed = compound.getBoolean("Pressed");
        progress = compound.getFloat("Progress");
        if (compound.contains("ChemicalTank"))
            chemicalTank.deserializeNBT(registries, compound.getCompound("ChemicalTank"));
        prevProgress = progress;
    }

    /**
     * 부서질 때 세 슬롯의 내용물을 돌려준다. 받침대를 부숴도 본체가 함께 부서지며 여기를 거친다.
     * 탱크의 화학 물질은 담을 아이템이 없으므로 돌려주지 않는다.
     */
    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, inventory);
    }
}
