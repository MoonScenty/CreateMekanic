package me.moonscenty.createmekanic.content.compressor;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * 받침대는 인벤토리를 갖지 않고, 본체의 화학 변환 슬롯을 자기 아이템 capability로 내준다.
 * 그래서 가공할 아이템은 앞(회전 헤드 아래)으로, 오스뮴은 뒤로 넣는다. 깔때기 두 개, 필터 없이.
 */
public class MechanicalCompressorCradleBlockEntity extends KineticBlockEntity {

    public MechanicalCompressorCradleBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event,
            BlockEntityType<MechanicalCompressorCradleBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.chemicalItemHandler());
    }

    /** 본체가 없으면 null. */
    @Nullable
    private IItemHandler chemicalItemHandler() {
        if (level == null)
            return null;
        BlockPos masterPos = MechanicalCompressorCradleBlock.masterPos(worldPosition, getBlockState());
        return level.getBlockEntity(masterPos) instanceof MechanicalCompressorBlockEntity master
                ? master.chemicalItemHandler()
                : null;
    }
}
