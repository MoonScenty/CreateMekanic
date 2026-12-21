package me.moonscenty.createmekanic.content.chargepad;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;

import mekanism.api.Action;
import mekanism.api.energy.IStrictEnergyHandler;
import mekanism.common.integration.curios.CuriosIntegration;
import mekanism.common.integration.energy.EnergyCompatUtils;
import mekanism.common.util.UnitDisplayUtils.EnergyUnit;

import me.moonscenty.createmekanic.CreateMekanic;
import me.moonscenty.createmekanic.config.CMConfigs;

import net.createmod.catnip.lang.LangBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Mechanical Chargepad의 충전. Mekanism Chargepad처럼 매 틱 위에 올라선 개체를 찾아, 개체 자신의 배터리(Robit),
 * 인벤토리와 갑옷, Curios 슬롯의 전력 아이템 순서로 충전한다.
 *
 * <p>한 틱에 넣는 전력은 회전 속도에 비례한다: RPM × {@code chargepadEnergyPerRpm} FE. 이 양을 위에 있는 모든
 * 개체와 아이템이 나눠 받는다. Mekanism처럼 Mekanism 에너지 API로 넣으므로 Mekanism 아이템(J)과 다른 모드의
 * FE 아이템을 모두 충전한다.</p>
 */
public class MechanicalChargepadBlockEntity extends KineticBlockEntity {

    /** 발판 위 높이. 발판 윗면(7/16)에 선 개체의 발이 이 안에 들어온다. Mekanism Chargepad는 0.4블록이다. */
    private static final double DETECTION_HEIGHT = 0.75;

    public MechanicalChargepadBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** 지금 회전 속도에서 한 틱에 넣는 FE. */
    public long energyPerTick() {
        return (long) Math.abs(getSpeed()) * CMConfigs.server().kinetics.chargepadEnergyPerRpm.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        List<LivingEntity> entities = getSpeed() == 0 ? List.of()
                : level.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition.getX(), worldPosition.getY(),
                        worldPosition.getZ(), worldPosition.getX() + 1, worldPosition.getY() + DETECTION_HEIGHT,
                        worldPosition.getZ() + 1), entity -> !entity.isSpectator());
        setActive(!entities.isEmpty());

        // FE를 Mekanism 단위(J)로 바꿔 넣는다. Mekanism API는 FE 아이템도 받아 준다.
        long budget = EnergyUnit.FORGE_ENERGY.convertFrom(energyPerTick());
        for (LivingEntity entity : entities) {
            if (budget <= 0)
                break;
            budget = charge(EnergyCompatUtils.getStrictEnergyHandler(entity), budget);
            budget = charge(entity.getCapability(Capabilities.ItemHandler.ENTITY), budget);
            if (ModList.get().isLoaded("curios"))
                budget = charge(CuriosIntegration.getCuriosInventory(entity), budget);
        }
    }

    private static long charge(@Nullable IItemHandler inventory, long budget) {
        if (inventory == null)
            return budget;
        for (int slot = 0; slot < inventory.getSlots() && budget > 0; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty())
                budget = charge(EnergyCompatUtils.getStrictEnergyHandler(stack), budget);
        }
        return budget;
    }

    /** 넣고 남은 양을 돌려준다. */
    private static long charge(@Nullable IStrictEnergyHandler handler, long budget) {
        if (handler == null || budget <= 0)
            return budget;
        return handler.insertEnergy(budget, Action.EXECUTE);
    }

    /** Mekanism Chargepad처럼 켜지고 꺼질 때 압력판 소리를 낸다. */
    private void setActive(boolean active) {
        BlockState state = getBlockState();
        if (!state.hasProperty(MechanicalChargepadBlock.ACTIVE) || state.getValue(MechanicalChargepadBlock.ACTIVE) == active)
            return;
        level.setBlock(worldPosition, state.setValue(MechanicalChargepadBlock.ACTIVE, active), 3);
        level.playSound(null, worldPosition,
                active ? SoundEvents.STONE_PRESSURE_PLATE_CLICK_ON : SoundEvents.STONE_PRESSURE_PLATE_CLICK_OFF,
                SoundSource.BLOCKS, 0.3F, active ? 0.8F : 0.7F);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        lang().translate("gui.mechanical_chargepad.rate")
                .style(ChatFormatting.GRAY)
                .forGoggles(tooltip);
        CreateLang.number(energyPerTick())
                .add(CreateLang.text(" FE/t"))
                .style(ChatFormatting.AQUA)
                .forGoggles(tooltip, 1);
        return true;
    }

    private static LangBuilder lang() {
        return new LangBuilder(CreateMekanic.MODID);
    }
}
