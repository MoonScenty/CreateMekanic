package me.moonscenty.createmekanic.content.vat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.basin.BasinOperatingBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.item.SmartInventory;

import net.createmod.catnip.data.Couple;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/**
 * {@link VatBlock}의 처리 루프. Create의 {@code MechanicalMixerBlockEntity}를 줄여 옮겼다.
 *
 * <p>동작 주기는 Create와 같다. 헤드가 20틱 동안 내려가고, 내려간 동안 레시피가 돌고, 20틱 동안
 * 올라온다. 내려가 있는 시간은 Mixer와 같은 방식으로 RPM에 따라 줄어든다.</p>
 *
 * <p>Create의 Basin 레시피 대신 Mekanism 레시피를 돌리므로, 레시피를 찾고 적용하는 부분은 하위 클래스가
 * 맡는다: {@link #getMatchingRecipes}, {@link #matchBasinRecipe}, {@link #applyRecipe}.</p>
 */
public abstract class VatBlockEntity extends BasinOperatingBlockEntity {

    public int runningTicks;
    public int processingTicks;
    public boolean running;

    public VatBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** 레시피 한 번의 기준 가공 시간(틱). Create 레시피의 {@code processing_time}에 해당한다. */
    protected abstract int getProcessingDuration(Recipe<?> recipe);

    /**
     * 레시피를 한 번 적용한다: 입력을 쓰고 결과를 Basin에 넣는다. 입력이 사라졌거나 결과가 들어가지
     * 않으면 아무것도 바꾸지 않고 false를 돌려준다.
     */
    protected abstract boolean applyRecipe(BasinBlockEntity basin, Recipe<?> recipe);

