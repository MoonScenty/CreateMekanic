package me.moonscenty.createmekanic.foundation;

import java.util.function.Predicate;

import org.jetbrains.annotations.Nullable;

import mekanism.api.IContentsListener;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalTank;
import mekanism.api.chemical.attribute.ChemicalAttributeValidator;
import mekanism.api.functions.ConstantPredicates;

/** Mekanism 기본 팩토리로는 만들 수 없는 화학 탱크. */
public final class CMChemicalTanks {

    private CMChemicalTanks() {}

    /**
     * 방사성 화학 물질도 담는 입력 탱크.
     *
     * <p>{@link BasicChemicalTank#input}은 기본 속성 검사기를 쓰는데, 그 검사기는 검사를 요구하는 속성
     * (방사능)이 있는 화학 물질을 모두 거부한다. 플루토늄·폴로늄·핵폐기물이 그렇다. 출력 탱크는
     * {@link ChemicalAttributeValidator#ALWAYS_ALLOW}로 만들어지므로 문제가 없고, 방사성 물질을 <em>쓰는</em>
     * 기계도 들어오는 쪽에 같은 허가가 필요하다. 나머지는 {@code BasicChemicalTank.input}과 같다:
     * 밖에서 넣을 수 있고, 꺼내는 것은 기계 자신만 한다.</p>
     *
     * @param validator 담을 수 있는 화학 물질. 넣을 때마다, 그리고 유효성을 물을 때마다 검사한다.
     */
    public static IChemicalTank radioactiveInput(long capacity, Predicate<ChemicalStack> validator,
            @Nullable IContentsListener listener) {
        return BasicChemicalTank.createModern(capacity, ConstantPredicates.notExternal(),
                ConstantPredicates.alwaysTrueBi(), validator, ChemicalAttributeValidator.ALWAYS_ALLOW, listener);
    }
}
