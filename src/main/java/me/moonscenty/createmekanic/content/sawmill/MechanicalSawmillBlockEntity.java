package me.moonscenty.createmekanic.content.sawmill;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.content.processing.recipe.ProcessingInventory;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.infrastructure.config.AllConfigs;

import mekanism.api.recipes.SawmillRecipe;
import mekanism.api.recipes.SawmillRecipe.ChanceOutput;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.common.tile.machine.TileEntityPrecisionSawmill;

import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Clearable;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Mechanical Sawmill의 내용물과 처리. Create Mechanical Saw가 위를 볼 때 하는 일을 그대로 하고, 레시피만 Mekanism
 * {@code mekanism:sawing}을 쓴다: 주 결과물 하나와, 확률로 나오는 부산물 하나(대개 톱밥).
 *
 * <p>Create 톱처럼 기본 설정에서는 아이템을 하나씩 받는다(Create 서버 설정 {@code bulkCutting}이 켜져 있으면 한
 * 묶음씩). 다만 Mekanism 레시피 중에는 한 번에 여러 개를 먹는 것이 있어서(사다리 3개, 횃불 4개), 그런 아이템은
 * 레시피가 요구하는 개수까지 같은 아이템을 더 받고, 다 모이면 시작한다. 모이는 동안 벨트는 기다린다.</p>
 *
 * <p>레시피가 없는 아이템은 Create 톱처럼 그대로 지나간다. Create 톱의 필터 칸은 없다: Mekanism은 한 아이템에
 * 레시피가 하나뿐이라 고를 것이 없다. 상자(Package)를 뜯는 Create 톱의 기능도 없다.</p>
 *
 * <p>Create 코드를 옮긴 부분은 MIT - LICENSE-THIRD-PARTY.md 참고.</p>
 */
public class MechanicalSawmillBlockEntity extends KineticBlockEntity implements Clearable {

    /**
     * 레시피 한 번의 작업량. Mekanism Precision Sawmill의 기본 처리 시간(200틱)과 같은 값이다. Create 톱처럼 매 틱
     * 회전 속도 / 24만큼 줄어드므로 24 RPM에서 Mekanism과 같은 10초가 걸린다.
     */
    public static final int PROCESSING_DURATION = TileEntityPrecisionSawmill.BASE_TICKS_REQUIRED;
    /** 레시피가 없는 아이템이 지나가는 시간. Create 톱과 같다. */
    private static final int PASS_THROUGH_DURATION = 10;

    public ProcessingInventory inventory;
    private ItemStack playEvent = ItemStack.EMPTY;
    @Nullable
    private SawmillRecipe lastRecipe;

    public MechanicalSawmillBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        inventory = new ProcessingInventory(this::start) {

            /** 비어 있을 때, 또는 여러 개를 먹는 레시피의 입력을 모으는 중일 때 같은 아이템만 받는다. */
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                if (slot != 0)
                    return false;
                if (isEmpty())
                    return true;
                return isGathering() && ItemStack.isSameItemSameComponents(getStackInSlot(0), stack);
            }

