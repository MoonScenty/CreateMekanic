package me.moonscenty.createmekanic;

import me.moonscenty.createmekanic.registry.CMPartialModels;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

/**
 * 클라이언트 진입점. 블록 엔티티 렌더러와 Flywheel 비주얼은 CMBlockEntityTypes에서 Registrate로 붙인다.
 */
@Mod(value = CreateMekanic.MODID, dist = Dist.CLIENT)
public class CreateMekanicClient {

    public CreateMekanicClient(ModContainer container) {
        // 클래스를 건드려야 PartialModel 필드가 베이킹 대상으로 등록된다.
        CMPartialModels.init();
    }
}
