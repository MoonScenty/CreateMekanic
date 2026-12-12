package me.moonscenty.createmekanic.content.crusher;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.sound.SoundScapes;
import com.simibubi.create.foundation.sound.SoundScapes.AmbienceGroup;

import mekanism.api.recipes.ItemStackToItemStackRecipe;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.common.tile.prefab.TileEntityElectricMachine;

import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.Clearable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/**
 * Mechanical Crusher의 내용물과 처리. Create Millstone과 같은 방식으로 돌고, 레시피만 Mekanism
 * {@code mekanism:crushing}을 쓴다.
 *
 * <p>Millstone처럼 입력 칸에 한 종류를 쌓아 두고 한 번에 레시피 한 번씩 처리한다. Mekanism 레시피는 한 번에 여러
 * 개를 먹는 것이 있어서(쿠키 4개, 나뭇잎 10개), 입력 칸에 그만큼 모일 때까지 기다렸다가 시작하고, 한 번 처리할 때
 * 그만큼 덜어 낸다. 결과물이 들어갈 자리가 없으면 입력을 덜지 않고 기다린다.</p>
 *
 * <p>Create 코드를 옮긴 부분은 MIT - LICENSE-THIRD-PARTY.md 참고.</p>
 */
public class MechanicalCrusherBlockEntity extends KineticBlockEntity implements Clearable {

    /**
     * 레시피 한 번의 작업량. Mekanism Crusher의 기본 처리 시간(200틱)과 같은 값이다. Millstone처럼 매 틱 회전 속도
     * / 16만큼 줄어드므로 16 RPM에서 Mekanism Crusher와 같은 10초가 걸린다.
     */
    public static final int PROCESSING_DURATION = TileEntityElectricMachine.BASE_TICKS_REQUIRED;
    /** 레시피 없는 아이템이 남아 있을 때 다시 볼 때까지. Millstone과 같다. */
    private static final int NO_RECIPE_DURATION = 100;

    public ItemStackHandler inputInv;
    public ItemStackHandler outputInv;
    public IItemHandler capability;
    public int timer;
    @Nullable
    private ItemStackToItemStackRecipe lastRecipe;