    /**
     * Basin 입력 칸의 같은 아이템끼리 합친 목록. Basin은 한 칸에 16개까지라 Mekanism 레시피의 개수
     * 조건을 한 칸만으로는 못 채울 수 있다.
     */
    protected static List<ItemStack> pooledInputs(BasinBlockEntity basin) {
        IItemHandlerModifiable inv = basin.getInputInventory();
        List<ItemStack> pooled = new ArrayList<>();
        for (int slot = 0; slot < inv.getSlots(); slot++) {
            ItemStack stack = inv.getStackInSlot(slot);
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

    /** 같은 아이템이 여러 칸에 나뉘어 있을 수 있으므로 칸을 돌며 필요한 만큼 뺀다. */
    protected static void consumeInput(BasinBlockEntity basin, ItemStack used) {
        IItemHandlerModifiable inv = basin.getInputInventory();
        int remaining = used.getCount();
        for (int slot = 0; slot < inv.getSlots() && remaining > 0; slot++) {
            if (!ItemStack.isSameItemSameComponents(inv.getStackInSlot(slot), used))
                continue;
            remaining -= inv.extractItem(slot, remaining, false).getCount();
        }
    }

    public float getRenderedHeadOffset(float partialTicks) {
        int localTick;
        float offset = 0;
        if (running) {
            if (runningTicks < 20) {
                localTick = runningTicks;
                float num = (localTick + partialTicks) / 20f;
                num = ((2 - Mth.cos((float) (num * Math.PI))) / 2);
                offset = num - .5f;
            } else if (runningTicks <= 20) {
                offset = 1;
            } else {
                localTick = 40 - runningTicks;
                float num = (localTick - partialTicks) / 20f;
                num = ((2 - Mth.cos((float) (num * Math.PI))) / 2);
                offset = num - .5f;
            }
        }
        return offset + 7 / 16f;
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).expandTowards(0, -1.5, 0);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        running = compound.getBoolean("Running");
        runningTicks = compound.getInt("Ticks");
        super.read(compound, registries, clientPacket);

        if (clientPacket && hasLevel())
            getBasin().ifPresent(basin -> basin.setAreFluidsMoving(running && runningTicks <= 20));
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putBoolean("Running", running);
        compound.putInt("Ticks", runningTicks);
        super.write(compound, registries, clientPacket);
    }

    @Override
    public void tick() {
        super.tick();

        if (runningTicks >= 40) {
            running = false;
            runningTicks = 0;
            basinChecker.scheduleUpdate();
            return;
        }

        float speed = Math.abs(getSpeed());
        if (running && level != null) {
            if (level.isClientSide && runningTicks == 20)
                renderParticles();

            if (getSpeed() == 0 || !isSpeedRequirementFulfilled()) {
                if (runningTicks < 20)
                    runningTicks = 40 - runningTicks;
                else if (runningTicks == 20)
                    runningTicks++;
            }

            if ((!level.isClientSide || isVirtual()) && runningTicks == 20) {
                if (processingTicks < 0) {
                    float recipeSpeed = 1;
                    if (currentRecipe != null) {
                        int duration = getProcessingDuration(currentRecipe);
                        if (duration != 0)
                            recipeSpeed = duration / 100f;
                    }

                    processingTicks = Math.max((Mth.log2((int) (512 / speed))) * Mth.ceil(recipeSpeed * 15) + 1, 1);

                    Optional<BasinBlockEntity> basin = getBasin();
                    if (basin.isPresent()) {
                        Couple<SmartFluidTankBehaviour> tanks = basin.get().getTanks();
                        if (!tanks.getFirst().isEmpty() || !tanks.getSecond().isEmpty())
                            level.playSound(null, worldPosition, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT,
                                    SoundSource.BLOCKS, .75f, speed < 65 ? .75f : 1.5f);
                    }

                } else {
                    processingTicks--;
                    if (processingTicks == 0) {
                        runningTicks++;
                        processingTicks = -1;
                        applyBasinRecipe();
                        sendData();
                    }
                }
            }

            if (runningTicks != 20)
                runningTicks++;
        }
    }

    public void renderParticles() {
        Optional<BasinBlockEntity> basin = getBasin();
        if (basin.isEmpty() || level == null)
            return;

        for (SmartInventory inv : basin.get().getInvs()) {
            for (int slot = 0; slot < inv.getSlots(); slot++) {
                ItemStack stackInSlot = inv.getItem(slot);
                if (stackInSlot.isEmpty())
                    continue;
                spillParticle(new ItemParticleOption(ParticleTypes.ITEM, stackInSlot));
            }
        }
    }

    protected void spillParticle(ParticleOptions data) {
        float angle = level.random.nextFloat() * 360;
        Vec3 offset = new Vec3(0, 0, 0.25f);
        offset = VecHelper.rotate(offset, angle, Axis.Y);
        Vec3 target = VecHelper.rotate(offset, getSpeed() > 0 ? 25 : -25, Axis.Y).add(0, .25f, 0);
        Vec3 center = offset.add(VecHelper.getCenterOf(worldPosition));
        target = VecHelper.offsetRandomly(target.subtract(offset), level.random, 1 / 128f);
        level.addParticle(data, center.x, center.y - 1.75f, center.z, target.x, target.y, target.z);
    }

    /**
     * Create의 {@code applyBasinRecipe}를 Create의 {@code BasinRecipe.apply} 대신 {@link #applyRecipe}로
     * 돌리도록 다시 썼다. 나머지(같은 레시피 계속 돌리기, Basin 갱신 알림)는 원본 그대로다.
     */
    @Override
    protected void applyBasinRecipe() {
        if (currentRecipe == null)
            return;

        Optional<BasinBlockEntity> optionalBasin = getBasin();
        if (optionalBasin.isEmpty())
            return;
        BasinBlockEntity basin = optionalBasin.get();
        boolean wasEmpty = basin.canContinueProcessing();
        if (!applyRecipe(basin, currentRecipe))
            return;

        basin.inputTank.sendDataImmediately();

        if (wasEmpty && matchBasinRecipe(currentRecipe)) {
            continueWithPreviousRecipe();
            sendData();
        }

        basin.notifyChangeOfContents();
    }

    @Override
    public void startProcessingBasin() {
        if (running && runningTicks <= 20)
            return;
        super.startProcessingBasin();
        running = true;
        runningTicks = 0;
    }

    @Override
    public boolean continueWithPreviousRecipe() {
        runningTicks = 20;
        return true;
    }

    @Override
    protected void onBasinRemoved() {
        if (!running)
            return;
        runningTicks = 40;
        running = false;
    }

    @Override
    protected boolean isRunning() {
        return running;
    }
}
