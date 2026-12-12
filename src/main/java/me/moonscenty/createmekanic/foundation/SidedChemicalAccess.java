package me.moonscenty.createmekanic.foundation;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import mekanism.api.chemical.IChemicalTank;
import mekanism.api.chemical.IMekanismChemicalHandler;
import net.minecraft.core.Direction;

/**
 * 요청받은 면에 묶인 기계의 화학 핸들러.
 *
 * <p>Mekanism 탱크는 요청자의 {@code AutomationType}에 따라 넣기·빼기를 허용한다. 입력 탱크는 밖에서
 * 빼는 것을, 출력 탱크는 밖에서 넣는 것을 막는다. 어느 쪽인지는 호출에 실린 {@code Direction}으로
 * 정해지는데, {@link IMekanismChemicalHandler}의 기본 면은 {@code null}(내부)이다. 그래서 기계 자신을
 * 그대로 capability로 내주면 모든 파이프가 내부 권한을 갖게 된다. 이 래퍼가 그 면을 붙여 준다.</p>
 */
public record SidedChemicalAccess(IMekanismChemicalHandler machine, @Nullable Direction side)
        implements IMekanismChemicalHandler {

    @Override
    @Nullable
    public Direction getSideFor() {
        return side;
    }

    @Override
    public List<IChemicalTank> getChemicalTanks(@Nullable Direction side) {
        return machine.getChemicalTanks(side);
    }

    @Override
    public void onContentsChanged() {
        machine.onContentsChanged();
    }
}
