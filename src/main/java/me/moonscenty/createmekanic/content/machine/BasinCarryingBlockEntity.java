package me.moonscenty.createmekanic.content.machine;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.item.SmartInventory;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/**
 * Basin 위에 서는 대신 Basin을 품고 다니는 기계.
 *
 * <p>대부분의 Basin 기계는 아래에 놓인 진짜 Basin을 쓴다. 이 기계들은 그럴 수 없다: Basin이 헤드와 함께
 * 움직여야 하는데, 월드의 블록은 한 픽셀도 움직일 수 없다. 그래서 Basin을 기계 <em>안에</em> 끼운다 -
 * 아이템으로 갖고, 렌더러가 그리고, 함께 흔든다. 입력·출력 칸은 Basin과 같은 모양으로 기계가 직접 갖고,
 * 같은 capability로 내주므로 깔때기와 Mechanical Arm은 차이를 모른다.</p>
 *
 * <p>Basin이 없으면 인벤토리도 없다. 빈 받침대가 아이템을 삼키지 않고 거부하게 하려는 것이다.</p>
 *
 * <p>레시피를 찾고 적용하는 것은 하위 클래스가 한다. Mekanism 레시피는 화학 물질이 섞여 있어 기계마다
 * 다르다.</p>
 */
public abstract class BasinCarryingBlockEntity extends KineticBlockEntity {

    public final SmartInventory inputInventory;
    public final SmartInventory outputInventory;
    protected final IItemHandlerModifiable itemCapability;

    public int processingTicks = -1;
    public boolean running;
    protected boolean contentsChanged = true;

    private ItemStack installedBasin = ItemStack.EMPTY;

