package me.moonscenty.createmekanic;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

// 클라이언트 전용 초기화 (렌더러, 파트 모델 등). 데디케이티드 서버에서는 로드되지 않는다.
@Mod(value = CreateMekanic.MODID, dist = Dist.CLIENT)
public class CreateMekanicClient {
    public CreateMekanicClient(ModContainer container) {
    }
}