            /** 하나씩 받는 설정이면 레시피가 한 번에 먹는 개수까지만 받는다. */
            @Override
            protected int getStackLimit(int slot, ItemStack stack) {
                int limit = super.getStackLimit(slot, stack);
                if (slot != 0 || AllConfigs.server().recipes.bulkCutting.get())
                    return limit;
                return Math.min(limit, Math.max(1, neededAmount(stack)));
            }
        };
        inventory.remainingTime = -1;
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event,
            BlockEntityType<MechanicalSawmillBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type,
                (be, context) -> context != Direction.DOWN ? be.inventory : null);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        behaviours.add(new DirectBeltInputBehaviour(this).allowingBeltFunnels());
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Inventory", inventory.serializeNBT(registries));
        super.write(compound, registries, clientPacket);

        if (!clientPacket || playEvent.isEmpty())
            return;
        compound.put("PlayEvent", playEvent.saveOptional(registries));
        playEvent = ItemStack.EMPTY;
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        inventory.deserializeNBT(registries, compound.getCompound("Inventory"));
        if (compound.contains("PlayEvent"))
            playEvent = ItemStack.parseOptional(registries, compound.getCompound("PlayEvent"));
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(getBlockPos()).inflate(.125f);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void tickAudio() {
        super.tickAudio();
        if (getSpeed() == 0)
            return;
        if (playEvent.isEmpty())
            return;

        boolean isWood = false;
        Item item = playEvent.getItem();
        if (item instanceof BlockItem blockItem) {
            Block block = blockItem.getBlock();
            isWood = block.getSoundType(block.defaultBlockState(), level, worldPosition, null) == SoundType.WOOD;
        }
        spawnEventParticles(playEvent);
        playEvent = ItemStack.EMPTY;
        if (!isWood)
            AllSoundEvents.SAW_ACTIVATE_STONE.playAt(level, worldPosition, 3, 1, true);
        else
            AllSoundEvents.SAW_ACTIVATE_WOOD.playAt(level, worldPosition, 3, 1, true);
    }

    /** Create {@code SawBlockEntity.tick}의 가공 부분. */
    @Override
    public void tick() {
        super.tick();

        if (getSpeed() == 0)
            return;
        if (inventory.remainingTime == -1) {
            if (!inventory.isEmpty() && !inventory.appliedRecipe)
                start(inventory.getStackInSlot(0));
            return;
        }

        float processingSpeed = Mth.clamp(Math.abs(getSpeed()) / 24, 1, 128);
        inventory.remainingTime -= processingSpeed;

        if (inventory.remainingTime > 0)
            spawnParticles(inventory.getStackInSlot(0));

        if (inventory.remainingTime < 5 && !inventory.appliedRecipe) {
            if (level.isClientSide && !isVirtual())
                return;
            playEvent = inventory.getStackInSlot(0);
            applyRecipe();
            inventory.appliedRecipe = true;
            inventory.recipeDuration = 20;
            inventory.remainingTime = 20;
            sendData();
            return;
        }

        Vec3 itemMovement = getItemMovementVec();
        Direction itemMovementFacing = Direction.getNearest(itemMovement.x, itemMovement.y, itemMovement.z);
        if (inventory.remainingTime > 0)
            return;
        inventory.remainingTime = 0;

        // 위에 벨트 Funnel이 있으면 그리로.
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            ItemStack tryExportingToBeltFunnel = getBehaviour(DirectBeltInputBehaviour.TYPE)
                    .tryExportingToBeltFunnel(stack, itemMovementFacing.getOpposite(), false);
            if (tryExportingToBeltFunnel != null) {
                if (tryExportingToBeltFunnel.getCount() != stack.getCount()) {
                    inventory.setStackInSlot(slot, tryExportingToBeltFunnel);
                    notifyUpdate();
                    return;
                }
                if (!tryExportingToBeltFunnel.isEmpty())
                    return;
            }
        }

        // 진행 방향 다음 칸에 벨트나 Depot이 있으면 그리로.
        BlockPos nextPos = worldPosition.offset(BlockPos.containing(itemMovement));
        DirectBeltInputBehaviour behaviour = BlockEntityBehaviour.get(level, nextPos, DirectBeltInputBehaviour.TYPE);
        if (behaviour != null) {
            boolean changed = false;
            if (!behaviour.canInsertFromSide(itemMovementFacing))
                return;
            if (level.isClientSide && !isVirtual())
                return;
            for (int slot = 0; slot < inventory.getSlots(); slot++) {
                ItemStack stack = inventory.getStackInSlot(slot);
                if (stack.isEmpty())
                    continue;
                ItemStack remainder = behaviour.handleInsertion(stack, itemMovementFacing, false);
                if (ItemStack.matches(remainder, stack))
                    continue;
                inventory.setStackInSlot(slot, remainder);
                changed = true;
            }
            if (changed) {
                setChanged();
                sendData();
            }
            return;
        }

        // 아니면 진행 방향으로 뱉는다.
        Vec3 outPos = VecHelper.getCenterOf(worldPosition).add(itemMovement.scale(.5f).add(0, .5, 0));
        Vec3 outMotion = itemMovement.scale(.0625).add(0, .125, 0);
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            ItemEntity entityIn = new ItemEntity(level, outPos.x, outPos.y, outPos.z, stack);
            entityIn.setDeltaMovement(outMotion);
            level.addFreshEntity(entityIn);
        }
        inventory.clear();
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        inventory.remainingTime = -1;
        sendData();
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void clearContent() {
        inventory.clear();
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, inventory);
    }

    // --- 레시피 ---------------------------------------------------------------------------------

    /**
     * 이 아이템 종류에 맞는 레시피. 개수는 보지 않는다: Mekanism은 요구 개수보다 적으면 레시피를 찾아 주지 않으므로
     * 한 묶음 가득 있다고 치고 찾는다.
     */
    @Nullable
    private SawmillRecipe findRecipe(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return null;
        ItemStack probe = stack.copyWithCount(Math.max(stack.getCount(), stack.getMaxStackSize()));
        if (lastRecipe != null && lastRecipe.test(probe))
            return lastRecipe;
        SawmillRecipe recipe = MekanismRecipeType.SAWING.getInputCache().findFirstRecipe(level, probe);
        if (recipe != null)
            lastRecipe = recipe;
        return recipe;
    }

    /** 레시피가 한 번에 먹는 개수. 레시피가 없으면 0. */
    private int neededAmount(ItemStack stack) {
        SawmillRecipe recipe = findRecipe(stack);
        return recipe == null ? 0 : (int) recipe.getInput().getNeededAmount(stack);
    }

    /** 입력 칸에 레시피가 요구하는 개수가 아직 모이지 않아 시작하지 않고 기다리는 중인지. */
    private boolean isGathering() {
        if (inventory.appliedRecipe || inventory.remainingTime != -1)
            return false;
        for (int slot = 1; slot < inventory.getSlots(); slot++)
            if (!inventory.getStackInSlot(slot).isEmpty())
                return false;
        ItemStack input = inventory.getStackInSlot(0);
        return !input.isEmpty() && input.getCount() < neededAmount(input);
    }

    public void insertItem(ItemEntity entity) {
        if (!entity.isAlive())
            return;
        if (level.isClientSide)
            return;
        if (inventory.isEmpty())
            inventory.clear();
        else if (!isGathering())
            return;

        ItemStack remainder = inventory.insertItem(0, entity.getItem().copy(), false);
        if (remainder.isEmpty())
            entity.discard();
        else
            entity.setItem(remainder);
    }

    /** 입력 칸이 바뀌면 불린다. 다 모였으면 시간을 재기 시작하고, 아니면 기다린다. Create 톱과 같은 시간 규칙이다. */
    public void start(ItemStack inserted) {
        if (inventory.isEmpty())
            return;
        if (level == null || level.isClientSide && !isVirtual())
            return;

        ItemStack input = inventory.getStackInSlot(0);
        SawmillRecipe recipe = findRecipe(input);
        if (recipe == null) {
            inventory.remainingTime = inventory.recipeDuration = PASS_THROUGH_DURATION;
            inventory.appliedRecipe = false;
            sendData();
            return;
        }
        if (input.getCount() < recipe.getInput().getNeededAmount(input)) {
            inventory.remainingTime = -1;
            inventory.recipeDuration = 0;
            inventory.appliedRecipe = false;
            sendData();
            return;
        }

        inventory.remainingTime = PROCESSING_DURATION * Math.max(1, (input.getCount() / 5));
        inventory.recipeDuration = inventory.remainingTime;
        inventory.appliedRecipe = false;
        sendData();
    }

    /**
     * 입력을 결과물로 바꾼다. 레시피를 입력 개수 / 요구 개수만큼 돌리고, 매번 부산물 확률을 새로 굴린다. 나누어떨어지지
     * 않은 입력은 결과물과 같이 내보낸다. 레시피가 없으면 입력을 그대로 둔다 - 그대로 지나간다.
     */
    private void applyRecipe() {
        ItemStack input = inventory.getStackInSlot(0).copy();
        SawmillRecipe recipe = findRecipe(input);
        if (recipe == null)
            return;
        int needed = (int) recipe.getInput().getNeededAmount(input);
        if (needed <= 0)
            return;
        int runs = input.getCount() / needed;
        if (runs <= 0)
            return;

        List<ItemStack> list = new ArrayList<>();
        ChanceOutput output = recipe.getOutput(input.copyWithCount(needed));
        for (int run = 0; run < runs; run++) {
            ItemStack main = output.getMainOutput();
            if (!main.isEmpty())
                ItemHelper.addToList(main, list);
            ItemStack secondary = run == 0 ? output.getSecondaryOutput() : output.nextSecondaryOutput();
            if (!secondary.isEmpty())
                ItemHelper.addToList(secondary, list);
        }
        int leftover = input.getCount() - runs * needed;
        if (leftover > 0)
            ItemHelper.addToList(input.copyWithCount(leftover), list);

        inventory.clear();
        for (int slot = 0; slot < list.size() && slot + 1 < inventory.getSlots(); slot++)
            inventory.setStackInSlot(slot + 1, list.get(slot));
    }

    // --- 표시 -----------------------------------------------------------------------------------

    protected void spawnEventParticles(ItemStack stack) {
        if (stack == null || stack.isEmpty())
            return;

        ParticleOptions particleData;
        if (stack.getItem() instanceof BlockItem blockItem)
            particleData = new BlockParticleOption(ParticleTypes.BLOCK, blockItem.getBlock().defaultBlockState());
        else
            particleData = new ItemParticleOption(ParticleTypes.ITEM, stack);

        RandomSource r = level.random;
        Vec3 v = VecHelper.getCenterOf(this.worldPosition).add(0, 5 / 16f, 0);
        for (int i = 0; i < 10; i++) {
            Vec3 m = VecHelper.offsetRandomly(new Vec3(0, 0.25f, 0), r, .125f);
            level.addParticle(particleData, v.x, v.y, v.z, m.x, m.y, m.y);
        }
    }

    protected void spawnParticles(ItemStack stack) {
        if (stack == null || stack.isEmpty())
            return;

        ParticleOptions particleData;
        float speed = 1;
        if (stack.getItem() instanceof BlockItem blockItem)
            particleData = new BlockParticleOption(ParticleTypes.BLOCK, blockItem.getBlock().defaultBlockState());
        else {
            particleData = new ItemParticleOption(ParticleTypes.ITEM, stack);
            speed = .125f;
        }

        RandomSource r = level.random;
        Vec3 vec = getItemMovementVec();
        Vec3 pos = VecHelper.getCenterOf(this.worldPosition);
        float offset = inventory.recipeDuration != 0 ? inventory.remainingTime / inventory.recipeDuration : 0;
        offset /= 2;
        if (inventory.appliedRecipe)
            offset -= .5f;
        level.addParticle(particleData, pos.x() + -vec.x * offset, pos.y() + .45f, pos.z() + -vec.z * offset,
                -vec.x * speed, r.nextFloat() * speed, -vec.z * speed);
    }

    /** 아이템이 지나가는 방향. 축과 직각이고, 도는 방향에 따라 앞뒤가 바뀐다. */
    public Vec3 getItemMovementVec() {
        boolean alongX = !getBlockState().getValue(MechanicalSawmillBlock.AXIS_ALONG_FIRST_COORDINATE);
        int offset = getSpeed() < 0 ? -1 : 1;
        return new Vec3(offset * (alongX ? 1 : 0), 0, offset * (alongX ? 0 : -1));
    }
}