    public MechanicalCrusherBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        inputInv = new ItemStackHandler(1);
        outputInv = new ItemStackHandler(9);
        capability = new CrusherInventoryHandler();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event,
            BlockEntityType<MechanicalCrusherBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, context) -> be.capability);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(new DirectBeltInputBehaviour(this));
        super.addBehaviours(behaviours);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void tickAudio() {
        super.tickAudio();

        if (getSpeed() == 0)
            return;
        if (inputInv.getStackInSlot(0).isEmpty())
            return;

        float pitch = Mth.clamp((Math.abs(getSpeed()) / 256f) + .45f, .85f, 1f);
        SoundScapes.play(AmbienceGroup.MILLING, worldPosition, pitch);
    }

    @Override
    public void tick() {
        super.tick();

        if (getSpeed() == 0)
            return;
        for (int i = 0; i < outputInv.getSlots(); i++)
            if (outputInv.getStackInSlot(i).getCount() == outputInv.getSlotLimit(i))
                return;

        if (timer > 0) {
            timer -= getProcessingSpeed();

            if (level.isClientSide) {
                spawnParticles();
                return;
            }
            if (timer <= 0)
                process();
            return;
        }

        ItemStack input = inputInv.getStackInSlot(0);
        if (input.isEmpty())
            return;

        ItemStackToItemStackRecipe recipe = findRecipe(input);
        if (recipe == null) {
            timer = NO_RECIPE_DURATION;
            sendData();
            return;
        }
        // 한 번에 여러 개를 먹는 레시피는 그만큼 모일 때까지 기다린다.
        if (input.getCount() < recipe.getInput().getNeededAmount(input))
            return;

        timer = PROCESSING_DURATION;
        sendData();
    }

    /**
     * 이 아이템 종류에 맞는 레시피. 개수는 보지 않는다: Mekanism은 요구 개수보다 적으면 레시피를 찾아 주지 않으므로
     * 한 묶음 가득 있다고 치고 찾는다. 모자란지는 부르는 쪽이 따진다.
     */
    @Nullable
    private ItemStackToItemStackRecipe findRecipe(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return null;
        ItemStack probe = stack.copyWithCount(Math.max(stack.getCount(), stack.getMaxStackSize()));
        if (lastRecipe != null && lastRecipe.test(probe))
            return lastRecipe;
        ItemStackToItemStackRecipe recipe = MekanismRecipeType.CRUSHING.getInputCache().findFirstRecipe(level, probe);
        if (recipe != null)
            lastRecipe = recipe;
        return recipe;
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void clearContent() {
        for (int slot = 0; slot < inputInv.getSlots(); slot++)
            inputInv.setStackInSlot(slot, ItemStack.EMPTY);
        for (int slot = 0; slot < outputInv.getSlots(); slot++)
            outputInv.setStackInSlot(slot, ItemStack.EMPTY);
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, inputInv);
        ItemHelper.dropContents(level, worldPosition, outputInv);
    }

    /** 레시피 한 번: 입력에서 요구 개수만큼 덜고 결과물을 넣는다. 결과물이 다 들어가지 못하면 하지 않는다. */
    private void process() {
        ItemStack input = inputInv.getStackInSlot(0);
        ItemStackToItemStackRecipe recipe = findRecipe(input);
        if (recipe == null)
            return;
        ItemStack perRun = recipe.getInput().getMatchingInstance(input);
        if (perRun.isEmpty())
            return;
        ItemStack product = recipe.getOutput(perRun);
        if (!ItemHandlerHelper.insertItemStacked(outputInv, product.copy(), true).isEmpty())
            return;

        input.shrink(perRun.getCount());
        inputInv.setStackInSlot(0, input);
        ItemHandlerHelper.insertItemStacked(outputInv, product, false);

        sendData();
        setChanged();
    }

    public void spawnParticles() {
        ItemStack stackInSlot = inputInv.getStackInSlot(0);
        if (stackInSlot.isEmpty())
            return;

        ItemParticleOption data = new ItemParticleOption(ParticleTypes.ITEM, stackInSlot);
        float angle = level.random.nextFloat() * 360;
        Vec3 offset = new Vec3(0, 0, 0.5f);
        offset = VecHelper.rotate(offset, angle, Axis.Y);
        Vec3 target = VecHelper.rotate(offset, getSpeed() > 0 ? 25 : -25, Axis.Y);

        Vec3 center = offset.add(VecHelper.getCenterOf(worldPosition));
        target = VecHelper.offsetRandomly(target.subtract(offset), level.random, 1 / 128f);
        level.addParticle(data, center.x, center.y, center.z, target.x, target.y, target.z);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Timer", timer);
        compound.put("InputInventory", inputInv.serializeNBT(registries));
        compound.put("OutputInventory", outputInv.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        timer = compound.getInt("Timer");
        inputInv.deserializeNBT(registries, compound.getCompound("InputInventory"));
        outputInv.deserializeNBT(registries, compound.getCompound("OutputInventory"));
        super.read(compound, registries, clientPacket);
    }

    /** Millstone과 같다: RPM / 16, 최소 1. */
    public int getProcessingSpeed() {
        return Mth.clamp((int) Math.abs(getSpeed() / 16f), 1, 512);
    }

    /** Mekanism이 이 아이템 종류로 레시피를 갖고 있는지. 개수는 보지 않는다. */
    private boolean canProcess(ItemStack stack) {
        return level != null && MekanismRecipeType.CRUSHING.getInputCache().containsInput(level, stack);
    }

    /** 밖에서 보는 인벤토리: 입력 칸에는 갈 수 있는 것만 넣고, 결과 칸에서만 꺼낸다. Millstone과 같다. */
    private class CrusherInventoryHandler extends CombinedInvWrapper {

        public CrusherInventoryHandler() {
            super(inputInv, outputInv);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (outputInv == getHandlerFromIndex(getIndexForSlot(slot)))
                return false;
            return canProcess(stack) && super.isItemValid(slot, stack);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (outputInv == getHandlerFromIndex(getIndexForSlot(slot)))
                return stack;
            if (!isItemValid(slot, stack))
                return stack;
            return super.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (inputInv == getHandlerFromIndex(getIndexForSlot(slot)))
                return ItemStack.EMPTY;
            return super.extractItem(slot, amount, simulate);
        }
    }
}