    public BasinCarryingBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        inputInventory = new SmartInventory(9, this, (slot, stack) -> isValidInput(stack));
        inputInventory.whenContentsChanged($ -> contentsChanged = true);
        outputInventory = new SmartInventory(9, this).forbidInsertion().withMaxStackSize(64);
        itemCapability = new CombinedInvWrapper(inputInventory, outputInventory);
    }

    public static <T extends BasinCarryingBlockEntity> void registerItemCapability(RegisterCapabilitiesEvent event,
            BlockEntityType<T> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type,
                (be, side) -> be.hasBasin() ? be.itemCapability : null);
    }

    // --- 하위 클래스 ----------------------------------------------------------------------------

    /** 입력 칸에 받을 아이템. 쓸 레시피가 없는 아이템으로 칸이 막히지 않게 한다. */
    protected abstract boolean isValidInput(ItemStack stack);

    /** 지금 내용물로 돌릴 수 있는 레시피. 없으면 null. */
    @Nullable
    protected abstract Recipe<?> findRecipe();

    /** 레시피를 한 번 적용한다. 입력이 사라졌거나 결과가 들어가지 않으면 아무것도 바꾸지 않고 false. */
    protected abstract boolean applyRecipe(Recipe<?> recipe);

    /** 레시피 한 번의 가공 시간(틱). */
    protected abstract int getProcessingDuration(Recipe<?> recipe);

    // --- Basin ----------------------------------------------------------------------------------

    public boolean hasBasin() {
        return !installedBasin.isEmpty();
    }

    public ItemStack getInstalledBasin() {
        return installedBasin;
    }

    public boolean installBasin(ItemStack stack) {
        if (hasBasin() || !stack.is(AllBlocks.BASIN.asItem()))
            return false;
        installedBasin = stack.copyWithCount(1);
        contentsChanged = true;
        basinChanged();
        return true;
    }

    /** Basin을 빼낸다. 안에 든 것은 {@link #spillContents()}로 먼저 꺼내야 한다. */
    public ItemStack removeBasin() {
        if (!hasBasin())
            return ItemStack.EMPTY;
        ItemStack basin = installedBasin;
        installedBasin = ItemStack.EMPTY;
        stopRunning();
        basinChanged();
        return basin;
    }

    /**
     * Basin을 끼우거나 빼면 이 기계가 내주는 capability가 바뀐다. 이웃은 받은 것(null 포함)을 캐시하고,
     * NeoForge는 블록이 무효화를 알릴 때만 다시 묻는다. 이게 없으면 빈 받침대를 본 깔때기는 Basin을
     * 끼운 뒤에도 계속 아무것도 못 보고, 반대로 Basin을 뺀 뒤에도 핸들러를 쥐고 있게 된다.
     */
    private void basinChanged() {
        setChanged();
        sendData();
        invalidateCapabilities();
    }

    /** 기계가 들고 있는 아이템 전부. 비울 때나 부술 때 쓴다. */
    public List<ItemStack> spillContents() {
        List<ItemStack> spilled = new ArrayList<>();
        for (SmartInventory inv : List.of(inputInventory, outputInventory))
            for (int slot = 0; slot < inv.getSlots(); slot++) {
                ItemStack stack = inv.getStackInSlot(slot);
                if (!stack.isEmpty())
                    spilled.add(stack.copy());
                inv.setStackInSlot(slot, ItemStack.EMPTY);
            }
        return spilled;
    }

    // --- 처리 -----------------------------------------------------------------------------------

    /** 같은 아이템끼리 합친 입력 목록. 레시피의 개수 조건을 여러 칸에 걸쳐 채울 수 있게 한다. */
    protected List<ItemStack> pooledInputs() {
        List<ItemStack> pooled = new ArrayList<>();
        for (int slot = 0; slot < inputInventory.getSlots(); slot++) {
            ItemStack stack = inputInventory.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            ItemStack existing = pooled.stream()
                    .filter(p -> ItemStack.isSameItemSameComponents(p, stack))
                    .findFirst()
                    .orElse(null);
            if (existing == null)
                pooled.add(stack.copy());
            else
                existing.grow(stack.getCount());
        }
        return pooled;
    }

    /** 입력 칸들에서 이 아이템을 개수만큼 뺀다. */
    protected void consumeInput(ItemStack used) {
        int remaining = used.getCount();
        for (int slot = 0; slot < inputInventory.getSlots() && remaining > 0; slot++) {
            ItemStack stack = inputInventory.getStackInSlot(slot);
            if (!ItemStack.isSameItemSameComponents(stack, used))
                continue;
            int taken = Math.min(remaining, stack.getCount());
            stack.shrink(taken);
            remaining -= taken;
        }
        inputInventory.setChanged();
        contentsChanged = true;
    }

    /** 결과가 출력 칸에 다 들어가는지 보거나 넣는다. */
    protected boolean acceptOutput(ItemStack result, boolean simulate) {
        outputInventory.allowInsertion();
        ItemStack remainder = result.copy();
        for (int slot = 0; slot < outputInventory.getSlots() && !remainder.isEmpty(); slot++)
            remainder = outputInventory.insertItem(slot, remainder, simulate);
        outputInventory.forbidInsertion();
        return remainder.isEmpty();
    }

    protected void stopRunning() {
        running = false;
        processingTicks = -1;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        if (getSpeed() == 0 || !hasBasin()) {
            if (running) {
                stopRunning();
                sendData();
            }
            return;
        }

        if (!running) {
            // Basin처럼 내용물이 바뀌었을 때만 일을 찾는다. 매 틱 모든 레시피를 뒤지지 않도록.
            if (!contentsChanged)
                return;
            contentsChanged = false;
            Recipe<?> recipe = findRecipe();
            if (recipe == null)
                return;
            running = true;
            processingTicks = Math.max(getProcessingDuration(recipe), 20);
            sendData();
            return;
        }

        if (processingTicks > 0) {
            processingTicks--;
            return;
        }

        // 기억해 둔 레시피가 아니라 다시 찾는다: 도는 동안 내용물이 바뀔 수 있고, 입력이 더는 맞지 않는
        // 레시피를 마치면 없던 것이 생긴다.
        Recipe<?> recipe = findRecipe();
        if (recipe != null)
            applyRecipe(recipe);
        stopRunning();
        contentsChanged = true;
        sendData();
    }

    @Override
    protected AABB createRenderBoundingBox() {
        // Basin이 한 칸 위에 얹혀 있다.
        return new AABB(worldPosition).expandTowards(0, 1.5, 0);
    }

    // --- 저장 -----------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (hasBasin())
            compound.put("Basin", installedBasin.save(registries));
        compound.putBoolean("Running", running);
        compound.putInt("ProcessingTicks", processingTicks);
        compound.put("InputItems", inputInventory.serializeNBT(registries));
        compound.put("OutputItems", outputInventory.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        installedBasin = compound.contains("Basin")
                ? ItemStack.parseOptional(registries, compound.getCompound("Basin"))
                : ItemStack.EMPTY;
        running = compound.getBoolean("Running");
        processingTicks = compound.getInt("ProcessingTicks");
        if (compound.contains("InputItems"))
            inputInventory.deserializeNBT(registries, compound.getCompound("InputItems"));
        if (compound.contains("OutputItems"))
            outputInventory.deserializeNBT(registries, compound.getCompound("OutputItems"));
        super.read(compound, registries, clientPacket);
    }
}
